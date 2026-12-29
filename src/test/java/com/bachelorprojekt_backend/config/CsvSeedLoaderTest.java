package com.bachelorprojekt_backend.config;

import org.junit.jupiter.api.Test;
import org.postgresql.PGConnection;
import org.postgresql.copy.CopyManager;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class CsvSeedLoaderTest {
    private final DataSource dataSource = mock(DataSource.class);
    private final JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
    private final ResourceLoader resourceLoader = mock(ResourceLoader.class);
    private final Connection connection = mock(Connection.class);
    private final PGConnection pgConnection = mock(PGConnection.class);
    private final CopyManager copyManager = mock(CopyManager.class);

    @Test
    void loadsBothSeedFilesWhenTablesAreEmptyAndCsvHasData() throws Exception {
        CsvSeedLoader loader = new CsvSeedLoader(dataSource, jdbcTemplate, resourceLoader, true);
        Resource csv = new ByteArrayResource("""
                id,value
                1,test
                """.getBytes(StandardCharsets.UTF_8));

        when(resourceLoader.getResource(anyString())).thenReturn(csv);
        when(jdbcTemplate.queryForObject(anyString(), eq(Boolean.class))).thenReturn(false);
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.unwrap(PGConnection.class)).thenReturn(pgConnection);
        when(pgConnection.getCopyAPI()).thenReturn(copyManager);
        when(copyManager.copyIn(anyString(), any(Reader.class))).thenReturn(1L);

        loader.run(new DefaultApplicationArguments(new String[0]));

        verify(copyManager, times(2)).copyIn(anyString(), any(Reader.class));
        verify(copyManager).copyIn(contains("COPY device_events"), any(Reader.class));
        verify(copyManager).copyIn(contains("COPY alarms"), any(Reader.class));
    }

    @Test
    void skipsCopyWhenTablesAlreadyContainRows() {
        CsvSeedLoader loader = new CsvSeedLoader(dataSource, jdbcTemplate, resourceLoader, true);
        Resource csv = new ByteArrayResource("""
                id,value
                1,test
                """.getBytes(StandardCharsets.UTF_8));

        when(resourceLoader.getResource(anyString())).thenReturn(csv);
        when(jdbcTemplate.queryForObject(anyString(), eq(Boolean.class))).thenReturn(true);

        loader.run(new DefaultApplicationArguments(new String[0]));

        verifyNoInteractions(dataSource);
    }

    @Test
    void throwsIllegalStateWhenCopyFails() throws Exception {
        CsvSeedLoader loader = new CsvSeedLoader(dataSource, jdbcTemplate, resourceLoader, true);
        Resource csv = new ByteArrayResource("""
                id,value
                1,test
                """.getBytes(StandardCharsets.UTF_8));

        when(resourceLoader.getResource(anyString())).thenReturn(csv);
        when(jdbcTemplate.queryForObject(anyString(), eq(Boolean.class))).thenReturn(false);
        when(dataSource.getConnection()).thenThrow(new SQLException("db down"));

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> loader.run(new DefaultApplicationArguments(new String[0])));

        assertEquals("Failed to load CSV seed for device_events", error.getMessage());
    }
}
