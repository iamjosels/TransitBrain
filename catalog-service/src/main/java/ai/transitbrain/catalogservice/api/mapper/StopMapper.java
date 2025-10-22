package ai.transitbrain.catalogservice.api.mapper;

import ai.transitbrain.catalogservice.api.dto.StopDto;
import ai.transitbrain.catalogservice.domain.entity.Stop;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface StopMapper {
    // El DTO sí tiene distanceMeters → ignorar al mapear desde Entity
    @Mapping(target = "distanceMeters", ignore = true)
    StopDto toDto(Stop entity);

    // El Entity no tiene distanceMeters → NO intentes ignorarlo aquí
    Stop toEntity(StopDto dto);
}
