package ai.transitbrain.catalogservice.domain.repository;

import ai.transitbrain.catalogservice.domain.entity.Agency;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AgencyRepository extends JpaRepository<Agency, String> { }
