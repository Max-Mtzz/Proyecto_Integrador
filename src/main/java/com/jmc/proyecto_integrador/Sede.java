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
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class Sede {
    @FXML private TableView<Sedes> tablaSede;
    @FXML private TableColumn<Sedes, Integer> colNombre;
    @FXML private TableColumn<Sedes, String> colSede;
    @FXML private TableColumn<Sedes, Integer> colClave;
    @FXML private ProgressIndicator loader;


    public void initialize() {
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colSede.setCellValueFactory(new PropertyValueFactory<>("sede"));
        colClave.setCellValueFactory(new PropertyValueFactory<>("clave"));

        cargarSede();
    }

    public void cargarSede() {
        loader.setVisible(true);      // Muestra la animación
        tablaSede.setDisable(true);  // Bloquea la tabla mientras carga

        Task<ObservableList<Sedes>> task = new Task<>() {
            @Override
            protected ObservableList<Sedes> call() throws Exception {
                ObservableList<Sedes> lista = FXCollections.observableArrayList();

                try (Connection con = conexion.getConnection()) {
                    String sql = "SELECT * FROM SEDE ORDER BY SEDE ASC";
                    PreparedStatement ps = con.prepareStatement(sql);
                    ResultSet rs = ps.executeQuery();

                    while (rs.next()) {
                        Sedes sede = new Sedes(
                                rs.getString("nombre"),
                                rs.getInt("sede"),
                                rs.getString("clave")
                        );
                        lista.add(sede);
                    }
                }
                return lista;
            }
        };

        task.setOnSucceeded(e -> {
            tablaSede.setItems(task.getValue());
            loader.setVisible(false);  // Oculta la animación
            tablaSede.setDisable(false);
        });

        task.setOnFailed(e -> {
            loader.setVisible(false);
            tablaSede.setDisable(false);
            task.getException().printStackTrace();
        });

        new Thread(task).start();
    }

    @FXML
    private void eliminarSede() {
        Sedes seleccionada = tablaSede.getSelectionModel().getSelectedItem();
        if (seleccionada == null) return;

        // Crear botones personalizados
        ButtonType btnEliminar = new ButtonType("Sí, eliminar", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancelar = new ButtonType("No", ButtonBar.ButtonData.CANCEL_CLOSE);

        // Crear alerta de confirmación
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Estás seguro de que quieres eliminar la sede " + seleccionada.getSede() + "?",
                btnEliminar, btnCancelar);
        alerta.setTitle("Confirmar eliminación");
        alerta.setHeaderText(null);

        // Mostrar alerta y esperar respuesta
        Optional<ButtonType> resultado = alerta.showAndWait();
        if (resultado.isPresent() && resultado.get() == btnEliminar) {
            String sql = "DELETE FROM SEDE WHERE sede = ?";

            try (Connection conn = conexion.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, seleccionada.getSede());
                stmt.executeUpdate();
                cargarSede();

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
    protected void Admin_Clientes(ActionEvent event) {

        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Admin_Clientes.fxml"));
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
    protected void Admin_Almacenes(ActionEvent event) {

        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Admin_Almacenes.fxml"));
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
    protected void Admin_Pagos(ActionEvent event) {

        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Admin_Pagos.fxml"));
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
    private void abrirVentanaAgregarSede() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AgregarSede.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Añadir Sede");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);
            stage.showAndWait();
            cargarSede();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void abrirventanaModificarSede() {
        Sedes seleccionado = tablaSede.getSelectionModel().getSelectedItem();
        if (seleccionado == null) return;

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ModificarSede.fxml"));
            Parent root = loader.load();

            // Obtener el controlador y pasarle el objeto seleccionado
            ModificarSede controlador = loader.getController();
            controlador.setSede(seleccionado);

            Stage stage = new Stage();
            stage.setTitle("Modificar Sede");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);
            stage.showAndWait();

            // Recargar la tabla después de la modificación
            cargarSede();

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
