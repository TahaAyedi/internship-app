package spring.internship.controller.rest;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;

import spring.internship.service.InternshipService;

// API REST, avec les données de DataInitializer : student1 est encadré par teacher1.
// Les jetons JWT sont testés dans SecurityTest, les règles métier dans FollowUpServicesTest
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApiTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private InternshipService internshipService;

    private String internship;

    @BeforeEach
    void findInternship() {
        internship = "/api/internships/" + internshipService.findForStudent("student1").getId();
    }

    private ResultActions call(String username, String method, String url, String body) throws Exception {
        var builder = request(HttpMethod.valueOf(method), url)
                .with(user(username).roles(username.startsWith("teacher") ? "TEACHER" : "STUDENT"));
        if (body != null) {
            builder.contentType(MediaType.APPLICATION_JSON).content(body);
        }
        return mvc.perform(builder);
    }

    private ResultActions get(String username, String url) throws Exception {
        return call(username, "GET", url, null);
    }

    // retourne l'id de l'objet créé
    private long create(String username, String url, String body) throws Exception {
        String json = call(username, "POST", url, body).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(json).get("id").asLong();
    }

    @Test
    void teacherListsAssignedInternships() throws Exception {
        get("teacher1", "/api/internships").andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].studentName").value("Amine Trabelsi"))
                .andExpect(jsonPath("$[0].progress").value(33))
                // jamais de compte ni de mot de passe dans la réponse
                .andExpect(jsonPath("$[0].student").doesNotExist());
        get("student1", "/api/internships").andExpect(status().isForbidden());
    }

    @Test
    void studentReadsOwnInternship() throws Exception {
        get("student1", "/api/internships/me").andExpect(status().isOk())
                .andExpect(jsonPath("$.companyName").value("Demo Software"))
                .andExpect(jsonPath("$.teacherName").value("Leila Mansour"));
        get("student3", "/api/internships/me").andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("You have no internship yet"));
        get("teacher1", "/api/internships/me").andExpect(status().isForbidden());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "/steps", "/meetings", "/observations", "/deliverables"})
    void onlyMembersReadAnInternship(String path) throws Exception {
        get("teacher1", internship + path).andExpect(status().isOk());
        get("student1", internship + path).andExpect(status().isOk());
        get("teacher2", internship + path).andExpect(status().isForbidden());
        get("student2", internship + path).andExpect(status().isForbidden());
    }

    @Test
    void stepGoesFromCreationToValidation() throws Exception {
        String step = "/api/steps/" + create("teacher1", internship + "/steps",
                "{\"title\":\"Defense\",\"dueDate\":\"2027-03-01\"}");
        call("teacher1", "PUT", step, "{\"title\":\"Final defense\",\"dueDate\":\"2027-03-02\"}")
                .andExpect(jsonPath("$.title").value("Final defense"))
                .andExpect(jsonPath("$.dueDate").value("2027-03-02"));
        // valider avant la déclaration de l'étudiant : conflit
        call("teacher1", "PUT", step + "/validate", "{}").andExpect(status().isConflict());
        call("teacher1", "PUT", step + "/submit", "{}").andExpect(status().isForbidden());

        call("student1", "PUT", step + "/submit", "{\"comment\":\"Slides ready\"}")
                .andExpect(jsonPath("$.status").value("SUBMITTED"));
        call("student1", "PUT", step + "/validate", "{}").andExpect(status().isForbidden());
        call("teacher1", "PUT", step + "/return", "{\"comment\":\"Too long\"}")
                .andExpect(jsonPath("$.status").value("RETURNED"))
                .andExpect(jsonPath("$.teacherComment").value("Too long"));
        call("student1", "PUT", step + "/submit", "{}").andExpect(status().isOk());
        call("teacher1", "PUT", step + "/validate", "{}").andExpect(jsonPath("$.status").value("VALIDATED"));
        // 2 étapes validées sur 4
        get("student1", internship).andExpect(jsonPath("$.progress").value(50));

        call("teacher1", "DELETE", step, null).andExpect(status().isNoContent());
        get("teacher1", internship + "/steps").andExpect(jsonPath("$", hasSize(3)));
    }

    @Test
    void teacherManagesMeetings() throws Exception {
        String body = "{\"dateTime\":\"2027-01-15T10:30\",\"location\":\"Room 1\"}";
        String meeting = "/api/meetings/" + create("teacher1", internship + "/meetings", body);
        call("teacher1", "PUT", meeting, "{\"dateTime\":\"2027-01-16T09:00\",\"notes\":\"Moved\"}")
                .andExpect(jsonPath("$.dateTime").value("2027-01-16T09:00:00"));
        get("student1", internship + "/meetings").andExpect(jsonPath("$[0].notes").value("Moved"));
        call("student1", "POST", internship + "/meetings", body).andExpect(status().isForbidden());
        call("student1", "DELETE", meeting, null).andExpect(status().isForbidden());
        call("teacher1", "DELETE", meeting, null).andExpect(status().isNoContent());
    }

    @Test
    void teacherAddsObservationsThatTheStudentReads() throws Exception {
        String body = "{\"type\":\"OBSERVATION\",\"content\":\"Good work\"}";
        create("teacher1", internship + "/observations", body);
        get("student1", internship + "/observations").andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].content").value("Good work"));
        call("student1", "POST", internship + "/observations", body).andExpect(status().isForbidden());
    }

    @Test
    void studentAddsDeliverables() throws Exception {
        String body = "{\"title\":\"Report\",\"url\":\"https://example.com/report\"}";
        String deliverable = "/api/deliverables/" + create("student1", internship + "/deliverables", body);
        get("teacher1", internship + "/deliverables").andExpect(jsonPath("$[0].title").value("Report"));
        call("teacher1", "POST", internship + "/deliverables", body).andExpect(status().isForbidden());
        call("teacher1", "DELETE", deliverable, null).andExpect(status().isForbidden());
        call("student1", "DELETE", deliverable, null).andExpect(status().isNoContent());
    }

    @Test
    void invalidRequestsReturn400WithAnExplanation() throws Exception {
        call("teacher1", "POST", internship + "/steps", "{\"title\":\" \"}")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fields.title").exists());
        call("teacher1", "POST", internship + "/meetings", "{\"location\":\"Room 1\"}")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fields.dateTime").exists());
        call("student1", "POST", internship + "/deliverables", "{\"title\":\"x\",\"url\":\"javascript:alert(1)\"}")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fields.url").exists());
        call("teacher1", "POST", internship + "/observations", "{\"type\":\"OTHER\",\"content\":\"x\"}")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("Invalid request body"));
        get("teacher1", "/api/internships/abc").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid value for id"));
        get("teacher1", "/api/internships/999999").andExpect(status().isNotFound());
    }
}
