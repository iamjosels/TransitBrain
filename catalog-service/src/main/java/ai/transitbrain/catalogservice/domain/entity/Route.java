package ai.transitbrain.catalogservice.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "route")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Route {

    @Id
    @Column(name = "route_id", length = 64, nullable = false, updatable = false)
    private String routeId;

    @Column(name = "agency_id", length = 64, nullable = false)
    private String agencyId;

    @Column(name = "short_name", length = 64)
    private String shortName;

    @Column(name = "long_name", length = 255)
    private String longName;

    // Campos GTFS opcionales
    @Column(name = "type")
    private Integer type; // route_type (0..7 + extensiones)

    @Column(name = "color", length = 6)
    private String color; // HEX sin '#'

    @Column(name = "text_color", length = 6)
    private String textColor; // HEX sin '#'
}
