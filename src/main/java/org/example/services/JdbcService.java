package org.example.services;

import org.example.models.MascotaJson;
import org.example.models.VisitaJson;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Servicio JDBC de la clínica: importación de mascotas y registro de visitas.
 */
public class JdbcService {

    private final DataSource dataSource;

    public JdbcService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Importa del JSON solo las mascotas que no existan (mismo nombre y dueño).
     *
     * @param mascotas mascotas leídas del JSON
     * @return número de mascotas insertadas
     */
    public int importarMascotas(List<MascotaJson> mascotas) throws SQLException {
        int insertadas = 0;

        try (Connection conexion = dataSource.getConnection()) {
            conexion.setAutoCommit(false);
            try {
                // Consulta reutilizada para comprobar si la mascota ya está en la BD.
                try (PreparedStatement existe = conexion.prepareStatement(
                        "SELECT id FROM mascota WHERE nombre = ? AND nombre_dueno = ?")) {
                    for (MascotaJson mascota : mascotas) {
                        existe.setString(1, mascota.nombre());
                        existe.setString(2, mascota.nombreDueno());
                        try (ResultSet resultado = existe.executeQuery()) {
                            if (resultado.next()) {
                                continue; // ya existe: no se inserta
                            }
                        }

                        int idMascota = insertarMascota(conexion, mascota);
                        insertarVisitas(conexion, idMascota, mascota.visitas());
                        insertadas++;
                    }
                }
                conexion.commit();
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }

        return insertadas;
    }

    /**
     * Devuelve el importe total facturado por cada mascota (id -> total).
     * Incluye las mascotas sin visitas, con total 0.
     */
    public Map<Integer, BigDecimal> facturacionPorMascota() throws SQLException {
        String sql = "SELECT m.id, COALESCE(SUM(v.importe), 0) AS total "
                + "FROM mascota m LEFT JOIN visita v ON v.mascota_id = m.id "
                + "GROUP BY m.id ORDER BY m.id";

        Map<Integer, BigDecimal> facturacion = new LinkedHashMap<>();
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                facturacion.put(resultado.getInt("id"), resultado.getBigDecimal("total"));
            }
        }
        return facturacion;
    }

    /**
     * Inserta una visita para una mascota existente y actualiza su ultima_visita.
     * Las dos operaciones van en la misma transacción.
     *
     * @return id de la visita insertada
     */
    public int registrarVisita(int idMascota, LocalDate fecha, String motivo, BigDecimal importe)
            throws SQLException {
        try (Connection conexion = dataSource.getConnection()) {
            conexion.setAutoCommit(false);
            try {
                int idVisita;
                String insertar = "INSERT INTO visita (fecha, motivo, importe, mascota_id) VALUES (?, ?, ?, ?)";
                try (PreparedStatement sentencia = conexion.prepareStatement(insertar,
                        Statement.RETURN_GENERATED_KEYS)) {
                    sentencia.setDate(1, Date.valueOf(fecha));
                    sentencia.setString(2, motivo);
                    sentencia.setBigDecimal(3, importe);
                    sentencia.setInt(4, idMascota);
                    sentencia.executeUpdate();

                    try (ResultSet claves = sentencia.getGeneratedKeys()) {
                        claves.next();
                        idVisita = claves.getInt(1);
                    }
                }

                String actualizar = "UPDATE mascota SET ultima_visita = ? WHERE id = ?";
                try (PreparedStatement sentencia = conexion.prepareStatement(actualizar)) {
                    sentencia.setDate(1, Date.valueOf(fecha));
                    sentencia.setInt(2, idMascota);
                    sentencia.executeUpdate();
                }

                conexion.commit();
                return idVisita;
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    /**
     * Inserta una mascota y devuelve el id generado por MySQL.
     */    private int insertarMascota(Connection conexion, MascotaJson mascota) throws SQLException {
        String sql = "INSERT INTO mascota "
                + "(nombre, especie, fecha_nacimiento, nombre_dueno, telefono_dueno, ultima_visita) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, mascota.nombre());
            sentencia.setString(2, mascota.especie());
            sentencia.setDate(3, Date.valueOf(mascota.fechaNacimiento()));
            sentencia.setString(4, mascota.nombreDueno());
            sentencia.setString(5, mascota.telefonoDueno());

            // ultima_visita = fecha de la visita más reciente del JSON (o null).
            LocalDate ultima = ultimaVisita(mascota.visitas());
            if (ultima == null) {
                sentencia.setNull(6, Types.DATE);
            } else {
                sentencia.setDate(6, Date.valueOf(ultima));
            }

            sentencia.executeUpdate();

            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                claves.next();
                return claves.getInt(1);
            }
        }
    }

    /**
     * Inserta todas las visitas de una mascota.
     */
    private void insertarVisitas(Connection conexion, int idMascota, List<VisitaJson> visitas) throws SQLException {
        String sql = "INSERT INTO visita (fecha, motivo, importe, mascota_id) VALUES (?, ?, ?, ?)";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            for (VisitaJson visita : visitas) {
                sentencia.setDate(1, Date.valueOf(visita.fecha()));
                sentencia.setString(2, visita.motivo());
                sentencia.setBigDecimal(3, visita.importe());
                sentencia.setInt(4, idMascota);
                sentencia.executeUpdate();
            }
        }
    }

    /**
     * Devuelve la fecha de la visita más reciente, o null si no hay visitas.
     */
    private LocalDate ultimaVisita(List<VisitaJson> visitas) {
        LocalDate ultima = null;
        for (VisitaJson visita : visitas) {
            if (ultima == null || visita.fecha().isAfter(ultima)) {
                ultima = visita.fecha();
            }
        }
        return ultima;
    }
}
