package cl.duoc.energy.repository;

import cl.duoc.energy.dao.PersistenciaException;
import cl.duoc.energy.dao.ServicioDAO;
import cl.duoc.energy.model.*;
import java.util.*;

public class ServicioRepository {
    public static final int MAX_POR_SOCIO = 4;
    public static final int CAP_SALA_MAQUINAS = 20;
    public static final int CAP_CLASE_GRUPAL = 12;
    public static final int CAP_ENTRENAMIENTO_PERSONAL = 6;

    private final ServicioDAO dao;
    private final Map<String, Socio> sociosPorRut = new LinkedHashMap<>();
    private final Map<String, ServicioGimnasio> serviciosPorCodigo = new LinkedHashMap<>();

    public ServicioRepository(ServicioDAO dao) throws PersistenciaException {
        this.dao = Objects.requireNonNull(dao, "La implementación ServicioDAO no puede ser nula.");
        recargarDesdeBaseDeDatos();
    }

    public final void recargarDesdeBaseDeDatos() throws PersistenciaException {
        sociosPorRut.clear();
        serviciosPorCodigo.clear();

        for (Socio s : dao.listarSocios()) {
            sociosPorRut.put(s.getRut(), s);
        }
        for (ServicioGimnasio srv : dao.listarServicios()) {
            serviciosPorCodigo.put(srv.getCodigoInscripcion(), srv);
        }
        for (String rut : sociosPorRut.keySet()) {
            recalcularDescuentosSocio(rut, true);
        }
    }

    public void registrarSocio(Socio socio) throws PersistenciaException {
        Objects.requireNonNull(socio, "El socio no puede ser nulo.");
        if (sociosPorRut.containsKey(socio.getRut())) {
            throw new ValidacionNegocioException("Ya existe un socio registrado con el RUT " + socio.getRut() + ".");
        }
        dao.guardarSocio(socio);
        sociosPorRut.put(socio.getRut(), socio);
    }

    public List<Socio> listarSocios() {
        return new ArrayList<>(sociosPorRut.values());
    }

    public Optional<Socio> buscarSocioPorRut(String rut) {
        if (rut == null) return Optional.empty();
        return Optional.ofNullable(sociosPorRut.get(rut.trim().toUpperCase()));
    }

    public void registrarServicio(ServicioGimnasio nuevo, boolean esSocioNuevo) throws PersistenciaException {
        Objects.requireNonNull(nuevo, "El servicio no puede ser nulo.");
        if (serviciosPorCodigo.containsKey(nuevo.getCodigoInscripcion())) {
            throw new ValidacionNegocioException("Ya existe un servicio con el código " + nuevo.getCodigoInscripcion() + ". Use otro código GE-XXXX.");
        }

        Socio socio = nuevo.getSocio();
        if (esSocioNuevo) {
            if (sociosPorRut.containsKey(socio.getRut())) {
                throw new ValidacionNegocioException("El RUT " + socio.getRut() + " ya está registrado. Selecciónelo desde la lista de socios existentes.");
            }
        } else if (!sociosPorRut.containsKey(socio.getRut())) {
            throw new ValidacionNegocioException("El socio seleccionado no existe en el sistema.");
        }


        if (contarServiciosPorSocio(socio.getRut()) >= MAX_POR_SOCIO) {
            throw new ValidacionNegocioException("Límite por socio (R2): " + socio.getNombreCompleto() + " ya tiene el máximo de " + MAX_POR_SOCIO + " servicios registrados.");
        }


        if (!"Finalizado".equalsIgnoreCase(nuevo.getEstado())) {
            validarCapacidadTipo(nuevo.getTipoServicio(), null);
        }

        if (esSocioNuevo) {
            dao.guardarSocio(socio);
            sociosPorRut.put(socio.getRut(), socio);
        }

        dao.guardarServicio(nuevo);
        serviciosPorCodigo.put(nuevo.getCodigoInscripcion(), nuevo);
        recalcularDescuentosSocio(socio.getRut(), true);
    }

