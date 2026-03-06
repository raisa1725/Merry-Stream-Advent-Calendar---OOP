module com.example.merrystream {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.merrystream.gui to javafx.fxml;
    exports com.example.merrystream.gui;
    exports com.example.merrystream.services;
}