package ai.transitbrain.catalogservice.it;

import ai.transitbrain.catalogservice.api.controller.StopController;
import ai.transitbrain.catalogservice.api.dto.StopDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@Testcontainers
class StopsNearIT {

    // Declarar compatibilidad de la imagen PostGIS con postgres
    private static final DockerImageName POSTGIS_IMAGE =
            DockerImageName.parse("postgis/postgis:16-3.4")
                    .asCompatibleSubstituteFor("postgres");

    @Container
    static PostgreSQLContainer<?> pg = new PostgreSQLContainer<>(POSTGIS_IMAGE)
            .withDatabaseName("transitbrain")
            .withUsername("transit")
            .withPassword("transit");

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", pg::getJdbcUrl);
        r.add("spring.datasource.username", pg::getUsername);
        r.add("spring.datasource.password", pg::getPassword);
        r.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
        r.add("spring.flyway.enabled", () -> "true");
        r.add("spring.flyway.locations", () -> "classpath:db/migration");
    }

    @Autowired
    StopController stopController;

    @Test
    void near_should_return_seeded_stops_sorted_by_distance() {
        // Coordenadas del seed S001 (Paradero Central)
        double lat = -12.046374;
        double lon = -77.042793;

        List<StopDto> list = stopController.near(lat, lon, 2000, 10);

        assertThat(list).isNotEmpty();
        assertThat(list.get(0).stopId()).isEqualTo("S001");
        assertThat(list).extracting(StopDto::stopId).contains("S002", "S003");
        // el primero debe estar prácticamente a 0 metros
        assertThat(list.get(0).distanceMeters()).isNotNull();
        assertThat(list.get(0).distanceMeters()).isLessThan(1.0);
    }
}
