package cl.duoc.aquasur.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionMySQL {
    private static final String URL_LOCAL = "jdbc:mysql://localhost:3306/aquasur";

    private ConexionMySQL() {
    }

    public static Connection abrir() throws SQLException {
        String url = System.getenv().getOrDefault("AQUASUR_DB_URL", URL_LOCAL);
        String usuario = System.getenv("AQUASUR_DB_USUARIO");
        String clave = System.getenv("AQUASUR_DB_CLAVE");

        if (usuario == null || usuario.isBlank() || clave == null) {
            throw new SQLException(
                    "Configura AQUASUR_DB_USUARIO y AQUASUR_DB_CLAVE para conectar con MySQL.");
        }

        return DriverManager.getConnection(url, usuario, clave);
    }
}