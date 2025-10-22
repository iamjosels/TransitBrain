package ai.transitbrain.catalogservice.api.controller;

import ai.transitbrain.catalogservice.api.dto.StopDto;
import ai.transitbrain.catalogservice.application.service.StopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Stops")
@RestController
@RequestMapping("/v1/stops")
@RequiredArgsConstructor
@Validated
public class StopController {

    private final StopService service;

    @Operation(summary = "Buscar paraderos cercanos",
            description = "Devuelve paraderos dentro de un radio (metros), ordenados por distancia geodésica.")
    @GetMapping("/near")
    public List<StopDto> near(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(defaultValue = "1000") @Min(1) @Max(50000) int radiusMeters,
            @RequestParam(defaultValue = "20") @Min(1) @Max(200) int limit
    ) {
        return service.findNear(lat, lon, radiusMeters, limit);
    }
}
