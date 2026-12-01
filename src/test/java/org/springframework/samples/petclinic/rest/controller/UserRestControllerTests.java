package org.springframework.samples.petclinic.rest.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.samples.petclinic.model.User;
import org.springframework.samples.petclinic.rest.advice.ExceptionControllerAdvice;
import org.springframework.samples.petclinic.service.UserService;
import org.springframework.samples.petclinic.service.clinicService.ApplicationTestConfig;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests de UserRestController: valida la creacio d'usuaris (201) i la
 * conversio de rols pel mapper, amb UserService mockejat.
 */
@SpringBootTest
@ContextConfiguration(classes = ApplicationTestConfig.class)
@WebAppConfiguration
class UserRestControllerTests {

    @Autowired
    private UserRestController userRestController;

    @MockitoBean
    private UserService userService;

    private MockMvc mockMvc;

    @BeforeEach
    void init() {
        this.mockMvc = MockMvcBuilders.standaloneSetup(userRestController)
            .setControllerAdvice(new ExceptionControllerAdvice())
            .build();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void addUserWithRolesCreated() throws Exception {
        String json = "{\"username\":\"marc\",\"password\":\"secret\",\"enabled\":true,"
            + "\"roles\":[{\"name\":\"ROLE_OWNER_ADMIN\"},{\"name\":\"ROLE_VET_ADMIN\"}]}";
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON).content(json)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.username").value("marc"))
            .andExpect(jsonPath("$.roles[0].name").value("ROLE_OWNER_ADMIN"));
        verify(userService).saveUser(any(User.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void addUserWithoutRolesCreated() throws Exception {
        String json = "{\"username\":\"anna\",\"password\":\"secret\",\"enabled\":false}";
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON).content(json)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.username").value("anna"));
        verify(userService).saveUser(any(User.class));
    }
}
