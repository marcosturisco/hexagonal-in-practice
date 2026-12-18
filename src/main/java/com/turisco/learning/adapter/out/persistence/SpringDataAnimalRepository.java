package com.turisco.learning.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataAnimalRepository extends JpaRepository<AnimalJpaEntity, Long> {
}
