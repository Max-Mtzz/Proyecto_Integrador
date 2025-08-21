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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class AgregarSede {
    @FXML
    private SplitMenuButton adminMenu;
    @FXML private TextField txtSede;
    @FXML private Button btnGuardar;

    private Map<String, String> adminMap = new HashMap<>();

    public void initialize() {
        cargarAdministradores();
    }

    private void cargarAdministradores() {
        String sql = "SELECT ID_ADMIN, NOMBRE FROM ADMINISTRADORES";

        try (Connection conn = conexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String idAmin = rs.getString("ID_ADMIN");
                String nombreAdmin = rs.getString("NOMBRE");

                // Agregamos el nombre como menu
                MenuItem item = new MenuItem(nombreAdmin);

                // Al hacer clic, cambia el texto del SplitMenuButton
                item.setOnAction(e -> {
                    adminMenu.setText(nombreAdmin);
                });

                adminMenu.getItems().add(item);
                adminMap.put(nombreAdmin, idAmin); // Guarda relacion para insert
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    private void guardarSede() {
        String adminSeleccionado = adminMenu.getText();
        String nombreSede = txtSede.getText().trim();

        // 1️⃣ Validar que se haya seleccionado un admin y que txtSede no esté vacío
        if (adminSeleccionado == null || adminSeleccionado.equals("Seleccionar") || nombreSede.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Campos incompletos");
            alert.setHeaderText("Faltan campos por llenar");
            alert.setContentText("Por favor, selecciona un administrador y completa el numero de la sede.");
            alert.showAndWait();
            return;
        }

        try (Connection conn = conexion.getConnection()) {

            // 2️⃣ Validar que la sede no exista
            String sqlCheck = "SELECT COUNT(*) FROM SEDE WHERE sede = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(sqlCheck)) {
                checkStmt.setString(1, nombreSede);
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Error al guardar");
                    alert.setHeaderText("Sede duplicada");
                    alert.setContentText("La sede \"" + nombreSede + "\" ya existe. Por favor elige otro numero.");
                    alert.showAndWait();
                    return;
                }
            }

            // 3️⃣ Generar el nuevo ID (clave)
            int siguienteNumero = obtenerSiguienteNumero(conn);
            String nuevoID = generarID(siguienteNumero);

            // 4️⃣ Insertar la sede
            String sqlInsert = "INSERT INTO SEDE (nombre, sede, clave) VALUES (?,?,?)";
            try (PreparedStatement stmt = conn.prepareStatement(sqlInsert)) {
                stmt.setString(1, adminSeleccionado);
                stmt.setString(2, nombreSede);
                stmt.setString(3, nuevoID);
                stmt.executeUpdate();
            }

            // 5️⃣ Cerrar ventana
            Stage stage = (Stage) btnGuardar.getScene().getWindow();
            stage.close();

        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    private int obtenerSiguienteNumero(Connection conn) throws SQLException {
        String sql = "SELECT clave " +
                "FROM SEDE " +
                "WHERE REGEXP_LIKE(clave, '^A[0-9]{2}-[0-9]{8}-[0-9]{4}$') " +
                "ORDER BY TO_NUMBER(SUBSTR(clave, 2, 2)) DESC " +  // ✅ Orden numérico
                "FETCH FIRST 1 ROWS ONLY";

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                String ultimoID = rs.getString("clave"); // 🔹 Ahora sí tomamos la columna correcta
                String numeroStr = ultimoID.substring(1, 3); // Extrae "05"
                return Integer.parseInt(numeroStr) + 1;
            }
        }
        return 1; // Si no hay registros aún, empezamos en 1
    }

    private String generarID(int numeroIncremental) {
        String parteIncremental = "A" + String.format("%02d", numeroIncremental); // A01, A02...

        // Fecha actual en formato ddMMyyyy
        String fecha = new java.text.SimpleDateFormat("ddMMyyyy").format(new java.util.Date());

        // Número aleatorio de 4 dígitos
        int aleatorio = (int)(Math.random() * 9000) + 1000;

        return parteIncremental + "-" + fecha + "-" + aleatorio;
    }


    @FXML
    private void cerrarVentana(ActionEvent e) {
        ((Stage) ((Node) e.getSource()).getScene().getWindow()).close();
    }
}
