package ai.transitbrain.catalogservice.it;

import ai.transitbrain.catalogservice.api.dto.AgencyDto;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public class AgencyCrudIT extends BaseIntegrationTest {

    @Test
    void shouldCreateListUpdateAndDeleteAgency() {
        String base = "/v1/agency";
        String id = "AG-" + UUID.randomUUID();        // <— ID único

        // --- Create
        AgencyDto dto = new AgencyDto(id, "Lima Metropolitano");
        ResponseEntity<AgencyDto> created = restTemplate.postForEntity(base, dto, AgencyDto.class);
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(created.getBody()).isNotNull();
        assertThat(created.getBody().agencyId()).isEqualTo(id);

        // --- List
        ResponseEntity<String> list = restTemplate.getForEntity(base, String.class);
        assertThat(list.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(list.getBody()).contains(id);

        // --- Update
        AgencyDto updated = new AgencyDto("IGNORED", "Lima Metropolitano Actualizado");
        restTemplate.put(base + "/" + id, updated);

        ResponseEntity<AgencyDto> afterUpdate = restTemplate.getForEntity(base + "/" + id, AgencyDto.class);
        assertThat(afterUpdate.getBody()).isNotNull();
        assertThat(afterUpdate.getBody().name()).contains("Actualizado");

        // --- Delete
        restTemplate.delete(base + "/" + id);

        ResponseEntity<String> afterDelete = restTemplate.getForEntity(base + "/" + id, String.class);
        assertThat(afterDelete.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
