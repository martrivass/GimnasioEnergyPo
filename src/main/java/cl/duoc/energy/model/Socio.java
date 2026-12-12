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
    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("\\d{9}")) {
            throw new ValidacionNegocioException("El teléfono debe contener exactamente 9 dígitos numéricos (ej. 987654321).");
        }
        this.telefono = telefono.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || !correo.trim().matches("^[^@\s]+@[^@\s]+\\.[^@\s]+$")) {
            throw new ValidacionNegocioException("El correo electrónico ingresado no tiene un formato válido (ej. socio@correo.cl).");
        }
        this.correo = correo.trim();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Socio socio)) return false;
        return Objects.equals(rut, socio.rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut);
    }

    @Override
    public String toString() {

        return nombreCompleto + " (" + rut + ")";
    }

}

