package org.example;

import com.mysql.cj.jdbc.MysqlDataSource;

import javax.sql.DataSource;
import java.sql.SQLException;

/**
 * Crea el DataSource de MySQL de la clínica veterinaria.
 * Las credenciales se leen de las variables de entorno DB_USER y DB_PASSWORD.
 */
public final class DataSourceFactory {

    private static final String URL =
            "jdbc:mysql://localhost:3309/ad?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private DataSourceFactory() {
    }

    /**
     * Devuelve un DataSource configurado para la base de datos 'ad'.
     */
    public static DataSource getDataSource() throws SQLException {
        MysqlDataSource dataSource = new MysqlDataSource();
        dataSource.setURL(URL);
        dataSource.setUser(System.getenv("DB_USER"));
        dataSource.setPassword(System.getenv("DB_PASSWORD"));
        return dataSource;
    }
}
