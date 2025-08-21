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
import com.jmc.proyecto_integrador.Almacen;
import com.jmc.proyecto_integrador.conexion;
import com.jmc.proyecto_integrador.AgregarAlmacen;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class Almacenes {
    @FXML private TableView<Almacen> tablaAlmacen;
    @FXML private TableColumn<Almacen, Integer> colId;
    @FXML private TableColumn<Almacen, String> colEstado;
    @FXML private TableColumn<Almacen, Integer> colPrecio;
    @FXML private TableColumn<Almacen, String> colSede;
    @FXML private TableColumn<Almacen, String> colCliente;
    @FXML private ProgressIndicator loader;


    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colSede.setCellValueFactory(new PropertyValueFactory<>("sede"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("cliente"));

        cargarAlmacen();
    }

    public void cargarAlmacen() {
        loader.setVisible(true);      // Muestra la animación
        tablaAlmacen.setDisable(true);  // Bloquea la tabla mientras carga

        Task<ObservableList<Almacen>> task = new Task<>() {
            @Override
            protected ObservableList<Almacen> call() throws Exception {
                ObservableList<Almacen> lista = FXCollections.observableArrayList();

                try (Connection con = conexion.getConnection()) {
                    String sql = "SELECT * FROM ALMACENES ORDER BY ID_ALMACEN ASC";
                    PreparedStatement ps = con.prepareStatement(sql);
                    ResultSet rs = ps.executeQuery();

                    while (rs.next()) {
                        Almacen almacen = new Almacen(
                                rs.getString("id_almacen"),
                                rs.getString("ESTADO"),
                                rs.getInt("precio"),
                                rs.getString("SEDE"),
                                rs.getString("cliente")
                        );
                        lista.add(almacen);
                    }
                }
                return lista;
            }
        };

        task.setOnSucceeded(e -> {
            tablaAlmacen.setItems(task.getValue());
            loader.setVisible(false);  // Oculta la animación
            tablaAlmacen.setDisable(false);
        });

        task.setOnFailed(e -> {
            loader.setVisible(false);
            tablaAlmacen.setDisable(false);
            task.getException().printStackTrace();
        });

        new Thread(task).start();
    }

    @FXML
    private void eliminarAlmacen() {
        Almacen seleccionada = tablaAlmacen.getSelectionModel().getSelectedItem();
        if (seleccionada == null) return;

        // Crear botones personalizados
        ButtonType btnEliminar = new ButtonType("Sí, eliminar", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancelar = new ButtonType("No", ButtonBar.ButtonData.CANCEL_CLOSE);

        // Crear alerta de confirmación
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Estás seguro de que quieres eliminar el almacén " + seleccionada.getId() + "?",
                btnEliminar, btnCancelar);
        alerta.setTitle("Confirmar eliminación");
        alerta.setHeaderText(null);

        // Mostrar alerta y esperar respuesta
        Optional<ButtonType> resultado = alerta.showAndWait();
        if (resultado.isPresent() && resultado.get() == btnEliminar) {
            String sql = "DELETE FROM ALMACENES WHERE id_almacen = ?";

            try (Connection conn = conexion.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, seleccionada.getId());
                stmt.executeUpdate();
                cargarAlmacen();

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
    private void abrirVentanaAgregarAlmacen() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AgregarAlmacen.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Añadir Almacén");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);
            stage.showAndWait();
            cargarAlmacen();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void abrirventanaModificarAlmacen() {
        Almacen seleccionado = tablaAlmacen.getSelectionModel().getSelectedItem();
        if (seleccionado == null) return;

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ModificarAlmacen.fxml"));
            Parent root = loader.load();

            // Obtener el controlador y pasarle el objeto seleccionado
            ModificarAlmacen controlador = loader.getController();
            controlador.setAlmacen(seleccionado);

            Stage stage = new Stage();
            stage.setTitle("Modificar Almacen");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);
            stage.showAndWait();

            // Recargar la tabla después de la modificación
            cargarAlmacen();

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
