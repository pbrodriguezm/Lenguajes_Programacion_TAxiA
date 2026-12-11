package pe.taxiia.modelo;

/**
 * Contrato comun de toda entidad del dominio: tener un identificador.
 * Permite que el repositorio generico trabaje con cualquier entidad.
 */
public interface Entidad {
    long getId();
}
