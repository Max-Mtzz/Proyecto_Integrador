package com.jmc.proyecto_integrador;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.*;
import java.util.Optional;

import com.jmc.proyecto_integrador.Admin;
import com.jmc.proyecto_integrador.conexion;
import com.jmc.proyecto_integrador.AgregarAdministrador;

public class Administradores {

    @FXML private TableView<Admin> tablaAdmin;
    @FXML private TableColumn<Admin,Integer> colId;
    @FXML private TableColumn<Admin,String> colEstado;
    @FXML private TableColumn<Admin,String> colNombre;
    @FXML private TableColumn<Admin,String> colCorreo;
    @FXML private ProgressIndicator loader;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;

    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));

        cargarAdmins();
    }

    public void cargarAdmins() {
        loader.setVisible(true);      // Muestra la animación
        tablaAdmin.setDisable(true);  // Bloquea la tabla mientras carga

        Task<ObservableList<Admin>> task = new Task<>() {
            @Override
            protected ObservableList<Admin> call() throws Exception {
                ObservableList<Admin> lista = FXCollections.observableArrayList();

                try (Connection con = conexion.getConnection()) {
                    String sql = "SELECT * FROM ADMINISTRADORES ORDER BY ID_ADMIN ASC";
                    PreparedStatement ps = con.prepareStatement(sql);
                    ResultSet rs = ps.executeQuery();

                    while (rs.next()) {
                        Admin admin = new Admin(
                                rs.getInt("ID_ADMIN"),
                                rs.getString("ESTADO"),
                                rs.getString("NOMBRE"),
                                rs.getString("CORREO"),
                                rs.getString("CONTRASEÑA")
                        );
                        lista.add(admin);
                    }
                }
                return lista;
            }
        };

        task.setOnSucceeded(e -> {
            tablaAdmin.setItems(task.getValue());
            loader.setVisible(false);  // Oculta la animación
            tablaAdmin.setDisable(false);
        });

        task.setOnFailed(e -> {
            loader.setVisible(false);
            tablaAdmin.setDisable(false);
            task.getException().printStackTrace();
        });

        new Thread(task).start();
    }

    @FXML
    private void eliminarAdmin() {
        Admin seleccionada = tablaAdmin.getSelectionModel().getSelectedItem();
        if (seleccionada == null) return;

        // Crear botones personalizados
        ButtonType btnEliminar = new ButtonType("Sí, eliminar", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancelar = new ButtonType("No", ButtonBar.ButtonData.CANCEL_CLOSE);

        // Crear alerta de confirmación
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Estás seguro de que quieres eliminar al administrador " + seleccionada.getNombre() + "?",
                btnEliminar, btnCancelar);
        alerta.setTitle("Confirmar eliminación");
        alerta.setHeaderText(null);

        // Mostrar alerta y esperar respuesta
        Optional<ButtonType> resultado = alerta.showAndWait();
        if (resultado.isPresent() && resultado.get() == btnEliminar) {
            String sql = "DELETE FROM ADMINISTRADORES WHERE id_admin = ?";

            try (Connection conn = conexion.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, seleccionada.getId());
                stmt.executeUpdate();
                cargarAdmins();

            } catch (SQLException | ClassNotFoundException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    protected void Administradores(ActionEvent event) {

        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Administradores.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);

            stage.setScene(scene);
            stage.setTitle("Compra y Renta de Almacenes");
            stage.show();
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    @FXML
    protected void Clientes(ActionEvent event) {

            try{
                FXMLLoader loader = new FXMLLoader(getClass().getResource("Clientes.fxml"));
                Parent root = loader.load();

                Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
                Scene scene = new Scene(root);

                stage.setScene(scene);
                stage.setTitle("Compra y Renta de Almacenes");
                stage.show();
            }catch(IOException e){
                e.printStackTrace();
            }
    }

    @FXML
    protected void Almacenes(ActionEvent event) {

        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Almacenes.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);

            stage.setScene(scene);
            stage.setTitle("Compra y Renta de Almacenes");
            stage.show();
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    @FXML
    protected void Pagos(ActionEvent event) {

        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Pagos.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);

            stage.setScene(scene);
            stage.setTitle("Compra y Renta de Almacenes");
            stage.show();
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    @FXML
    protected void Sede(ActionEvent event) {

        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Sede.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);

            stage.setScene(scene);
            stage.setTitle("Compra y Renta de Almacenes");
            stage.show();
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    @FXML
    private void abrirVentanaAgregarAdministrador() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AgregarAdministrador.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Añadir administrador");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);
            stage.showAndWait();

            cargarAdmins();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void abrirventanaModificarAdministrador() {
        Admin seleccionado = tablaAdmin.getSelectionModel().getSelectedItem();
        if (seleccionado == null) return;

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ModificarAdministrador.fxml"));
            Parent root = loader.load();

            // Obtener el controlador y pasarle el objeto seleccionado
            ModificarAdministrador controlador = loader.getController();
            controlador.setAdmin(seleccionado);

            Stage stage = new Stage();
            stage.setTitle("Modificar administrador");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);
            stage.showAndWait();

            // Recargar la tabla después de la modificación
            cargarAdmins();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    protected void cerrarSesion(ActionEvent event) {
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Login.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);

            stage.setScene(scene);
            stage.show();
        }catch(IOException e){
            e.printStackTrace();
        }
    }

}
