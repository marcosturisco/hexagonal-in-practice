package com.turisco.learning.adapter.in.graphql;

import com.turisco.learning.domain.model.Animal;

/**
 * GraphQL representation of an animal. Each adapter owns its own model,
 * so changing the REST API never breaks GraphQL clients.
 */
public record AnimalView(Long id, String name, String species, int age, String status) {

    static AnimalView from(Animal animal) {
        return new AnimalView(animal.getId(), animal.getName(), animal.getSpecies(),
                animal.getAge(), animal.getStatus().name());
    }
}
