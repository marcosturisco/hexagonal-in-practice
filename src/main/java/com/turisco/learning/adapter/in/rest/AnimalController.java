package com.turisco.learning.adapter.in.rest;

import com.turisco.learning.application.model.PageResult;
import com.turisco.learning.application.model.ReportFormat;
import com.turisco.learning.application.port.in.ChangeAnimalStatusUseCase;
import com.turisco.learning.application.port.in.ExportAnimalReportUseCase;
import com.turisco.learning.application.port.in.FindAnimalsUseCase;
import com.turisco.learning.application.port.in.RegisterAnimalUseCase;
import com.turisco.learning.application.port.in.RegisterAnimalUseCase.RegisterAnimalCommand;
import com.turisco.learning.application.port.in.RemoveAnimalUseCase;
import com.turisco.learning.domain.model.Animal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * Inbound adapter: translates HTTP requests into use case calls.
 * It depends only on inbound ports, never on the service class or on other adapters.
 */
@RestController
@RequestMapping("/zoo")
@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
@Tag(name = "Animals", description = "Register, query and manage the animals of the zoo")
public class AnimalController {

    private final RegisterAnimalUseCase registerAnimal;
    private final FindAnimalsUseCase findAnimals;
    private final ChangeAnimalStatusUseCase changeStatus;
    private final RemoveAnimalUseCase removeAnimal;
    private final ExportAnimalReportUseCase exportReport;

    public AnimalController(RegisterAnimalUseCase registerAnimal, FindAnimalsUseCase findAnimals,
                            ChangeAnimalStatusUseCase changeStatus, RemoveAnimalUseCase removeAnimal,
                            ExportAnimalReportUseCase exportReport) {
        this.registerAnimal = registerAnimal;
        this.findAnimals = findAnimals;
        this.changeStatus = changeStatus;
        this.removeAnimal = removeAnimal;
        this.exportReport = exportReport;
    }

    @GetMapping("/all")
    @Operation(summary = "List all animals")
    public CollectionModel<EntityModel<AnimalResponse>> findAll() {
        List<EntityModel<AnimalResponse>> animals = findAnimals.findAll().stream().map(this::toModel).toList();
        return CollectionModel.of(animals, linkTo(methodOn(AnimalController.class).findAll()).withSelfRel());
    }

    @GetMapping
    @Operation(summary = "List animals page by page")
    public PagedModel<EntityModel<AnimalResponse>> findPage(@RequestParam(defaultValue = "0") int page,
                                                            @RequestParam(defaultValue = "10") int size) {
        PageResult<Animal> result = findAnimals.findPage(page, size);
        List<EntityModel<AnimalResponse>> animals = result.content().stream().map(this::toModel).toList();
        PagedModel.PageMetadata metadata = new PagedModel.PageMetadata(
                result.size(), result.page(), result.totalElements(), result.totalPages());
        PagedModel<EntityModel<AnimalResponse>> model = PagedModel.of(animals, metadata,
                linkTo(methodOn(AnimalController.class).findPage(result.page(), result.size())).withSelfRel());
        if (result.page() > 0) {
            model.add(linkTo(methodOn(AnimalController.class).findPage(result.page() - 1, result.size()))
                    .withRel(IanaLinkRelations.PREV));
        }
        if (result.page() + 1 < result.totalPages()) {
            model.add(linkTo(methodOn(AnimalController.class).findPage(result.page() + 1, result.size()))
                    .withRel(IanaLinkRelations.NEXT));
        }
        return model;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one animal")
    public EntityModel<AnimalResponse> findById(@PathVariable long id) {
        return toModel(findAnimals.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Register an animal", description = "Set classifySpecies to true to fill the species automatically")
    public ResponseEntity<EntityModel<AnimalResponse>> register(@Valid @RequestBody AnimalRequest request) {
        Animal animal = registerAnimal.register(new RegisterAnimalCommand(
                request.name(), request.species(), request.age(), request.classifySpecies()));
        return ResponseEntity
                .created(linkTo(methodOn(AnimalController.class).findById(animal.getId())).toUri())
                .body(toModel(animal));
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activate an animal")
    public EntityModel<AnimalResponse> activate(@PathVariable long id) {
        return toModel(changeStatus.activate(id));
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Deactivate an animal")
    public EntityModel<AnimalResponse> deactivate(@PathVariable long id) {
        return toModel(changeStatus.deactivate(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Remove an animal")
    public ResponseEntity<Void> remove(@PathVariable long id) {
        removeAnimal.remove(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/report")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Download a report with all animals", description = "format: PDF or EXCEL")
    public ResponseEntity<byte[]> report(@RequestParam(defaultValue = "PDF") ReportFormat format) {
        byte[] file = exportReport.export(format);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=animals." + format.extension())
                .contentType(MediaType.parseMediaType(format.mediaType()))
                .body(file);
    }

    private EntityModel<AnimalResponse> toModel(Animal animal) {
        return EntityModel.of(AnimalResponse.from(animal),
                linkTo(methodOn(AnimalController.class).findById(animal.getId())).withSelfRel(),
                linkTo(methodOn(AnimalController.class).findAll()).withRel("animals"));
    }
}
