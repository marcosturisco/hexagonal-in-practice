package com.turisco.learning.adapter.in.graphql;

import com.turisco.learning.application.port.in.FindAnimalsUseCase;
import com.turisco.learning.application.port.in.RegisterAnimalUseCase;
import com.turisco.learning.application.port.in.RegisterAnimalUseCase.RegisterAnimalCommand;
import com.turisco.learning.application.port.in.RemoveAnimalUseCase;
import com.turisco.learning.domain.exception.AnimalNotFoundException;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;

import java.util.List;

/**
 * Second inbound adapter on the same ports: GraphQL reuses the use cases the REST API uses.
 */
@Controller
public class AnimalGraphQLController {

    private final RegisterAnimalUseCase registerAnimal;
    private final FindAnimalsUseCase findAnimals;
    private final RemoveAnimalUseCase removeAnimal;

    public AnimalGraphQLController(RegisterAnimalUseCase registerAnimal, FindAnimalsUseCase findAnimals,
                                   RemoveAnimalUseCase removeAnimal) {
        this.registerAnimal = registerAnimal;
        this.findAnimals = findAnimals;
        this.removeAnimal = removeAnimal;
    }

    @QueryMapping
    public List<AnimalView> animals() {
        return findAnimals.findAll().stream().map(AnimalView::from).toList();
    }

    @QueryMapping
    public AnimalView animalById(@Argument Long id) {
        try {
            return AnimalView.from(findAnimals.findById(id));
        } catch (AnimalNotFoundException exception) {
            return null;
        }
    }

    @MutationMapping
    @PreAuthorize("hasRole('ADMIN')")
    public AnimalView createAnimal(@Argument String name, @Argument String species,
                                       @Argument Integer age, @Argument Boolean classifySpecies) {
        boolean classify = Boolean.TRUE.equals(classifySpecies);
        return AnimalView.from(registerAnimal.register(new RegisterAnimalCommand(name, species, age, classify)));
    }

    @MutationMapping
    @PreAuthorize("hasRole('ADMIN')")
    public boolean removeAnimal(@Argument Long id) {
        removeAnimal.remove(id);
        return true;
    }
}
