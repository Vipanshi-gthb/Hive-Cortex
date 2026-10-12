package com.hivecortex.controller;

import com.hivecortex.config.JwtService;
import com.hivecortex.entity.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=PostgreSQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false"
})
class SecurityAuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Test
    void unauthenticatedRequestReturns401() throws Exception {
        mockMvc.perform(get("/api/v1/debug/pm-only"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void developerRequestReturns403() throws Exception {
        String devToken = jwtService.generateToken("dev@hivecortex.com", UUID.randomUUID(), Role.DEVELOPER);

        mockMvc.perform(get("/api/v1/debug/pm-only")
                        .header("Authorization", "Bearer " + devToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void stakeholderRequestReturns403() throws Exception {
        String stakeholderToken = jwtService.generateToken("stakeholder@hivecortex.com", UUID.randomUUID(), Role.STAKEHOLDER);

        mockMvc.perform(get("/api/v1/debug/pm-only")
                        .header("Authorization", "Bearer " + stakeholderToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void projectManagerRequestReturns200() throws Exception {
        String pmToken = jwtService.generateToken("pm@hivecortex.com", UUID.randomUUID(), Role.PROJECT_MANAGER);

        mockMvc.perform(get("/api/v1/debug/pm-only")
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isOk());
    }
}
