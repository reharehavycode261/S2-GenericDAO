package test;

import database.core.GenericDAO;
import database.core.DBConnection;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        try {
            DBConnection dbConnection = new DBConnection("jdbc:your_database_url", "user", "password");
            GenericDAO dao = new GenericDAO();
            
            int offset = 0;
            int limit = 10; // Exemple: affiche 10 résultats par page

            // Boucle pour simuler la navigation sur différentes pages
            while (true) {
                System.out.println("Affichage de la page avec offset " + offset);
                dao.findAllPaginated(dbConnection, offset, limit).forEach(System.out::println);

                // Logique pour avancer vers la page suivante
                offset += limit;
                
                // Par exemple, sortir de la boucle après deux pages pour démonstration
                if (offset >= 20) break;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}