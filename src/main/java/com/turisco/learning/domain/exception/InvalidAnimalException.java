package com.turisco.learning.domain.exception;

/**
 * Thrown when an animal would break one of the domain rules.
 */
public class InvalidAnimalException extends RuntimeException {

    public InvalidAnimalException(String message) {
        super(message);
    }
}
