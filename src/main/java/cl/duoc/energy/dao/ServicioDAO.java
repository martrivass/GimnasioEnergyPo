package cl.duoc.energy.dao;

import cl.duoc.energy.model.ServicioGimnasio;
import cl.duoc.energy.model.Socio;
import java.util.List;

public interface ServicioDAO {
    void guardarSocio(Socio socio) throws PersistenciaException;
    List<Socio> listarSocios() throws PersistenciaException;
    void guardarServicio(ServicioGimnasio servicio) throws PersistenciaException;
    void actualizarServicio(ServicioGimnasio servicio) throws PersistenciaException;
    void eliminarServicio(String codigoInscripcion) throws PersistenciaException;
    List<ServicioGimnasio> listarServicios() throws PersistenciaException;
}
