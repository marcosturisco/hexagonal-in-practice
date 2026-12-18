package com.turisco.learning.application.service;

import com.turisco.learning.application.model.PageResult;
import com.turisco.learning.application.model.ReportFormat;
import com.turisco.learning.application.port.in.RegisterAnimalUseCase.RegisterAnimalCommand;
import com.turisco.learning.domain.exception.AnimalNotFoundException;
import com.turisco.learning.domain.exception.InvalidAnimalException;
import com.turisco.learning.domain.model.Animal;
import com.turisco.learning.domain.model.AnimalStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests the use cases with test adapters plugged into the ports. No Spring, no mocks library.
 */
class AnimalServiceTest {

    private InMemoryAnimalRepository repository;
    private List<List<Animal>> reportedAnimals;
    private AnimalService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryAnimalRepository();
        reportedAnimals = new ArrayList<>();
        service = new AnimalService(
                repository,
                name -> "Classified " + name,
                (animals, format) -> {
                    reportedAnimals.add(animals);
                    return new byte[]{1, 2, 3};
                });
    }

    @Test
    void registersAnimalWithTheGivenSpecies() {
        Animal animal = service.register(new RegisterAnimalCommand("Lion", "Panthera leo", 10, false));

        assertThat(animal.getId()).isNotNull();
        assertThat(animal.getSpecies()).isEqualTo("Panthera leo");
        assertThat(repository.findAll()).hasSize(1);
    }

    @Test
    void usesTheClassifierWhenAsked() {
        Animal animal = service.register(new RegisterAnimalCommand("Lion", null, 10, true));

        assertThat(animal.getSpecies()).isEqualTo("Classified Lion");
    }

    @Test
    void doesNotSaveAnInvalidAnimal() {
        assertThatThrownBy(() -> service.register(new RegisterAnimalCommand("Lion", "Panthera leo", -5, false)))
                .isInstanceOf(InvalidAnimalException.class);

        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    void failsWhenTheAnimalDoesNotExist() {
        assertThatThrownBy(() -> service.findById(99))
                .isInstanceOf(AnimalNotFoundException.class)
                .hasMessage("Animal 99 was not found");
    }

    @Test
    void activatesAndSavesTheAnimal() {
        Animal saved = service.register(new RegisterAnimalCommand("Tiger", "Panthera tigris", 4, false));

        service.activate(saved.getId());

        assertThat(service.findById(saved.getId()).getStatus()).isEqualTo(AnimalStatus.ACTIVE);
    }

    @Test
    void removesAnExistingAnimal() {
        Animal saved = service.register(new RegisterAnimalCommand("Zebra", "Equus quagga", 3, false));

        service.remove(saved.getId());

        assertThat(repository.existsById(saved.getId())).isFalse();
    }

    @Test
    void failsToRemoveAMissingAnimal() {
        assertThatThrownBy(() -> service.remove(42)).isInstanceOf(AnimalNotFoundException.class);
    }

    @Test
    void limitsThePageSize() {
        for (int i = 0; i < 3; i++) {
            service.register(new RegisterAnimalCommand("Wolf " + i, "Canis lupus", i, false));
        }

        PageResult<Animal> page = service.findPage(-1, 1000);

        assertThat(page.page()).isZero();
        assertThat(page.size()).isEqualTo(AnimalService.MAX_PAGE_SIZE);
        assertThat(page.content()).hasSize(3);
    }

    @Test
    void exportsTheReportWithAllAnimals() {
        service.register(new RegisterAnimalCommand("Lion", "Panthera leo", 10, false));

        byte[] file = service.export(ReportFormat.PDF);

        assertThat(file).isNotEmpty();
        assertThat(reportedAnimals.get(0)).hasSize(1);
    }
}
