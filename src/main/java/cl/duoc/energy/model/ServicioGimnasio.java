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
