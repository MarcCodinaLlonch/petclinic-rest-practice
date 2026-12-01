package org.springframework.samples.petclinic.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.samples.petclinic.model.Role;
import org.springframework.samples.petclinic.model.User;
import org.springframework.samples.petclinic.repository.UserRepository;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * Tests unitaris de UserServiceImpl amb el repositori mockejat.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceImplTests {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void saveUserWithoutRolesThrows() {
        User user = new User();
        user.setUsername("marc");
        assertThatThrownBy(() -> userService.saveUser(user))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("at least a role");
        verifyNoInteractions(userRepository);
    }

    @Test
    void saveUserWithEmptyRolesThrows() {
        User user = new User();
        user.setRoles(new HashSet<>());
        assertThatThrownBy(() -> userService.saveUser(user))
            .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(userRepository);
    }

    @Test
    void saveUserAddsRolePrefixAndLinksUser() {
        User user = new User();
        user.setUsername("marc");
        user.addRole("ADMIN");

        userService.saveUser(user);

        Role role = user.getRoles().iterator().next();
        assertThat(role.getName()).isEqualTo("ROLE_ADMIN");
        assertThat(role.getUser()).isSameAs(user);
        verify(userRepository).save(user);
    }

    @Test
    void saveUserKeepsExistingPrefixAndUser() {
        User owner = new User();
        User user = new User();
        user.setUsername("anna");
        Role role = new Role();
        role.setName("ROLE_VET_ADMIN");
        role.setUser(owner);
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);

        userService.saveUser(user);

        assertThat(role.getName()).isEqualTo("ROLE_VET_ADMIN");
        assertThat(role.getUser()).isSameAs(owner);
        verify(userRepository).save(user);
    }
}
