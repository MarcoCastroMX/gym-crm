package org.marco.monitoring.health;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.health.contributor.Status;
import org.springframework.test.util.ReflectionTestUtils;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DatabaseProfileHealthIndicatorTest {

    private static final String EXPECTED_DATABASE = "gym_crm_local";

    @Mock
    private DataSource dataSource;
    @Mock
    private Connection connection;

    private DatabaseProfileHealthIndicator indicator;

    @BeforeEach
    void setUp() {
        indicator = new DatabaseProfileHealthIndicator();
        indicator.setDataSource(dataSource);
        ReflectionTestUtils.setField(indicator, "dbExpected", EXPECTED_DATABASE);
    }

    @ParameterizedTest(name = "catalog {0} reports {1}")
    @MethodSource("catalogCases")
    void health_checksCatalogAndClosesConnection(String catalog, Status expectedStatus) throws SQLException {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.getCatalog()).thenReturn(catalog);

        assertEquals(expectedStatus, indicator.health().getStatus());
        verify(connection).close();
    }

    @Test
    void health_whenConnectionCannotBeOpened_reportsDown() throws SQLException {
        when(dataSource.getConnection()).thenThrow(new SQLException("Connection unavailable"));

        assertEquals(Status.DOWN, indicator.health().getStatus());
        verifyNoInteractions(connection);
    }

    @Test
    void health_whenCatalogCannotBeRead_reportsDownAndClosesConnection() throws SQLException {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.getCatalog()).thenThrow(new SQLException("Catalog unavailable"));

        assertEquals(Status.DOWN, indicator.health().getStatus());
        verify(connection).close();
    }

    private static Stream<Arguments> catalogCases() {
        return Stream.of(
                Arguments.of(EXPECTED_DATABASE, Status.UP),
                Arguments.of("gym_crm_dev", Status.DOWN),
                Arguments.of(null, Status.DOWN));
    }
}
