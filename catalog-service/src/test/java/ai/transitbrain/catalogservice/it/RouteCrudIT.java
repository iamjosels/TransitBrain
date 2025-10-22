package ai.transitbrain.catalogservice.it;

import ai.transitbrain.catalogservice.api.dto.AgencyDto;
import ai.transitbrain.catalogservice.api.dto.RouteDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;

import static org.assertj.core.api.Assertions.assertThat;

public class RouteCrudIT extends BaseIntegrationTest {

    @BeforeEach
    void setupAgency() {
        restTemplate.postForEntity("/v1/agency", new AgencyDto("LIMA-MET", "Lima Metropolitano"), AgencyDto.class);
    }

    @Test
    void shouldCreateAndRetrieveRoute() {
        String base = "/v1/routes";

        RouteDto route = new RouteDto(
                "R100",
                "LIMA-MET",
                "100",
                "Ruta 100 - Tramo Central",
                3,
                "0057B7",
                "FFFFFF"
        );

        ResponseEntity<RouteDto> created = restTemplate.postForEntity(base, route, RouteDto.class);
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<RouteDto> retrieved = restTemplate.getForEntity(base + "/R100", RouteDto.class);
        assertThat(retrieved.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(retrieved.getBody()).isNotNull();
        assertThat(retrieved.getBody().routeId()).isEqualTo("R100");
    }

    @Test
    void shouldReturn400WhenAgencyDoesNotExist() {
        RouteDto route = new RouteDto(
                "R200",
                "NO-EXISTE",
                "200",
                "Ruta sin agencia",
                3,
                "FF0000",
                "FFFFFF"
        );

        ResponseEntity<String> resp = restTemplate.postForEntity("/v1/routes", route, String.class);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(resp.getBody()).contains("agencyId not found");
    }
}
