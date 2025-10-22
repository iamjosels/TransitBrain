package ai.transitbrain.catalogservice.api.controller;

import ai.transitbrain.catalogservice.api.dto.StopDto;
import ai.transitbrain.catalogservice.application.service.StopCrudService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@Tag(name = "Stops")
@RestController
@RequestMapping("/v1/stops")
@RequiredArgsConstructor
public class StopCrudController {

    private final StopCrudService service;

    @Operation(summary = "Crear paradero")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<StopDto> create(@RequestBody @Valid StopDto body) {
        var created = service.create(body);
        return ResponseEntity
                .created(URI.create("/v1/stops/" + created.stopId()))
                .body(created);
    }

    @Operation(summary = "Crear/Actualizar paradero por ID (upsert)")
    @PutMapping("/{id}")
    public StopDto upsert(@PathVariable String id, @RequestBody @Valid StopDto body) {
        return service.upsert(id, body);
    }

    @Operation(summary = "Obtener paradero por ID")
    @GetMapping("/{id}")
    public StopDto get(@PathVariable String id) {
        return service.findById(id);
    }

    @Operation(summary = "Eliminar paradero por ID")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        service.deleteById(id);
    }
}
