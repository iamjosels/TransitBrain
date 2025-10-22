package ai.transitbrain.catalogservice.domain.spec;

import ai.transitbrain.catalogservice.domain.entity.Route;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class RouteSpecifications {

    private RouteSpecifications() {}

    /** Spec por agencyId (ignora nulos/blancos) */
    public static Specification<Route> byAgencyId(String agencyId) {
        if (agencyId == null || agencyId.isBlank()) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("agencyId"), agencyId);
    }

    /**
     * Búsqueda por texto (ignora nulos/blancos).
     * Busca en routeId, shortName y longName (case-insensitive).
     */
    public static Specification<Route> search(String q) {
        if (q == null || q.isBlank()) {
            return null;
        }
        final String like = "%" + q.trim().toLowerCase() + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("routeId")), like),
                cb.like(cb.lower(root.get("shortName")), like),
                cb.like(cb.lower(root.get("longName")), like)
        );
    }

    /**
     * Helper para combinar specs ignorando nulos usando el reemplazo moderno de `where(...)`.
     * Ej: RouteSpecifications.allOf(byAgencyId(...), search(...))
     */
    public static Specification<Route> allOf(Specification<Route>... specs) {
        List<Specification<Route>> nonNull = new ArrayList<>();
        if (specs != null) {
            for (Specification<Route> s : specs) {
                if (s != null) nonNull.add(s);
            }
        }
        return nonNull.isEmpty() ? null : Specification.allOf(nonNull);
    }
}
