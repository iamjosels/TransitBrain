package ai.transitbrain.catalogservice.api.controller;

import ai.transitbrain.catalogservice.api.dto.StopDto;
import ai.transitbrain.catalogservice.application.service.StopQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Stops")
@RestController
@RequestMapping("/v1/stops")
@RequiredArgsConstructor
public class StopQueryController {

    private final StopQueryService service;

    @Operation(summary = "Listar paraderos (paginado)")
    @GetMapping
    public Page<StopDto> list(@ParameterObject Pageable pageable) {
        return service.list(pageable);
    }

    @Operation(summary = "Buscar paraderos por nombre (unaccent, case-insensitive)")
    @GetMapping("/search")
    public List<StopDto> search(@RequestParam("q") String q) {
        return service.search(q);
    }
}
