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

