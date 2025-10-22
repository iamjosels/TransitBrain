package ai.transitbrain.catalogservice.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StopDto(
        @NotBlank @Size(max = 64) String stopId,
        @NotBlank @Size(max = 255) String name,
        @NotNull Double lat,
        @NotNull Double lon,
        Double distanceMeters // solo en respuestas "near"
) {}
