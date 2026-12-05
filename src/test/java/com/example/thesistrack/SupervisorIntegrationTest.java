package com.example.thesistrack;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SupervisorIntegrationTest {

    @Autowired MockMvc mvc;

    @Test
    @WithMockUser(username = "t@x.com", roles = "SUPERVISOR")
    void supervisor_canOpenOwnDashboard() throws Exception {
        mvc.perform(get("/supervisor/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("supervisor/dashboard"));
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void student_cannotOpenSupervisorDashboard() throws Exception {
        mvc.perform(get("/supervisor/dashboard")).andExpect(status().isForbidden());
    }

    @Test
    void anonymous_isRedirectedToLogin() throws Exception {
        mvc.perform(get("/supervisor/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }
}