package com.turisco.learning.application.port.out;

import com.turisco.learning.application.model.PageResult;
import com.turisco.learning.domain.model.Animal;

import java.util.List;
import java.util.Optional;

/**
 * Outbound port: where animals are stored. The application does not know if it is
 * H2, MySQL or a list in memory.
 */
public interface AnimalRepositoryPort {

    Animal save(Animal animal);

    Optional<Animal> findById(long id);

    List<Animal> findAll();

    PageResult<Animal> findPage(int page, int size);

    boolean existsById(long id);

    void deleteById(long id);
}
