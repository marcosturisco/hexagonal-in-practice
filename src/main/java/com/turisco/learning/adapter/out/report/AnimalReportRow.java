package com.turisco.learning.adapter.out.report;

import com.turisco.learning.domain.model.Animal;
import com.turisco.learning.domain.model.AnimalStatus;

/**
 * One line of the Jasper report. JasperReports reads the values through these getters.
 */
public class AnimalReportRow {

    private final String name;
    private final String species;
    private final Integer age;
    private final AnimalStatus status;

    AnimalReportRow(Animal animal) {
        this.name = animal.getName();
        this.species = animal.getSpecies();
        this.age = animal.getAge();
        this.status = animal.getStatus();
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
