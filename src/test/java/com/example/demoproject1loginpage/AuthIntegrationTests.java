package com.example.demoproject1loginpage;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class AuthIntegrationTests {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void registrationLoginAndAccountDeletionWorks() throws Exception {
        mockMvc.perform(post("/api/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"labuser\",\"password\":\"password123\"}"))
                .andExpect(status().isCreated());

        MvcResult login = mockMvc.perform(post("/api/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"labuser\",\"password\":\"password123\"}"))
                .andExpect(status().isOk())
                .andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);

        mockMvc.perform(get("/api/account").session(session))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/account").session(session).with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    void accountIsProtectedWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/api/account"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registrationRejectsPasswordsShorterThanEightCharacters() throws Exception {
        mockMvc.perform(post("/api/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"shortpass\",\"password\":\"short7\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.password").value("Password must be at least 8 characters long."));
    }

    @Test
    void registrationReturnsConflictOnlyForDuplicateUsernames() throws Exception {
        String username = "duplicate" + System.nanoTime();
        String request = "{\"username\":\"" + username + "\",\"password\":\"securePass123\"}";
        mockMvc.perform(post("/api/register").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/register").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isConflict());
    }

    @Test
    void loginRotatesExistingSessionId() throws Exception {
        MockHttpSession preLoginSession = new MockHttpSession();
        String oldSessionId = preLoginSession.getId();
        MvcResult result = mockMvc.perform(post("/api/login").with(csrf()).session(preLoginSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk()).andReturn();
        MockHttpSession authenticatedSession = (MockHttpSession) result.getRequest().getSession(false);
        assertNotEquals(oldSessionId, authenticatedSession.getId());
    }
}
