package com.turisco.learning.application.service;

import com.turisco.learning.application.model.PageResult;
import com.turisco.learning.application.port.out.AnimalRepositoryPort;
import com.turisco.learning.domain.model.Animal;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * A test adapter: the same port the database adapter implements, backed by a map.
 * This is what Hexagonal Architecture buys us: the core can be tested without a database.
 */
class InMemoryAnimalRepository implements AnimalRepositoryPort {

    private final Map<Long, Animal> animals = new TreeMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public Animal save(Animal animal) {
        long id = animal.getId() != null ? animal.getId() : sequence.incrementAndGet();
        Animal stored = Animal.restore(id, animal.getName(), animal.getSpecies(), animal.getAge(), animal.getStatus());
        animals.put(id, stored);
        return stored;
    }

    @Override
    public Optional<Animal> findById(long id) {
        return Optional.ofNullable(animals.get(id));
    }

    @Override
    public List<Animal> findAll() {
        return new ArrayList<>(animals.values());
    }

    @Override
    public PageResult<Animal> findPage(int page, int size) {
        List<Animal> all = findAll();
        int from = Math.min(page * size, all.size());
        int to = Math.min(from + size, all.size());
        int totalPages = (int) Math.ceil((double) all.size() / size);
        return new PageResult<>(all.subList(from, to), page, size, all.size(), totalPages);
    }

    @Override
    public boolean existsById(long id) {
        return animals.containsKey(id);
    }

    @Override
    public void deleteById(long id) {
        animals.remove(id);
    }
}
