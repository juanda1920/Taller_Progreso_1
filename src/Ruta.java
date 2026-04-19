public class Ruta {
    // Atributos
    private String nombre;
    private double precio;
    private int capacidadMaxima = 20;
    private int asientosVendidos = 0;

    // Constructor
    public Ruta(String nombre, double precio) {
        this.nombre = nombre;
        this.precio = precio;
    }

    // Getters
    public String getNombre() { return nombre; }
    public double getPrecio() { return precio; }
    public int getAsientosDisponibles() { return capacidadMaxima - asientosVendidos; }
    public int getAsientosVendidos() { return asientosVendidos; }

    // Métodos
    public void venderAsientos(int cantidad) {
        this.asientosVendidos += cantidad;
    }
}
