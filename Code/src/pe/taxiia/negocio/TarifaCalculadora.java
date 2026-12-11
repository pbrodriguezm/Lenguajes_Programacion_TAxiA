package pe.taxiia.negocio;

/**
 * Regla de negocio para calcular la tarifa de un viaje.
 * Se aisla en su propia clase para poder cambiar la formula sin tocar el
 * resto del sistema (una sola responsabilidad).
 */
public class TarifaCalculadora {

    private static final double BANDERAZO = 5.00;   // S/ fijo por abordar
    private static final double COSTO_KM  = 1.40;   // S/ por kilometro

    public double calcular(double distanciaKm) {
        double tarifa = BANDERAZO + COSTO_KM * distanciaKm;
        return Math.round(tarifa * 100.0) / 100.0;   // 2 decimales
    }
}
