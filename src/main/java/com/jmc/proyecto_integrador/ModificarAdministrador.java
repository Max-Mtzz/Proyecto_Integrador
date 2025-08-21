package com.jmc.proyecto_integrador;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import com.jmc.proyecto_integrador.Administradores;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.scene.Node;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Optional;

public class ModificarAdministrador {

    @FXML private TextField txtId;
    @FXML private TextField txtEstado;
    @FXML private TextField txtNombre;
    @FXML private TextField txtSede;
    @FXML private TextField txtPass;
    @FXML private TextField txtCorreo;
    @FXML private Button btnGuardar;
    @FXML private SplitMenuButton estadoMenu;

    private String estadoSeleccionado = "";

    private Admin adminActual;

    public void setAdmin(Admin admin) {
        this.adminActual = admin;

        txtId.setText(String.valueOf(admin.getId()));
        estadoMenu.setText(admin.getEstado());
        estadoSeleccionado = admin.getEstado();
        txtNombre.setText(admin.getNombre());
        txtCorreo.setText(admin.getCorreo());
        txtPass.setText(admin.getContrasena());
    }

    public void initialize() {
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

    @FXML
    private void modificarAdmin() {
        // Validaciones
        if (txtNombre.getText() == null || txtNombre.getText().trim().isEmpty()) {
            mostrarAlerta("Campo vacío", "Nombre no puede estar vacío");
            return;
        }

        if (txtCorreo.getText() == null || txtCorreo.getText().trim().isEmpty()) {
            mostrarAlerta("Campo vacío", "Correo no puede estar vacío");
            return;
        }

        if (txtPass.getText() == null || txtPass.getText().trim().isEmpty()) {
            mostrarAlerta("Campo vacío", "Contraseña no puede estar vacía");
            return;
        }

        // Confirmación antes de guardar
        ButtonType btnModificar = new ButtonType("Sí, modificar", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancelar = new ButtonType("No", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Estás seguro de que quieres modificar este administrador?",
                btnModificar, btnCancelar);
        alerta.setTitle("Confirmar modificación");
        alerta.setHeaderText(null);

        Optional<ButtonType> resultado = alerta.showAndWait();
        if (resultado.isPresent() && resultado.get() == btnModificar) {
            String sql = "UPDATE ADMINISTRADORES SET estado = ?, nombre = ?, correo = ?, contraseña = ? WHERE id_admin = ?";

            try (Connection conn = conexion.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, estadoSeleccionado);
                stmt.setString(2, txtNombre.getText());
                stmt.setString(3, txtCorreo.getText());
                stmt.setString(4, txtPass.getText());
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

    @FXML
    private void cerrarVentana(ActionEvent e) {
        ((Stage) ((Node) e.getSource()).getScene().getWindow()).close();
    }
}
