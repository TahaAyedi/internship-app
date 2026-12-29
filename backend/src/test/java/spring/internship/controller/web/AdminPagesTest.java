package spring.internship.controller.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.Cookie;
import spring.internship.model.Internship;
import spring.internship.model.Student;
import spring.internship.service.InternshipService;
import spring.internship.service.StudentService;

// Pages de l'administrateur, avec les données de DataInitializer
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(roles = "ADMIN")
class AdminPagesTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private StudentService studentService;
    @Autowired
    private InternshipService internshipService;

    private Internship internship1() {
        return internshipService.findForStudent("student1");
    }

    private Student student(String number) {
        return studentService.search(number, 0).getContent().get(0);
    }

    private MockHttpServletRequestBuilder studentForm(String url) {
        return post(url).with(csrf()).param("firstName", "New").param("lastName", "Person")
                .param("email", "new@example.com").param("studentNumber", "ST900");
    }

    private MockHttpServletRequestBuilder internshipForm(String url, Student student) {
        Internship existing = internship1();
        return post(url).with(csrf()).param("student", student.getId().toString())
                .param("teacher", existing.getTeacher().getId().toString())
                .param("company", existing.getCompany().getId().toString())
                .param("subject", "New subject").param("status", "PLANNED")
                .param("startDate", "2027-02-01").param("endDate", "2027-05-01");
    }

    @ParameterizedTest
    @CsvSource({"/student/index,Amine Trabelsi", "/teacher/index,Leila Mansour", "/company/index,Demo Software",
            "/internship/index,33 %", "/stats,16 %", "/home,Inventory tracking web application"})
    void listsShowTheData(String url, String expected) throws Exception {
        mvc.perform(get(url)).andExpect(status().isOk()).andExpect(content().string(containsString(expected)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/student/form", "/teacher/form", "/company/form", "/internship/form"})
    void emptyFormsOpen(String url) throws Exception {
        mvc.perform(get(url)).andExpect(status().isOk()).andExpect(content().string(containsString("_csrf")));
    }

    @Test
    @WithMockUser(roles = "TEACHER")
    void teachersAreRefused() throws Exception {
        for (String url : new String[] {"/student/index", "/internship/form", "/stats"}) {
            mvc.perform(get(url)).andExpect(status().isForbidden());
        }
    }

    @Test
    void searchFiltersTheList() throws Exception {
        mvc.perform(get("/student/index").param("keyword", "sarra"))
                .andExpect(content().string(containsString("Sarra Ben Ali")))
                .andExpect(content().string(not(containsString("Amine Trabelsi"))));
    }

    @Test
    void addsAStudent() throws Exception {
        mvc.perform(studentForm("/student/save").param("username", "newbie").param("password", "password1"))
                .andExpect(redirectedUrl("/student/index")).andExpect(flash().attributeExists("message"));
        assertEquals("newbie", student("ST900").getUser().getUsername());
    }

    @Test
    void studentFormShowsValidationErrors() throws Exception {
        mvc.perform(post("/student/save").with(csrf()).param("firstName", "").param("email", "wrong"))
                .andExpect(view().name("studentForm"))
                .andExpect(model().attributeHasFieldErrors("student", "firstName", "lastName", "email", "studentNumber"))
                .andExpect(content().string(containsString("must not be blank")));
    }

    @Test
    void studentFormKeepsTheInputAfterABusinessError() throws Exception {
        mvc.perform(studentForm("/student/save").param("username", "student1").param("password", "password1"))
                .andExpect(view().name("studentForm"))
                .andExpect(content().string(containsString("This username is already used")))
                .andExpect(content().string(containsString("new@example.com")))
                .andExpect(content().string(not(containsString("password1"))));
    }

    @Test
    void editsAStudent() throws Exception {
        String id = student("ST001").getId().toString();
        mvc.perform(get("/student/edit").param("id", id))
                .andExpect(content().string(containsString("type=\"email\"")))
                .andExpect(content().string(containsString("amine.trabelsi@example.com")))
                .andExpect(content().string(not(containsString("Initial password"))));
        mvc.perform(studentForm("/student/update").param("id", id)).andExpect(redirectedUrl("/student/index"));
        assertEquals("student1", student("ST900").getUser().getUsername());
    }

    @Test
    void refusedDeletionIsExplained() throws Exception {
        mvc.perform(post("/student/delete").with(csrf()).param("id", student("ST001").getId().toString()))
                .andExpect(redirectedUrl("/student/index")).andExpect(flash().attributeExists("error"));
        mvc.perform(post("/student/delete").with(csrf()).param("id", student("ST003").getId().toString()))
                .andExpect(flash().attribute("message", "Student deleted"));
    }

    @Test
    void addsAnInternshipOnlyForStudentsWithoutOne() throws Exception {
        mvc.perform(get("/internship/form"))
                .andExpect(content().string(containsString("Youssef Gharbi")))
                .andExpect(content().string(not(containsString("Amine Trabelsi"))));
        mvc.perform(internshipForm("/internship/save", student("ST003")))
                .andExpect(redirectedUrl("/internship/index"));
        assertEquals("New subject", internshipService.findForStudent("student3").getSubject());
    }

    @Test
    void editFormSelectsTheCurrentValues() throws Exception {
        Internship i = internship1();
        mvc.perform(get("/internship/edit").param("id", i.getId().toString()))
                .andExpect(content().string(matchesPattern("(?s).*<option value=\"" + i.getTeacher().getId()
                        + "\" selected=\"selected\">Leila Mansour</option>.*")))
                .andExpect(content().string(matchesPattern(
                        "(?s).*<option value=\"IN_PROGRESS\" selected=\"selected\">In progress</option>.*")))
                .andExpect(content().string(containsString("value=\"" + i.getStartDate() + "\"")));
    }

    @Test
    void reassignsTheTeacher() throws Exception {
        Internship i = internship1();
        Long other = internshipService.findForStudent("student2").getTeacher().getId();
        mvc.perform(post("/internship/update").with(csrf()).param("id", i.getId().toString())
                .param("student", i.getStudent().getId().toString()).param("teacher", other.toString())
                .param("company", i.getCompany().getId().toString()).param("subject", i.getSubject())
                .param("status", "IN_PROGRESS").param("startDate", "2027-02-01").param("endDate", "2027-05-01"))
                .andExpect(redirectedUrl("/internship/index"));
        assertEquals(2, internshipService.findForTeacher("teacher2").size());
    }

    @Test
    void internshipFormShowsErrors() throws Exception {
        mvc.perform(post("/internship/save").with(csrf()).param("subject", "x").param("status", "PLANNED")
                .param("teacher", "").param("startDate", "not-a-date"))
                .andExpect(view().name("internshipForm"))
                .andExpect(model().attributeHasFieldErrors("internship", "student", "teacher", "company", "startDate",
                        "endDate"));
    }

    @Test
    void internshipFormExplainsABusinessError() throws Exception {
        mvc.perform(internshipForm("/internship/save", internship1().getStudent()))
                .andExpect(view().name("internshipForm"))
                .andExpect(content().string(containsString("This student already has an internship")))
                .andExpect(content().string(containsString("New subject")));
    }

    @Test
    void internshipFormCannotChangeTheStudentsOwnData() throws Exception {
        mvc.perform(internshipForm("/internship/save", student("ST003")).param("student.email", "hacked@example.com"));
        assertEquals("youssef.gharbi@example.com", student("ST003").getEmail());
    }

    @Test
    void deletesAnInternship() throws Exception {
        mvc.perform(post("/internship/delete").with(csrf()).param("id", internship1().getId().toString()))
                .andExpect(redirectedUrl("/internship/index"));
        assertTrue(internshipService.findForTeacher("teacher1").isEmpty());
    }

    @Test
    void unknownIdShowsThe404Page() throws Exception {
        mvc.perform(get("/student/edit").param("id", "999999")).andExpect(status().isNotFound())
                .andExpect(content().string(containsString("Student not found")));
    }

    @Test
    void htmlInNamesIsEscaped() throws Exception {
        mvc.perform(post("/company/save").with(csrf()).param("name", "<script>alert(1)</script>"))
                .andExpect(redirectedUrl("/company/index"));
        mvc.perform(get("/company/index")).andExpect(content().string(not(containsString("<script>alert(1)"))));
    }

    @Test
    void pagesAndErrorsAreTranslated() throws Exception {
        Cookie french = new Cookie("lang", "fr");
        mvc.perform(get("/student/index").cookie(french))
                .andExpect(content().string(containsString("<html lang=\"fr\"")))
                .andExpect(content().string(containsString("Ajouter un étudiant")))
                .andExpect(content().string(containsString("Supprimer Amine Trabelsi et son compte de connexion ?")));
        mvc.perform(internshipForm("/internship/save", internship1().getStudent()).cookie(french))
                .andExpect(content().string(containsString("Cet étudiant a déjà un stage")));
        mvc.perform(post("/api/auth/login").cookie(french).contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"teacher1\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Nom d’utilisateur ou mot de passe incorrect"));
    }
}
