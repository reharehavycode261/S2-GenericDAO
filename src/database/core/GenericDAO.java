package database.core;

import database.exception.SQL.AttributeMissingException;
import database.exception.SQL.AttributeTypeNotExistingException;
import database.exception.object.NotIdentifiedInDatabaseException;

import java.lang.reflect.InvocationTargetException;
import java.sql.*;
import java.util.List;

public class GenericDAO<T> {
    private Connection connection;

    // Constructeur
    public GenericDAO(Connection connection) {
        this.connection = connection;
    }

    // Méthode générique pour récupérer des entités avec pagination
    public List<T> findAll(String tableName, int limit, int offset) throws SQLException {
        String sql = "SELECT * FROM " + tableName + " LIMIT ? OFFSET ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, limit);
            stmt.setInt(2, offset);
            try (ResultSet rs = stmt.executeQuery()) {
                // Transformation du ResultSet en liste d'entités - méthode à implémenter
                return resultSetToEntityList(rs);
            }
        }
    }
    
    // Cette méthode doit transformer un ResultSet en liste d'entités
    private List<T> resultSetToEntityList(ResultSet rs) throws SQLException {
        // Implémentation nécessaire selon votre logic - Placeholder
        return null;
    }

    // ... autres méthodes potentielles ...
}