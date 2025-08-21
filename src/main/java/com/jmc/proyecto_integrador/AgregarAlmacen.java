package com.jmc.proyecto_integrador;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class AgregarAlmacen {
    @FXML private TextField txtId;
    @FXML private SplitMenuButton estadoMenu;
    @FXML private TextField txtPrecio;
    @FXML private SplitMenuButton txtSede;
    @FXML private SplitMenuButton clienteMenu;
    @FXML private Button btnGuardar;


    private String estadoSeleccionado="";
    private Map<String, String> clienteMap = new HashMap<>();
    private Map<String, String> sedeMap = new HashMap<>();

    public void initialize() {
        cargarClientes();
        cargarSedes();
        inicializarestadoMenu();

    }

    private void inicializarestadoMenu() {
        // Solo agregamos Rentado y Comprado manualmente
        String[] estados = {"Comprado", "Rentado"};
        for (String estado : estados) {
            MenuItem item = new MenuItem(estado);
            item.setOnAction(e -> {
                estadoSeleccionado = estado;
                estadoMenu.setText(estado);
            });
            estadoMenu.getItems().add(item);
        }
    }


    private void cargarClientes() {
        String sql = "SELECT ID_CLIENTE, NOMBRE FROM CLIENTES";

        try (Connection conn = conexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            clienteMenu.getItems().clear();   // Limpia antes de recargar
            clienteMap.clear();

            // ✅ Agregamos opción manual "Sin cliente"
            MenuItem sinClienteItem = new MenuItem("N/A");
            sinClienteItem.setOnAction(e -> {
                clienteMenu.setText("N/A");
                clienteMap.put("N/A", null); // Guardamos como null
            });
            clienteMenu.getItems().add(sinClienteItem);

            // Ahora cargamos los clientes desde la BD
            while (rs.next()) {
                String idCliente = rs.getString("ID_CLIENTE");
                String nombreCliente = rs.getString("NOMBRE");

                MenuItem item = new MenuItem(nombreCliente);

                item.setOnAction(e -> {
                    clienteMenu.setText(nombreCliente);
                });

                clienteMenu.getItems().add(item);
                clienteMap.put(nombreCliente, idCliente); // Guarda relación
            }

        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }


    private void cargarSedes() {
        String sql = "SELECT SEDE FROM SEDE"; // Solo traemos la sede

        try (Connection conn = conexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String idSede = rs.getString("SEDE"); // SEDE es PK y lo usamos directamente

                // Creamos el item del menú
                MenuItem item = new MenuItem(idSede);

                // Al hacer clic, actualizamos el SplitMenuButton
                item.setOnAction(e -> {
                    txtSede.setText(idSede); // txt es tu SplitMenuButton
                });

                txtSede.getItems().add(item);
                sedeMap.put(idSede, idSede); // guardamos la sede como clave y valor
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    private void guardarAlmacen() {
        // 🔹 Validar campos obligatorios
        String sede = txtSede.getText();
        String precio = txtPrecio.getText();
        String cliente = clienteMenu.getText();

        if (sede == null || sede.trim().isEmpty() || sede.equals("Seleccionar") ||
                precio == null || precio.trim().isEmpty() ||
                estadoSeleccionado == null || estadoSeleccionado.trim().isEmpty() ||
                cliente == null || cliente.trim().isEmpty() || cliente.equals("Seleccionar")) {

            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Campos incompletos");
            alert.setHeaderText("Faltan campos por llenar");
            alert.setContentText("Por favor, completa todos los campos antes de guardar.");
            alert.showAndWait();
            return;
        }

        String sqlInsert = "INSERT INTO ALMACENES (id_almacen, estado, precio, sede, cliente) VALUES (?,?,?,?,?)";

        try (Connection conn = conexion.getConnection()) {

            // 🔹 Obtener la clave de la sede seleccionada
            String claveSede = obtenerClaveSede(conn, sede);
            if (claveSede == null) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText("Sede inválida");
                alert.setContentText("La sede seleccionada no tiene clave asignada.");
                alert.showAndWait();
                return;
            }

            // 🔹 Contar almacenes existentes
            int siguienteNumero = contarAlmacenes(conn, claveSede);

            // 🔹 Generar ID del almacén
            String nuevoID = claveSede + "-" + (siguienteNumero + 1);

            // 🔹 Validaciones de reglas de negocio
            String estadoFinal = estadoSeleccionado;

            if ("N/A".equals(cliente)) {
                estadoFinal = "Disponible";
                estadoMenu.setText("Disponible");
            }

            if (("Rentado".equals(estadoFinal) || "Comprado".equals(estadoFinal)) && "N/A".equals(cliente)) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Error de negocio");
                alert.setHeaderText("Cliente no asignado");
                alert.setContentText("No puedes marcar un almacén como " + estadoFinal + " sin asignar cliente.");
                alert.showAndWait();
                return;
            }

            // 🔹 Insertar en la base
            try (PreparedStatement stmt = conn.prepareStatement(sqlInsert)) {
                stmt.setString(1, nuevoID);
                stmt.setString(2, estadoFinal);
                stmt.setString(3, precio);
                stmt.setString(4, sede);
                stmt.setString(5, cliente);
                stmt.executeUpdate();
            }

            // 🔹 Cerrar ventana
            Stage stage = (Stage) btnGuardar.getScene().getWindow();
            stage.close();

        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("No se pudo guardar el almacén");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    private String obtenerClaveSede(Connection conn, String nombreSede) throws SQLException {
        String sql = "SELECT clave FROM SEDE WHERE SEDE = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            // Convertir el texto a número
            int idSede = Integer.parseInt(nombreSede);
            stmt.setInt(1, idSede);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("clave");
                }
            }
        }
        return null;
    }


    // 🔹 Cuenta cuántos almacenes existen para una sede
    private int contarAlmacenes(Connection conn, String claveSede) throws SQLException {
        String sql = "SELECT COUNT(*) AS total FROM ALMACENES WHERE id_almacen LIKE ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, claveSede + "-%"); // Todos los almacenes de esa sede
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
        }
        return 0;
    }

    @FXML
    private void cerrarVentana(ActionEvent e) {
        ((Stage) ((Node) e.getSource()).getScene().getWindow()).close();
    }


}
