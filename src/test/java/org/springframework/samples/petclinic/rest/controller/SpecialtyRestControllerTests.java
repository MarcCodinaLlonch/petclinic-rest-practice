package org.springframework.samples.petclinic.rest.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.samples.petclinic.model.Specialty;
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
 * Tests de SpecialtyRestController: codis HTTP i JSON de cada endpoint,
 * amb el ClinicService mockejat.
 */
@SpringBootTest
@ContextConfiguration(classes = ApplicationTestConfig.class)
@WebAppConfiguration
class SpecialtyRestControllerTests {

    @Autowired
    private SpecialtyRestController specialtyRestController;

    @MockitoBean
    private ClinicService clinicService;

    private MockMvc mockMvc;
    private Specialty specialty;

    private static final String SPECIALTY_JSON = "{\"id\":1,\"name\":\"radiology\"}";

    @BeforeEach
    void init() {
        this.mockMvc = MockMvcBuilders.standaloneSetup(specialtyRestController)
            .setControllerAdvice(new ExceptionControllerAdvice())
            .build();

        specialty = new Specialty();
        specialty.setId(1);
        specialty.setName("surgery");
    }

    @Test
    @WithMockUser(roles = "VET_ADMIN")
    void listSpecialtiesSuccess() throws Exception {
        List<Specialty> list = new ArrayList<>();
        list.add(specialty);
        given(clinicService.findAllSpecialties()).willReturn(list);
        mockMvc.perform(get("/api/specialties").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].name").value("surgery"));
    }

    @Test
    @WithMockUser(roles = "VET_ADMIN")
    void listSpecialtiesEmptyReturnsNotFound() throws Exception {
        given(clinicService.findAllSpecialties()).willReturn(new ArrayList<>());
        mockMvc.perform(get("/api/specialties").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "VET_ADMIN")
    void getSpecialtySuccess() throws Exception {
        given(clinicService.findSpecialtyById(1)).willReturn(specialty);
        mockMvc.perform(get("/api/specialties/1").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("surgery"));
    }

    @Test
    @WithMockUser(roles = "VET_ADMIN")
    void getSpecialtyNotFound() throws Exception {
        given(clinicService.findSpecialtyById(999)).willReturn(null);
        mockMvc.perform(get("/api/specialties/999").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "VET_ADMIN")
    void addSpecialtyCreated() throws Exception {
        mockMvc.perform(post("/api/specialties")
                .contentType(MediaType.APPLICATION_JSON).content(SPECIALTY_JSON)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("radiology"));
        verify(clinicService).saveSpecialty(any(Specialty.class));
    }

    @Test
    @WithMockUser(roles = "VET_ADMIN")
    void updateSpecialtySuccess() throws Exception {
        given(clinicService.findSpecialtyById(1)).willReturn(specialty);
        mockMvc.perform(put("/api/specialties/1")
                .contentType(MediaType.APPLICATION_JSON).content(SPECIALTY_JSON)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());
        verify(clinicService).saveSpecialty(specialty);
    }

    @Test
    @WithMockUser(roles = "VET_ADMIN")
    void updateSpecialtyNotFound() throws Exception {
        given(clinicService.findSpecialtyById(999)).willReturn(null);
        mockMvc.perform(put("/api/specialties/999")
                .contentType(MediaType.APPLICATION_JSON).content(SPECIALTY_JSON)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "VET_ADMIN")
    void deleteSpecialtySuccess() throws Exception {
        given(clinicService.findSpecialtyById(1)).willReturn(specialty);
        mockMvc.perform(delete("/api/specialties/1").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());
        verify(clinicService).deleteSpecialty(specialty);
    }

    @Test
    @WithMockUser(roles = "VET_ADMIN")
    void deleteSpecialtyNotFound() throws Exception {
        given(clinicService.findSpecialtyById(999)).willReturn(null);
        mockMvc.perform(delete("/api/specialties/999").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }
}
