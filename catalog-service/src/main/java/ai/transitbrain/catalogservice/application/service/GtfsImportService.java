package ai.transitbrain.catalogservice.application.service;

import ai.transitbrain.catalogservice.api.dto.GtfsImportResult;
import ai.transitbrain.catalogservice.domain.entity.Agency;
import ai.transitbrain.catalogservice.domain.entity.Route;
import ai.transitbrain.catalogservice.domain.entity.Stop;
import ai.transitbrain.catalogservice.domain.repository.AgencyRepository;
import ai.transitbrain.catalogservice.domain.repository.RouteRepository;
import ai.transitbrain.catalogservice.domain.repository.StopRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
@RequiredArgsConstructor
public class GtfsImportService {

    private final AgencyRepository agencyRepository;
    private final RouteRepository routeRepository;
    private final StopRepository stopRepository;

    @Transactional
    public GtfsImportResult importZip(MultipartFile zipFile, boolean upsert, boolean dryRun) {
        var notes = new HashMap<String, String>();
        var counters = new Counters();

        try (var zis = new ZipInputStream(new BufferedInputStream(zipFile.getInputStream()))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                final String name = entry.getName().toLowerCase();
                if (name.endsWith("agency.txt")) {
                    counters.merge(processAgency(zis, upsert, dryRun));
                } else if (name.endsWith("routes.txt")) {
                    counters.merge(processRoutes(zis, upsert, dryRun));
                } else if (name.endsWith("stops.txt")) {
                    counters.merge(processStops(zis, upsert, dryRun));
                }
                // ¡Importante! No cerrar zis aquí por debajo (reader/parser no deben cerrarlo)
                zis.closeEntry();
            }
        } catch (IOException e) {
            throw new IllegalStateException("Error leyendo ZIP GTFS: " + e.getMessage(), e);
        }

        notes.put("tz", ZoneOffset.UTC.toString());
        return new GtfsImportResult(
                dryRun, upsert,
                counters.agencyInserted, counters.agencyUpdated,
                counters.routeInserted, counters.routeUpdated,
                counters.stopInserted, counters.stopUpdated,
                notes
        );
    }

    private Counters processAgency(ZipInputStream zis, boolean upsert, boolean dryRun) throws IOException {
        var cnt = new Counters();

        // ⚠️ No usar try-with-resources: cerrar reader/parser cerraría también el ZipInputStream
        InputStreamReader reader = new InputStreamReader(zis, StandardCharsets.UTF_8);
        CSVFormat fmt = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).build();
        CSVParser parser = new CSVParser(reader, fmt);

        for (CSVRecord r : parser) {
            String agencyId = val(r, "agency_id");
            String name = firstNonBlank(val(r, "agency_name"), agencyId);

            if (dryRun) continue;

            var existing = agencyRepository.findById(agencyId);
            if (existing.isEmpty()) {
                agencyRepository.save(Agency.builder().agencyId(agencyId).name(name).build());
                cnt.agencyInserted++;
            } else if (upsert) {
                var a = existing.get();
                a.setName(name);
                agencyRepository.save(a);
                cnt.agencyUpdated++;
            }
        }
        // No llamar parser.close() ni reader.close() aquí
        return cnt;
    }

    private Counters processRoutes(ZipInputStream zis, boolean upsert, boolean dryRun) throws IOException {
        var cnt = new Counters();

        InputStreamReader reader = new InputStreamReader(zis, StandardCharsets.UTF_8);
        CSVFormat fmt = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).build();
        CSVParser parser = new CSVParser(reader, fmt);

        for (CSVRecord r : parser) {
            String routeId = val(r, "route_id");
            String agencyId = val(r, "agency_id");
            String shortName = val(r, "route_short_name");
            String longName = val(r, "route_long_name");
            Integer type = parseInt(val(r, "route_type"));
            String color = cleanHex(val(r, "route_color"));
            String textColor = cleanHex(val(r, "route_text_color"));

            if (dryRun) continue;

            var existing = routeRepository.findById(routeId);
            if (existing.isEmpty()) {
                var entity = Route.builder()
                        .routeId(routeId)
                        .agencyId(agencyId)
                        .shortName(shortName)
                        .longName(longName)
                        .type(type)
                        .color(color)
                        .textColor(textColor)
                        .build();
                routeRepository.save(entity);
                cnt.routeInserted++;
            } else if (upsert) {
                var rt = existing.get();
                rt.setAgencyId(agencyId);
                rt.setShortName(shortName);
                rt.setLongName(longName);
                rt.setType(type);
                rt.setColor(color);
                rt.setTextColor(textColor);
                routeRepository.save(rt);
                cnt.routeUpdated++;
            }
        }
        return cnt;
    }

    private Counters processStops(ZipInputStream zis, boolean upsert, boolean dryRun) throws IOException {
        var cnt = new Counters();

        InputStreamReader reader = new InputStreamReader(zis, StandardCharsets.UTF_8);
        CSVFormat fmt = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).build();
        CSVParser parser = new CSVParser(reader, fmt);

        for (CSVRecord r : parser) {
            String stopId = val(r, "stop_id");
            String name = firstNonBlank(val(r, "stop_name"), stopId);
            Double lat = parseDouble(val(r, "stop_lat"));
            Double lon = parseDouble(val(r, "stop_lon"));

            if (lat == null || lon == null) continue; // saltar inválidos
            if (dryRun) continue;

            var existing = stopRepository.findById(stopId);
            if (existing.isEmpty()) {
                var st = Stop.builder().stopId(stopId).name(name).lat(lat).lon(lon).build();
                stopRepository.save(st);
                cnt.stopInserted++;
            } else if (upsert) {
                var st = existing.get();
                st.setName(name);
                st.setLat(lat);
                st.setLon(lon);
                stopRepository.save(st);
                cnt.stopUpdated++;
            }
        }
        return cnt;
    }

    private static String val(CSVRecord r, String header) {
        try { return r.get(header); } catch (IllegalArgumentException e) { return null; }
    }
    private static String firstNonBlank(String a, String b) {
        return (a != null && !a.isBlank()) ? a : ((b != null) ? b : "");
    }
    private static Integer parseInt(String s) {
        try { return (s == null || s.isBlank()) ? null : Integer.parseInt(s); } catch (Exception e) { return null; }
    }
    private static Double parseDouble(String s) {
        try { return (s == null || s.isBlank()) ? null : Double.parseDouble(s); } catch (Exception e) { return null; }
    }
    private static String cleanHex(String s) {
        if (s == null) return null;
        var t = s.trim().replace("#", "");
        return t.isBlank() ? null : t.toUpperCase();
    }

    private static class Counters {
        int agencyInserted, agencyUpdated;
        int routeInserted, routeUpdated;
        int stopInserted, stopUpdated;

        void merge(Counters o) {
            this.agencyInserted += o.agencyInserted;
            this.agencyUpdated  += o.agencyUpdated;
            this.routeInserted  += o.routeInserted;
            this.routeUpdated   += o.routeUpdated;
            this.stopInserted   += o.stopInserted;
            this.stopUpdated    += o.stopUpdated;
        }
    }
}
