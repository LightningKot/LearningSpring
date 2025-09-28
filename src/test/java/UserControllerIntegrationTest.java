import com.example.UserServAppMain;
import com.example.dto.UserRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = UserServAppMain.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateUser() throws Exception {
        UserRequest userRequest = new UserRequest("User Normal", "pochta@normal.qwe", 30);

        mockMvc.perform(post("/qwe_api/manage_users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("User Normal"))
                .andExpect(jsonPath("$.email").value("pochta@normal.qwe"))
                .andExpect(jsonPath("$.age").value(30))
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    void shouldReturnBadRequestForInvalidEmail() throws Exception {
        UserRequest userRequest = new UserRequest("User Normal", "invalid-email", 30);

        mockMvc.perform(post("/qwe_api/manage_users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldGetUserById() throws Exception {
        // First create a user
        UserRequest userRequest = new UserRequest("Qwe Qwe123", "qwe@qweqwe.com", 35);

        String response = mockMvc.perform(post("/qwe_api/manage_users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRequest)))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long userId = objectMapper.readTree(response).get("id").asLong();

        // Then get the user by ID
        mockMvc.perform(get("/qwe_api/manage_users/" + userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.name").value("Qwe Qwe123"))
                .andExpect(jsonPath("$.email").value("qwe@qweqwe.com"));
    }

    @Test
    void shouldUpdateUser() throws Exception {
        // First create a user
        UserRequest createRequest = new UserRequest("Staroe Name", "old@example.com", 20);

        String response = mockMvc.perform(post("/qwe_api/manage_users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long userId = objectMapper.readTree(response).get("id").asLong();

        // Then update the user
        UserRequest updateRequest = new UserRequest("Novoe Name", "new@example.com", 30);

        mockMvc.perform(put("/qwe_api/manage_users/" + userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Novoe Name"))
                .andExpect(jsonPath("$.email").value("new@example.com"))
                .andExpect(jsonPath("$.age").value(30));
    }

    @Test
    void shouldDeleteUser() throws Exception {
        // First create a user
        UserRequest userRequest = new UserRequest("I'm delete", "delete@example.com", 40);

        String response = mockMvc.perform(post("/qwe_api/manage_users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRequest)))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long userId = objectMapper.readTree(response).get("id").asLong();

        // Then delete the user
        mockMvc.perform(delete("/qwe_api/manage_users/" + userId))
                .andExpect(status().isNoContent());

        // Verify user is deleted
        mockMvc.perform(get("/qwe_api/manage_users/" + userId))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnNotFoundForNonExistentUser() throws Exception {
        mockMvc.perform(get("/qwe_api/manage_users/987"))
                .andExpect(status().isNotFound());
    }
}