package ai.transitbrain.catalogservice.application.service;

import ai.transitbrain.catalogservice.api.dto.StopDto;
import ai.transitbrain.catalogservice.api.mapper.StopMapper;
import ai.transitbrain.catalogservice.domain.entity.Stop;
import ai.transitbrain.catalogservice.domain.repository.StopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StopService {
    private final StopRepository stopRepository;
    private final StopMapper mapper;

    @Transactional(readOnly = true)
    public List<StopDto> findNear(double lat, double lon, int radiusMeters, int limit) {
        var rows = stopRepository.findNear(lat, lon, radiusMeters, limit);
        var result = new ArrayList<StopDto>(rows.size());
        for (Object[] r : rows) {
            // columnas: stop_id, name, lat, lon, distance
            var stop = Stop.builder()
                    .stopId((String) r[0])
                    .name((String) r[1])
                    .lat(((Number) r[2]).doubleValue())
                    .lon(((Number) r[3]).doubleValue())
                    .build();
            var dto = mapper.toDto(stop);
            dto = new StopDto(dto.stopId(), dto.name(), dto.lat(), dto.lon(),
                    r[4] != null ? ((Number) r[4]).doubleValue() : null);
            result.add(dto);
        }
        return result;
    }
}
