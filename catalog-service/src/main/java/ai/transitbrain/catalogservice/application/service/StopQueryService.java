package ai.transitbrain.catalogservice.application.service;

import ai.transitbrain.catalogservice.api.dto.StopDto;
import ai.transitbrain.catalogservice.api.mapper.StopMapper;
import ai.transitbrain.catalogservice.domain.repository.StopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StopQueryService {

    private final StopRepository repo;
    private final StopMapper mapper;

    @Transactional(readOnly = true)
    public Page<StopDto> list(Pageable pageable) {
        var page = repo.findAll(pageable);
        var dtoList = page.getContent().stream().map(mapper::toDto).toList();
        return new PageImpl<>(dtoList, pageable, page.getTotalElements());
    }

    @Transactional(readOnly = true)
    public List<StopDto> search(String q) {
        // Construimos to_tsquery "simple": espacios -> AND (&), ignoramos vacíos
        String tsQuery = q == null ? "" : q.trim().replaceAll("\\s+", " & ");
        if (!tsQuery.isEmpty()) {
            return repo.searchByNameTs(tsQuery).stream().map(mapper::toDto).toList();
        }
        // Fallback: ILIKE con trigram (limit razonable)
        return repo.searchByNameLike(q == null ? "" : q.trim(), 25).stream().map(mapper::toDto).toList();
    }
}
