package com.turisco.learning.adapter.in.rest;

import com.turisco.learning.domain.exception.AnimalNotFoundException;
import com.turisco.learning.domain.exception.InvalidAnimalException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Turns domain errors into clear HTTP answers (RFC 7807 problem details).
 */
@RestControllerAdvice
class RestExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(AnimalNotFoundException.class)
    ProblemDetail handleNotFound(AnimalNotFoundException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
        problem.setTitle("Animal not found");
        return problem;
    }

    @ExceptionHandler(InvalidAnimalException.class)
    ProblemDetail handleInvalidAnimal(InvalidAnimalException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
        problem.setTitle("Invalid animal");
        return problem;
    }
}
