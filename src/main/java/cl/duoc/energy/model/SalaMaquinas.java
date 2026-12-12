package cl.duoc.energy.model;

import java.util.List;

public class SalaMaquinas extends ServicioGimnasio {
    public static final List<String> NIVELES_VALIDOS = List.of("Estándar", "VIP");

    private int diasPorSemana;
    private String nivelAcceso;

    public SalaMaquinas(
            String codigoInscripcion,
            Socio socio,
            int duracionMeses,
            String jornadaAcceso,
            boolean evaluacionFisica,
            int diasPorSemana,
            String nivelAcceso
    ) {
        super(codigoInscripcion, socio, duracionMeses, jornadaAcceso, evaluacionFisica);
        setDiasPorSemana(diasPorSemana);
        setNivelAcceso(nivelAcceso);
        recalcularCostoBase();
    }

    @Override
    protected int calcularSubtotalSinDescuentoCantidad() {
        int mensualidad = 25_000 + (3_000 * diasPorSemana);
        if ("VIP".equalsIgnoreCase(nivelAcceso)) {
            mensualidad += 15_000;
        }
        return mensualidad * getDuracionMeses();
    }

    @Override
    public int calcularHorasMensualesEstimadas() {
        return diasPorSemana * 4;
    }

    @Override
    public String generarResumenPlan() {
        return String.format(
                "[%s] Sala de Máquinas (%s) | Socio: %s | %d días/sem | %d meses | Jornada: %s | Eval. Física: %s | Estado: %s | Total: $%,d CLP",
                getCodigoInscripcion(), nivelAcceso, getSocio().getNombreCompleto(),
                diasPorSemana, getDuracionMeses(), getJornadaAcceso(),
                isEvaluacionFisica() ? "Sí" : "No", getEstado(), getCostoCalculado()
        );
    }

    @Override
    public String getTipoServicio() {
        return "SALA_MAQUINAS";
    }

    @Override
    public String getTipoNombre() {
        return "Sala de Máquinas";
    }

    @Override
    public String getDetalleEspecifico() {
        return diasPorSemana + " días/sem - " + nivelAcceso;
    }

    public int getDiasPorSemana() {
        return diasPorSemana;
    }

    public void setDiasPorSemana(int diasPorSemana) {
        if (diasPorSemana < 1 || diasPorSemana > 7) {
            throw new ValidacionNegocioException("Para Sala de Máquinas, los días por semana deben estar entre 1 y 7.");
        }
        this.diasPorSemana = diasPorSemana;
        recalcularCostoBase();
    }

    public String getNivelAcceso() {
        return nivelAcceso;
    }

    public void setNivelAcceso(String nivelAcceso) {
        if (nivelAcceso == null || (!"Estándar".equalsIgnoreCase(nivelAcceso)
                && !"Estandar".equalsIgnoreCase(nivelAcceso)
                && !"VIP".equalsIgnoreCase(nivelAcceso))) {
            throw new ValidacionNegocioException("Nivel de acceso inválido: seleccione Estándar o VIP.");
        }
        this.nivelAcceso = "VIP".equalsIgnoreCase(nivelAcceso) ? "VIP" : "Estándar";
        recalcularCostoBase();
    }
}