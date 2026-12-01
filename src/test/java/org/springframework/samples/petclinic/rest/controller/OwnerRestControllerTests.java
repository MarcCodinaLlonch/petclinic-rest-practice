package org.springframework.samples.petclinic.rest.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.samples.petclinic.model.Owner;
import org.springframework.samples.petclinic.model.Pet;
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

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests de OwnerRestController: valida codis HTTP i JSON de cada endpoint,
 * amb el ClinicService mockejat (no toca la base de dades).
 */
@SpringBootTest
@ContextConfiguration(classes = ApplicationTestConfig.class)
@WebAppConfiguration
class OwnerRestControllerTests {

    @Autowired
    private OwnerRestController ownerRestController;

    @MockitoBean
    private ClinicService clinicService;

    private MockMvc mockMvc;
    private Owner owner;

    private static final String OWNER_JSON =
        "{\"firstName\":\"George\",\"lastName\":\"Franklin\",\"address\":\"110 W. Liberty St.\","
        + "\"city\":\"Madison\",\"telephone\":\"6085551023\"}";
    private static final String PET_JSON =
        "{\"name\":\"Leo\",\"birthDate\":\"2020-01-01\",\"type\":{\"id\":1,\"name\":\"cat\"}}";
    private static final String VISIT_JSON =
        "{\"date\":\"2024-01-01\",\"description\":\"revisio\"}";

    @BeforeEach
    void init() {
        this.mockMvc = MockMvcBuilders.standaloneSetup(ownerRestController)
            .setControllerAdvice(new ExceptionControllerAdvice())
            .build();

        PetType cat = new PetType();
        cat.setId(1);
        cat.setName("cat");

        Pet pet = new Pet();
        pet.setId(10);
        pet.setName("Leo");
        pet.setType(cat);

        owner = new Owner();
        owner.setId(1);
        owner.setFirstName("George");
        owner.setLastName("Franklin");
        owner.setAddress("110 W. Liberty St.");
        owner.setCity("Madison");
        owner.setTelephone("6085551023");
        owner.addPet(pet);
    }

    // ---------- GET /api/owners ----------
    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void listOwnersAll() throws Exception {
        List<Owner> owners = new ArrayList<>();
        owners.add(owner);
        given(clinicService.findAllOwners()).willReturn(owners);
        mockMvc.perform(get("/api/owners").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].lastName").value("Franklin"));
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void listOwnersByLastName() throws Exception {
        List<Owner> owners = new ArrayList<>();
        owners.add(owner);
        given(clinicService.findOwnerByLastName("Franklin")).willReturn(owners);
        mockMvc.perform(get("/api/owners").param("lastName", "Franklin")
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].firstName").value("George"));
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void listOwnersEmptyReturnsNotFound() throws Exception {
        given(clinicService.findAllOwners()).willReturn(new ArrayList<>());
        mockMvc.perform(get("/api/owners").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }

    // ---------- GET /api/owners/{id} ----------
    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void getOwnerSuccess() throws Exception {
        given(clinicService.findOwnerById(1)).willReturn(owner);
        mockMvc.perform(get("/api/owners/1").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.city").value("Madison"));
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void getOwnerNotFound() throws Exception {
        given(clinicService.findOwnerById(999)).willReturn(null);
        mockMvc.perform(get("/api/owners/999").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }

    // ---------- POST /api/owners ----------
    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void addOwnerCreated() throws Exception {
        mockMvc.perform(post("/api/owners")
                .contentType(MediaType.APPLICATION_JSON).content(OWNER_JSON)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.firstName").value("George"));
        verify(clinicService).saveOwner(org.mockito.ArgumentMatchers.any(Owner.class));
    }

    // ---------- PUT /api/owners/{id} ----------
    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void updateOwnerSuccess() throws Exception {
        given(clinicService.findOwnerById(1)).willReturn(owner);
        mockMvc.perform(put("/api/owners/1")
                .contentType(MediaType.APPLICATION_JSON).content(OWNER_JSON)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());
        verify(clinicService).saveOwner(owner);
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void updateOwnerNotFound() throws Exception {
        given(clinicService.findOwnerById(999)).willReturn(null);
        mockMvc.perform(put("/api/owners/999")
                .contentType(MediaType.APPLICATION_JSON).content(OWNER_JSON)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }

    // ---------- DELETE /api/owners/{id} ----------
    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void deleteOwnerSuccess() throws Exception {
        given(clinicService.findOwnerById(1)).willReturn(owner);
        mockMvc.perform(delete("/api/owners/1").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());
        verify(clinicService).deleteOwner(owner);
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void deleteOwnerNotFound() throws Exception {
        given(clinicService.findOwnerById(999)).willReturn(null);
        mockMvc.perform(delete("/api/owners/999").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }

    // ---------- POST /api/owners/{id}/pets ----------
    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void addPetToOwnerCreated() throws Exception {
        mockMvc.perform(post("/api/owners/1/pets")
                .contentType(MediaType.APPLICATION_JSON).content(PET_JSON)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("Leo"));
        verify(clinicService).savePet(org.mockito.ArgumentMatchers.any(Pet.class));
    }

    // ---------- PUT /api/owners/{id}/pets/{petId} ----------
    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void updateOwnersPetSuccess() throws Exception {
        given(clinicService.findOwnerById(1)).willReturn(owner);
        given(clinicService.findPetById(10)).willReturn(owner.getPet(10));
        mockMvc.perform(put("/api/owners/1/pets/10")
                .contentType(MediaType.APPLICATION_JSON).content(PET_JSON)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void updateOwnersPetOwnerNotFound() throws Exception {
        given(clinicService.findOwnerById(999)).willReturn(null);
        mockMvc.perform(put("/api/owners/999/pets/10")
                .contentType(MediaType.APPLICATION_JSON).content(PET_JSON)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void updateOwnersPetPetNotFound() throws Exception {
        given(clinicService.findOwnerById(1)).willReturn(owner);
        given(clinicService.findPetById(999)).willReturn(null);
        mockMvc.perform(put("/api/owners/1/pets/999")
                .contentType(MediaType.APPLICATION_JSON).content(PET_JSON)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }

    // ---------- POST /api/owners/{id}/pets/{petId}/visits ----------
    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void addVisitToOwnerCreated() throws Exception {
        mockMvc.perform(post("/api/owners/1/pets/10/visits")
                .contentType(MediaType.APPLICATION_JSON).content(VISIT_JSON)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.description").value("revisio"));
    }

    // ---------- GET /api/owners/{id}/pets/{petId} ----------
    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void getOwnersPetSuccess() throws Exception {
        given(clinicService.findOwnerById(1)).willReturn(owner);
        mockMvc.perform(get("/api/owners/1/pets/10").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Leo"));
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void getOwnersPetNotFound() throws Exception {
        given(clinicService.findOwnerById(1)).willReturn(owner);
        mockMvc.perform(get("/api/owners/1/pets/999").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void getOwnersPetOwnerNotFound() throws Exception {
        given(clinicService.findOwnerById(999)).willReturn(null);
        mockMvc.perform(get("/api/owners/999/pets/10").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }
}
