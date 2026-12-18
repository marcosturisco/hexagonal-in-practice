package com.turisco.learning.application.port.in;

import com.turisco.learning.domain.model.Animal;

/**
 * Inbound port: activates or deactivates an animal.
 */
public interface ChangeAnimalStatusUseCase {

    Animal activate(long id);

    Animal deactivate(long id);
}
