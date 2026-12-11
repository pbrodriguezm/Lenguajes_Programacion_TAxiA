package pe.taxiia.modelo;

/** Usuario que solicita viajes. */
public class Pasajero extends Usuario {

    private MetodoPago metodoPagoPref;
    private double califPromedio;   // 1.0 .. 5.0

    public Pasajero(long id, String nombre, String email, String telefono,
                    MetodoPago metodoPagoPref) {
        super(id, nombre, email, telefono, Rol.PASAJERO);
        this.metodoPagoPref = metodoPagoPref;
        this.califPromedio = 5.0;
    }

    public MetodoPago getMetodoPagoPref() { return metodoPagoPref; }
    public double getCalifPromedio()      { return califPromedio; }

    public void setMetodoPagoPref(MetodoPago m) { this.metodoPagoPref = m; }
    public void setCalifPromedio(double c)      { this.califPromedio = c; }
}
