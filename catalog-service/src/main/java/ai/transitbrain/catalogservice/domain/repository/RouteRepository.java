package ai.transitbrain.catalogservice.domain.repository;

import ai.transitbrain.catalogservice.domain.entity.Route;
import ai.transitbrain.catalogservice.domain.repository.projection.AgencyRouteCount;
import ai.transitbrain.catalogservice.domain.repository.projection.RouteTypeCount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface RouteRepository extends JpaRepository<Route, String>, JpaSpecificationExecutor<Route> {

    boolean existsByAgencyIdAndShortName(String agencyId, String shortName);
    boolean existsByAgencyId(String agencyId);

    @Query("select r.type as type, count(r) as cnt from Route r group by r.type")
    List<RouteTypeCount> countByType();

    @Query("select r.agencyId as agencyId, count(r) as cnt from Route r group by r.agencyId order by cnt desc")
    List<AgencyRouteCount> countByAgency();

    @org.springframework.transaction.annotation.Transactional
    void deleteByAgencyId(String agencyId);
}
