package ai.transitbrain.catalogservice.api.dto;

import jakarta.validation.constraints.*;

public record RouteDto(
        @NotBlank @Size(max = 64) String routeId,
        @NotBlank @Size(max = 64) String agencyId,
        @NotBlank @Size(max = 32) String shortName,
        @NotBlank @Size(max = 255) String longName,
        @NotNull Integer type,
        @Pattern(regexp = "^[0-9A-Fa-f]{6}$", message = "Color must be a 6-digit HEX (no #)")
        String color,
        @Pattern(regexp = "^[0-9A-Fa-f]{6}$", message = "Text color must be a 6-digit HEX (no #)")
        String textColor
) {}
