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

import java.sql.*;

public class AgregarAdministrador {
    @FXML private TextField txtId;
    @FXML private TextField txtEstado;
    @FXML private TextField txtNombre;
    @FXML private TextField txtPass;
    @FXML private TextField txtCorreo;
    @FXML private Button btnGuardar;
    @FXML private SplitMenuButton estadoMenu;
    private String estadoSeleccionado = "";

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
    private void agregarAdmin() {
        // 1️⃣ Validar que los campos no estén vacíos
        if (estadoSeleccionado == null || estadoSeleccionado.trim().isEmpty() ||
                txtNombre.getText().trim().isEmpty() ||
                txtCorreo.getText().trim().isEmpty() ||
                txtPass.getText().trim().isEmpty()) {

            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Campos incompletos");
            alert.setHeaderText("Faltan campos por llenar");
            alert.setContentText("Por favor, completa todos los campos antes de guardar.");
            alert.showAndWait();
            return; // Salir del método sin insertar
        }

        String sql = "INSERT INTO ADMINISTRADORES (estado, nombre, correo, contraseña) VALUES (?,?,?,?)";

        try (Connection conn = conexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, estadoSeleccionado);
            stmt.setString(2, txtNombre.getText());
            stmt.setString(3, txtCorreo.getText());
            stmt.setString(4, txtPass.getText());

            stmt.executeUpdate();

            // Cerrar ventana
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
