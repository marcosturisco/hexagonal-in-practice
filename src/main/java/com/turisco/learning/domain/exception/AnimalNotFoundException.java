package com.turisco.learning.domain.exception;

/**
 * Thrown when no animal exists for the given id.
 */
public class AnimalNotFoundException extends RuntimeException {

    public AnimalNotFoundException(long id) {
        super("Animal " + id + " was not found");
    }
}
