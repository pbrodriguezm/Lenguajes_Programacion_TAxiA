package pe.taxiia.modelo;

/** Usuario que atiende viajes con su vehiculo. */
public class Conductor extends Usuario {

    private final String licencia;
    private EstadoDisp estadoDisp;
    private double califPromedio;   // 1.0 .. 5.0
    private Vehiculo vehiculo;

    public Conductor(long id, String nombre, String email, String telefono,
                     String licencia, double califPromedio) {
        super(id, nombre, email, telefono, Rol.CONDUCTOR);
        this.licencia = licencia;
        this.califPromedio = califPromedio;
        this.estadoDisp = EstadoDisp.DESCONECTADO;
    }

    public String getLicencia()        { return licencia; }
    public EstadoDisp getEstadoDisp()  { return estadoDisp; }
    public double getCalifPromedio()   { return califPromedio; }
    public Vehiculo getVehiculo()      { return vehiculo; }

    public void setEstadoDisp(EstadoDisp e) { this.estadoDisp = e; }
    public void setVehiculo(Vehiculo v)     { this.vehiculo = v; }

    /** Regla de dominio: un conductor solo acepta viajes si esta en linea. */
    public boolean estaDisponible() {
        return estadoDisp == EstadoDisp.EN_LINEA;
    }
}
