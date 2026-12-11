package cl.duoc.semillaviva.dao;

import cl.duoc.semillaviva.conexion.ConexionBD;
import cl.duoc.semillaviva.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MuestraDAOImpl implements MuestraDAO {

    @Override
    public List<Custodio> obtenerCustodios() throws PersistenciaException {
        String sql = "SELECT rut, nombre_completo, comuna, contacto FROM custodio ORDER BY nombre_completo";
        List<Custodio> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Custodio(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4)));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible conectarse o leer los custodios.", e);
        }
    }

    @Override
    public List<MuestraBotanica> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT m.*, c.nombre_completo, c.comuna, c.contacto FROM muestra m "
                + "JOIN custodio c ON c.rut = m.rut_custodio ORDER BY m.id";
        List<MuestraBotanica> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(leer(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible leer las muestras.", e);
        }
    }

    private MuestraBotanica leer(ResultSet rs) throws SQLException {
        Custodio c = new Custodio(rs.getString("rut_custodio"), rs.getString("nombre_completo"),
                rs.getString("comuna"), rs.getString("contacto"));
        MuestraBotanica m;
        if (Semilla.TIPO.equals(rs.getString("tipo"))) {
            m = new Semilla(rs.getString("codigo"), rs.getString("nombre_comun"), rs.getString("especie"),
                    rs.getInt("cantidad"), rs.getString("temporada"), rs.getString("rareza"), c,
                    rs.getInt("germinacion"), rs.getBoolean("estratificacion"));
        } else {
            m = new Esqueje(rs.getString("codigo"), rs.getString("nombre_comun"), rs.getString("especie"),
                    rs.getInt("cantidad"), rs.getString("temporada"), rs.getString("rareza"), c,
                    rs.getInt("largo_cm"), rs.getString("sustrato"));
        }
        m.setId(rs.getInt("id"));
        m.setEstado(EstadoMuestra.valueOf(rs.getString("estado")));
        m.setFechaRegistro(rs.getDate("fecha_registro").toLocalDate());
        return m;
    }

    @Override
    public void insertar(MuestraBotanica m) throws PersistenciaException {
        String sql = "INSERT INTO muestra (codigo, tipo, nombre_comun, especie, cantidad, temporada, rareza, "
                + "rut_custodio, estado, fecha_registro, germinacion, estratificacion, largo_cm, sustrato) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        // new String[]{"id"} sirve en MySQL y en Oracle
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, new String[]{"id"})) {
            asignar(ps, m);
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    m.setId(claves.getInt(1));
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("No se registró: revisa que el código " + m.getCodigo() + " no esté repetido.", e);
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar la muestra.", e);
        }
    }

    @Override
    public void actualizar(MuestraBotanica m) throws PersistenciaException {
        String sql = "UPDATE muestra SET codigo = ?, tipo = ?, nombre_comun = ?, especie = ?, cantidad = ?, "
                + "temporada = ?, rareza = ?, rut_custodio = ?, estado = ?, fecha_registro = ?, "
                + "germinacion = ?, estratificacion = ?, largo_cm = ?, sustrato = ? WHERE id = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            asignar(ps, m);
            ps.setInt(15, m.getId());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("La muestra ya no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar (¿código repetido o sin conexión?).", e);
        }
    }

    /** Completa los 14 marcadores comunes de INSERT y UPDATE. */
    private void asignar(PreparedStatement ps, MuestraBotanica m) throws SQLException {
        ps.setString(1, m.getCodigo());
        ps.setString(2, m.getTipo());
        ps.setString(3, m.getNombreComun());
        ps.setString(4, m.getEspecie());
        ps.setInt(5, m.getCantidad());
        ps.setString(6, m.getTemporadaSiembra());
        ps.setString(7, m.getRareza());
        ps.setString(8, m.getCustodio().rut());
        ps.setString(9, m.getEstado().name());
        ps.setDate(10, Date.valueOf(m.getFechaRegistro()));
        if (m instanceof Semilla s) {
            ps.setInt(11, s.getPorcentajeGerminacion());
            ps.setBoolean(12, s.isRequiereEstratificacion());
            ps.setNull(13, Types.INTEGER);
            ps.setNull(14, Types.VARCHAR);
        } else if (m instanceof Esqueje e) {
            ps.setNull(11, Types.INTEGER);
            ps.setNull(12, Types.INTEGER);
            ps.setInt(13, e.getLargoCm());
            ps.setString(14, e.getSustratoRecomendado());
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM muestra WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la muestra.", e);
        }
    }
}
