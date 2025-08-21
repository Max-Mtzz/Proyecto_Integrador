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
import com.jmc.proyecto_integrador.conexion;
import com.jmc.proyecto_integrador.Client;
import com.jmc.proyecto_integrador.AgregarCliente;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class Clientes {

    @FXML private TableView<Client> tablaCliente;
    @FXML private TableColumn<Client, Integer> colId;
    @FXML private TableColumn<Client, String> colNombre;
    @FXML private TableColumn<Client, String> colCorreo;
    @FXML private TableColumn<Client, String> colTelefono;
    @FXML private ProgressIndicator loader;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;

    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));

        cargarClientes();
    }

    public void cargarClientes() {
        loader.setVisible(true);      // Muestra la animación
        tablaCliente.setDisable(true);  // Bloquea la tabla mientras carga

        Task<ObservableList<Client>> task = new Task<>() {
            @Override
            protected ObservableList<Client> call() throws Exception {
                ObservableList<Client> lista = FXCollections.observableArrayList();

                try (Connection con = conexion.getConnection()) {
                    String sql = "SELECT * FROM CLIENTES ORDER BY ID_CLIENTE ASC";
                    PreparedStatement ps = con.prepareStatement(sql);
                    ResultSet rs = ps.executeQuery();

                    while (rs.next()) {
                        Client cliente = new Client(
                                rs.getInt("id_cliente"),
                                rs.getString("nombre"),
                                rs.getString("correo"),
                                rs.getString("telefono")
                        );
                        lista.add(cliente);
                    }
                }
                return lista;
            }
        };

        task.setOnSucceeded(e -> {
            tablaCliente.setItems(task.getValue());
            loader.setVisible(false);  // Oculta la animación
            tablaCliente.setDisable(false);
        });

        task.setOnFailed(e -> {
            loader.setVisible(false);
            tablaCliente.setDisable(false);
            task.getException().printStackTrace();
        });

        new Thread(task).start();
    }

    @FXML
    private void eliminarCliente() {
        Client seleccionada = tablaCliente.getSelectionModel().getSelectedItem();
        if (seleccionada == null) return;

        // Crear botones personalizados
        ButtonType btnEliminar = new ButtonType("Sí, eliminar", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancelar = new ButtonType("No", ButtonBar.ButtonData.CANCEL_CLOSE);

        // Crear alerta de confirmación
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Estás seguro de que quieres eliminar al cliente " + seleccionada.getNombre() + "?",
                btnEliminar, btnCancelar);
        alerta.setTitle("Confirmar eliminación");
        alerta.setHeaderText(null);

        // Mostrar alerta y esperar respuesta
        Optional<ButtonType> resultado = alerta.showAndWait();
        if (resultado.isPresent() && resultado.get() == btnEliminar) {
            String sql = "DELETE FROM CLIENTES WHERE id_cliente = ?";

            try (Connection conn = conexion.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, seleccionada.getId());
                stmt.executeUpdate();
                cargarClientes();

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
    private void abrirVentanaAgregarCliente() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AgregarCliente.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Añadir Cliente");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);
            stage.showAndWait();
            cargarClientes();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void abrirventanaModificarCliente() {
        Client seleccionado = tablaCliente.getSelectionModel().getSelectedItem();
        if (seleccionado == null) return;

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ModificarCliente.fxml"));
            Parent root = loader.load();

            // Obtener el controlador y pasarle el objeto seleccionado
            ModificarCliente controlador = loader.getController();
            controlador.setCliente(seleccionado);

            Stage stage = new Stage();
            stage.setTitle("Modificar Cliente");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);
            stage.showAndWait();

            // Recargar la tabla después de la modificación
            cargarClientes();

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
