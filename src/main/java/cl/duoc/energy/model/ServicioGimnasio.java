package cl.duoc.energy.model;

import java.util.List;

public abstract class ServicioGimnasio implements Planificable {
    public static final List<String> JORNADAS_VALIDAS = List.of("Mañana", "Tarde", "Full");
    public static final List<String> ESTADOS_ORDENADOS = List.of("Inscrito", "Activo", "Finalizado");
    public static final int COSTO_EVALUACION_FISICA = 10_000;

    private final String codigoInscripcion;
    private Socio socio;
    private int duracionMeses;
    private String jornadaAcceso;
    private boolean evaluacionFisica;
    private String estado;
    private int costoCalculado;

    protected ServicioGimnasio(
            String codigoInscripcion,
            Socio socio,
            int duracionMeses,
            String jornadaAcceso,
            boolean evaluacionFisica
    ) {
        if (codigoInscripcion == null || !codigoInscripcion.trim().matches("GE-\\d{4}")) {
            throw new ValidacionNegocioException("Código inválido: debe tener formato GE-XXXX con 4 dígitos (ej. GE-0101, GE-4820).");
        }

        this.codigoInscripcion = codigoInscripcion.trim().toUpperCase();
        setSocio(socio);
        setDuracionMeses(duracionMeses);
        setJornadaAcceso(jornadaAcceso);
        this.evaluacionFisica = evaluacionFisica;
        this.estado = ESTADOS_ORDENADOS.get(0); // Siempre inicia en "Inscrito" (C6)
        recalcularCostoBase();
    }

    public final void recalcularCostoBase() {
        int total = calcularSubtotalSinDescuentoCantidad();
        if (evaluacionFisica) {
            total += COSTO_EVALUACION_FISICA;
        }
        this.costoCalculado = total;
    }


    public void aplicarDescuentoCantidad(boolean aplicaDescuentoDiezPorCiento) {
        aplicarDescuentoCantidad(aplicaDescuentoDiezPorCiento ? 0.10 : 0.0);
    }

    public void aplicarDescuentoCantidad(double porcentajeDescuento) {
        recalcularCostoBase();
        if (porcentajeDescuento > 0.0) {
            this.costoCalculado = (int) Math.round(this.costoCalculado * (1.0 - porcentajeDescuento));
        }
    }
    protected abstract int calcularSubtotalSinDescuentoCantidad();

    public abstract String getTipoServicio();

    public abstract String getTipoNombre();

    public abstract String getDetalleEspecifico();

    public void avanzarEstado() {
        int idx = ESTADOS_ORDENADOS.indexOf(this.estado);
        if (idx < ESTADOS_ORDENADOS.size() - 1) {
            this.estado = ESTADOS_ORDENADOS.get(idx + 1);
        } else {
            throw new ValidacionNegocioException("El servicio ya se encuentra en el último estado (Finalizado).");
        }
    }

    public String getCodigoInscripcion() {
        return codigoInscripcion;
    }

    public Socio getSocio() {
        return socio;
    }

    public void setSocio(Socio socio) {
        if (socio == null) {
            throw new ValidacionNegocioException("Debe seleccionar o registrar un socio válido.");
        }
        this.socio = socio;
    }



    public int getDuracionMeses() {
        return duracionMeses;
    }

    public void setDuracionMeses(int duracionMeses) {
        if (duracionMeses < 1 || duracionMeses > 12) {
            throw new ValidacionNegocioException("La duración en meses debe estar entre 1 y 12.");
        }
        this.duracionMeses = duracionMeses;
        recalcularCostoBase();
    }

    public String getJornadaAcceso() {
        return jornadaAcceso;
    }

    public void setJornadaAcceso(String jornadaAcceso) {
        if (jornadaAcceso == null || !JORNADAS_VALIDAS.contains(jornadaAcceso)) {
            throw new ValidacionNegocioException("Jornada inválida: seleccione Mañana, Tarde o Full.");
        }
        this.jornadaAcceso = jornadaAcceso;
    }

    public boolean isEvaluacionFisica() {
        return evaluacionFisica;
    }

    public void setEvaluacionFisica(boolean evaluacionFisica) {
        this.evaluacionFisica = evaluacionFisica;
        recalcularCostoBase();
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || !ESTADOS_ORDENADOS.contains(estado)) {
            throw new ValidacionNegocioException("Estado inválido: seleccione Inscrito, Activo o Finalizado.");
        }
        this.estado = estado;
    }

    public int getCostoCalculado() {
        return costoCalculado;
    }
}
