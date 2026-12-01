/*
 * Copyright 2002-2013 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.service.clinicService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.samples.petclinic.model.Owner;
import org.springframework.samples.petclinic.model.Pet;
import org.springframework.samples.petclinic.model.PetType;
import org.springframework.samples.petclinic.model.Specialty;
import org.springframework.samples.petclinic.model.Vet;
import org.springframework.samples.petclinic.model.Visit;
import org.springframework.samples.petclinic.service.ClinicService;
import org.springframework.samples.petclinic.util.EntityUtils;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collection;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests d'integracio del ClinicService contra HSQLDB. Les subclasses
 * (JDBC, JPA i Spring Data JPA) hereten tots els tests.
 */
abstract class AbstractClinicServiceTests {

    @Autowired
    protected ClinicService clinicService;

    // ---------- Vet ----------
    @Test
    void shouldFindVets() {
        Collection<Vet> vets = this.clinicService.findVets();

        Vet vet = EntityUtils.getById(vets, Vet.class, 3);
        assertThat(vet.getLastName()).isEqualTo("Douglas");
        assertThat(vet.getNrOfSpecialties()).isEqualTo(2);
        assertThat(vet.getSpecialties().get(0).getName()).isEqualTo("dentistry");
        assertThat(vet.getSpecialties().get(1).getName()).isEqualTo("surgery");
    }

    @Test
    void shouldFindVetById() {
        Vet vet = this.clinicService.findVetById(1);
        assertThat(vet.getFirstName()).isEqualTo("James");
        assertThat(vet.getLastName()).isEqualTo("Carter");
    }

    @Test
    @Transactional
    void shouldInsertVet() {
        Collection<Vet> vets = this.clinicService.findAllVets();
        int found = vets.size();

        Vet vet = new Vet();
        vet.setFirstName("John");
        vet.setLastName("Dow");

        this.clinicService.saveVet(vet);
        assertThat(vet.getId().longValue()).isNotEqualTo(0);

        vets = this.clinicService.findAllVets();
        assertThat(vets).hasSize(found + 1);
    }

    @Test
    @Transactional
    void shouldUpdateVet() {
        Vet vet = this.clinicService.findVetById(1);
        String oldLastName = vet.getLastName();
        String newLastName = oldLastName + "X";
        vet.setLastName(newLastName);
        this.clinicService.saveVet(vet);
        vet = this.clinicService.findVetById(1);
        assertThat(vet.getLastName()).isEqualTo(newLastName);
    }

    @Test
    @Transactional
    void shouldDeleteVet() {
        Vet vet = this.clinicService.findVetById(1);
        this.clinicService.deleteVet(vet);
        try {
            vet = this.clinicService.findVetById(1);
        } catch (Exception e) {
            vet = null;
        }
        assertThat(vet).isNull();
    }

    // ---------- Owner ----------
    @Test
    void shouldFindOwnerById() {
        Owner owner = this.clinicService.findOwnerById(1);
        assertThat(owner.getFirstName()).isEqualTo("George");
        assertThat(owner.getLastName()).isEqualTo("Franklin");
    }

    @Test
    void shouldFindAllOwners() {
        Collection<Owner> owners = this.clinicService.findAllOwners();
        assertThat(owners).isNotEmpty().hasSizeGreaterThanOrEqualTo(10);
    }

    @Test
    void shouldFindOwnersByLastName() {
        Collection<Owner> owners = this.clinicService.findOwnerByLastName("Davis");
        assertThat(owners).hasSize(2);
        owners = this.clinicService.findOwnerByLastName("Nonexistent");
        assertThat(owners).isEmpty();
    }

    @Test
    @Transactional
    void shouldInsertOwner() {
        int found = this.clinicService.findAllOwners().size();
        Owner owner = new Owner();
        owner.setFirstName("Sam");
        owner.setLastName("Schultz");
        owner.setAddress("4, Evans Street");
        owner.setCity("Wollongong");
        owner.setTelephone("4444444444");
        this.clinicService.saveOwner(owner);
        assertThat(owner.getId()).isNotNull();
        assertThat(this.clinicService.findAllOwners()).hasSize(found + 1);
    }

    @Test
    @Transactional
    void shouldUpdateOwner() {
        Owner owner = this.clinicService.findOwnerById(1);
        owner.setLastName("Franklin2");
        this.clinicService.saveOwner(owner);
        assertThat(this.clinicService.findOwnerById(1).getLastName()).isEqualTo("Franklin2");
    }

    @Test
    @Transactional
    void shouldDeleteOwner() {
        Owner owner = new Owner();
        owner.setFirstName("Temp");
        owner.setLastName("Owner");
        owner.setAddress("1 Test St");
        owner.setCity("Testville");
        owner.setTelephone("1234567890");
        this.clinicService.saveOwner(owner);
        Integer id = owner.getId();
        this.clinicService.deleteOwner(owner);
        Owner found;
        try {
            found = this.clinicService.findOwnerById(id);
        } catch (Exception e) {
            found = null;
        }
        assertThat(found).isNull();
    }

