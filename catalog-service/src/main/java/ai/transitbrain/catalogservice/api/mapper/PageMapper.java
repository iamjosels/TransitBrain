package ai.transitbrain.catalogservice.api.mapper;

import ai.transitbrain.catalogservice.api.dto.PageResponse;
import org.springframework.data.domain.Page;

import java.util.function.Function;

/**
 * Utilidad para mapear Page<Entity> -> PageResponse<DTO>.
 */
public final class PageMapper {
    private PageMapper() {}

    public static <T, U> PageResponse<U> map(Page<T> page, Function<T, U> mapper) {
        var content = page.getContent().stream().map(mapper).toList();
        return new PageResponse<>(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }
}
