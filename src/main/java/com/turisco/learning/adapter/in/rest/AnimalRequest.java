package com.turisco.learning.adapter.in.rest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Body of POST /zoo. Leave species empty and set classifySpecies to true to let the classifier fill it.
 */
public record AnimalRequest(
        @NotBlank(message = "Name is required") String name,
        String species,
        @NotNull(message = "Age is required") @PositiveOrZero(message = "Age cannot be negative") Integer age,
        boolean classifySpecies) {
}
