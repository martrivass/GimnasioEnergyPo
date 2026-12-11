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

