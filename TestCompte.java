import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class TestCompte {
    public static void main(String[] args) {
        try {
            Compte c = new Compte(1, "Alice", 1000.0);
            System.out.println(c);
            c.deposer(500);
            System.out.println("Après dépôt: " + c.getSolde());
            c.retirer(200);
            System.out.println("Après retrait: " + c.getSolde());

            CompteEpargne ce = new CompteEpargne(2, "amin", 2000.0, 0.03);
            System.out.println(ce);
            System.out.println("Intérêts: " + ce.calculerInterets());

            // Exemple de connexion PostgreSQL (nécessite le driver JDBC dans le classpath)
            String host = System.getenv().getOrDefault("DB_HOST", "localhost");
            String port = System.getenv().getOrDefault("DB_PORT", "5432");
            String dbName = System.getenv().getOrDefault("DB_NAME", "testdb");
            String user = System.getenv().getOrDefault("DB_USER", "postgres");
            String pass = System.getenv().getOrDefault("DB_PASS", "0000");

            String url = String.format("jdbc:postgresql://%s:%s/%s", host, port, dbName);

            boolean hasDriver = true;
            try {
                Class.forName("org.postgresql.Driver");
            } catch (ClassNotFoundException cnfe) {
                hasDriver = false;
                System.out.println("Driver JDBC PostgreSQL introuvable. Placez postgresql-<version>.jar dans le dossier 'lib' et lancez via run_with_driver.bat.");
            }

            if (hasDriver) {
                try (Connection conn = DriverManager.getConnection(url, user, pass)) {
                    System.out.println("Connecté à PostgreSQL");
                    try (Statement st = conn.createStatement()) {
                        // Create schema: banque, clients, comptes
                        st.executeUpdate("CREATE TABLE IF NOT EXISTS banque (id SERIAL PRIMARY KEY, nom VARCHAR(255) NOT NULL)");
                        st.executeUpdate("CREATE TABLE IF NOT EXISTS clients (id SERIAL PRIMARY KEY, nom VARCHAR(255) NOT NULL, banque_id INTEGER REFERENCES banque(id))");
                        st.executeUpdate("CREATE TABLE IF NOT EXISTS comptes (id SERIAL PRIMARY KEY, client_id INTEGER REFERENCES clients(id), proprietaire VARCHAR(255), solde NUMERIC)");

                        // Seed example data if empty
                        var rsCheck = st.executeQuery("SELECT COUNT(*) FROM banque");
                        rsCheck.next();
                        int banqueCount = rsCheck.getInt(1);
                        if (banqueCount == 0) {
                            st.executeUpdate("INSERT INTO banque (nom) VALUES ('Banque Centrale'), ('Banque Locale')");
                            st.executeUpdate("INSERT INTO clients (nom, banque_id) VALUES ('Alice', 1), ('amin', 2)");
                            st.executeUpdate("INSERT INTO comptes (client_id, proprietaire, solde) VALUES (1, 'Alice', 1000.0), (2, 'amin', 2000.0)");
                        }

                        // Query accounts with their client and bank
                        ResultSet rs = st.executeQuery(
                            "SELECT cpt.id, clt.id AS client_id, clt.nom AS proprietaire, cpt.solde, b.id AS banque_id, b.nom AS banque " +
                            "FROM comptes cpt " +
                            "JOIN clients clt ON cpt.client_id = clt.id " +
                            "JOIN banque b ON clt.banque_id = b.id"
                        );
                        while (rs.next()) {
                            int id = rs.getInt("id");
                            int clientId = rs.getInt("client_id");
                            String prop = rs.getString("proprietaire");
                            double solde = rs.getDouble("solde");
                            int banqueId = rs.getInt("banque_id");
                            String banqueName = rs.getString("banque");

                            Client client = new Client(clientId, prop, banqueId);
                            Banque banque = new Banque(banqueId, banqueName);

                            System.out.println(new Compte(id, client.getNom(), solde) + " client=" + client + " banque=" + banque);
                        }
                    }
                } catch (Exception e) {
                    System.out.println("Erreur connexion DB: " + e.getMessage());
                    System.out.println("Vérifiez les variables d'environnement: DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASS");
                    System.out.println("Ou adaptez les valeurs par défaut dans TestCompte.java si nécessaire.");
                    // Fallback: si la connexion échoue, afficher des données en mémoire
                    System.out.println("--- Utilisation d'un jeu de données en mémoire (fallback) ---");
                    Banque b1 = new Banque(1, "Banque Centrale");
                    Banque b2 = new Banque(2, "Banque Locale");
                    Client cl1 = new Client(1, "Alice", 1);
                    Client cl2 = new Client(2, "amin", 2);
                    Compte comp1 = new Compte(1, cl1.getNom(), 1000.0);
                    Compte comp2 = new Compte(2, cl2.getNom(), 2000.0);
                    System.out.println(comp1 + " client=" + cl1 + " banque=" + b1);
                    System.out.println(comp2 + " client=" + cl2 + " banque=" + b2);
                }
            } else {
                System.out.println("Connexion DB ignorée car le driver JDBC est introuvable.");
            }
        } catch (MontantNonValideException ex) {
            System.out.println("Erreur montant: " + ex.getMessage());
        }
    }
}
