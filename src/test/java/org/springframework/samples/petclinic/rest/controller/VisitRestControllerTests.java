package org.springframework.samples.petclinic.rest.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.samples.petclinic.model.Pet;
import org.springframework.samples.petclinic.model.Visit;
import org.springframework.samples.petclinic.rest.advice.ExceptionControllerAdvice;
import org.springframework.samples.petclinic.service.ClinicService;
import org.springframework.samples.petclinic.service.clinicService.ApplicationTestConfig;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests de VisitRestController: codis HTTP i JSON de cada endpoint,
 * amb el ClinicService mockejat.
 */
@SpringBootTest
@ContextConfiguration(classes = ApplicationTestConfig.class)
@WebAppConfiguration
class VisitRestControllerTests {

    @Autowired
    private VisitRestController visitRestController;

    @MockitoBean
    private ClinicService clinicService;

    private MockMvc mockMvc;
    private Visit visit;

    private static final String VISIT_DTO_JSON =
        "{\"id\":5,\"petId\":10,\"date\":\"2024-02-02\",\"description\":\"vacuna\"}";
    private static final String VISIT_FIELDS_JSON =
        "{\"date\":\"2024-03-03\",\"description\":\"revisio\"}";

    @BeforeEach
    void init() {
        this.mockMvc = MockMvcBuilders.standaloneSetup(visitRestController)
            .setControllerAdvice(new ExceptionControllerAdvice())
            .build();

        Pet pet = new Pet();
        pet.setId(10);

        visit = new Visit();
        visit.setId(5);
        visit.setPet(pet);
        visit.setDate(LocalDate.of(2024, 1, 1));
        visit.setDescription("rabies shot");
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void listVisitsSuccess() throws Exception {
        List<Visit> visits = new ArrayList<>();
        visits.add(visit);
        given(clinicService.findAllVisits()).willReturn(visits);
        mockMvc.perform(get("/api/visits").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(5))
            .andExpect(jsonPath("$[0].description").value("rabies shot"));
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void listVisitsEmptyReturnsNotFound() throws Exception {
        given(clinicService.findAllVisits()).willReturn(new ArrayList<>());
        mockMvc.perform(get("/api/visits").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void getVisitSuccess() throws Exception {
        given(clinicService.findVisitById(5)).willReturn(visit);
        mockMvc.perform(get("/api/visits/5").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(5))
            .andExpect(jsonPath("$.petId").value(10));
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void getVisitNotFound() throws Exception {
        given(clinicService.findVisitById(999)).willReturn(null);
        mockMvc.perform(get("/api/visits/999").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void addVisitCreated() throws Exception {
        mockMvc.perform(post("/api/visits")
                .contentType(MediaType.APPLICATION_JSON).content(VISIT_DTO_JSON)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.description").value("vacuna"));
        verify(clinicService).saveVisit(any(Visit.class));
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void updateVisitSuccess() throws Exception {
        given(clinicService.findVisitById(5)).willReturn(visit);
        mockMvc.perform(put("/api/visits/5")
                .contentType(MediaType.APPLICATION_JSON).content(VISIT_FIELDS_JSON)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());
        verify(clinicService).saveVisit(visit);
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void updateVisitNotFound() throws Exception {
        given(clinicService.findVisitById(999)).willReturn(null);
        mockMvc.perform(put("/api/visits/999")
                .contentType(MediaType.APPLICATION_JSON).content(VISIT_FIELDS_JSON)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void deleteVisitSuccess() throws Exception {
        given(clinicService.findVisitById(5)).willReturn(visit);
        mockMvc.perform(delete("/api/visits/5").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());
        verify(clinicService).deleteVisit(visit);
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void deleteVisitNotFound() throws Exception {
        given(clinicService.findVisitById(999)).willReturn(null);
        mockMvc.perform(delete("/api/visits/999").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }
}
