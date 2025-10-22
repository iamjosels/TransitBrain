package ai.transitbrain.catalogservice.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AgencyDto(
        @NotBlank @Size(max = 64) String agencyId,
        @NotBlank @Size(max = 255) String name
) {}
