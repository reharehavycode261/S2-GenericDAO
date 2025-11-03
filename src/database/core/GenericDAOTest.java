package database.core;

import database.exception.SQL.AttributeMissingException;
import database.exception.SQL.AttributeTypeNotExistingException;
import database.exception.object.NotIdentifiedInDatabaseException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mockito;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class GenericDAOTest {

    private GenericDAO genericDAO;
    private DBConnection mockDbConnection;
    private Connection mockConnection;
    private PreparedStatement mockPreparedStatement;
    private ResultSet mockResultSet;

    @BeforeEach
    void setUp() throws SQLException {
        genericDAO = new GenericDAO();
        mockDbConnection = mock(DBConnection.class);
        mockConnection = mock(Connection.class);
        mockPreparedStatement = mock(PreparedStatement.class);
        mockResultSet = mock(ResultSet.class);

        when(mockDbConnection.getConnection()).thenReturn(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    }

    @AfterEach
    void tearDown() {
        genericDAO = null;
        mockDbConnection = null;
        mockConnection = null;
        mockPreparedStatement = null;
        mockResultSet = null;
    }

    @Test
    void testFindAllPaginatedSuccess() throws SQLException {
        // Setup mock ResultSet
        when(mockResultSet.next()).thenReturn(true, false);
        // Assuming mapResultSetToObjects is properly implemented
        when(genericDAO.mapResultSetToObjects(mockResultSet)).thenReturn(List.of(new Object()));

        List<Object> result = genericDAO.findAllPaginated(mockDbConnection, 0, 10);

        Assertions.assertNotNull(result, "Result should not be null");
        Assertions.assertEquals(1, result.size(), "Result size should be 1");
        verify(mockPreparedStatement, times(1)).setInt(1, 10);
        verify(mockPreparedStatement, times(1)).setInt(2, 0);
    }

    @Test
    void testFindAllPaginatedSQLException() throws SQLException {
        when(mockConnection.prepareStatement(anyString())).thenThrow(new SQLException("Database error"));

        SQLException exception = Assertions.assertThrows(SQLException.class, () -> {
            genericDAO.findAllPaginated(mockDbConnection, 0, 10);
        });

        Assertions.assertEquals("Database error", exception.getMessage(), "Exception message should match");
    }

    @Test
    void testFindAllPaginatedEmptyResultSet() throws SQLException {
        // Setup mock ResultSet
        when(mockResultSet.next()).thenReturn(false);
        // Assuming mapResultSetToObjects is properly implemented
        when(genericDAO.mapResultSetToObjects(mockResultSet)).thenReturn(List.of());

        List<Object> result = genericDAO.findAllPaginated(mockDbConnection, 0, 10);

        Assertions.assertNotNull(result, "Result should not be null");
        Assertions.assertTrue(result.isEmpty(), "Result should be empty");
    }
}