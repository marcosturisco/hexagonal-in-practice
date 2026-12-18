package com.turisco.learning.adapter.out.persistence;

import com.turisco.learning.domain.model.AnimalStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Database representation of an animal. It lives in the adapter, so JPA never reaches the domain.
 */
@Entity
@Table(name = "animal")
public class AnimalJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String species;

    @Column(nullable = false)
    private Integer age;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AnimalStatus status;

    protected AnimalJpaEntity() {
    }

    AnimalJpaEntity(Long id, String name, String species, Integer age, AnimalStatus status) {
        this.id = id;
        this.name = name;
        this.species = species;
        this.age = age;
        this.status = status;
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

    public Integer getAge() {
        return age;
    }

    public AnimalStatus getStatus() {
        return status;
    }
}
