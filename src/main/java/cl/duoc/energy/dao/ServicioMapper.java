package cl.duoc.energy.dao;

import cl.duoc.energy.model.*;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ServicioMapper {

    private ServicioMapper() {
    }

    public static Socio mapearSocio(ResultSet rs) throws SQLException {
        return new Socio(
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono"),
                rs.getString("correo")
        );
    }


