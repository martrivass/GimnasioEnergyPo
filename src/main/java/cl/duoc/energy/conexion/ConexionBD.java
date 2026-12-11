package cl.duoc.energy.conexion;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexionBD {
    private static final String URL;
    private static final String USER;
    private static final String PASSWORD;

    static {
        Properties props = new Properties();
        try (InputStream in = ConexionBD.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new ExceptionInInitializerError("No se encontró el archivo db.properties en resources.");
            }
            props.load(in);
            URL = props.getProperty("jdbc:mysql://localhost:3306/gimnasio_energy?useSSL=false&server");
            USER = props.getProperty("root");
            PASSWORD = props.getProperty("fonoaudiologiaadomicilio2;");
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Error al leer db.properties: " + e.getMessage());
        }
    }

    private ConexionBD() {
    }

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void cerrarConexion(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar conexión: " + e.getMessage());
            }
        }
    }
}
