package database.core;

import database.exception.SQL.AttributeMissingException;
import database.exception.SQL.AttributeTypeNotExistingException;
import database.exception.object.NotIdentifiedInDatabaseException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mockito;

import java.sql.*;
import java.util.List;
import java.util.ArrayList;

public class GenericDAOTest {

    private Connection mockConnection;
    private PreparedStatement mockPreparedStatement;
    private ResultSet mockResultSet;
    private GenericDAO<Object> genericDAO;

    @BeforeEach
    public void setUp() throws SQLException {
        mockConnection = Mockito.mock(Connection.class);
        mockPreparedStatement = Mockito.mock(PreparedStatement.class);
        mockResultSet = Mockito.mock(ResultSet.class);
        genericDAO = new GenericDAO<>(mockConnection);

        Mockito.when(mockConnection.prepareStatement(Mockito.anyString())).thenReturn(mockPreparedStatement);
        Mockito.when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    }

    @AfterEach
    public void tearDown() throws SQLException {
        mockConnection.close();
    }

    @Test
    public void testFindAllWithValidParameters() throws SQLException {
        // Setup mock ResultSet
        Mockito.when(mockResultSet.next()).thenReturn(true, false);
        // Assuming resultSetToEntityList is implemented to return a non-null list
        List<Object> expectedList = new ArrayList<>();
        expectedList.add(new Object()); // Add mock objects as expected results

        // Mock the behavior of resultSetToEntityList
        GenericDAO<Object> spyGenericDAO = Mockito.spy(genericDAO);
        Mockito.doReturn(expectedList).when(spyGenericDAO).resultSetToEntityList(mockResultSet);

        List<Object> result = spyGenericDAO.findAll("test_table", 10, 0);

        Assertions.assertNotNull(result, "The result should not be null.");
        Assertions.assertEquals(expectedList.size(), result.size(), "The result size should match the expected size.");
    }

    @Test
    public void testFindAllWithSQLException() throws SQLException {
        Mockito.when(mockConnection.prepareStatement(Mockito.anyString())).thenThrow(new SQLException("Database error"));

        SQLException exception = Assertions.assertThrows(SQLException.class, () -> {
            genericDAO.findAll("test_table", 10, 0);
        });

        Assertions.assertEquals("Database error", exception.getMessage(), "Exception message should match.");
    }

    @Test
    public void testFindAllWithEmptyResultSet() throws SQLException {
        Mockito.when(mockResultSet.next()).thenReturn(false);

        // Mock the behavior of resultSetToEntityList
        GenericDAO<Object> spyGenericDAO = Mockito.spy(genericDAO);
        Mockito.doReturn(new ArrayList<>()).when(spyGenericDAO).resultSetToEntityList(mockResultSet);

        List<Object> result = spyGenericDAO.findAll("test_table", 10, 0);

        Assertions.assertNotNull(result, "The result should not be null.");
        Assertions.assertTrue(result.isEmpty(), "The result should be an empty list.");
    }

    @Test
    public void testFindAllWithInvalidLimitAndOffset() throws SQLException {
        IllegalArgumentException exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            genericDAO.findAll("test_table", -1, -1);
        });

        Assertions.assertEquals("Limit and offset must be non-negative", exception.getMessage(), "Exception message should match.");
    }
}