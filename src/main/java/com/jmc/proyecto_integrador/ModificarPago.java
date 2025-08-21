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
import java.util.Optional;

public class ModificarPago {

    @FXML
    private TextField txtId;
    @FXML private SplitMenuButton estadoMenu;
    @FXML private TextField txtMonto;
    @FXML private SplitMenuButton txtSede;
    @FXML private SplitMenuButton clienteMenu;
    @FXML private Button btnGuardar;

    private String estadoSeleccionado="";
    private Pago pagoactual;
    private Map<String, String> clienteMap = new HashMap<>();
    private Map<String, String> sedeMap = new HashMap<>();


    public void initialize() {
        cargarSedes();
        cargarClientes();
        inicializarestadoMenu();
    }

    @FXML
    private void modificarPago() {
        // Validaciones
        if (clienteMenu.getText() == null || clienteMenu.getText().trim().isEmpty()) {
            mostrarAlerta("Campo vacío", "Cliente no puede estar vacío");
            return;
        }

        if (txtSede.getText() == null || txtSede.getText().trim().isEmpty()) {
            mostrarAlerta("Campo vacío", "Sede no puede estar vacía");
            return;
        }

        if (txtMonto.getText() == null || txtMonto.getText().trim().isEmpty()) {
            mostrarAlerta("Campo vacío", "Monto no puede estar vacío");
            return;
        }

        // Confirmación antes de guardar
        ButtonType btnModificar = new ButtonType("Sí, modificar", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancelar = new ButtonType("No", ButtonBar.ButtonData.CANCEL_CLOSE);

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Estás seguro de que quieres modificar este pago?",
                btnModificar, btnCancelar);
        alerta.setTitle("Confirmar modificación");
        alerta.setHeaderText(null);

        Optional<ButtonType> resultado = alerta.showAndWait();
        if (resultado.isPresent() && resultado.get() == btnModificar) {
            String sql = "UPDATE PAGOS SET estado = ?, cliente = ?, sede = ?, monto = ? WHERE id_pago = ?";

            try (Connection conn = conexion.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, estadoSeleccionado);
                stmt.setString(2, clienteMenu.getText());
                stmt.setString(3, txtSede.getText());
                stmt.setString(4, txtMonto.getText());
                stmt.setInt(5, Integer.parseInt(txtId.getText()));

                stmt.executeUpdate();

                // Cerrar ventana
                Stage stage = (Stage) btnGuardar.getScene().getWindow();
                stage.close();

            } catch (SQLException | ClassNotFoundException e) {
                e.printStackTrace();
            }
        }
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }


    public void setPago(Pago pago) {
        this.pagoactual = pago;

        txtId.setText(String.valueOf(pago.getId()));
        estadoMenu.setText(pago.getEstado());
        estadoSeleccionado = pago.getEstado();
        txtMonto.setText(String.valueOf(pago.getMonto()));
        txtSede.setText(pago.getSede());
        clienteMenu.setText(pago.getCliente());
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
                String nombreCliente = rs.getString("Nombre");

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

    @FXML
    private void cerrarVentana(ActionEvent e) {
        ((Stage) ((Node) e.getSource()).getScene().getWindow()).close();
    }
}
