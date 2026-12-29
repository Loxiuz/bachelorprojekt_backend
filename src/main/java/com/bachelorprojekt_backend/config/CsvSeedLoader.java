package com.bachelorprojekt_backend.config;

import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.postgresql.PGConnection;
import org.postgresql.copy.CopyManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

@Slf4j
@Component
@ConditionalOnProperty(name = "app.seed.csv.enabled", havingValue = "true", matchIfMissing = true)
public class CsvSeedLoader implements ApplicationRunner {
    private static final List<CopySeedSpec> COPY_SEEDS = List.of(
            new CopySeedSpec(
                    "device_events",
                    "classpath:data/device_events.csv",
                    "id,device_id,event_type,occurred_at"
            ),
            new CopySeedSpec(
                    "alarms",
                    "classpath:data/alarms.csv",
                    "id,device_id,device_event_id,created_at,type,severity,acknowledged"
            )
    );

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;
    private final ResourceLoader resourceLoader;
    private final boolean skipNonEmptyTables;

    public CsvSeedLoader(
            DataSource dataSource,
            JdbcTemplate jdbcTemplate,
            ResourceLoader resourceLoader,
            @Value("${app.seed.csv.skip-non-empty-tables:true}") boolean skipNonEmptyTables
    ) {
        this.dataSource = dataSource;
        this.jdbcTemplate = jdbcTemplate;
        this.resourceLoader = resourceLoader;
        this.skipNonEmptyTables = skipNonEmptyTables;
    }

    @Override
    public void run(@NonNull ApplicationArguments args) {
        for (CopySeedSpec spec : COPY_SEEDS) {
            copyFromCsv(spec);
        }
    }

    private void copyFromCsv(CopySeedSpec spec) {
        Resource resource = resourceLoader.getResource(spec.resourceLocation());
        if (!resource.exists()) {
            return;
        }

        if (skipNonEmptyTables && tableHasRows(spec.table())) {
            log.info("Skipping CSV seed for {} because table already has rows.", spec.table());
            return;
        }

        if (!resourceHasDataRows(resource)) {
            return;
        }

        String copySql = "COPY " + spec.table() + " (" + spec.columns() + ") FROM STDIN WITH (FORMAT csv, HEADER true)";

        try (Connection connection = dataSource.getConnection();
             Reader reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8)) {
            PGConnection pgConnection = connection.unwrap(PGConnection.class);
            CopyManager copyManager = pgConnection.getCopyAPI();
            long insertedRows = copyManager.copyIn(copySql, reader);
            log.info("Seeded {} rows into {} from {}.", insertedRows, spec.table(), spec.resourceLocation());
        } catch (SQLException | IOException e) {
            throw new IllegalStateException("Failed to load CSV seed for " + spec.table(), e);
        }
    }

    private boolean tableHasRows(String table) {
        String sql = switch (table) {
            case "device_events" -> "SELECT EXISTS (SELECT 1 FROM device_events)";
            case "alarms" -> "SELECT EXISTS (SELECT 1 FROM alarms)";
            default -> throw new IllegalArgumentException("Unsupported seed table: " + table);
        };
        Boolean hasRows = jdbcTemplate.queryForObject(sql, Boolean.class);
        return Boolean.TRUE.equals(hasRows);
    }

    private boolean resourceHasDataRows(Resource resource) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String header = reader.readLine();
            String firstDataLine = reader.readLine();
            return header != null && firstDataLine != null && !firstDataLine.isBlank();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to inspect CSV resource " + resource.getDescription(), e);
        }
    }

    private record CopySeedSpec(String table, String resourceLocation, String columns) {
    }
}
