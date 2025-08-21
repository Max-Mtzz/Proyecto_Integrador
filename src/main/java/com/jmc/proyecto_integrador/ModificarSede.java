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

public class ModificarSede {
    @FXML
    private SplitMenuButton adminMenu;
    @FXML private TextField txtSede;
    @FXML private Button btnGuardar;
    private int sedeOriginal;

    private Map<String, String> adminMap = new HashMap<>();

    public void initialize() {
        cargarAdministradores();
    }

    @FXML
    private void modificarSede() {
        // Validación
        if (adminMenu.getText() == null || adminMenu.getText().trim().isEmpty()) {
            mostrarAlerta("Campo vacío", "Administrador no puede estar vacío");
            return;
        }

        // Crear alerta de confirmación
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirmar modificación");
        confirmAlert.setHeaderText("¿Estás seguro de que quieres modificar el Administrador de esta sede?");
        confirmAlert.setContentText("Administrador nuevo: " + adminMenu.getText());

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            String sql = "UPDATE SEDE SET nombre = ? WHERE sede = ?";

            try (Connection conn = conexion.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, adminMenu.getText());  // Nuevo nombre
                stmt.setInt(2, sedeOriginal);            // PK para identificar el registro

                stmt.executeUpdate();

                // Cerrar ventana después de modificar
                Stage stage = (Stage) btnGuardar.getScene().getWindow();
                stage.close();

            } catch (SQLException | ClassNotFoundException e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("Modificación cancelada por el usuario.");
        }
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    public void setSede(Sedes sede) {
        adminMenu.setText(sede.getNombre());
        txtSede.setText(String.valueOf(sede.getSede()));
        sedeOriginal = sede.getSede();       // guardamos la PK
    }

    private void cargarAdministradores() {
        String sql = "SELECT ID_ADMIN, NOMBRE FROM ADMINISTRADORES";

        try (Connection conn = conexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String idAmin = rs.getString("ID_ADMIN");
                String nombreAdmin = rs.getString("NOMBRE");

                // Agregamos el nombre como menú
                MenuItem item = new MenuItem(nombreAdmin);

                // Al hacer clic, cambia el texto del SplitMenuButton
                item.setOnAction(e -> {
                    adminMenu.setText(nombreAdmin);
                });

                adminMenu.getItems().add(item);
                adminMap.put(nombreAdmin, idAmin); // Guarda relación para insert
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    private void cerrarVentana(ActionEvent e) {
        ((Stage) ((Node) e.getSource()).getScene().getWindow()).close();
    }
}
