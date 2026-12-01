package org.springframework.samples.petclinic.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitaris del model Owner: cerca de mascotes, ordre i toString.
 */
class OwnerModelTests {

    private Owner owner;

    @BeforeEach
    void init() {
        owner = new Owner();
        owner.setId(1);
        owner.setFirstName("George");
        owner.setLastName("Franklin");
        owner.setAddress("110 W. Liberty St.");
        owner.setCity("Madison");
        owner.setTelephone("6085551023");

        Pet leo = new Pet();
        leo.setId(10);
        leo.setName("Leo");
        owner.addPet(leo);
    }

    @Test
    void gettersReturnValues() {
        assertThat(owner.getAddress()).isEqualTo("110 W. Liberty St.");
        assertThat(owner.getCity()).isEqualTo("Madison");
        assertThat(owner.getTelephone()).isEqualTo("6085551023");
        assertThat(owner.getPets()).hasSize(1);
    }

    @Test
    void addPetLinksOwner() {
        assertThat(owner.getPets().get(0).getOwner()).isSameAs(owner);
    }

    @Test
    void getPetsAreSortedByNameIgnoringCase() {
        // Moltes mascotes inserides en ordre invers: un HashSet no les donaria ordenades per casualitat
        String[] names = {"zeta", "Yoko", "xena", "Wolf", "vera", "Uri", "tina", "Sam",
                          "rex", "Quin", "pipo", "Otto", "nina", "Max", "kira", "Jan"};
        int id = 100;
        for (String name : names) {
            Pet p = new Pet();
            p.setId(id++);
            p.setName(name);
            owner.addPet(p);
        }
        assertThat(owner.getPets()).extracting(Pet::getName)
            .isSortedAccordingTo(String.CASE_INSENSITIVE_ORDER)
            .hasSize(names.length + 1);
    }

    @Test
    void getPetByNameIsCaseInsensitive() {
        assertThat(owner.getPet("leo")).isNotNull();
        assertThat(owner.getPet("Inexistent")).isNull();
    }

    @Test
    void getPetByNameIgnoringNew() {
        Pet nou = new Pet();
        nou.setName("Nou");
        owner.addPet(nou);
        assertThat(owner.getPet("Nou", true)).isNull();
        assertThat(owner.getPet("Nou", false)).isNotNull();
        assertThat(owner.getPet("Leo", true)).isNotNull();
    }

    @Test
    void getPetById() {
        assertThat(owner.getPet(10)).isNotNull();
        assertThat(owner.getPet(999)).isNull();
    }

    @Test
    void setPetsReplacesList() {
        owner.setPets(new ArrayList<>());
        assertThat(owner.getPets()).isEmpty();
    }

    @Test
    void toStringContainsData() {
        assertThat(owner.toString()).contains("Franklin").contains("Madison");
    }
}
