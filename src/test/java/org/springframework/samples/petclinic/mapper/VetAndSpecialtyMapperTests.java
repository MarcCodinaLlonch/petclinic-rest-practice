package org.springframework.samples.petclinic.mapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.samples.petclinic.model.Specialty;
import org.springframework.samples.petclinic.model.Vet;
import org.springframework.samples.petclinic.rest.dto.SpecialtyDto;
import org.springframework.samples.petclinic.rest.dto.VetDto;
import org.springframework.samples.petclinic.rest.dto.VetFieldsDto;
import org.springframework.samples.petclinic.service.clinicService.ApplicationTestConfig;
import org.springframework.test.context.ContextConfiguration;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests directes de VetMapper i SpecialtyMapper.
 */
@SpringBootTest
@ContextConfiguration(classes = ApplicationTestConfig.class)
class VetAndSpecialtyMapperTests {

    @Autowired
    private VetMapper vetMapper;

    @Autowired
    private SpecialtyMapper specialtyMapper;

    private Vet buildVet() {
        Specialty s = new Specialty();
        s.setId(1);
        s.setName("radiology");
        Vet vet = new Vet();
        vet.setId(1);
        vet.setFirstName("James");
        vet.setLastName("Carter");
        vet.addSpecialty(s);
        return vet;
    }

    @Test
    void toVetDtoMapsSpecialties() {
        VetDto dto = vetMapper.toVetDto(buildVet());
        assertThat(dto.getId()).isEqualTo(1);
        assertThat(dto.getLastName()).isEqualTo("Carter");
        assertThat(dto.getSpecialties()).hasSize(1);
        assertThat(dto.getSpecialties().get(0).getName()).isEqualTo("radiology");
    }

    @Test
    void toVetDtoNullReturnsNull() {
        assertThat(vetMapper.toVetDto(null)).isNull();
    }

    @Test
    void toVetDtoWithoutSpecialties() {
        Vet vet = new Vet();
        vet.setId(2);
        vet.setFirstName("Helen");
        vet.setLastName("Leary");
        VetDto dto = vetMapper.toVetDto(vet);
        assertThat(dto.getFirstName()).isEqualTo("Helen");
        assertThat(dto.getSpecialties()).isEmpty();
    }

    @Test
    void toVetFromDto() {
        VetDto dto = vetMapper.toVetDto(buildVet());
        Vet vet = vetMapper.toVet(dto);
        assertThat(vet.getId()).isEqualTo(1);
        assertThat(vet.getSpecialties()).hasSize(1);
        assertThat(vetMapper.toVet((VetDto) null)).isNull();
    }

    @Test
    void toVetFromFieldsDto() {
        VetFieldsDto fields = new VetFieldsDto();
        fields.setFirstName("Linda");
        fields.setLastName("Douglas");
        Vet vet = vetMapper.toVet(fields);
        assertThat(vet.getId()).isNull();
        assertThat(vet.getFirstName()).isEqualTo("Linda");
        assertThat(vetMapper.toVet((VetFieldsDto) null)).isNull();
    }

    @Test
    void toVetDtosCollection() {
        List<Vet> vets = new ArrayList<>();
        vets.add(buildVet());
        assertThat(vetMapper.toVetDtos(vets)).hasSize(1);
        assertThat(vetMapper.toVetDtos(null)).isNull();
    }

    @Test
    void specialtyConversions() {
        Specialty s = new Specialty();
        s.setId(3);
        s.setName("dentistry");
        SpecialtyDto dto = specialtyMapper.toSpecialtyDto(s);
        assertThat(dto.getName()).isEqualTo("dentistry");
        assertThat(specialtyMapper.toSpecialty(dto).getId()).isEqualTo(3);
        assertThat(specialtyMapper.toSpecialtyDto(null)).isNull();
        assertThat(specialtyMapper.toSpecialty(null)).isNull();
    }

    @Test
    void specialtyCollections() {
        Specialty s = new Specialty();
        s.setId(3);
        s.setName("dentistry");
        List<Specialty> list = new ArrayList<>();
        list.add(s);
        Collection<SpecialtyDto> dtos = specialtyMapper.toSpecialtyDtos(list);
        assertThat(dtos).hasSize(1);
        assertThat(specialtyMapper.toSpecialtys(dtos)).hasSize(1);
        assertThat(specialtyMapper.toSpecialtyDtos(null)).isNull();
        assertThat(specialtyMapper.toSpecialtys(null)).isNull();
    }
}
