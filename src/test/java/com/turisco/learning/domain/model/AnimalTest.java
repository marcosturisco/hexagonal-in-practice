package com.turisco.learning.domain.model;

import com.turisco.learning.domain.exception.InvalidAnimalException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Pure unit tests: no Spring, no database. They run in milliseconds.
 */
class AnimalTest {

    @Test
    void newAnimalStartsInactive() {
        Animal animal = Animal.register("Lion", "Panthera leo", 10);

        assertThat(animal.getStatus()).isEqualTo(AnimalStatus.INACTIVE);
        assertThat(animal.getId()).isNull();
    }

    @Test
    void newbornAnimalIsValid() {
        Animal animal = Animal.register("Cub", "Panthera leo", 0);

        assertThat(animal.getAge()).isZero();
    }

    @Test
    void rejectsNegativeAge() {
        assertThatThrownBy(() -> Animal.register("Lion", "Panthera leo", -1))
                .isInstanceOf(InvalidAnimalException.class)
                .hasMessage("Age cannot be negative");
    }

    @Test
    void rejectsBlankName() {
        assertThatThrownBy(() -> Animal.register(" ", "Panthera leo", 3))
                .isInstanceOf(InvalidAnimalException.class)
                .hasMessage("Name is required");
    }

    @Test
    void rejectsMissingSpecies() {
        assertThatThrownBy(() -> Animal.register("Lion", null, 3))
                .isInstanceOf(InvalidAnimalException.class)
                .hasMessage("Species is required");
    }

    @Test
    void activatesAndDeactivates() {
        Animal animal = Animal.register("Tiger", "Panthera tigris", 5);

        animal.activate();
        assertThat(animal.isActive()).isTrue();

        animal.deactivate();
        assertThat(animal.isActive()).isFalse();
    }

    @Test
    void trimsNameAndSpecies() {
        Animal animal = Animal.register("  Lion ", " Panthera leo  ", 2);

        assertThat(animal.getName()).isEqualTo("Lion");
        assertThat(animal.getSpecies()).isEqualTo("Panthera leo");
    }
}
