/*
    Universidad de las Americas (UDLA) - Campus Park
    Carrera: Ingenieria en Ciberseguridad
    Materia: Programacion III
    Estudiantes: Juan Daniel Acosta, Daniel Argoti, Ignacio Eguez, Bernardo Utreras
    Trabajo: Taller Progreso 1
*/

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.LinkedList;
import java.util.Queue;

public class Main extends JFrame {
    // Componentes de la Interfaz
    private JComboBox<String> comboRutas;
    private JTextField txtCedula, txtNombre, txtBoletos;
    private JTextArea textAreaVentas;
    private JLabel lblEstadoGuayaquil, lblEstadoCuenca, lblEstadoLoja, lblTotalRecaudado;

    // Estructuras de datos requeridas
    private Ruta[] rutas;
    private Queue<Venta> historialVentas; // Uso de COLA para registrar las ventas
    private double recaudacionTotal = 0.0;

    public Main() {
        // Inicializar Datos
        rutas = new Ruta[]{
                new Ruta("QUITO - GUAYAQUIL", 10.50),
                new Ruta("QUITO - CUENCA", 12.75),
                new Ruta("QUITO - LOJA", 15.00)
        };
        historialVentas = new LinkedList<>();

        // Configurar Ventana
        // Interfaz grafica
        setTitle("Sistema de Venta de Boletos de Autobús");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Panel de Entrada de Datos (Norte)
        JPanel panelEntrada = new JPanel(new GridLayout(5, 2, 5, 5));
        panelEntrada.setBorder(BorderFactory.createTitledBorder("Nueva Compra"));

        panelEntrada.add(new JLabel("Seleccione la Ruta:"));
        comboRutas = new JComboBox<>(new String[]{rutas[0].getNombre(), rutas[1].getNombre(), rutas[2].getNombre()});
        panelEntrada.add(comboRutas);

        panelEntrada.add(new JLabel("Cédula del Pasajero:"));
        txtCedula = new JTextField();
        panelEntrada.add(txtCedula);

        panelEntrada.add(new JLabel("Nombre del Pasajero:"));
        txtNombre = new JTextField();
        panelEntrada.add(txtNombre);

        panelEntrada.add(new JLabel("Número de Boletos (Máx 5):"));
        txtBoletos = new JTextField();
        panelEntrada.add(txtBoletos);

        JButton btnComprar = new JButton("Comprar");
        btnComprar.setBackground(new Color(50, 150, 250));
        btnComprar.setForeground(Color.WHITE);
        panelEntrada.add(new JLabel("")); // Espacio vacío
        panelEntrada.add(btnComprar);

        add(panelEntrada, BorderLayout.NORTH);

        // Área de Texto para Ventas (Centro)
        textAreaVentas = new JTextArea();
        textAreaVentas.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textAreaVentas);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Historial de Compras (Cola)"));
        add(scrollPane, BorderLayout.CENTER);

        // Panel de Estadísticas (Sur)
        JPanel panelEstadisticas = new JPanel(new GridLayout(4, 1));
        panelEstadisticas.setBorder(BorderFactory.createTitledBorder("Estadísticas de Rutas"));

        lblEstadoGuayaquil = new JLabel();
        lblEstadoCuenca = new JLabel();
        lblEstadoLoja = new JLabel();
        lblTotalRecaudado = new JLabel("Monto Total Recaudado: $0.00");
        lblTotalRecaudado.setFont(new Font("Arial", Font.BOLD, 14));

        panelEstadisticas.add(lblEstadoGuayaquil);
        panelEstadisticas.add(lblEstadoCuenca);
        panelEstadisticas.add(lblEstadoLoja);
        panelEstadisticas.add(lblTotalRecaudado);

        add(panelEstadisticas, BorderLayout.SOUTH);

        actualizarEtiquetas();

