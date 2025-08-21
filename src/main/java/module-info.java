module com.jmc.proyecto_integrador {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires org.kordamp.bootstrapfx.core;

    opens com.jmc.proyecto_integrador to javafx.fxml;
    exports com.jmc.proyecto_integrador;
}