package pe.taxiia.negocio;

import java.util.List;
import java.util.Optional;
import pe.taxiia.modelo.Conductor;
import pe.taxiia.modelo.Pasajero;
import pe.taxiia.modelo.Viaje;
import pe.taxiia.persistencia.Repositorio;

/**
 * Orquesta el caso de uso principal: solicitar, emparejar y cerrar un viaje.
 * Recibe sus dependencias por el constructor (inyeccion de dependencias),
 * de modo que se apoya en abstracciones y no crea sus colaboradores.
 */
public class ViajeServicio {

    private final Repositorio<Viaje> viajeRepo;
    private final TarifaCalculadora tarifaCalculadora;
    private final EmparejamientoServicio emparejamiento;

    private long secuencia = 1;   // generador simple de ids de viaje

    public ViajeServicio(Repositorio<Viaje> viajeRepo,
                         TarifaCalculadora tarifaCalculadora,
                         EmparejamientoServicio emparejamiento) {
        this.viajeRepo = viajeRepo;
        this.tarifaCalculadora = tarifaCalculadora;
        this.emparejamiento = emparejamiento;
    }

    /** Crea el viaje con su tarifa y lo deja SOLICITADO. */
    public Viaje solicitar(Pasajero pasajero, String origen, String destino, double km) {
        double tarifa = tarifaCalculadora.calcular(km);
        Viaje viaje = new Viaje(secuencia++, pasajero, origen, destino, km, tarifa);
        return viajeRepo.guardar(viaje);
    }

    /** Intenta asignar un conductor disponible al viaje. */
    public Optional<Conductor> asignarConductor(Viaje viaje) {
        Optional<Conductor> elegido = emparejamiento.emparejar(viaje);
        elegido.ifPresent(viaje::asignarConductor);
        viajeRepo.guardar(viaje);
        return elegido;
    }

    /** Ejecuta el viaje completo (inicia y finaliza). */
    public void completar(Viaje viaje) {
        viaje.iniciar();
        viaje.finalizar();
        viajeRepo.guardar(viaje);
    }

    public List<Viaje> listar() {
        return viajeRepo.listarTodos();
    }
}
