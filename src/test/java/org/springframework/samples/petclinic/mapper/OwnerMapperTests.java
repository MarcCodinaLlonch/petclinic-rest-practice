package org.springframework.samples.petclinic.mapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.samples.petclinic.model.Owner;
import org.springframework.samples.petclinic.model.Pet;
import org.springframework.samples.petclinic.model.PetType;
import org.springframework.samples.petclinic.rest.dto.OwnerDto;
import org.springframework.samples.petclinic.rest.dto.OwnerFieldsDto;
import org.springframework.samples.petclinic.service.clinicService.ApplicationTestConfig;
import org.springframework.test.context.ContextConfiguration;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests directes de OwnerMapper: conversio normal, valors null i col.leccions.
 */
@SpringBootTest
@ContextConfiguration(classes = ApplicationTestConfig.class)
class OwnerMapperTests {

    @Autowired
    private OwnerMapper ownerMapper;

    private Owner buildOwner() {
        PetType type = new PetType();
        type.setId(1);
        type.setName("cat");

        Pet pet = new Pet();
        pet.setId(10);
        pet.setName("Leo");
        pet.setBirthDate(LocalDate.of(2020, 1, 1));
        pet.setType(type);

        Owner owner = new Owner();
        owner.setId(1);
        owner.setFirstName("George");
        owner.setLastName("Franklin");
        owner.setAddress("110 W. Liberty St.");
        owner.setCity("Madison");
        owner.setTelephone("6085551023");
        owner.addPet(pet);
        return owner;
    }

    @Test
    void toOwnerDtoMapsFieldsAndPets() {
        OwnerDto dto = ownerMapper.toOwnerDto(buildOwner());
        assertThat(dto.getId()).isEqualTo(1);
        assertThat(dto.getFirstName()).isEqualTo("George");
        assertThat(dto.getLastName()).isEqualTo("Franklin");
        assertThat(dto.getCity()).isEqualTo("Madison");
        assertThat(dto.getPets()).hasSize(1);
        assertThat(dto.getPets().get(0).getName()).isEqualTo("Leo");
    }

    @Test
    void toOwnerDtoNullReturnsNull() {
        assertThat(ownerMapper.toOwnerDto(null)).isNull();
    }

    @Test
    void toOwnerDtoWithoutPets() {
        Owner owner = new Owner();
        owner.setId(2);
        owner.setFirstName("Betty");
        owner.setLastName("Davis");
        OwnerDto dto = ownerMapper.toOwnerDto(owner);
        assertThat(dto.getFirstName()).isEqualTo("Betty");
        assertThat(dto.getPets()).isEmpty();
    }

    @Test
    void toOwnerFromDtoMapsPets() {
        OwnerDto dto = ownerMapper.toOwnerDto(buildOwner());
        Owner owner = ownerMapper.toOwner(dto);
        assertThat(owner.getId()).isEqualTo(1);
        assertThat(owner.getLastName()).isEqualTo("Franklin");
        assertThat(owner.getPets()).hasSize(1);
        assertThat(owner.getPets().get(0).getName()).isEqualTo("Leo");
    }

    @Test
    void toOwnerFromDtoNullReturnsNull() {
        assertThat(ownerMapper.toOwner((OwnerDto) null)).isNull();
    }

    @Test
    void toOwnerFromFieldsDto() {
        OwnerFieldsDto fields = new OwnerFieldsDto();
        fields.setFirstName("Sam");
        fields.setLastName("Schultz");
        fields.setAddress("4 Evans Street");
        fields.setCity("Wollongong");
        fields.setTelephone("4444444444");
        Owner owner = ownerMapper.toOwner(fields);
        assertThat(owner.getId()).isNull();
        assertThat(owner.getFirstName()).isEqualTo("Sam");
        assertThat(owner.getTelephone()).isEqualTo("4444444444");
    }

    @Test
    void toOwnerFromFieldsDtoNullReturnsNull() {
        assertThat(ownerMapper.toOwner((OwnerFieldsDto) null)).isNull();
    }

    @Test
    void collectionConversions() {
        List<Owner> owners = new ArrayList<>();
        owners.add(buildOwner());
        List<OwnerDto> dtos = ownerMapper.toOwnerDtoCollection(owners);
        assertThat(dtos).hasSize(1);
        Collection<Owner> back = ownerMapper.toOwners(dtos);
        assertThat(back).hasSize(1);
        assertThat(ownerMapper.toOwnerDtoCollection(null)).isNull();
        assertThat(ownerMapper.toOwners(null)).isNull();
    }
}
