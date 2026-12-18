package com.turisco.learning.application.port.out;

/**
 * Outbound port: suggests the species of an animal from its name.
 */
public interface SpeciesClassifierPort {

    String classify(String animalName);
}
