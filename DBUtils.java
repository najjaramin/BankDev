import java.sql.Connection;
import java.sql.DriverManager;

public class DBUtils {
    public static Connection getPostgresConnection(String host, int port, String dbName, String user, String password) throws Exception {
        String url = String.format("jdbc:postgresql://%s:%d/%s", host, port, dbName);
        return DriverManager.getConnection(url, user, password);
    }
}
