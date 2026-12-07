module com.proyecto_final {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.sql;

    opens com.proyecto_final to javafx.fxml;
    opens com.proyecto_final.controllers to javafx.fxml;
    opens com.proyecto_final.models to javafx.base;

    exports com.proyecto_final;
    exports com.proyecto_final.controllers;
    exports com.proyecto_final.models;
    exports com.proyecto_final.dao;
    exports com.proyecto_final.tools;
}
