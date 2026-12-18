package com.turisco.learning.adapter.out.persistence;

import com.turisco.learning.application.model.PageResult;
import com.turisco.learning.application.port.out.AnimalRepositoryPort;
import com.turisco.learning.domain.model.Animal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Outbound adapter: implements the repository port with Spring Data JPA.
 */
@Component
class AnimalPersistenceAdapter implements AnimalRepositoryPort {

    private final SpringDataAnimalRepository repository;

    AnimalPersistenceAdapter(SpringDataAnimalRepository repository) {
        this.repository = repository;
    }

    @Override
    public Animal save(Animal animal) {
        return toDomain(repository.save(toEntity(animal)));
    }

    @Override
    public Optional<Animal> findById(long id) {
        return repository.findById(id).map(AnimalPersistenceAdapter::toDomain);
    }

    @Override
    public List<Animal> findAll() {
        return repository.findAll(Sort.by("id")).stream()
                .map(AnimalPersistenceAdapter::toDomain)
                .toList();
    }

    @Override
    public PageResult<Animal> findPage(int page, int size) {
        Page<AnimalJpaEntity> result = repository.findAll(PageRequest.of(page, size, Sort.by("id")));
        List<Animal> content = result.getContent().stream()
                .map(AnimalPersistenceAdapter::toDomain)
                .toList();
        return new PageResult<>(content, page, size, result.getTotalElements(), result.getTotalPages());
    }

    @Override
    public boolean existsById(long id) {
        return repository.existsById(id);
    }

    @Override
    public void deleteById(long id) {
        repository.deleteById(id);
    }

    private static AnimalJpaEntity toEntity(Animal animal) {
        return new AnimalJpaEntity(animal.getId(), animal.getName(), animal.getSpecies(),
                animal.getAge(), animal.getStatus());
    }

    private static Animal toDomain(AnimalJpaEntity entity) {
        return Animal.restore(entity.getId(), entity.getName(), entity.getSpecies(),
                entity.getAge(), entity.getStatus());
    }
}