    public void editarServicio(ServicioGimnasio editado) throws PersistenciaException {
        Objects.requireNonNull(editado, "El servicio editado no puede ser nulo.");
        ServicioGimnasio anterior = serviciosPorCodigo.get(editado.getCodigoInscripcion());
        if (anterior == null) {
            throw new ValidacionNegocioException("No se encontró el servicio " + editado.getCodigoInscripcion() + " para editar.");
        }

        String rutAnterior = anterior.getSocio().getRut();
        String rutNuevo = editado.getSocio().getRut();


        if (!rutAnterior.equalsIgnoreCase(rutNuevo) && contarServiciosPorSocio(rutNuevo) >= MAX_POR_SOCIO) {
            throw new ValidacionNegocioException("Límite por socio (R2): el socio seleccionado ya tiene " + MAX_POR_SOCIO + " servicios.");
        }


        if (!"Finalizado".equalsIgnoreCase(editado.getEstado())) {
            validarCapacidadTipo(editado.getTipoServicio(), editado.getCodigoInscripcion());
        }

        dao.actualizarServicio(editado);
        serviciosPorCodigo.put(editado.getCodigoInscripcion(), editado);

        recalcularDescuentosSocio(rutNuevo, true);
        if (!rutAnterior.equalsIgnoreCase(rutNuevo)) {
            recalcularDescuentosSocio(rutAnterior, true);
        }
    }

    public void avanzarEstadoServicio(String codigoInscripcion) throws PersistenciaException {
        ServicioGimnasio s = buscarPorCodigo(codigoInscripcion);
        String estadoPrevio = s.getEstado();
        s.avanzarEstado();
        try {
            dao.actualizarServicio(s);
        } catch (PersistenciaException e) {
            s.setEstado(estadoPrevio);
            throw e;
        }
    }

    public void eliminarServicio(String codigoInscripcion) throws PersistenciaException {
        ServicioGimnasio existente = buscarPorCodigo(codigoInscripcion);
        String rutSocio = existente.getSocio().getRut();

        dao.eliminarServicio(codigoInscripcion);
        serviciosPorCodigo.remove(codigoInscripcion);
        recalcularDescuentosSocio(rutSocio, true);
    }

    public ServicioGimnasio buscarPorCodigo(String codigo) {
        ServicioGimnasio s = serviciosPorCodigo.get(codigo);
        if (s == null) {
            throw new ValidacionNegocioException("No existe un servicio con el código " + codigo + ".");
        }
        return s;
    }

    public List<ServicioGimnasio> listarTodos() {
        return new ArrayList<>(serviciosPorCodigo.values());
    }


    public int getTotalElementosRegistrados() {
        return serviciosPorCodigo.size();
    }

    public int getSumaTotalCostosCLP() {
        return serviciosPorCodigo.values().stream()
                .mapToInt(ServicioGimnasio::getCostoCalculado)
                .sum();
    }

    public long contarActivosPorTipo(String tipoServicio) {
        return serviciosPorCodigo.values().stream()
                .filter(s -> s.getTipoServicio().equals(tipoServicio))
                .filter(s -> !"Finalizado".equalsIgnoreCase(s.getEstado()))
                .count();
    }

    private long contarServiciosPorSocio(String rutSocio) {
        return serviciosPorCodigo.values().stream()
                .filter(s -> s.getSocio().getRut().equalsIgnoreCase(rutSocio))
                .count();
    }

    private void validarCapacidadTipo(String tipoServicio, String codigoExcluido) {
        long activos = serviciosPorCodigo.values().stream()
                .filter(s -> codigoExcluido == null || !s.getCodigoInscripcion().equalsIgnoreCase(codigoExcluido))
                .filter(s -> s.getTipoServicio().equals(tipoServicio))
                .filter(s -> !"Finalizado".equalsIgnoreCase(s.getEstado()))
                .count();

        int limite = switch (tipoServicio) {
            case "SALA_MAQUINAS" -> CAP_SALA_MAQUINAS;
            case "CLASE_GRUPAL" -> CAP_CLASE_GRUPAL;
            case "ENTRENAMIENTO_PERSONAL" -> CAP_ENTRENAMIENTO_PERSONAL;
            default -> throw new ValidacionNegocioException("Tipo de servicio desconocido: " + tipoServicio);
        };

        if (activos >= limite) {
            throw new ValidacionNegocioException("Capacidad máxima alcanzada (R3): máximo " + limite + " servicios vigentes para este tipo.");
        }
    }


    private void recalcularDescuentosSocio(String rutSocio, boolean persistirCambios) throws PersistenciaException {
        List<ServicioGimnasio> delSocio = serviciosPorCodigo.values().stream()
                .filter(s -> s.getSocio().getRut().equalsIgnoreCase(rutSocio))
                .toList();

        boolean aplicaDescuento = delSocio.size() >= 3;
        for (ServicioGimnasio servicio : delSocio) {
            int costoAntes = servicio.getCostoCalculado();
            servicio.aplicarDescuentoCantidad(aplicaDescuento);
            if (persistirCambios && servicio.getCostoCalculado() != costoAntes) {
                dao.actualizarServicio(servicio);
            }
        }
    }
}
