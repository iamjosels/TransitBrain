package ai.transitbrain.catalogservice.application.service;

import ai.transitbrain.catalogservice.api.dto.RouteDto;
import ai.transitbrain.catalogservice.api.dto.RouteStatsDto;
import ai.transitbrain.catalogservice.api.mapper.RouteMapper;
import ai.transitbrain.catalogservice.domain.entity.Route;
import ai.transitbrain.catalogservice.domain.repository.RouteRepository;
import ai.transitbrain.catalogservice.domain.repository.projection.AgencyRouteCount;
import ai.transitbrain.catalogservice.domain.repository.projection.RouteTypeCount;
import ai.transitbrain.catalogservice.domain.spec.RouteSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RouteService {

    private final RouteRepository routeRepository;
    private final RouteMapper routeMapper;

    @Transactional
    @CacheEvict(value = "routeStats", allEntries = true)
    public RouteDto create(RouteDto dto) {
        Route entity = routeMapper.toEntity(dto);
        Route saved = routeRepository.save(entity);
        return routeMapper.toDto(saved);
    }

    @Transactional
    @CacheEvict(value = "routeStats", allEntries = true)
    public RouteDto update(String routeId, RouteDto dto) {
        Route entity = routeRepository.findById(routeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "route not found"));
        routeMapper.updateFromDto(dto, entity); // ⬅️ ya no cambia el id
        return routeMapper.toDto(routeRepository.save(entity));
    }

    @Transactional
    @CacheEvict(value = "routeStats", allEntries = true)
    public void delete(String routeId) {
        routeRepository.deleteById(routeId);
    }

    @Transactional(readOnly = true)
    public RouteDto findById(String routeId) {
        Route entity = routeRepository.findById(routeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "route not found"));
        return routeMapper.toDto(entity);
    }

    @Transactional(readOnly = true)
    public Page<Route> search(String agencyId, String q, Pageable pageable) {
        Specification<Route> spec = Specification
                .where(RouteSpecifications.byAgencyId(agencyId))
                .and(RouteSpecifications.search(q));
        return routeRepository.findAll(spec, pageable);
    }

    @Transactional(readOnly = true)
    @Cacheable("routeStats")
    public RouteStatsDto getStatistics() {
        long total = routeRepository.count();

        Map<String, Long> byAgency = new LinkedHashMap<>();
        for (AgencyRouteCount row : routeRepository.countByAgency()) {

            if (row.getAgencyId() != null) {
                byAgency.put(row.getAgencyId(), row.getCnt());
            }
        }

        Map<Integer, Long> byType = new LinkedHashMap<>();
        for (RouteTypeCount row : routeRepository.countByType()) {
            Integer t = row.getType();
            if (t != null) {
                byType.put(t, row.getCnt());
            }
        }

        return new RouteStatsDto(total, byAgency, byType);
    }

}
