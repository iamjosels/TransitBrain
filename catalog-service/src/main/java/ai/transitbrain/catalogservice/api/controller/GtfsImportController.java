package ai.transitbrain.catalogservice.api.controller;

import ai.transitbrain.catalogservice.api.dto.GtfsImportResult;
import ai.transitbrain.catalogservice.application.service.GtfsImportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "GTFS")
@RestController
@RequestMapping("/v1/gtfs")
@RequiredArgsConstructor
public class GtfsImportController {

    private final GtfsImportService service;

    @Operation(summary = "Importar un ZIP GTFS (agency/routes/stops)")
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<GtfsImportResult> importZip(
            @RequestPart("file") MultipartFile zipFile,
            @RequestParam(defaultValue = "true") boolean upsert,
            @RequestParam(defaultValue = "false") boolean dryRun
    ) {
        var result = service.importZip(zipFile, upsert, dryRun);
        return ResponseEntity.ok(result);
    }
}
