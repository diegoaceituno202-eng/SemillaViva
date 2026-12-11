package cl.duoc.semillaviva.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Reúne los datos de conexión. Ninguna otra clase debe contenerlos. */
public class ConexionBD {

    // TAREA: completa los datos de conexión.
    //   MySQL  -> jdbc:mysql://localhost:3306/semillaviva
    //   Oracle -> jdbc:oracle:thin:@<servidor>:<puerto>/<servicio>
    private static final String URL = "jdbc:mysql://localhost:3306/semillaviva";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private ConexionBD() { }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
