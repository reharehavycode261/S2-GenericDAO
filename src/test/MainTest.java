package test;

import database.core.GenericDAO;
import database.core.DBConnection;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mockito;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

class MainTest {

    private DBConnection dbConnectionMock;
    private GenericDAO genericDAOMock;

    @BeforeEach
    void setUp() {
        dbConnectionMock = Mockito.mock(DBConnection.class);
        genericDAOMock = Mockito.mock(GenericDAO.class);
    }

    @AfterEach
    void tearDown() {
        dbConnectionMock = null;
        genericDAOMock = null;
    }

    @Test
    void testMainPagination() throws SQLException {
        // Setup mock behavior
        List<String> firstPageResults = Arrays.asList("Result1", "Result2", "Result3", "Result4", "Result5", 
                                                      "Result6", "Result7", "Result8", "Result9", "Result10");
        List<String> secondPageResults = Arrays.asList("Result11", "Result12", "Result13", "Result14", "Result15", 
                                                       "Result16", "Result17", "Result18", "Result19", "Result20");

        Mockito.when(genericDAOMock.findAllPaginated(dbConnectionMock, 0, 10)).thenReturn(firstPageResults);
        Mockito.when(genericDAOMock.findAllPaginated(dbConnectionMock, 10, 10)).thenReturn(secondPageResults);

        // Capture output
        StringBuilder output = new StringBuilder();
        System.setOut(new java.io.PrintStream(new java.io.OutputStream() {
            @Override
            public void write(int b) {
                output.append((char) b);
            }
        }));

        // Execute main method
        Main.main(new String[]{});

        // Assertions
        String expectedOutput = "Affichage de la page avec offset 0\n" +
                                "Result1\nResult2\nResult3\nResult4\nResult5\n" +
                                "Result6\nResult7\nResult8\nResult9\nResult10\n" +
                                "Affichage de la page avec offset 10\n" +
                                "Result11\nResult12\nResult13\nResult14\nResult15\n" +
                                "Result16\nResult17\nResult18\nResult19\nResult20\n";
        Assertions.assertEquals(expectedOutput, output.toString(), "The output should match the expected pagination results.");
    }

    @Test
    void testMainSQLExceptionHandling() throws SQLException {
        // Setup mock to throw SQLException
        Mockito.when(genericDAOMock.findAllPaginated(dbConnectionMock, 0, 10)).thenThrow(new SQLException("Database error"));

        // Capture output
        StringBuilder errorOutput = new StringBuilder();
        System.setErr(new java.io.PrintStream(new java.io.OutputStream() {
            @Override
            public void write(int b) {
                errorOutput.append((char) b);
            }
        }));

        // Execute main method
        Main.main(new String[]{});

        // Assertions
        Assertions.assertTrue(errorOutput.toString().contains("java.sql.SQLException: Database error"),
                "The error output should contain the SQLException message.");
    }
}