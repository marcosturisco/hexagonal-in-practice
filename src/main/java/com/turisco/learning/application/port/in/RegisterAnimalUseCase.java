package com.turisco.learning.application.port.in;

import com.turisco.learning.domain.model.Animal;

/**
 * Inbound port: registers a new animal in the zoo.
 */
public interface RegisterAnimalUseCase {

    Animal register(RegisterAnimalCommand command);

    /**
     * @param classifySpecies when true, the species is filled in by the species classifier
     */
    record RegisterAnimalCommand(String name, String species, int age, boolean classifySpecies) {
    }
}
