package pe.taxiia.negocio;

import java.util.Optional;
import pe.taxiia.modelo.Conductor;
import pe.taxiia.modelo.Viaje;
import pe.taxiia.persistencia.Repositorio;

/**
 * Asigna un conductor a un viaje.
 *
 * VERSION BASICA (sin IA): toma el primer conductor que este EN_LINEA.
 * Los modulos de Inteligencia Artificial quedan COMENTADOS abajo como
 * trabajo futuro (ver informe del proyecto TaxiIA).
 */
public class EmparejamientoServicio {

    private final Repositorio<Conductor> conductorRepo;

    public EmparejamientoServicio(Repositorio<Conductor> conductorRepo) {
        this.conductorRepo = conductorRepo;
    }

    /** Emparejamiento simple: primer conductor disponible. */
    public Optional<Conductor> emparejar(Viaje viaje) {
        for (Conductor c : conductorRepo.listarTodos()) {
            if (c.estaDisponible()) {
                return Optional.of(c);
            }
        }
        return Optional.empty();
    }

    // ========================================================================
    //  MODULOS DE IA — PENDIENTES (COMENTADOS, TRABAJO FUTURO)
    // ========================================================================
    //  En la version final se implementaran como servicios independientes
    //  (microservicio Python con ML o librerias Java). Firmas de referencia:
    //
    //  // 1) EMPAREJAMIENTO INTELIGENTE
    //  //    Elige al conductor optimo con un puntaje que combina cercania,
    //  //    calificacion, ETA y tasa de aceptacion historica.
    //  public Optional<Conductor> emparejarIA(Viaje viaje) {
    //      // double score = w1*cercania + w2*calificacion + w3*aceptacion ...
    //      // return conductorConMayorScore;
    //      throw new UnsupportedOperationException("IA no implementada aun");
    //  }
    //
    //  // 2) PREDICCION DE DEMANDA
    //  //    Predice viajes por zona y franja horaria para reposicionar flota.
    //  public int predecirDemanda(String zona, int hora) {
    //      // return modeloSerieTiempo.predecir(zona, hora);
    //      throw new UnsupportedOperationException("IA no implementada aun");
    //  }
    //
    //  // 3) SEGMENTACION PUBLICITARIA
    //  //    Recomienda el anuncio mas relevante segun zona, franja y perfil
    //  //    del pasajero para maximizar el ingreso por publicidad.
    //  public Anuncio seleccionarAnuncio(Viaje viaje) {
    //      // return recomendador.mejorAnuncio(viaje.getPasajero(), zona, hora);
    //      throw new UnsupportedOperationException("IA no implementada aun");
    //  }
    //
    //  // 4) DETECCION DE FRAUDE
    //  //    Marca viajes/pagos sospechosos (rutas imposibles, GPS falso, etc.).
    //  public boolean esFraude(Viaje viaje) {
    //      // return clasificadorFraude.predecir(features(viaje)) > UMBRAL;
    //      throw new UnsupportedOperationException("IA no implementada aun");
    //  }
    // ========================================================================
}
