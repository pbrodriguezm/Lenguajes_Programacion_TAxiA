package pe.taxiia.modelo;

/** Vehiculo que conduce un Conductor. */
public class Vehiculo implements Entidad {

    private final long id;
    private final String placa;
    private String marca;
    private String modelo;
    private String color;
    private int anio;
    private int capacidad;

    public Vehiculo(long id, String placa, String marca, String modelo,
                    String color, int anio, int capacidad) {
        this.id = id;
        this.placa = placa;
        this.marca = marca;
        this.modelo = modelo;
        this.color = color;
        this.anio = anio;
        this.capacidad = capacidad;
    }

    @Override
    public long getId()       { return id; }
    public String getPlaca()  { return placa; }
    public String getMarca()  { return marca; }
    public String getModelo() { return modelo; }
    public String getColor()  { return color; }
    public int getAnio()      { return anio; }
    public int getCapacidad() { return capacidad; }

    @Override
    public String toString() {
        return marca + " " + modelo + " " + color + " (" + placa + ")";
    }
}
