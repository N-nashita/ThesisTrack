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
class StudentIntegrationTest {

    @Autowired MockMvc mvc;

    @Test
    @WithMockUser(username = "s@x.com", roles = "STUDENT")
    void student_withoutSupervisor_seesWaitingPage() throws Exception {
        mvc.perform(get("/student/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("student/dashboard"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void admin_cannotOpenStudentDashboard() throws Exception {
        mvc.perform(get("/student/dashboard")).andExpect(status().isForbidden());
    }

    @Test
    void anonymous_cannotDownloadReports() throws Exception {
        mvc.perform(get("/submissions/1/download"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }
}