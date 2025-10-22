package ai.transitbrain.catalogservice.api.controller;

import ai.transitbrain.catalogservice.api.dto.AgencyDto;
import ai.transitbrain.catalogservice.application.service.AgencyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@Tag(name = "Agency")
@RestController
@RequestMapping("/v1/agency")
@RequiredArgsConstructor
public class AgencyController {

    private final AgencyService service;

    @Operation(summary = "Listar agencias (paginado)")
    @GetMapping
    public Page<AgencyDto> list(@ParameterObject Pageable pageable) {
        return service.findAll(pageable);
    }

    @Operation(summary = "Obtener agencia por ID")
    @GetMapping("/{id}")
    public AgencyDto get(@PathVariable String id) {
        return service.findById(id);
    }

    @Operation(summary = "Crear agencia")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<AgencyDto> create(@RequestBody @Valid AgencyDto body) {
        var created = service.create(body);
        return ResponseEntity.created(URI.create("/v1/agency/" + created.agencyId())).body(created);
    }

    @Operation(summary = "Actualizar agencia por ID")
    @PutMapping("/{id}")
    public AgencyDto update(@PathVariable String id, @RequestBody @Valid AgencyDto body) {
        return service.update(id, body);
    }

    @Operation(summary = "Eliminar agencia por ID")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        service.delete(id);
    }
}
