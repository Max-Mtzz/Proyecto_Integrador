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

public class ModificarAlmacen {
    @FXML private TextField txtId;
    @FXML private SplitMenuButton estadoMenu;
    @FXML private TextField txtPrecio;
    @FXML private SplitMenuButton txtSede;
    @FXML private SplitMenuButton clienteMenu;
    @FXML private Button btnGuardar;


    private String estadoSeleccionado="";
    private Almacen almacenactual;
    private Map<String, String> clienteMap = new HashMap<>();
    private Map<String, String> sedeMap = new HashMap<>();

    public void initialize() {
        cargarClientes();
        cargarSedes();
        inicializarestadoMenu();
    }

    private void inicializarestadoMenu() {
        String[] generos = {"Comprado", "Rentado"};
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
    private void modificarAlmacen() {
        // Validaciones antes de confirmar
        if (txtSede.getText() == null || txtSede.getText().trim().isEmpty()) {
            mostrarAlerta("Campo vacío", "Sede no puede estar vacía");
            return;
        }

        if (txtPrecio.getText() == null || txtPrecio.getText().trim().isEmpty()) {
            mostrarAlerta("Campo vacío", "Precio no puede estar vacío");
            return;
        }

        try {
            Double.parseDouble(txtPrecio.getText());
        } catch (NumberFormatException e) {
            mostrarAlerta("Valor inválido", "Precio debe ser un número");
            return;
        }

        // Confirmación antes de guardar
        ButtonType btnModificar = new ButtonType("Sí, modificar", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancelar = new ButtonType("No", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Estás seguro de que quieres modificar este almacén?",
                btnModificar, btnCancelar);
        alerta.setTitle("Confirmar modificación");
        alerta.setHeaderText(null);

        Optional<ButtonType> resultado = alerta.showAndWait();
        if (resultado.isPresent() && resultado.get() == btnModificar) {
            String sql = "UPDATE ALMACENES SET estado = ?, cliente = ?, sede = ?, precio = ? WHERE id_almacen = ?";

            try (Connection conn = conexion.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                String cliente = clienteMenu.getText();
                if ("N/A".equals(cliente)) {
                    stmt.setString(1, "Disponible"); // estado
                    stmt.setString(2, "N/A");        // cliente
                } else {
                    stmt.setString(1, estadoSeleccionado);
                    stmt.setString(2, cliente);
                }

                stmt.setString(3, txtSede.getText());
                stmt.setString(4, txtPrecio.getText());
                stmt.setString(5, txtId.getText());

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


    public void setAlmacen(Almacen almacen) {
        this.almacenactual = almacen;

        txtId.setText(String.valueOf(almacen.getId()));
        estadoMenu.setText(almacen.getEstado());
        estadoSeleccionado = almacen.getEstado();
        txtPrecio.setText(String.valueOf(almacen.getPrecio()));
        txtSede.setText(almacen.getSede());
        clienteMenu.setText(almacen.getCliente());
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
    private void cerrarVentana(ActionEvent e) {
        ((Stage) ((Node) e.getSource()).getScene().getWindow()).close();
    }

}
