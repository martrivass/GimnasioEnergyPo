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
    public static ServicioGimnasio mapearServicio(ResultSet rs, Socio socio) throws SQLException {
        String codigo = rs.getString("codigo_inscripcion");
        String tipo = rs.getString("tipo_servicio");
        int duracion = rs.getInt("duracion_meses");
        String jornada = rs.getString("jornada_acceso");
        boolean eval = rs.getBoolean("evaluacion_fisica");
        String estado = rs.getString("estado");

        ServicioGimnasio servicio = switch (tipo) {
            case "SALA_MAQUINAS" -> new SalaMaquinas(
                    codigo, socio, duracion, jornada, eval,
                    rs.getInt("dias_semana"),
                    rs.getString("nivel_acceso")
            );
            case "CLASE_GRUPAL" -> new ClaseGrupal(
                    codigo, socio, duracion, jornada, eval,
                    rs.getInt("sesiones_mensuales"),
                    rs.getString("disciplina")
            );
            case "ENTRENAMIENTO_PERSONAL" -> new EntrenamientoPersonal(
                    codigo, socio, duracion, jornada, eval,
                    rs.getInt("horas_semanales"),
                    rs.getString("objetivo")
            );
            default -> throw new SQLException("Tipo de servicio desconocido en base de datos: " + tipo);
        };

        servicio.setEstado(estado);
        return servicio;
    }
}

    public static ServicioGimnasio mapearServicio(ResultSet rs, Socio socio) throws SQLException {
        String codigo = rs.getString("codigo_inscripcion");
        String tipo = rs.getString("tipo_servicio");
        int duracion = rs.getInt("duracion_meses");
        String jornada = rs.getString("jornada_acceso");
        boolean eval = rs.getBoolean("evaluacion_fisica");
        String estado = rs.getString("estado");

        ServicioGimnasio servicio = switch (tipo) {
            case "SALA_MAQUINAS" -> new SalaMaquinas(
                    codigo, socio, duracion, jornada, eval,
                    rs.getInt("dias_semana"),
                    rs.getString("nivel_acceso")
            );
            case "CLASE_GRUPAL" -> new ClaseGrupal(
                    codigo, socio, duracion, jornada, eval,
                    rs.getInt("sesiones_mensuales"),
                    rs.getString("disciplina")
            );
            case "ENTRENAMIENTO_PERSONAL" -> new EntrenamientoPersonal(
                    codigo, socio, duracion, jornada, eval,
                    rs.getInt("horas_semanales"),
                    rs.getString("objetivo")
            );
            default -> throw new SQLException("Tipo de servicio desconocido en base de datos: " + tipo);
        };

        servicio.setEstado(estado);
        return servicio;
    }
}




