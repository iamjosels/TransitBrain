package ai.transitbrain.catalogservice.application.service;

import ai.transitbrain.catalogservice.api.dto.AgencyDto;
import ai.transitbrain.catalogservice.api.mapper.AgencyMapper;
import ai.transitbrain.catalogservice.domain.entity.Agency;
import ai.transitbrain.catalogservice.domain.repository.AgencyRepository;
import ai.transitbrain.catalogservice.domain.repository.RouteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AgencyService {

    private final AgencyRepository repository;
    private final AgencyMapper mapper;
    private final RouteRepository routeRepository;

    @Transactional(readOnly = true)
    public Page<AgencyDto> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDto);
    }

    @Transactional(readOnly = true)
    public AgencyDto findById(String id) {
        Agency a = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "agency not found"));
        return mapper.toDto(a);
    }

    @Transactional
    public AgencyDto create(AgencyDto dto) {
        if (repository.existsById(dto.agencyId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "agencyId already exists");
        }
        Agency saved = repository.save(mapper.toEntity(dto));
        return mapper.toDto(saved);
    }

    @Transactional
    public AgencyDto update(String id, AgencyDto dto) {
        Agency existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "agency not found"));
        existing.setName(dto.name());
        Agency saved = repository.save(existing);
        return mapper.toDto(saved);
    }

    @Transactional
    public void delete(String id, boolean cascade) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "agency not found");
        }

        if (routeRepository.existsByAgencyId(id)) {
            if (!cascade) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "agency has related routes; use ?cascade=true to delete all");
            }
            routeRepository.deleteByAgencyId(id);
        }

        repository.deleteById(id);
    }
}
