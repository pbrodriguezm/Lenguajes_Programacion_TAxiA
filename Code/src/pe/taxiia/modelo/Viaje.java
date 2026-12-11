package pe.taxiia.modelo;

/**
 * Nucleo operativo. Mantiene su propio estado y las reglas de transicion
 * (asignar, iniciar, finalizar). La tarifa se recibe ya calculada desde la
 * capa de negocio para no mezclar responsabilidades.
 */
public class Viaje implements Entidad {

    private final long id;
    private final Pasajero pasajero;
    private Conductor conductor;        // null hasta el emparejamiento
    private final String origen;
    private final String destino;
    private final double distanciaKm;
    private final double tarifa;
    private EstadoViaje estado;

    public Viaje(long id, Pasajero pasajero, String origen, String destino,
                 double distanciaKm, double tarifa) {
        this.id = id;
        this.pasajero = pasajero;
        this.origen = origen;
        this.destino = destino;
        this.distanciaKm = distanciaKm;
        this.tarifa = tarifa;
        this.estado = EstadoViaje.SOLICITADO;
    }

    // --- Transiciones de estado ---------------------------------------------
    public void asignarConductor(Conductor c) {
        this.conductor = c;
        this.estado = EstadoViaje.ASIGNADO;
        c.setEstadoDisp(EstadoDisp.OCUPADO);
    }

    public void iniciar() {
        this.estado = EstadoViaje.EN_CURSO;
    }

    public void finalizar() {
        this.estado = EstadoViaje.FINALIZADO;
        if (conductor != null) {
            conductor.setEstadoDisp(EstadoDisp.EN_LINEA);
        }
    }

    // --- Getters ------------------------------------------------------------
    @Override
    public long getId()           { return id; }
    public Pasajero getPasajero() { return pasajero; }
    public Conductor getConductor() { return conductor; }
    public String getOrigen()     { return origen; }
    public String getDestino()    { return destino; }
    public double getDistanciaKm(){ return distanciaKm; }
    public double getTarifa()     { return tarifa; }
    public EstadoViaje getEstado(){ return estado; }
}
