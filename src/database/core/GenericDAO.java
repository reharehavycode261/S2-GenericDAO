package database.core;

import java.sql.*;
import java.util.*;

public class GenericDAO<T> {
    private String tableName;
    private Connection connection;

    // Constructeur pour initialiser la connexion et le nom de la table
    public GenericDAO(Connection connection, String tableName) {
        this.connection = connection;
        this.tableName = tableName;
    }

    /**
     * Récupère une liste paginée d'enregistrements de la base de données.
     *
     * @param limit  Le nombre maximum d'enregistrements à récupérer.
     * @param offset Le décalage à partir duquel commencer la récupération.
     * @return Une liste d'enregistrements de type T.
     * @throws SQLException en cas d'erreur SQL.
     */
    public List<T> findPaginated(int limit, int offset) throws SQLException {
        String sql = "SELECT * FROM " + tableName + " LIMIT ? OFFSET ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, limit);
            stmt.setInt(2, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                List<T> results = new ArrayList<>();
                while (rs.next()) {
                    T item = extractEntityFromResultSet(rs);
                    results.add(item);
                }
                return results;
            }
        }
    }

    /**
     * Extraire une entité de type T à partir d'un ResultSet. 
     * Méthode à implémenter selon l'entité spécifique.
     *
     * @param rs ResultSet à analyser.
     * @return L'entité extraite.
     * @throws SQLException en cas d'erreur SQL.
     */
    protected T extractEntityFromResultSet(ResultSet rs) throws SQLException {
        // Implémentation spécifique à l'entité
        return null;
    }
}