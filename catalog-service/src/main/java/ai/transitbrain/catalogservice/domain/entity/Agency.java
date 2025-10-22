package ai.transitbrain.catalogservice.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "agency")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Agency {

    @Id
    @Column(name = "agency_id", length = 64, nullable = false)
    private String agencyId;

    @Column(name = "name", nullable = false, length = 255)
    private String name;
}
