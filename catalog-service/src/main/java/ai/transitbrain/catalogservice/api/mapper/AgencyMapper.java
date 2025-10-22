package ai.transitbrain.catalogservice.api.mapper;

import ai.transitbrain.catalogservice.api.dto.AgencyDto;
import ai.transitbrain.catalogservice.domain.entity.Agency;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AgencyMapper {
    AgencyDto toDto(Agency entity);
    Agency toEntity(AgencyDto dto);
}
