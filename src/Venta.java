public class Venta {
    // Atributos
    private Pasajero pasajero;
    private Ruta ruta;
    private int cantidad;
    private double totalPagado;

    // Constructor
    public Venta(Pasajero pasajero, Ruta ruta, int cantidad, double totalPagado) {
        this.pasajero = pasajero;
        this.ruta = ruta;
        this.cantidad = cantidad;
        this.totalPagado = totalPagado;
    }

    // Getters
    public Pasajero getPasajero() { return pasajero; }
    public int getCantidad() { return cantidad; }

    // Metodos
    @Override
    public String toString() {
        return String.format("Ruta: %s | Boletos: %d | Pasajero: %s | Total: $%.2f\n",
                ruta.getNombre(), cantidad, pasajero.getNombre(), totalPagado);
    }
}