        // Acción del botón Comprar
        btnComprar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                procesarCompra();
            }
        });
    }

    // Logica de compra y validaciones
    private void procesarCompra() {
        String cedula = txtCedula.getText().trim();
        String nombre = txtNombre.getText().trim();
        String boletosStr = txtBoletos.getText().trim();
        int indiceRuta = comboRutas.getSelectedIndex();
        Ruta rutaSeleccionada = rutas[indiceRuta];

        // Validar campos vacíos
        if (cedula.isEmpty() || nombre.isEmpty() || boletosStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todos los campos son obligatorios.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Validar Cedula Ecuatoriana
        if (!validarCedulaEcuatoriana(cedula)) {
            JOptionPane.showMessageDialog(this, "La cédula ingresada no es válida.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int cantidadBoletos;
        try {
            cantidadBoletos = Integer.parseInt(boletosStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El número de boletos debe ser numérico.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Validar cantidad por transacción (1 a 5 y sin negativos)
        if (cantidadBoletos <= 0 || cantidadBoletos > 5) {
            JOptionPane.showMessageDialog(this, "Debe comprar entre 1 y 5 boletos por transacción.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Validar límite de 5 boletos buscando en la Cola
        int boletosYaComprados = 0;
        for (Venta ventaAntigua : historialVentas) {
            if (ventaAntigua.getPasajero().getCedula().equals(cedula)) {

                // Revisar si el nombre coincide (ignorando mayúsculas/minúsculas)
                if (!ventaAntigua.getPasajero().getNombre().equalsIgnoreCase(nombre)) {
                    JOptionPane.showMessageDialog(this,
                            "Error: La cédula ya está registrada a nombre de: " + ventaAntigua.getPasajero().getNombre(),
                            "Inconsistencia de Datos",
                            JOptionPane.ERROR_MESSAGE);
                    return; // Detiene la compra
                }

                boletosYaComprados += ventaAntigua.getCantidad();
            }
        }

        if (boletosYaComprados + cantidadBoletos > 5) {
            JOptionPane.showMessageDialog(this, "El pasajero con esta cédula ya excedió el límite de 5 boletos totales. (Ya tiene " + boletosYaComprados + ").", "Límite Excedido", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validar capacidad de la furgoneta (Máximo 20)
        if (rutaSeleccionada.getAsientosDisponibles() < cantidadBoletos) {
            JOptionPane.showMessageDialog(this, "No hay suficientes asientos disponibles en esta ruta. Disponibles: " + rutaSeleccionada.getAsientosDisponibles(), "Capacidad Llena", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Si todas las validaciones pasan, se concreta la compra:
        double costoTotal = cantidadBoletos * rutaSeleccionada.getPrecio();
        rutaSeleccionada.venderAsientos(cantidadBoletos);
        recaudacionTotal += costoTotal;

        Pasajero pasajero = new Pasajero(cedula, nombre);
        Venta nuevaVenta = new Venta(pasajero, rutaSeleccionada, cantidadBoletos, costoTotal);

        // Agregar a la Cola (Estructura de Datos)
        historialVentas.offer(nuevaVenta);

        // Mostrar en TextArea
        textAreaVentas.append(nuevaVenta.toString());

        // Actualizar UI
        actualizarEtiquetas();
        limpiarCampos();
        JOptionPane.showMessageDialog(this, "¡Compra realizada con éxito!", "Éxito", JOptionPane.INFORMATION_MESSAGE);
    }

    private void actualizarEtiquetas() {
        lblEstadoGuayaquil.setText(String.format("QUITO - GUAYAQUIL -> Vendidos: %d | Disponibles: %d", rutas[0].getAsientosVendidos(), rutas[0].getAsientosDisponibles()));
        lblEstadoCuenca.setText(String.format("QUITO - CUENCA -> Vendidos: %d | Disponibles: %d", rutas[1].getAsientosVendidos(), rutas[1].getAsientosDisponibles()));
        lblEstadoLoja.setText(String.format("QUITO - LOJA -> Vendidos: %d | Disponibles: %d", rutas[2].getAsientosVendidos(), rutas[2].getAsientosDisponibles()));
        lblTotalRecaudado.setText(String.format("Monto Total Recaudado: $%.2f", recaudacionTotal));
    }

    private void limpiarCampos() {
        txtCedula.setText("");
        txtNombre.setText("");
        txtBoletos.setText("");
        comboRutas.setSelectedIndex(0);
    }

    // Algoritmo para validar la cedula ecuatoriana
    private boolean validarCedulaEcuatoriana(String cedula) {
        if (cedula == null || cedula.length() != 10 || !cedula.matches("\\d+")) return false;

        int provincia = Integer.parseInt(cedula.substring(0, 2));
        if (provincia < 1 || provincia > 24 && provincia != 30) return false;

        int tercerDigito = Character.getNumericValue(cedula.charAt(2));
        if (tercerDigito >= 6) return false;

        int[] coeficientes = {2, 1, 2, 1, 2, 1, 2, 1, 2};
        int suma = 0;

        for (int i = 0; i < 9; i++) {
            int valor = Character.getNumericValue(cedula.charAt(i)) * coeficientes[i];
            suma += (valor >= 10) ? valor - 9 : valor;
        }

        int digitoVerificadorEsperado = (suma % 10 == 0) ? 0 : 10 - (suma % 10);
        int digitoVerificadorReal = Character.getNumericValue(cedula.charAt(9));

        return digitoVerificadorEsperado == digitoVerificadorReal;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Main().setVisible(true);
        });
    }
}
