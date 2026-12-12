package cl.duoc.energy.model;

import java.util.List;

public class ClaseGrupal extends ServicioGimnasio {
    public static final List<String> DISCIPLINAS_VALIDAS = List.of("CrossFit", "Spinning", "Zumba", "Funcional");

    private int sesionesMensuales;
    private String disciplina;

    public ClaseGrupal(
            String codigoInscripcion,
            Socio socio,
            int duracionMeses,
            String jornadaAcceso,
            boolean evaluacionFisica,
            int sesionesMensuales,
            String disciplina
    ) {
        super(codigoInscripcion, socio, duracionMeses, jornadaAcceso, evaluacionFisica);
        setSesionesMensuales(sesionesMensuales);
        setDisciplina(disciplina);
        recalcularCostoBase();
    }

    @Override
    protected int calcularSubtotalSinDescuentoCantidad() {
        int mensualidad = 18_000 + (2_500 * sesionesMensuales);
        if ("CrossFit".equalsIgnoreCase(disciplina)) {
            mensualidad += 8_000;
        }
        return mensualidad * getDuracionMeses();
    }

    @Override
    public int calcularHorasMensualesEstimadas() {
        return sesionesMensuales;
    }

    @Override
    public String generarResumenPlan() {
        return String.format(
                "[%s] Clase Grupal (%s) | Socio: %s | %d ses/mes | %d meses | Jornada: %s | Eval. Física: %s | Estado: %s | Total: $%,d CLP",
                getCodigoInscripcion(), disciplina, getSocio().getNombreCompleto(),
                sesionesMensuales, getDuracionMeses(), getJornadaAcceso(),
                isEvaluacionFisica() ? "Sí" : "No", getEstado(), getCostoCalculado()
        );
    }

    @Override
    public String getTipoServicio() {
        return "CLASE_GRUPAL";
    }

    @Override
    public String getTipoNombre() {
        return "Clase Grupal";
    }

    @Override
    public String getDetalleEspecifico() {
        return sesionesMensuales + " ses/mes - " + disciplina;
    }

    public int getSesionesMensuales() {
        return sesionesMensuales;
    }

    public void setSesionesMensuales(int sesionesMensuales) {
        if (sesionesMensuales < 1 || sesionesMensuales > 30) {
            throw new ValidacionNegocioException("Para Clase Grupal, las sesiones mensuales deben estar entre 1 y 30.");
        }
        this.sesionesMensuales = sesionesMensuales;
        recalcularCostoBase();
    }

    public String getDisciplina() {
        return disciplina;
    }

    public void setDisciplina(String disciplina) {
        if (disciplina == null || disciplina.isBlank() || !DISCIPLINAS_VALIDAS.contains(disciplina.trim())) {
            throw new ValidacionNegocioException("Disciplina inválida: seleccione CrossFit, Spinning, Zumba o Funcional.");
        }
        this.disciplina = disciplina.trim();
        recalcularCostoBase();
    }




}

