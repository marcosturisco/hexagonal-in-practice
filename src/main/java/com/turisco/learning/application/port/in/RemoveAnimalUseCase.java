package com.turisco.learning.application.port.in;

/**
 * Inbound port: removes an animal from the zoo.
 */
public interface RemoveAnimalUseCase {

    void remove(long id);
}
