package ai.transitbrain.catalogservice.api.dto;

import java.util.Map;

public record GtfsImportResult(
        boolean dryRun,
        boolean upsert,
        int agenciesInserted,
        int agenciesUpdated,
        int routesInserted,
        int routesUpdated,
        int stopsInserted,
        int stopsUpdated,
        Map<String, String> notes
) { }
