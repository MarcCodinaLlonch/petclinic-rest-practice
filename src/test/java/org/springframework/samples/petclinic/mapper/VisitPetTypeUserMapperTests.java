package org.springframework.samples.petclinic.mapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.samples.petclinic.model.Pet;
import org.springframework.samples.petclinic.model.PetType;
import org.springframework.samples.petclinic.model.Role;
import org.springframework.samples.petclinic.model.User;
import org.springframework.samples.petclinic.model.Visit;
import org.springframework.samples.petclinic.rest.dto.PetTypeDto;
import org.springframework.samples.petclinic.rest.dto.PetTypeFieldsDto;
import org.springframework.samples.petclinic.rest.dto.RoleDto;
import org.springframework.samples.petclinic.rest.dto.UserDto;
import org.springframework.samples.petclinic.rest.dto.VisitDto;
import org.springframework.samples.petclinic.rest.dto.VisitFieldsDto;
import org.springframework.samples.petclinic.service.clinicService.ApplicationTestConfig;
import org.springframework.test.context.ContextConfiguration;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests directes de VisitMapper, PetTypeMapper i UserMapper.
 */
@SpringBootTest
@ContextConfiguration(classes = ApplicationTestConfig.class)
class VisitPetTypeUserMapperTests {

    @Autowired
    private VisitMapper visitMapper;

    @Autowired
    private PetTypeMapper petTypeMapper;

    @Autowired
    private UserMapper userMapper;

    // ---------- Visit ----------
    private Visit buildVisit() {
        Pet pet = new Pet();
        pet.setId(10);
        Visit visit = new Visit();
        visit.setId(5);
        visit.setPet(pet);
        visit.setDate(LocalDate.of(2024, 1, 1));
        visit.setDescription("rabies shot");
        return visit;
    }

    @Test
    void toVisitDtoMapsPetId() {
        VisitDto dto = visitMapper.toVisitDto(buildVisit());
        assertThat(dto.getId()).isEqualTo(5);
        assertThat(dto.getPetId()).isEqualTo(10);
        assertThat(dto.getDescription()).isEqualTo("rabies shot");
    }

    @Test
    void toVisitDtoNullAndWithoutPet() {
        assertThat(visitMapper.toVisitDto(null)).isNull();
        Visit visit = new Visit();
        visit.setDescription("sense pet");
        assertThat(visitMapper.toVisitDto(visit).getPetId()).isNull();
    }

    @Test
    void toVisitFromDtoMapsPetId() {
        VisitDto dto = visitMapper.toVisitDto(buildVisit());
        Visit visit = visitMapper.toVisit(dto);
        assertThat(visit.getId()).isEqualTo(5);
        assertThat(visit.getPet().getId()).isEqualTo(10);
        assertThat(visitMapper.toVisit((VisitDto) null)).isNull();
    }

    @Test
    void toVisitFromFieldsDto() {
        VisitFieldsDto fields = new VisitFieldsDto();
        fields.setDate(LocalDate.of(2024, 3, 3));
        fields.setDescription("revisio");
        Visit visit = visitMapper.toVisit(fields);
        assertThat(visit.getId()).isNull();
        assertThat(visit.getDescription()).isEqualTo("revisio");
        assertThat(visitMapper.toVisit((VisitFieldsDto) null)).isNull();
    }

    @Test
    void toVisitsDtoCollection() {
        List<Visit> visits = new ArrayList<>();
        visits.add(buildVisit());
        assertThat(visitMapper.toVisitsDto(visits)).hasSize(1);
        assertThat(visitMapper.toVisitsDto(null)).isNull();
    }

    // ---------- PetType ----------
    @Test
    void petTypeConversions() {
        PetType type = new PetType();
        type.setId(4);
        type.setName("lizard");
        PetTypeDto dto = petTypeMapper.toPetTypeDto(type);
        assertThat(dto.getName()).isEqualTo("lizard");
        assertThat(petTypeMapper.toPetType(dto).getId()).isEqualTo(4);
        assertThat(petTypeMapper.toPetTypeFieldsDto(type).getName()).isEqualTo("lizard");
        assertThat(petTypeMapper.toPetTypeDto(null)).isNull();
        assertThat(petTypeMapper.toPetType((PetTypeDto) null)).isNull();
        assertThat(petTypeMapper.toPetTypeFieldsDto(null)).isNull();
    }

    @Test
    void petTypeFromFieldsDtoAndCollection() {
        PetTypeFieldsDto fields = new PetTypeFieldsDto();
        fields.setName("hamster");
        PetType type = petTypeMapper.toPetType(fields);
        assertThat(type.getId()).isNull();
        assertThat(type.getName()).isEqualTo("hamster");
        assertThat(petTypeMapper.toPetType((PetTypeFieldsDto) null)).isNull();

        List<PetType> types = new ArrayList<>();
        types.add(type);
        assertThat(petTypeMapper.toPetTypeDtos(types)).hasSize(1);
        assertThat(petTypeMapper.toPetTypeDtos(null)).isNull();
    }

    // ---------- User / Role ----------
    @Test
    void toUserDtoMapsRoles() {
        User user = new User();
        user.setUsername("marc");
        user.setPassword("secret");
        user.setEnabled(true);
        user.addRole("ROLE_ADMIN");
        UserDto dto = userMapper.toUserDto(user);
        assertThat(dto.getUsername()).isEqualTo("marc");
        assertThat(dto.getRoles()).hasSize(1);
        assertThat(dto.getRoles().get(0).getName()).isEqualTo("ROLE_ADMIN");
        assertThat(userMapper.toUserDto(null)).isNull();
    }

    @Test
    void toUserFromDtoMapsRoles() {
        RoleDto roleDto = new RoleDto();
        roleDto.setName("ROLE_VET_ADMIN");
        UserDto dto = new UserDto();
        dto.setUsername("anna");
        dto.setPassword("pw");
        dto.setEnabled(false);
        List<RoleDto> roles = new ArrayList<>();
        roles.add(roleDto);
        dto.setRoles(roles);
        User user = userMapper.toUser(dto);
        assertThat(user.getUsername()).isEqualTo("anna");
        assertThat(user.getRoles()).hasSize(1);
        assertThat(userMapper.toUser(null)).isNull();
    }

    @Test
    void roleConversions() {
        Role role = new Role();
        role.setName("ROLE_OWNER_ADMIN");
        RoleDto dto = userMapper.toRoleDto(role);
        assertThat(dto.getName()).isEqualTo("ROLE_OWNER_ADMIN");
        assertThat(userMapper.toRole(dto).getName()).isEqualTo("ROLE_OWNER_ADMIN");
        assertThat(userMapper.toRoleDto(null)).isNull();
        assertThat(userMapper.toRole(null)).isNull();

        List<Role> roles = new ArrayList<>();
        roles.add(role);
        Collection<RoleDto> dtos = userMapper.toRoleDtos(roles);
        assertThat(dtos).hasSize(1);
        assertThat(userMapper.toRoles(dtos)).hasSize(1);
        assertThat(userMapper.toRoleDtos(null)).isNull();
        assertThat(userMapper.toRoles(null)).isNull();
    }
}
