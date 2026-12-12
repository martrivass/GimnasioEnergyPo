package cl.duoc.energy.dao;

import cl.duoc.energy.conexion.ConexionBD;
import cl.duoc.energy.model.*;
import java.sql.*;
import java.util.*;

public class ServicioDAOMySql implements ServicioDAO {

    @Override
    public void guardarSocio(Socio socio) throws PersistenciaException {
        String sql = "INSERT INTO Socio (rut, nombre_completo, telefono, correo) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, socio.getRut());
                ps.setString(2, socio.getNombreCompleto());
                ps.setString(3, socio.getTelefono());
                ps.setString(4, socio.getCorreo());
                int filas = ps.executeUpdate();
                if (filas == 0) {
                    throw new PersistenciaException("No se insertó ningún registro en la tabla socio.");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar socio en MySQL: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public List<Socio> listarSocios() throws PersistenciaException {
        String sql = "SELECT rut, nombre_completo, telefono, correo FROM Socio ORDER BY nombre_completo";
        List<Socio> lista = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(ServicioMapper.mapearSocio(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar socios en MySQL: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public void guardarServicio(ServicioGimnasio s) throws PersistenciaException{
        String sql = "INSERT INTO servicio_gimnasio(" + "codigo_inscripcion, rut_socio, tipo_servicio, duracion_meses," + "jornada_acceso, evaluacion_fisica, estado, costo_total," +
                "dias_semana, nivel_acceso, sesiones_mensuales, disciplina," +
                "horas_semanales, objetivo) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, s.getCodigoInscripcion());
                ps.setString(2, s.getSocio().getRut());
                ps.setString(3, s.getTipoServicio());
                ps.setInt(4, s.getDuracionMeses());
                ps.setString(5, s.getJornadaAcceso());
                ps.setBoolean(6, s.isEvaluacionFisica());
                ps.setString(7, s.getEstado());
                ps.setInt(8, s.getCostoCalculado());
                asignarParametrosSubtipo(ps, s, 9);

                int filas = ps.executeUpdate();
                if (filas == 0) {
                    throw new PersistenciaException("No se pudo insertar el servicio en la base de datos.");
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar servicio en MySQL: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }

    }

    @Override
    public void actualizarServicio(ServicioGimnasio s) throws PersistenciaException {
        String sql = "UPDATE servicio_gimnasio SET " +
                "rut_socio = ?, tipo_servicio = ?, duracion_meses = ?, jornada_acceso = ?, " +
                "evaluacion_fisica = ?, estado = ?, costo_total = ?, " +
                "dias_semana = ?, nivel_acceso = ?, sesiones_mensuales = ?, disciplina = ?, " +
                "horas_semanales = ?, objetivo = ? " +
                "WHERE codigo_inscripcion = ?";
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, s.getSocio().getRut());
                ps.setString(2, s.getTipoServicio());
                ps.setInt(3, s.getDuracionMeses());
                ps.setString(4, s.getJornadaAcceso());
                ps.setBoolean(5, s.isEvaluacionFisica());
                ps.setString(6, s.getEstado());
                ps.setInt(7, s.getCostoCalculado());
                asignarParametrosSubtipo(ps, s, 8);
                ps.setString(14, s.getCodigoInscripcion());

                int filas = ps.executeUpdate();
                if (filas == 0) {
                    throw new PersistenciaException("No se encontró el servicio " + s.getCodigoInscripcion() + " para actualizar.");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar servicio en MySQL: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public void eliminarServicio(String codigoInscripcion) throws PersistenciaException {
        String sql = "DELETE FROM servicio_gimnasio WHERE codigo_inscripcion = ?";
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, codigoInscripcion);
                int filas = ps.executeUpdate();
                if (filas == 0) {
                    throw new PersistenciaException("No se encontró el servicio " + codigoInscripcion + " para eliminar.");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar servicio en MySQL: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public List<ServicioGimnasio> listarServicios() throws PersistenciaException {
        Map<String, Socio> sociosMap = new HashMap<>();
        for (Socio s : listarSocios()) {
            sociosMap.put(s.getRut(), s);
        }

        String sql = "SELECT * FROM servicio_gimnasio ORDER BY codigo_inscripcion";
        List<ServicioGimnasio> lista = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String rut = rs.getString("rut_socio");
                    Socio socio = sociosMap.get(rut);
                    if (socio != null) {
                        lista.add(ServicioMapper.mapearServicio(rs, socio));
                    }
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar servicios en MySQL: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    private void asignarParametrosSubtipo(PreparedStatement ps, ServicioGimnasio s, int startIndex) throws SQLException {
        if (s instanceof SalaMaquinas sm) {
            ps.setInt(startIndex, sm.getDiasPorSemana());
            ps.setString(startIndex + 1, sm.getNivelAcceso());
            ps.setNull(startIndex + 2, Types.INTEGER);
            ps.setNull(startIndex + 3, Types.VARCHAR);
            ps.setNull(startIndex + 4, Types.INTEGER);
            ps.setNull(startIndex + 5, Types.VARCHAR);
        } else if (s instanceof ClaseGrupal cg) {
            ps.setNull(startIndex, Types.INTEGER);
            ps.setNull(startIndex + 1, Types.VARCHAR);
            ps.setInt(startIndex + 2, cg.getSesionesMensuales());
            ps.setString(startIndex + 3, cg.getDisciplina());
            ps.setNull(startIndex + 4, Types.INTEGER);
            ps.setNull(startIndex + 5, Types.VARCHAR);
        } else if (s instanceof EntrenamientoPersonal ep) {
            ps.setNull(startIndex, Types.INTEGER);
            ps.setNull(startIndex + 1, Types.VARCHAR);
            ps.setNull(startIndex + 2, Types.INTEGER);
            ps.setNull(startIndex + 3, Types.VARCHAR);
            ps.setInt(startIndex + 4, ep.getHorasSemanales());
            ps.setString(startIndex + 5, ep.getObjetivo());
        }
    }
}

