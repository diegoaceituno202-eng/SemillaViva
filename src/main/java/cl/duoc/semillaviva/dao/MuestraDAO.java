package cl.duoc.semillaviva.dao;

import cl.duoc.semillaviva.model.Custodio;
import cl.duoc.semillaviva.model.MuestraBotanica;
import java.util.List;

/** Operaciones de almacenamiento que utiliza la ventana. */
public interface MuestraDAO {
    List<Custodio> obtenerCustodios() throws PersistenciaException;
    List<MuestraBotanica> obtenerTodos() throws PersistenciaException;
    void insertar(MuestraBotanica muestra) throws PersistenciaException;
    void actualizar(MuestraBotanica muestra) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;
}
