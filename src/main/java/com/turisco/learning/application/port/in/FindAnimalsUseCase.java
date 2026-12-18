package com.turisco.learning.application.port.in;

import com.turisco.learning.application.model.PageResult;
import com.turisco.learning.domain.model.Animal;

import java.util.List;

/**
 * Inbound port: queries the animals of the zoo.
 */
public interface FindAnimalsUseCase {

    Animal findById(long id);

    List<Animal> findAll();

    PageResult<Animal> findPage(int page, int size);
}
