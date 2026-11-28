
package com.klu.controller;

import com.klu.entity.User;
import com.klu.repository.UserRepository;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "eureka.client.enabled=false"
})
@AutoConfigureMockMvc
@Transactional
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    // Helper method
    private User createUser() {

        User user = new User();

        user.setName("Test User");
        user.setEmail("test@gmail.com");
        user.setPassword("123456");
        user.setRole("CUSTOMER");

        return userRepository.save(user);
    }

    // 1. Test user registration
    @Test
    void testRegisterUser() throws Exception {

        String json = """
            {
                "name": "New User",
                "email": "newuser@gmail.com",
                "password": "123456"
            }
            """;

        mockMvc.perform(post("/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New User"))
                .andExpect(jsonPath("$.role").value("CUSTOMER"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    // 2. Test getting all users
    @Test
    void testGetAllUsers() throws Exception {

        createUser();

        mockMvc.perform(get("/users")
                .with(user("test@gmail.com").roles("CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0]").exists());
    }

    // 3. Test getting user by ID
    @Test
    void testGetUserById() throws Exception {

        User user = createUser();

        mockMvc.perform(get("/users/" + user.getId())
                .with(user("test@gmail.com").roles("CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test User"));
    }

    // 4. Test getting current user profile
    @Test
    void testGetMyProfile() throws Exception {

        createUser();

        mockMvc.perform(get("/users/me")
                .with(user("test@gmail.com").roles("CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@gmail.com"));
    }

    // 5. Test updating user role as pharmacy
    @Test
    void testUpdateUserRole() throws Exception {

        User user = createUser();

        mockMvc.perform(put("/users/" + user.getId() + "/role")
                .param("role", "PHARMACY")
                .with(user("pharmacy@gmail.com").roles("PHARMACY")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("PHARMACY"));
    }

    // 6. Test customer cannot update role
    @Test
    void testCustomerCannotUpdateRole() throws Exception {

        User user = createUser();

        mockMvc.perform(put("/users/" + user.getId() + "/role")
                .param("role", "PHARMACY")
                .with(user("customer@gmail.com").roles("CUSTOMER")))
                .andExpect(status().isForbidden());
    }

    // 7. Test invalid role
    @Test
    void testInvalidRole() throws Exception {

        User user = createUser();

        mockMvc.perform(put("/users/" + user.getId() + "/role")
                .param("role", "ADMIN")
                .with(user("pharmacy@gmail.com").roles("PHARMACY")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Invalid role. Use CUSTOMER or PHARMACY"));
    }
}
