package ai.transitbrain.catalogservice.domain.repository;

import ai.transitbrain.catalogservice.domain.entity.Stop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StopRepository extends JpaRepository<Stop, String> {

    @Query(value = """
    select s.stop_id, s.name, s.lat, s.lon,
           ST_Distance(
             s.geom::geography,
             ST_SetSRID(ST_MakePoint(:lon, :lat), 4326)::geography
           ) as distance
    from stop s
    where ST_DWithin(
             s.geom::geography,
             ST_SetSRID(ST_MakePoint(:lon, :lat), 4326)::geography,
             :radiusMeters
          )
    order by distance
    limit :limit
    """, nativeQuery = true)
    List<Object[]> findNear(
            @Param("lat") double lat,
            @Param("lon") double lon,
            @Param("radiusMeters") double radiusMeters,
            @Param("limit") int limit
    );

    // Búsqueda full-text: usamos immutable_unaccent() en el índice y en la consulta
    @Query(value = """
        select s.*
        from stop s
        where to_tsvector('simple', immutable_unaccent(s.name))
              @@ to_tsquery('simple', :tsQuery)
        """, nativeQuery = true)
    List<Stop> searchByNameTs(@Param("tsQuery") String tsQuery);

    // Fallback por ILIKE con trigram (útil para queries libres)
    @Query(value = """
        select s.*
        from stop s
        where immutable_unaccent(s.name) ilike immutable_unaccent(concat('%', :q, '%'))
        order by s.name
        limit :limit
        """, nativeQuery = true)
    List<Stop> searchByNameLike(@Param("q") String q, @Param("limit") int limit);
}
