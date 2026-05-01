package org.example.clientbank.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityIntegrationTest {
    @Autowired MockMvc mockMvc;

    @Test void customersEndpointRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/customers"))
                .andExpect(status().is3xxRedirection());
    }

    @Test void customersEndpointAllowsAuthenticatedUser() throws Exception {
        mockMvc.perform(get("/customers").with(httpBasic("yaroslav@example.com", "password123")))
                .andExpect(status().isOk());
    }
}
