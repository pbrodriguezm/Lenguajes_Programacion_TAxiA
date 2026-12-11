package pe.taxiia.modelo;

/**
 * Entidad base de la plataforma. Es abstracta: no se instancia por si misma,
 * siempre se crea como Pasajero o Conductor.
 */
public abstract class Usuario implements Entidad {

    private final long id;
    private String nombre;
    private String email;
    private String telefono;
    private final Rol rol;

    protected Usuario(long id, String nombre, String email, String telefono, Rol rol) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.rol = rol;
    }

    @Override
    public long getId()         { return id; }
    public String getNombre()   { return nombre; }
    public String getEmail()    { return email; }
    public String getTelefono() { return telefono; }
    public Rol getRol()         { return rol; }

    public void setNombre(String nombre)     { this.nombre = nombre; }
    public void setEmail(String email)       { this.email = email; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    @Override
    public String toString() {
        return nombre + " (" + rol + ")";
    }
}
