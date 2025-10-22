package ai.transitbrain.catalogservice.application.service;

import ai.transitbrain.catalogservice.api.dto.StopDto;
import ai.transitbrain.catalogservice.api.mapper.StopMapper;
import ai.transitbrain.catalogservice.domain.entity.Stop;
import ai.transitbrain.catalogservice.domain.repository.StopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class StopCrudService {

    private final StopRepository repo;
    private final StopMapper mapper;

    @Transactional
    public StopDto create(StopDto dto) {
        if (repo.existsById(dto.stopId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "stopId already exists");
        }
        Stop saved = repo.save(mapper.toEntity(dto));
        return mapper.toDto(saved);
    }

    @Transactional
    public StopDto upsert(String id, StopDto dto) {
        Stop entity = mapper.toEntity(new StopDto(id, dto.name(), dto.lat(), dto.lon(), null));
        Stop saved = repo.save(entity);
        return mapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public StopDto findById(String id) {
        Stop s = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "stop not found"));
        return mapper.toDto(s);
    }

    @Transactional
    public void deleteById(String id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "stop not found");
        }
        repo.deleteById(id);
    }
}
