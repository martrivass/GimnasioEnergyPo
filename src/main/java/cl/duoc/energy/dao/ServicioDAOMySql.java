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

