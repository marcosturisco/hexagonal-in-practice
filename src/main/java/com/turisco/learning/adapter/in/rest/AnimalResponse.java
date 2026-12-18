package com.turisco.learning.adapter.in.rest;

import com.turisco.learning.domain.model.Animal;

/**
 * What the API returns. The domain object never leaves the application as it is.
 */
public record AnimalResponse(Long id, String name, String species, int age, String status) {

    public static AnimalResponse from(Animal animal) {
        return new AnimalResponse(animal.getId(), animal.getName(), animal.getSpecies(),
                animal.getAge(), animal.getStatus().name());
    }
}
