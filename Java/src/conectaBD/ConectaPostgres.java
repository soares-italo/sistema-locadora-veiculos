package conectaBD;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConectaPostgres {
    public static Connection conectar() throws SQLException {
        String url = System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/locacao");
        String usuario = System.getenv().getOrDefault("DB_USER", "postgres");
        String senha = System.getenv("DB_PASSWORD");
        if (senha == null) {
            throw new SQLException("Configure a variável de ambiente DB_PASSWORD.");
        }
        return DriverManager.getConnection(url, usuario, senha);
    }
}
