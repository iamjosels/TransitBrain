package ai.transitbrain.catalogservice.api.dto;

import java.util.Map;

/**
 * Estadísticas agregadas para rutas.
 */
public record RouteStatsDto(
        long totalRoutes,
        Map<String, Long> byAgency,
        Map<Integer, Long> byType
) { }
