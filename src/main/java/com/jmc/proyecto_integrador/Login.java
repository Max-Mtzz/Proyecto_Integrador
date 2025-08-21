package com.jmc.proyecto_integrador;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXMLLoader;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Login {

    @FXML private Label error_lbl;
    @FXML private PasswordField password_fld;
    @FXML private TextField user_fld;
    @FXML private ProgressIndicator loadingIndicator;

    private String username;
    private String password;

    @FXML
    public void initialize() {
        // Ejecutar login al presionar Enter en usuario o contraseña
        user_fld.setOnAction(e -> login());
        password_fld.setOnAction(e -> login());
    }

    @FXML
    protected void login() {
        // Limpiar el error al intentar de nuevo
        error_lbl.setText("");

        username = user_fld.getText().trim();
        password = password_fld.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            error_lbl.setText("Por favor, ingresa usuario y contraseña.");
            return;
        }

        loadingIndicator.setVisible(true);

        Task<Void> loginTask = new Task<>() {
            @Override
            protected Void call() {
                try (Connection conn = conexion.getConnection()) {

                    // 1. Validar SUPERADMIN
                    String sqlSuperAdmin = "SELECT * FROM SUPER_ADMINISTRADOR WHERE nombre = ? AND contraseña = ?";
                    try (PreparedStatement stmt = conn.prepareStatement(sqlSuperAdmin)) {
                        stmt.setString(1, username);
                        stmt.setString(2, password);
                        ResultSet rs = stmt.executeQuery();
                        if (rs.next()) {
                            Platform.runLater(() -> openScene("Administradores.fxml", "Panel de Superadministrador"));
                            return null;
                        }
                    }

                    // 2. Validar ADMIN
                    String sqlAdmin = "SELECT * FROM ADMINISTRADORES WHERE nombre = ? AND contraseña = ?";
                    try (PreparedStatement stmt = conn.prepareStatement(sqlAdmin)) {
                        stmt.setString(1, username);
                        stmt.setString(2, password);
                        ResultSet rs = stmt.executeQuery();

                        if (rs.next()) {
                            String estado = rs.getString("ESTADO");

                            Platform.runLater(() -> {
                                if (estado.equalsIgnoreCase("Activo")) {
                                    openScene("Admin_Almacenes.fxml", "Panel de Administrador");
                                } else {
                                    error_lbl.setText("Usuario inactivo.");
                                }
                            });
                            return null;
                        }
                    }

                    Platform.runLater(() -> error_lbl.setText("Usuario o contraseña incorrectos."));

                } catch (Exception e) {
                    e.printStackTrace();
                    Platform.runLater(() -> error_lbl.setText("Error al conectar con la base de datos."));
                }
                return null;
            }

            @Override
            protected void succeeded() {
                loadingIndicator.setVisible(false);
            }

            @Override
            protected void failed() {
                loadingIndicator.setVisible(false);
            }
        };

        new Thread(loginTask).start();
    }

    private void openScene(String fxmlFile, String title) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlFile));
            Stage stage = (Stage) user_fld.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle(title);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
