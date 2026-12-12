package cl.duoc.energy.model;

import java.util.List;

public class EntrenamientoPersonal extends ServicioGimnasio {
    public static final List<String> OBJETIVOS_VALIDOS = List.of("Rehabilitación", "Hipertrofia", "Pérdida de peso", "Rendimiento");

    private int horasSemanales;
    private String objetivo;

    public EntrenamientoPersonal(
            String codigoInscripcion,
            Socio socio,
            int duracionMeses,
            String jornadaAcceso,
            boolean evaluacionFisica,
            int horasSemanales,
            String objetivo
    ) {
        super(codigoInscripcion, socio, duracionMeses, jornadaAcceso, evaluacionFisica);
        setHorasSemanales(horasSemanales);
        setObjetivo(objetivo);
        recalcularCostoBase();
    }

    @Override
    protected int calcularSubtotalSinDescuentoCantidad() {
        int mensualidad = 45_000 + (12_000 * horasSemanales);
        if ("Rehabilitación".equalsIgnoreCase(objetivo) || "Rehabilitacion".equalsIgnoreCase(objetivo)) {
            mensualidad += 10_000;
        }
        return mensualidad * getDuracionMeses();
    }

    @Override
    public int calcularHorasMensualesEstimadas() {
        return horasSemanales * 4;
    }


    @Override
    public String generarResumenPlan() {
        return String.format(
                "[%s] Entrenamiento Personal (%s) | Socio: %s | %d hrs/sem | %d meses | Jornada: %s | Eval. Física: %s | Estado: %s | Total: $%,d CLP",
                getCodigoInscripcion(), objetivo, getSocio().getNombreCompleto(),
                horasSemanales, getDuracionMeses(), getJornadaAcceso(),
                isEvaluacionFisica() ? "Sí" : "No", getEstado(), getCostoCalculado()
        );
    }

    @Override
    public String getTipoServicio() {
        return "ENTRENAMIENTO_PERSONAL";
    }

    @Override
    public String getTipoNombre() {

        return "Entrenamiento Personal";
    }

}

