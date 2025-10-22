package ai.transitbrain.catalogservice.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "stop")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Stop {
    @Id
    @Column(name = "stop_id", length = 64, nullable = false)
    private String stopId;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "lat", nullable = false)
    private Double lat;

    @Column(name = "lon", nullable = false)
    private Double lon;

    // Columna geom existe en BD, pero no la mapeamos aún.
}
