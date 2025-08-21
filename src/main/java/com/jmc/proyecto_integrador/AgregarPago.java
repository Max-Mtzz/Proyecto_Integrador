package com.jmc.proyecto_integrador;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class AgregarPago {
    @FXML private TextField txtId;
    @FXML private SplitMenuButton estadoMenu;
    @FXML private TextField txtMonto;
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
        String[] generos = {"Activo", "Inactivo"};
        for (String genero : generos) {
            MenuItem item = new MenuItem(genero);
            item.setOnAction(e -> {
                estadoSeleccionado = genero;
                estadoMenu.setText(genero);
            });
            estadoMenu.getItems().add(item);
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

    private void cargarClientes() {
        String sql = "SELECT ID_CLIENTE, NOMBRE FROM CLIENTES";

        try (Connection conn = conexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String idCliente = rs.getString("ID_CLIENTE");
                String nombreCliente = rs.getString("NOMBRE");

                // Agregamos el nombre como menú
                MenuItem item = new MenuItem(nombreCliente);

                // Al hacer clic, cambia el texto del SplitMenuButton
                item.setOnAction(e -> {
                    clienteMenu.setText(nombreCliente);
                });

                clienteMenu.getItems().add(item);
                clienteMap.put(nombreCliente, idCliente); // Guarda relación para insert
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    private void guardarPago() {
        String sede = txtSede.getText().trim();
        String cliente = clienteMenu.getText();

        // Validar campos vacíos y que no se haya dejado el texto por defecto
        if (estadoSeleccionado == null || estadoSeleccionado.isEmpty() ||
                sede.isEmpty() || sede.equals("Seleccionar") ||
                cliente == null || cliente.isEmpty() || cliente.equals("Seleccionar")) {

            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Campos incompletos");
            alert.setHeaderText("Faltan campos por llenar");
            alert.setContentText("Por favor, selecciona un estado, una sede y un cliente antes de guardar.");
            alert.showAndWait();
            return;
        }

        String sql = "INSERT INTO PAGOS (estado, monto, sede, cliente) VALUES (?,?,?,?)";

        try (Connection conn = conexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, estadoSeleccionado);
            stmt.setString(2, txtMonto.getText());
            stmt.setString(3, sede);
            stmt.setString(4, cliente);

            stmt.executeUpdate();

            Stage stage = (Stage) btnGuardar.getScene().getWindow();
            stage.close();

        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void cerrarVentana(ActionEvent e) {
        ((Stage) ((Node) e.getSource()).getScene().getWindow()).close();
    }
}
