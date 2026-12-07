package com.proyecto_final;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class App extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        setRoot("LoginView.fxml", "SISTEMA BANCARIO", 1120, 720);
        primaryStage.show();
    }

    public static void setRoot(String fxmlFileName, String title, double width, double height) throws Exception {
        String resourcePath = "/com/proyecto_final/resources/pages/" + fxmlFileName;
        URL fxmlUrl = App.class.getResource(resourcePath);
        if (fxmlUrl == null) {
            throw new IllegalStateException("No se encontró el recurso FXML: " + resourcePath);
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();

        Scene scene = new Scene(root, width, height);
        URL cssUrl = App.class.getResource("/com/proyecto_final/resources/css/bank-theme.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.setTitle(title);
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
