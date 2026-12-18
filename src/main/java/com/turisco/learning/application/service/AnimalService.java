package com.turisco.learning.application.service;

import com.turisco.learning.application.model.PageResult;
import com.turisco.learning.application.model.ReportFormat;
import com.turisco.learning.application.port.in.ChangeAnimalStatusUseCase;
import com.turisco.learning.application.port.in.ExportAnimalReportUseCase;
import com.turisco.learning.application.port.in.FindAnimalsUseCase;
import com.turisco.learning.application.port.in.RegisterAnimalUseCase;
import com.turisco.learning.application.port.in.RemoveAnimalUseCase;
import com.turisco.learning.application.port.out.AnimalReportPort;
import com.turisco.learning.application.port.out.AnimalRepositoryPort;
import com.turisco.learning.application.port.out.SpeciesClassifierPort;
import com.turisco.learning.domain.exception.AnimalNotFoundException;
import com.turisco.learning.domain.model.Animal;

import java.util.List;

/**
 * Implements every inbound port using only outbound ports.
 * It has no framework annotation: Spring creates it in ApplicationConfig.
 */
public class AnimalService implements RegisterAnimalUseCase, FindAnimalsUseCase,
        ChangeAnimalStatusUseCase, RemoveAnimalUseCase, ExportAnimalReportUseCase {

    static final int MAX_PAGE_SIZE = 100;

    private final AnimalRepositoryPort repository;
    private final SpeciesClassifierPort classifier;
    private final AnimalReportPort report;

    public AnimalService(AnimalRepositoryPort repository, SpeciesClassifierPort classifier, AnimalReportPort report) {
        this.repository = repository;
        this.classifier = classifier;
        this.report = report;
    }

    @Override
    public Animal register(RegisterAnimalCommand command) {
        String species = command.classifySpecies()
                ? classifier.classify(command.name())
                : command.species();
        Animal animal = Animal.register(command.name(), species, command.age());
        return repository.save(animal);
    }

    @Override
    public Animal findById(long id) {
        return repository.findById(id).orElseThrow(() -> new AnimalNotFoundException(id));
    }

    @Override
    public List<Animal> findAll() {
        return repository.findAll();
    }

    @Override
    public PageResult<Animal> findPage(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        return repository.findPage(safePage, safeSize);
    }

    @Override
    public Animal activate(long id) {
        Animal animal = findById(id);
        animal.activate();
        return repository.save(animal);
    }

    @Override
    public Animal deactivate(long id) {
        Animal animal = findById(id);
        animal.deactivate();
        return repository.save(animal);
    }

    @Override
    public void remove(long id) {
        if (!repository.existsById(id)) {
            throw new AnimalNotFoundException(id);
        }
        repository.deleteById(id);
    }

    @Override
    public byte[] export(ReportFormat format) {
        return report.generate(repository.findAll(), format);
    }
}
