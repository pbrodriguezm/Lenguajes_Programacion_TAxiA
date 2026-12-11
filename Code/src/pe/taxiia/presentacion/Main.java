package pe.taxiia.presentacion;

import java.util.Optional;
import pe.taxiia.modelo.Conductor;
import pe.taxiia.modelo.EstadoDisp;
import pe.taxiia.modelo.MetodoPago;
import pe.taxiia.modelo.Pasajero;
import pe.taxiia.modelo.Vehiculo;
import pe.taxiia.modelo.Viaje;
import pe.taxiia.negocio.EmparejamientoServicio;
import pe.taxiia.negocio.TarifaCalculadora;
import pe.taxiia.negocio.ViajeServicio;
import pe.taxiia.persistencia.Repositorio;
import pe.taxiia.persistencia.RepositorioMemoria;

/**
 * Punto de entrada (capa de presentacion). Arma las capas manualmente
 * (persistencia -> negocio) y ejecuta una demo por consola.
 *
 * Compilar:  javac -d out $(find src -name "*.java")
 * Ejecutar:  java -cp out pe.taxiia.presentacion.Main
 */
public class Main {

    public static void main(String[] args) {

        System.out.println("==========================================");
        System.out.println("   TaxiIA  —  Modelo basico por capas     ");
        System.out.println("==========================================\n");

        // --- Capa de persistencia (repositorios en memoria) --------------
        Repositorio<Pasajero>  pasajeroRepo  = new RepositorioMemoria<>();
        Repositorio<Conductor> conductorRepo = new RepositorioMemoria<>();
        Repositorio<Viaje>     viajeRepo     = new RepositorioMemoria<>();

        // --- Capa de negocio (servicios) ---------------------------------
        TarifaCalculadora tarifa = new TarifaCalculadora();
        EmparejamientoServicio emparejamiento = new EmparejamientoServicio(conductorRepo);
        ViajeServicio viajeServicio = new ViajeServicio(viajeRepo, tarifa, emparejamiento);

        // --- Datos de ejemplo --------------------------------------------
        Pasajero p1 = pasajeroRepo.guardar(new Pasajero(
                1, "Patrick Rodriguez", "patrick@taxiia.pe", "987654321", MetodoPago.TARJETA));
        Pasajero p2 = pasajeroRepo.guardar(new Pasajero(
                2, "Maria Quispe", "maria.q@taxiia.pe", "981112223", MetodoPago.EFECTIVO));

        Conductor c1 = new Conductor(
                3, "Carlos Mendoza", "carlos.m@taxiia.pe", "965443321", "Q-1029384", 4.9);
        c1.setVehiculo(new Vehiculo(1, "ABC-123", "Toyota", "Yaris", "Gris", 2021, 4));
        c1.setEstadoDisp(EstadoDisp.EN_LINEA);
        conductorRepo.guardar(c1);

        Conductor c2 = new Conductor(
                4, "Lucia Rojas", "lucia.r@taxiia.pe", "954332211", "Q-5566778", 4.8);
        c2.setVehiculo(new Vehiculo(2, "XYZ-908", "Kia", "Rio", "Blanco", 2022, 4));
        c2.setEstadoDisp(EstadoDisp.EN_LINEA);
        conductorRepo.guardar(c2);

        // --- Caso de uso 1: viaje completo -------------------------------
        Viaje v1 = viajeServicio.solicitar(
                p1, "Av. Universitaria 1801, Lima", "Jockey Plaza, Surco", 6.8);
        imprimirSolicitud(v1);

        Optional<Conductor> asignado1 = viajeServicio.asignarConductor(v1);
        imprimirAsignacion(asignado1);

        viajeServicio.completar(v1);
        System.out.println("  Estado final: " + v1.getEstado()
                + " | Total: S/ " + v1.getTarifa() + "\n");

        // --- Caso de uso 2: segundo viaje --------------------------------
        Viaje v2 = viajeServicio.solicitar(
                p2, "San Juan de Lurigancho", "Centro de Lima", 9.2);
        imprimirSolicitud(v2);
        imprimirAsignacion(viajeServicio.asignarConductor(v2));
        System.out.println();

        // --- Resumen ------------------------------------------------------
        System.out.println("Total de viajes registrados: " + viajeServicio.listar().size());
        System.out.println("\n(NOTA: los modulos de IA estan comentados en "
                + "EmparejamientoServicio.java como trabajo futuro.)");
    }

    // --- Helpers de presentacion -----------------------------------------
    private static void imprimirSolicitud(Viaje v) {
        System.out.println("Viaje #" + v.getId() + " solicitado por "
                + v.getPasajero().getNombre()
                + "  (" + v.getOrigen() + " -> " + v.getDestino()
                + ", S/ " + v.getTarifa() + ")");
    }

    private static void imprimirAsignacion(Optional<Conductor> conductor) {
        if (conductor.isPresent()) {
            Conductor c = conductor.get();
            System.out.println("  -> Asignado a " + c.getNombre() + " | " + c.getVehiculo());
        } else {
            System.out.println("  -> No hay conductores disponibles.");
        }
    }
}
