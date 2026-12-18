package com.turisco.learning.bdd;

import com.turisco.learning.application.port.in.FindAnimalsUseCase;
import com.turisco.learning.application.port.in.RegisterAnimalUseCase;
import com.turisco.learning.application.port.in.RegisterAnimalUseCase.RegisterAnimalCommand;
import com.turisco.learning.application.port.in.RemoveAnimalUseCase;
import com.turisco.learning.domain.exception.InvalidAnimalException;
import com.turisco.learning.domain.model.Animal;
import io.cucumber.java.After;
import io.cucumber.java.DataTableType;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Step definitions talk to the application through its inbound ports, like any other adapter.
 */
public class ZooSteps {

    private final RegisterAnimalUseCase registerAnimal;
    private final FindAnimalsUseCase findAnimals;
    private final RemoveAnimalUseCase removeAnimal;

    private final List<Long> createdIds = new ArrayList<>();
    private List<Animal> listedAnimals = List.of();
    private Exception lastError;

    public ZooSteps(RegisterAnimalUseCase registerAnimal, FindAnimalsUseCase findAnimals,
                    RemoveAnimalUseCase removeAnimal) {
        this.registerAnimal = registerAnimal;
        this.findAnimals = findAnimals;
        this.removeAnimal = removeAnimal;
    }

    @DataTableType
    public RegisterAnimalCommand animal(Map<String, String> row) {
        return new RegisterAnimalCommand(row.get("name"), row.get("species"),
                Integer.parseInt(row.get("age")), false);
    }

    @After
    public void cleanUp() {
        createdIds.forEach(removeAnimal::remove);
        createdIds.clear();
    }

    @Given("the zoo has no animals")
    public void theZooHasNoAnimals() {
        assertThat(findAnimals.findAll()).isEmpty();
    }

    @Given("the zoo has the following animals")
    @When("the keeper registers the following animals")
    public void registerAnimals(List<RegisterAnimalCommand> animals) {
        animals.forEach(command -> createdIds.add(registerAnimal.register(command).getId()));
    }

    @When("the keeper registers an animal named {string} of species {string} aged {int}")
    public void registerOneAnimal(String name, String species, int age) {
        try {
            createdIds.add(registerAnimal.register(new RegisterAnimalCommand(name, species, age, false)).getId());
        } catch (InvalidAnimalException exception) {
            lastError = exception;
        }
    }

    @When("the keeper lists all animals")
    public void listAllAnimals() {
        listedAnimals = findAnimals.findAll();
    }

    @Then("the zoo should have {int} animals")
    public void theZooShouldHave(int count) {
        assertThat(findAnimals.findAll()).hasSize(count);
    }

    @Then("the list should contain {string} and {string}")
    public void theListShouldContain(String first, String second) {
        assertThat(listedAnimals).extracting(Animal::getName).containsExactlyInAnyOrder(first, second);
    }

    @Then("every new animal should be inactive")
    public void everyNewAnimalShouldBeInactive() {
        assertThat(findAnimals.findAll()).allMatch(animal -> !animal.isActive());
    }

    @Then("the registration should be rejected with {string}")
    public void theRegistrationShouldBeRejected(String message) {
        assertThat(lastError).isNotNull().hasMessage(message);
    }
}
