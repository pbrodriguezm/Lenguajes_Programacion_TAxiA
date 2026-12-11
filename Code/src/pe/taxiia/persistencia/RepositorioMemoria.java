package pe.taxiia.persistencia;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import pe.taxiia.modelo.Entidad;

/**
 * Implementacion en memoria del repositorio generico (para la demo).
 * Guarda las entidades en un Map indexado por id.
 *
 * NOTA: La version final del proyecto reemplazaria esta clase por repositorios
 * Spring Data JPA sobre MySQL 8 (ver informe). Al depender de la interfaz
 * Repositorio, la capa de negocio no cambia.
 */
public class RepositorioMemoria<T extends Entidad> implements Repositorio<T> {

    private final Map<Long, T> datos = new LinkedHashMap<>();

    @Override
    public T guardar(T entidad) {
        datos.put(entidad.getId(), entidad);
        return entidad;
    }

    @Override
    public Optional<T> buscarPorId(long id) {
        return Optional.ofNullable(datos.get(id));
    }

    @Override
    public List<T> listarTodos() {
        return new ArrayList<>(datos.values());
    }
}
