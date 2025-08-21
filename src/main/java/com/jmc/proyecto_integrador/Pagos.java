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

public class Pagos {

    @FXML TableView<Pago> tablaPagos;
    @FXML private TableColumn<Pago, Integer> colId;
    @FXML private TableColumn<Pago, String> colEstado;
    @FXML private TableColumn<Pago, Integer> colMonto;
    @FXML private TableColumn<Pago, String> colSede;
    @FXML private TableColumn<Pago, String> colCliente;
    @FXML private ProgressIndicator loader;


    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colMonto.setCellValueFactory(new PropertyValueFactory<>("monto"));
        colSede.setCellValueFactory(new PropertyValueFactory<>("sede"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("cliente"));

        cargarPagos();
    }

    public void cargarPagos() {
        loader.setVisible(true);      // Muestra la animación
        tablaPagos.setDisable(true);  // Bloquea la tabla mientras carga

        Task<ObservableList<Pago>> task = new Task<>() {
            @Override
            protected ObservableList<Pago> call() throws Exception {
                ObservableList<Pago> lista = FXCollections.observableArrayList();

                try (Connection con = conexion.getConnection()) {
                    String sql = "SELECT * FROM PAGOS ORDER BY ID_PAGO ASC";
                    PreparedStatement ps = con.prepareStatement(sql);
                    ResultSet rs = ps.executeQuery();

                    while (rs.next()) {
                        Pago pago = new Pago(
                                rs.getInt("id_pago"),
                                rs.getString("estado"),
                                rs.getInt("monto"),
                                rs.getString("sede"),
                                rs.getString("cliente")
                        );
                        lista.add(pago);
                    }
                }
                return lista;
            }
        };

        task.setOnSucceeded(e -> {
            tablaPagos.setItems(task.getValue());
            loader.setVisible(false);  // Oculta la animación
            tablaPagos.setDisable(false);
        });

        task.setOnFailed(e -> {
            loader.setVisible(false);
            tablaPagos.setDisable(false);
            task.getException().printStackTrace();
        });

        new Thread(task).start();
    }

    @FXML
    private void eliminarPago() {
        Pago seleccionada = tablaPagos.getSelectionModel().getSelectedItem();
        if (seleccionada == null) return;

        // Crear botones personalizados
        ButtonType btnEliminar = new ButtonType("Sí, eliminar", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancelar = new ButtonType("No", ButtonBar.ButtonData.CANCEL_CLOSE);

        // Crear alerta de confirmación
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Estás seguro de que quieres eliminar el pago de " + seleccionada.getMonto() + "?",
                btnEliminar, btnCancelar);
        alerta.setTitle("Confirmar eliminación");
        alerta.setHeaderText(null);

        // Mostrar alerta y esperar respuesta
        Optional<ButtonType> resultado = alerta.showAndWait();
        if (resultado.isPresent() && resultado.get() == btnEliminar) {
            String sql = "DELETE FROM PAGOS WHERE id_pago = ?";

            try (Connection conn = conexion.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, seleccionada.getId());
                stmt.executeUpdate();
                cargarPagos();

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
    private void abrirVentanaAgregarPagos() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AgregarPago.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Añadir Pago");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);
            stage.showAndWait();
            cargarPagos();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void abrirVentanaModificarPagos() {
        Pago seleccionado = tablaPagos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) return;

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ModificarPago.fxml"));
            Parent root = loader.load();

            // Obtener el controlador y pasarle el objeto seleccionado
            ModificarPago controlador = loader.getController();
            controlador.setPago(seleccionado);

            Stage stage = new Stage();
            stage.setTitle("Modificar Pago");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);
            stage.showAndWait();

            // Recargar la tabla después de la modificación
            cargarPagos();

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
