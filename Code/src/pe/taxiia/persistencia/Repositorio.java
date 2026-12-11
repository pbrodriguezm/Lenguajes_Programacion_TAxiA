package pe.taxiia.persistencia;

import java.util.List;
import java.util.Optional;
import pe.taxiia.modelo.Entidad;

/**
 * Abstraccion de acceso a datos (patron Repository). La capa de negocio
 * depende de esta interfaz, NO de una implementacion concreta: asi se puede
 * cambiar "en memoria" por MySQL/JPA sin tocar los servicios.
 */
public interface Repositorio<T extends Entidad> {

    T guardar(T entidad);

    Optional<T> buscarPorId(long id);

    List<T> listarTodos();
}