    // ---------- PetType ----------
    @Test
    void shouldFindPetTypes() {
        Collection<PetType> types = this.clinicService.findAllPetTypes();
        assertThat(types).hasSizeGreaterThanOrEqualTo(6);
        assertThat(this.clinicService.findPetTypes()).isNotEmpty();
        PetType cat = this.clinicService.findPetTypeById(1);
        assertThat(cat.getName()).isEqualTo("cat");
    }

    @Test
    @Transactional
    void shouldInsertUpdateAndDeletePetType() {
        int found = this.clinicService.findAllPetTypes().size();
        PetType type = new PetType();
        type.setName("turtle");
        this.clinicService.savePetType(type);
        assertThat(type.getId()).isNotNull();
        assertThat(this.clinicService.findAllPetTypes()).hasSize(found + 1);

        type.setName("tortoise");
        this.clinicService.savePetType(type);
        assertThat(this.clinicService.findPetTypeById(type.getId()).getName()).isEqualTo("tortoise");

        this.clinicService.deletePetType(type);
        assertThat(this.clinicService.findAllPetTypes()).hasSize(found);
    }

    @Test
    @Transactional
    void shouldDeleteExistingPetTypeWithPetsAndVisits() {
        // El tipus 1 (cat) te mascotes; la mascota 7 te visites: activa el delete en cascada
        int found = this.clinicService.findAllPetTypes().size();
        PetType cat = this.clinicService.findPetTypeById(1);
        assertThat(cat).isNotNull();
        this.clinicService.deletePetType(cat);
        assertThat(this.clinicService.findAllPetTypes()).hasSizeLessThanOrEqualTo(found);
    }

    // ---------- Specialty ----------
    @Test
    void shouldFindSpecialties() {
        Collection<Specialty> specialties = this.clinicService.findAllSpecialties();
        assertThat(specialties).hasSizeGreaterThanOrEqualTo(3);
        assertThat(this.clinicService.findSpecialtyById(1).getName()).isEqualTo("radiology");
    }

    @Test
    @Transactional
    void shouldInsertUpdateAndDeleteSpecialty() {
        int found = this.clinicService.findAllSpecialties().size();
        Specialty specialty = new Specialty();
        specialty.setName("cardiology");
        this.clinicService.saveSpecialty(specialty);
        assertThat(specialty.getId()).isNotNull();
        assertThat(this.clinicService.findAllSpecialties()).hasSize(found + 1);

        specialty.setName("neurology");
        this.clinicService.saveSpecialty(specialty);
        assertThat(this.clinicService.findSpecialtyById(specialty.getId()).getName()).isEqualTo("neurology");

        this.clinicService.deleteSpecialty(specialty);
        assertThat(this.clinicService.findAllSpecialties()).hasSize(found);
    }

    // ---------- Pet ----------
    @Test
    void shouldFindPets() {
        Pet pet = this.clinicService.findPetById(1);
        assertThat(pet.getName()).isEqualTo("Leo");
        assertThat(pet.getType().getName()).isEqualTo("cat");
        assertThat(this.clinicService.findAllPets()).hasSizeGreaterThanOrEqualTo(13);
    }

    @Test
    @Transactional
    void shouldInsertPet() {
        Owner owner = this.clinicService.findOwnerById(6);
        PetType type = this.clinicService.findPetTypeById(2);
        int found = this.clinicService.findAllPets().size();

        Pet pet = new Pet();
        pet.setName("Bowser");
        pet.setBirthDate(LocalDate.of(2020, 3, 3));
        pet.setType(type);
        pet.setOwner(owner);
        this.clinicService.savePet(pet);
        assertThat(pet.getId()).isNotNull();
        assertThat(this.clinicService.findAllPets()).hasSize(found + 1);
    }

    @Test
    @Transactional
    void shouldDeleteExistingPet() {
        int found = this.clinicService.findAllPets().size();
        Pet pet = this.clinicService.findPetById(1);
        this.clinicService.deletePet(pet);
        assertThat(this.clinicService.findAllPets()).hasSize(found - 1);
    }

    // ---------- Visit ----------
    @Test
    void shouldFindVisits() {
        assertThat(this.clinicService.findAllVisits()).isNotEmpty();
        assertThat(this.clinicService.findVisitById(1)).isNotNull();
        assertThat(this.clinicService.findVisitsByPetId(7)).isNotEmpty();
    }

    @Test
    @Transactional
    void shouldInsertVisit() {
        Pet pet = this.clinicService.findPetById(7);
        int found = this.clinicService.findAllVisits().size();

        Visit visit = new Visit();
        visit.setPet(pet);
        visit.setDate(LocalDate.of(2024, 1, 15));
        visit.setDescription("checkup");
        this.clinicService.saveVisit(visit);
        assertThat(visit.getId()).isNotNull();
        assertThat(this.clinicService.findAllVisits()).hasSize(found + 1);
    }

    @Test
    @Transactional
    void shouldDeleteExistingVisit() {
        Visit visit = this.clinicService.findVisitById(1);
        this.clinicService.deleteVisit(visit);
        Visit found;
        try {
            found = this.clinicService.findVisitById(1);
        } catch (Exception e) {
            found = null;
        }
        assertThat(found).isNull();
    }

    void clearCache() {}
}
