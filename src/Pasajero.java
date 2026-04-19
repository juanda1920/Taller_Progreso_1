public class Pasajero {
    // Atributos
    private String cedula;
    private String nombre;

    // Constructor
    public Pasajero(String cedula, String nombre) {
        this.cedula = cedula;
        this.nombre = nombre;
    }

    // Getters
    public String getCedula() { return cedula; }
    public String getNombre() { return nombre; }
}
