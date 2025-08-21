package com.jmc.proyecto_integrador;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Optional;

public class ModificarCliente {

    @FXML private TextField txtId;
    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtTelefono;
    @FXML private Button btnGuardar;

    private Client clienteActual;

    public void setCliente(Client cliente) {
        this.clienteActual = cliente;

        txtId.setText(String.valueOf(cliente.getId()));
        txtNombre.setText(cliente.getNombre());
        txtCorreo.setText(cliente.getCorreo());
        txtTelefono.setText(cliente.getTelefono());
    }

    @FXML
    private void modificarCliente() {
        // Validaciones
        if (txtNombre.getText() == null || txtNombre.getText().trim().isEmpty()) {
            mostrarAlerta("Campo vacío", "Nombre no puede estar vacío");
            return;
        }

        if (txtCorreo.getText() == null || txtCorreo.getText().trim().isEmpty()) {
            mostrarAlerta("Campo vacío", "Correo no puede estar vacío");
            return;
        }

        if (txtTelefono.getText() == null || txtTelefono.getText().trim().isEmpty()) {
            mostrarAlerta("Campo vacío", "Teléfono no puede estar vacío");
            return;
        }

        // Confirmación antes de guardar
        ButtonType btnModificar = new ButtonType("Sí, modificar", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancelar = new ButtonType("No", ButtonBar.ButtonData.CANCEL_CLOSE);

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Estás seguro de que quieres modificar este cliente?",
                btnModificar, btnCancelar);
        alerta.setTitle("Confirmar modificación");
        alerta.setHeaderText(null);

        Optional<ButtonType> resultado = alerta.showAndWait();
        if (resultado.isPresent() && resultado.get() == btnModificar) {
            String sql = "UPDATE CLIENTES SET nombre = ?, correo = ?, telefono = ? WHERE id_cliente = ?";

            try (Connection conn = conexion.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, txtNombre.getText());
                stmt.setString(2, txtCorreo.getText());
                stmt.setString(3, txtTelefono.getText());
                stmt.setInt(4, Integer.parseInt(txtId.getText()));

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

    @FXML
    private void cerrarVentana(ActionEvent e) {
        ((Stage) ((Node) e.getSource()).getScene().getWindow()).close();
    }

}
