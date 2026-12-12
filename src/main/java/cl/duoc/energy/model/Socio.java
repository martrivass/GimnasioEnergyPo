package cl.duoc.energy.model;

import java.util.Objects;

public class Socio {
    private final String rut;
    private String nombreCompleto;
    private String telefono;
    private String correo;

    public Socio(String rut, String nombreCompleto, String telefono, String correo) {
        if (rut == null || !rut.trim().matches("\\d{7,8}-[0-9Kk]")) {
            throw new ValidacionNegocioException("RUT inválido: debe ingresarse sin puntos y con guion (ej. 18456123-4).");
        }
        this.rut = rut.trim().toUpperCase();
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setCorreo(correo);
    }
    public String getRut() {

         return rut;
    }

    public String getNombreCompleto() {

        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new ValidacionNegocioException("El nombre completo del socio no puede quedar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {

        return telefono;
    }


}

