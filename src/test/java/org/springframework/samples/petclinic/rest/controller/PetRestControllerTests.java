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

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests de PetRestController: codis HTTP i JSON de cada endpoint,
 * amb el ClinicService mockejat.
 */
@SpringBootTest
@ContextConfiguration(classes = ApplicationTestConfig.class)
@WebAppConfiguration
class PetRestControllerTests {

    @Autowired
    private PetRestController petRestController;

    @MockitoBean
    private ClinicService clinicService;

    private MockMvc mockMvc;
    private Pet pet;

    private static final String PET_JSON =
        "{\"id\":10,\"name\":\"Rex\",\"birthDate\":\"2021-05-05\",\"type\":{\"id\":2,\"name\":\"dog\"}}";

    @BeforeEach
    void init() {
        this.mockMvc = MockMvcBuilders.standaloneSetup(petRestController)
            .setControllerAdvice(new ExceptionControllerAdvice())
            .build();

        PetType cat = new PetType();
        cat.setId(1);
        cat.setName("cat");

        Owner owner = new Owner();
        owner.setId(1);
        owner.setFirstName("George");
        owner.setLastName("Franklin");

        pet = new Pet();
        pet.setId(10);
        pet.setName("Leo");
        pet.setBirthDate(LocalDate.of(2020, 1, 1));
        pet.setType(cat);
        pet.setOwner(owner);
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void getPetSuccess() throws Exception {
        given(clinicService.findPetById(10)).willReturn(pet);
        mockMvc.perform(get("/api/pets/10").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(10))
            .andExpect(jsonPath("$.name").value("Leo"));
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void getPetNotFound() throws Exception {
        given(clinicService.findPetById(999)).willReturn(null);
        mockMvc.perform(get("/api/pets/999").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void listPetsSuccess() throws Exception {
        List<Pet> pets = new ArrayList<>();
        pets.add(pet);
        given(clinicService.findAllPets()).willReturn(pets);
        mockMvc.perform(get("/api/pets").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].name").value("Leo"));
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void listPetsEmptyReturnsNotFound() throws Exception {
        given(clinicService.findAllPets()).willReturn(new ArrayList<>());
        mockMvc.perform(get("/api/pets").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void updatePetSuccess() throws Exception {
        given(clinicService.findPetById(10)).willReturn(pet);
        mockMvc.perform(put("/api/pets/10")
                .contentType(MediaType.APPLICATION_JSON).content(PET_JSON)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());
        verify(clinicService).savePet(pet);
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void updatePetNotFound() throws Exception {
        given(clinicService.findPetById(999)).willReturn(null);
        mockMvc.perform(put("/api/pets/999")
                .contentType(MediaType.APPLICATION_JSON).content(PET_JSON)
                .accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void deletePetSuccess() throws Exception {
        given(clinicService.findPetById(10)).willReturn(pet);
        mockMvc.perform(delete("/api/pets/10").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());
        verify(clinicService).deletePet(pet);
    }

    @Test
    @WithMockUser(roles = "OWNER_ADMIN")
    void deletePetNotFound() throws Exception {
        given(clinicService.findPetById(999)).willReturn(null);
        mockMvc.perform(delete("/api/pets/999").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
    }
}
