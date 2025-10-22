package ai.transitbrain.catalogservice.api.controller;

import ai.transitbrain.catalogservice.api.dto.PageResponse;
import ai.transitbrain.catalogservice.api.dto.RouteDto;
import ai.transitbrain.catalogservice.api.dto.RouteStatsDto;
import ai.transitbrain.catalogservice.api.mapper.PageMapper;
import ai.transitbrain.catalogservice.api.mapper.RouteMapper;
import ai.transitbrain.catalogservice.application.service.RouteService;
import ai.transitbrain.catalogservice.domain.entity.Route;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/routes")
@RequiredArgsConstructor
public class RouteController {

    private final RouteService routeService;
    private final RouteMapper routeMapper;

    @GetMapping
    public PageResponse<RouteDto> list(
            @RequestParam(required = false) String agencyId,
            @RequestParam(required = false) String q,
            Pageable pageable
    ) {
        Page<Route> page = routeService.search(agencyId, q, pageable);
        return PageMapper.map(page, routeMapper::toDto);
    }

    @GetMapping("/{routeId}")
    public RouteDto get(@PathVariable String routeId) {
        return routeService.findById(routeId);
    }

    @PostMapping
    public ResponseEntity<RouteDto> create(@Valid @RequestBody RouteDto dto) {
        var created = routeService.create(dto);
        return ResponseEntity.created(java.net.URI.create("/v1/routes/" + created.routeId()))
                .body(created);
    }

    @PutMapping("/{routeId}")
    public RouteDto update(@PathVariable String routeId, @Valid @RequestBody RouteDto dto) {
        return routeService.update(routeId, dto);
    }

    @DeleteMapping("/{routeId}")
    public void delete(@PathVariable String routeId) {
        routeService.delete(routeId);
    }

    @GetMapping("/statistics")
    public RouteStatsDto statistics() {
        return routeService.getStatistics();
    }
}
