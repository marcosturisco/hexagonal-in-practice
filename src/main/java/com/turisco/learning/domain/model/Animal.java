package com.turisco.learning.domain.model;

import com.turisco.learning.domain.exception.InvalidAnimalException;

/**
 * The heart of the domain. It knows nothing about HTTP, databases or frameworks:
 * it only protects its own rules.
 */
public class Animal {

    private final Long id;
    private final String name;
    private final String species;
    private final int age;
    private AnimalStatus status;

    private Animal(Long id, String name, String species, int age, AnimalStatus status) {
        if (name == null || name.isBlank()) {
            throw new InvalidAnimalException("Name is required");
        }
        if (species == null || species.isBlank()) {
            throw new InvalidAnimalException("Species is required");
        }
        if (age < 0) {
            throw new InvalidAnimalException("Age cannot be negative");
        }
        if (status == null) {
            throw new InvalidAnimalException("Status is required");
        }
        this.id = id;
        this.name = name.trim();
        this.species = species.trim();
        this.age = age;
        this.status = status;
    }

    /**
     * Registers a new animal. Every new animal starts as INACTIVE.
     */
    public static Animal register(String name, String species, int age) {
        return new Animal(null, name, species, age, AnimalStatus.INACTIVE);
    }

    /**
     * Rebuilds an animal that already exists, for example when it is loaded from storage.
     */
    public static Animal restore(Long id, String name, String species, int age, AnimalStatus status) {
        return new Animal(id, name, species, age, status);
    }

    public void activate() {
        this.status = AnimalStatus.ACTIVE;
    }

    public void deactivate() {
        this.status = AnimalStatus.INACTIVE;
    }

    public boolean isActive() {
        return status == AnimalStatus.ACTIVE;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSpecies() {
        return species;
    }

    public int getAge() {
        return age;
    }

    public AnimalStatus getStatus() {
        return status;
    }
}
