package ai.transitbrain.catalogservice.api.mapper;

import ai.transitbrain.catalogservice.api.dto.RouteDto;
import ai.transitbrain.catalogservice.domain.entity.Route;
import org.mapstruct.*;

/**
 * MapStruct mapper para convertir entre Route y RouteDto.
 * - Ignora propiedades destino no mapeadas.
 * - En updateFromDto, los nulls NO sobreescriben valores existentes.
 * - Normaliza color y textColor a HEX de 6 caracteres, sin '#', en mayúsculas.
 */
@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface RouteMapper {

    // Entity -> DTO
    RouteDto toDto(Route entity);

    // DTO -> Entity
    Route toEntity(RouteDto dto);

    // Actualización parcial (para PUT o PATCH)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateFromDto(RouteDto dto, @MappingTarget Route entity);

    /* ---------- Normalización de colores ---------- */

    @AfterMapping
    default void normalizeColors(@MappingTarget Route entity) {
        entity.setColor(cleanHex(entity.getColor()));
        entity.setTextColor(cleanHex(entity.getTextColor()));
    }

    /**
     * Limpia HEX: quita '#', recorta espacios, upper-case. Devuelve null si queda vacío.
     */
    default String cleanHex(String s) {
        if (s == null) return null;
        String t = s.trim().replace("#", "");
        if (t.isEmpty()) return null;
        return t.toUpperCase();
    }
}
