package com.proyecto_final.controllers;

import com.proyecto_final.App;
import com.proyecto_final.dao.BancoDao;
import com.proyecto_final.models.Administrador;
import com.proyecto_final.models.Usuario;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;

import java.net.URL;

public class LoginController {

    @FXML private TextField txtLoginCorreo;
    @FXML private PasswordField txtLoginPassword;
    @FXML private ComboBox<String> cmbRol;
    @FXML private Label lblLoginEstado;

    @FXML private TextField txtRegNombre;
    @FXML private TextField txtRegApellido;
    @FXML private TextField txtRegCorreo;
    @FXML private TextField txtRegTelefono;
    @FXML private PasswordField txtRegPassword;
    @FXML private TextField txtRegDireccion;
    @FXML private ComboBox<String> cmbTipoCuenta;
    @FXML private Label lblRegEstado;

    private final BancoDao bancoDao = new BancoDao();

    @FXML
    public void initialize() {
        cmbRol.setItems(FXCollections.observableArrayList("USER", "ADMIN"));
        cmbRol.setValue("USER");

        cmbTipoCuenta.setItems(FXCollections.observableArrayList("AHORRO", "CORRIENTE", "NOMINA"));
        cmbTipoCuenta.setValue("AHORRO");
    }

    @FXML
    private void handleLogin() {
        lblLoginEstado.setText("");
        String correo = txtLoginCorreo.getText();
        String pass = txtLoginPassword.getText();
        String rol = cmbRol.getValue();

        if (correo == null || correo.isBlank() || pass == null || pass.isBlank()) {
            lblLoginEstado.setText("Ingresa correo y contraseña.");
            return;
        }

        try {
            if ("ADMIN".equalsIgnoreCase(rol)) {
                Administrador admin = bancoDao.loginAdministrador(correo, pass);
                if (admin == null) {
                    lblLoginEstado.setText("Credenciales de administrador inválidas.");
                    return;
                }
                abrirVistaAdmin(admin);
            } else {
                Usuario usuario = bancoDao.loginUsuario(correo, pass);
                if (usuario == null) {
                    lblLoginEstado.setText("Credenciales de usuario inválidas.");
                    return;
                }
                abrirVistaCliente(usuario);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            lblLoginEstado.setText("Error al iniciar sesión: " + ex.getMessage());
        }
    }

    @FXML
    private void handleRegistro() {
        lblRegEstado.setText("");
        String nombre = txtRegNombre.getText();
        String apellido = txtRegApellido.getText();
        String correo = txtRegCorreo.getText();
        String telefono = txtRegTelefono.getText();
        String pass = txtRegPassword.getText();
        String direccion = txtRegDireccion.getText();
        String tipoCuenta = cmbTipoCuenta.getValue();

        if (nombre == null || nombre.isBlank() ||
            apellido == null || apellido.isBlank() ||
            correo == null || correo.isBlank() ||
            pass == null || pass.isBlank()) {
            lblRegEstado.setText("Completa nombre, apellido, correo y contraseña.");
            return;
        }

        try {
            String numCuenta = bancoDao.registrarUsuarioConCuenta(
                    nombre, apellido, correo,
                    telefono != null ? telefono : "",
                    pass,
                    direccion != null ? direccion : "",
                    tipoCuenta != null ? tipoCuenta : "AHORRO"
            );
            lblRegEstado.setStyle("-fx-text-fill: #15803d;");
            lblRegEstado.setText("Registro exitoso. Cuenta creada: " + numCuenta);
            limpiarCamposRegistro();
        } catch (Exception ex) {
            ex.printStackTrace();
            lblRegEstado.setStyle("-fx-text-fill: #dc2626;");
            lblRegEstado.setText("Error al registrar: " + ex.getMessage());
        }
    }

    private void abrirVistaCliente(Usuario usuario) throws Exception {
        URL fxmlUrl = App.class.getResource("/com/proyecto_final/resources/pages/ClienteDashboardView.fxml");
        if (fxmlUrl == null) {
            throw new IllegalStateException("No se encontró ClienteDashboardView.fxml");
        }
        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();

        ClienteDashboardController controller = loader.getController();
        controller.initData(usuario);

        Scene scene = new Scene(root, 1200, 760);
        URL cssUrl = App.class.getResource("/com/proyecto_final/resources/css/bank-theme.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
        App.getPrimaryStage().setTitle("SISTEMA BANCARIO Panel de Cliente");
        App.getPrimaryStage().setScene(scene);
        App.getPrimaryStage().centerOnScreen();
    }

    private void abrirVistaAdmin(Administrador admin) throws Exception {
        URL fxmlUrl = App.class.getResource("/com/proyecto_final/resources/pages/AdminDashboardView.fxml");
        if (fxmlUrl == null) {
            throw new IllegalStateException("No se encontró AdminDashboardView.fxml");
        }
        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();

        AdminDashboardController controller = loader.getController();
        controller.initData(admin);

        Scene scene = new Scene(root, 1200, 760);
        URL cssUrl = App.class.getResource("/com/proyecto_final/resources/css/bank-theme.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
        App.getPrimaryStage().setTitle("SISTEMA BANCARIO Panel Administrativo");
        App.getPrimaryStage().setScene(scene);
        App.getPrimaryStage().centerOnScreen();
    }

    private void limpiarCamposRegistro() {
        txtRegNombre.clear();
        txtRegApellido.clear();
        txtRegCorreo.clear();
        txtRegTelefono.clear();
        txtRegPassword.clear();
        txtRegDireccion.clear();
    }
}
