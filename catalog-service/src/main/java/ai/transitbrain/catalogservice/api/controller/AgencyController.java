package ai.transitbrain.catalogservice.api.controller;

import ai.transitbrain.catalogservice.application.service.AgencyService;
import ai.transitbrain.catalogservice.api.dto.*;
import ai.transitbrain.catalogservice.api.mapper.PageMapper;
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

@Tag(name = "Agencies")
@RestController
@RequestMapping("/v1/agencies")
@RequiredArgsConstructor
public class AgencyController {

    private final AgencyService service;

    @Operation(summary = "Listar agencias (paginado)")
    @GetMapping
    public PageResponse<AgencyDto> list(@ParameterObject Pageable pageable) {
        var page = service.findAll(pageable);
        return PageMapper.map(page, a -> a); // ya es DTO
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
        return ResponseEntity.created(URI.create("/v1/agencies/" + created.agencyId())).body(created);
    }

    @Operation(summary = "Actualizar agencia por ID")
    @PutMapping("/{id}")
    public AgencyDto update(@PathVariable String id, @RequestBody @Valid AgencyDto body) {
        return service.update(id, body);
    }

    @Operation(summary = "Eliminar agencia por ID")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id,
                       @RequestParam(defaultValue = "false") boolean cascade) {
        service.delete(id, cascade);
    }
}

