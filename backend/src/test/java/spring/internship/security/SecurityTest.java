package spring.internship.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;

import spring.internship.dto.LoginRequest;
import spring.internship.repository.UserRepository;

// les comptes viennent de DataInitializer
@SpringBootTest
@AutoConfigureMockMvc
class SecurityTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserRepository userRepository;
    @Value("${app.demo-password}")
    private String password;

    private ResultActions apiLogin(String username, String pwd) throws Exception {
        return mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new LoginRequest(username, pwd))));
    }

    private String token(String username) throws Exception {
        String body = apiLogin(username, password).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("token").asText();
    }

    // --- API (JWT) ---

    @Test
    void apiWithoutTokenReturns401Json() throws Exception {
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Authentication required"));
    }

    @Test
    void apiAcceptsAValidToken() throws Exception {
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token("teacher1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("teacher1"))
                .andExpect(jsonPath("$.roles[0]").value("TEACHER"));
    }

    // même navigateur : l'API reçoit aussi le cookie de session de l'administrateur
    @Test
    void apiKeepsTheAdministratorSession() throws Exception {
        MockHttpSession session = new MockHttpSession();
        String id = session.getId();
        mvc.perform(get("/api/auth/me").session(session).header("Authorization", "Bearer " + token("teacher1")))
                .andExpect(status().isOk());
        assertEquals(id, session.getId());
    }

    @Test
    void apiRejectsAnInvalidToken() throws Exception {
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer not.a.token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Transactional
    void apiRejectsTheTokenOfADisabledAccount() throws Exception {
        String token = token("student1");
        userRepository.findById("student1").orElseThrow().setActive(false);
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void apiLoginRejectsAWrongPassword() throws Exception {
        apiLogin("student1", "wrong").andExpect(status().isUnauthorized());
    }

    @Test
    void apiLoginReportsMissingFields() throws Exception {
        apiLogin("", "").andExpect(status().isBadRequest()).andExpect(jsonPath("$.fields.username").exists());
    }

    @Test
    void apiLoginRefusesAdministrators() throws Exception {
        apiLogin("admin", password).andExpect(status().isForbidden());
    }

    // --- pages Thymeleaf (session) ---

    @Test
    void pagesRedirectToLogin() throws Exception {
        mvc.perform(get("/home")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void adminSignsInWithTheForm() throws Exception {
        mvc.perform(formLogin().user("admin").password(password)).andExpect(redirectedUrl("/home"));
        mvc.perform(get("/home").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
    }

    @Test
    void teacherCannotOpenAdminPages() throws Exception {
        mvc.perform(get("/home").with(user("teacher1").roles("TEACHER")))
                .andExpect(status().isForbidden()).andExpect(forwardedUrl("/access-denied"));
    }

    @Test
    void formLoginRequiresTheCsrfToken() throws Exception {
        mvc.perform(post("/login").param("username", "admin").param("password", password))
                .andExpect(status().isForbidden());
    }
}
