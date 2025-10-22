package ai.transitbrain.catalogservice.api.dto;

import java.util.List;

/**
 * Respuesta de paginación estable y predecible para APIs.
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) { }
