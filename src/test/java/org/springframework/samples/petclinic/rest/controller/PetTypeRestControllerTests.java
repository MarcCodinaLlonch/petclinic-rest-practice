package org.springframework.samples.petclinic.rest.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.samples.petclinic.model.PetType;
import org.springframework.samples.petclinic.rest.advice.ExceptionControllerAdvice;
import org.springframework.samples.petclinic.service.ClinicService;
import org.springframework.samples.petclinic.service.clinicService.ApplicationTestConfig;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests de PetTypeRestController: codis HTTP i JSON de cada endpoint,
 * amb el ClinicService mockejat.
 */
@SpringBootTest
@ContextConfiguration(classes = ApplicationTestConfig.class)
@WebAppConfiguration
class PetTypeRestControllerTests {

    @Autowired
    private PetTypeRestController petTypeRestController;

    @MockitoBean
    private ClinicService clinicService;

    private MockMvc mockMvc;
    private PetType petType;

    private static final String FIELDS_JSON = "{\"name\":\"hamster\"}";
    private static final String DTO_JSON = "{\"id\":1,\"name\":\"lizard\"}";

    @BeforeEach
    void init() {
        this.mockMvc = MockMvcBuilders.standaloneSetup(petTypeRestController)
            .setControllerAdvice(new ExceptionControllerAdvice())
            .build();

        petType = new PetType();
        petType.setId(1);
        petType.setName("cat");
    }

    @Test
    @WithMockUser(roles = "VET_ADMIN")
    void listPetTypesSuccess() throws Exception {
        List<PetType> list = new ArrayList<>();
        list.add(petType);
        given(clinicService.findAllPetTypes()).willReturn(list);
        mockMvc.perform(get("/api/pettypes").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].name").value("cat"));
    }

    @Test
    @WithMockUser(roles = "VET_ADMIN")
    void listPetTypesEmptyReturnsNotFound() throws Exception {
        given(clinicService.findAllPetTypes()).willReturn(new ArrayList<>());
        mockMvc.perform(get("/api/pettypes").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void getPetTypeSuccess() throws Exception {
        given(clinicService.findPetTypeById(1)).willReturn(petType);
        mockMvc.perform(get("/api/pettypes/1").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("cat"));
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void getPetTypeNotFound() throws Exception {
        given(clinicService.findPetTypeById(999)).willReturn(null);
        mockMvc.perform(get("/api/pettypes/999").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "VET_ADMIN")
    void addPetTypeCreated() throws Exception {
        mockMvc.perform(post("/api/pettypes")
                .contentType(MediaType.APPLICATION_JSON).content(FIELDS_JSON)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("hamster"));
        verify(clinicService).savePetType(any(PetType.class));
    }

    @Test
    @WithMockUser(roles = "VET_ADMIN")
    void updatePetTypeSuccess() throws Exception {
        given(clinicService.findPetTypeById(1)).willReturn(petType);
        mockMvc.perform(put("/api/pettypes/1")
                .contentType(MediaType.APPLICATION_JSON).content(DTO_JSON)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());
        verify(clinicService).savePetType(petType);
    }

    @Test
    @WithMockUser(roles = "VET_ADMIN")
    void updatePetTypeNotFound() throws Exception {
        given(clinicService.findPetTypeById(999)).willReturn(null);
        mockMvc.perform(put("/api/pettypes/999")
                .contentType(MediaType.APPLICATION_JSON).content(DTO_JSON)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "VET_ADMIN")
    void deletePetTypeSuccess() throws Exception {
        given(clinicService.findPetTypeById(1)).willReturn(petType);
        mockMvc.perform(delete("/api/pettypes/1").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());
        verify(clinicService).deletePetType(petType);
    }

    @Test
    @WithMockUser(roles = "VET_ADMIN")
    void deletePetTypeNotFound() throws Exception {
        given(clinicService.findPetTypeById(999)).willReturn(null);
        mockMvc.perform(delete("/api/pettypes/999").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }
}
