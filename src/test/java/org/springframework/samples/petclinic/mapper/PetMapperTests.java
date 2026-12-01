package org.springframework.samples.petclinic.mapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.samples.petclinic.model.Owner;
import org.springframework.samples.petclinic.model.Pet;
import org.springframework.samples.petclinic.model.PetType;
import org.springframework.samples.petclinic.rest.dto.PetDto;
import org.springframework.samples.petclinic.rest.dto.PetFieldsDto;
import org.springframework.samples.petclinic.rest.dto.PetTypeDto;
import org.springframework.samples.petclinic.service.clinicService.ApplicationTestConfig;
import org.springframework.test.context.ContextConfiguration;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests directes de PetMapper: conversio normal, valors null i col.leccions.
 */
@SpringBootTest
@ContextConfiguration(classes = ApplicationTestConfig.class)
class PetMapperTests {

    @Autowired
    private PetMapper petMapper;

    private Pet buildPet() {
        PetType type = new PetType();
        type.setId(1);
        type.setName("cat");
        Owner owner = new Owner();
        owner.setId(7);
        Pet pet = new Pet();
        pet.setId(10);
        pet.setName("Leo");
        pet.setBirthDate(LocalDate.of(2020, 1, 1));
        pet.setType(type);
        pet.setOwner(owner);
        return pet;
    }

    @Test
    void toPetDtoMapsFieldsAndOwnerId() {
        PetDto dto = petMapper.toPetDto(buildPet());
        assertThat(dto.getId()).isEqualTo(10);
        assertThat(dto.getName()).isEqualTo("Leo");
        assertThat(dto.getOwnerId()).isEqualTo(7);
        assertThat(dto.getType().getName()).isEqualTo("cat");
    }

    @Test
    void toPetDtoNullReturnsNull() {
        assertThat(petMapper.toPetDto(null)).isNull();
    }

    @Test
    void toPetDtoWithoutOwnerAndType() {
        Pet pet = new Pet();
        pet.setId(3);
        pet.setName("Solo");
        PetDto dto = petMapper.toPetDto(pet);
        assertThat(dto.getName()).isEqualTo("Solo");
        assertThat(dto.getOwnerId()).isNull();
        assertThat(dto.getType()).isNull();
    }

    @Test
    void toPetFromDtoMapsOwnerId() {
        PetDto dto = petMapper.toPetDto(buildPet());
        Pet pet = petMapper.toPet(dto);
        assertThat(pet.getName()).isEqualTo("Leo");
        assertThat(pet.getOwner().getId()).isEqualTo(7);
        assertThat(pet.getType().getName()).isEqualTo("cat");
    }

    @Test
    void toPetFromDtoNullReturnsNull() {
        assertThat(petMapper.toPet((PetDto) null)).isNull();
    }

    @Test
    void toPetFromFieldsDto() {
        PetFieldsDto fields = new PetFieldsDto();
        fields.setName("Rex");
        fields.setBirthDate(LocalDate.of(2021, 2, 2));
        PetTypeDto typeDto = new PetTypeDto();
        typeDto.setId(2);
        typeDto.setName("dog");
        fields.setType(typeDto);
        Pet pet = petMapper.toPet(fields);
        assertThat(pet.getName()).isEqualTo("Rex");
        assertThat(pet.getId()).isNull();
        assertThat(pet.getType().getName()).isEqualTo("dog");
    }

    @Test
    void toPetFromFieldsDtoNullReturnsNull() {
        assertThat(petMapper.toPet((PetFieldsDto) null)).isNull();
    }

    @Test
    void petTypeConversions() {
        PetType type = new PetType();
        type.setId(4);
        type.setName("lizard");
        PetTypeDto dto = petMapper.toPetTypeDto(type);
        assertThat(dto.getName()).isEqualTo("lizard");
        assertThat(petMapper.toPetType(dto).getId()).isEqualTo(4);
        assertThat(petMapper.toPetTypeDto(null)).isNull();
        assertThat(petMapper.toPetType(null)).isNull();
    }

    @Test
    void collectionConversions() {
        List<Pet> pets = new ArrayList<>();
        pets.add(buildPet());
        Collection<PetDto> dtos = petMapper.toPetsDto(pets);
        assertThat(dtos).hasSize(1);
        Collection<Pet> back = petMapper.toPets(dtos);
        assertThat(back).hasSize(1);
        assertThat(petMapper.toPetsDto(null)).isNull();
        assertThat(petMapper.toPets(null)).isNull();

        PetType type = new PetType();
        type.setId(1);
        type.setName("cat");
        List<PetType> types = new ArrayList<>();
        types.add(type);
        assertThat(petMapper.toPetTypeDtos(types)).hasSize(1);
        assertThat(petMapper.toPetTypeDtos(null)).isNull();
    }
}
