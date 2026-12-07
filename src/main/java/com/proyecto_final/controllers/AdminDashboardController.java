package com.proyecto_final.controllers;

import com.proyecto_final.App;
import com.proyecto_final.dao.BancoDao;
import com.proyecto_final.models.Administrador;
import com.proyecto_final.models.Deposito;
import com.proyecto_final.models.Usuario;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AdminDashboardController {

    @FXML private Label lblAdminInfo;
    @FXML private Label lblAdminEstado;

    @FXML private TextField txtAdmIdUsuario;
    @FXML private TextField txtAdmMonto;
    @FXML private ComboBox<String> cmbAdmMetodo;
    @FXML private TextField txtAdmReferencia;

    @FXML private TableView<Usuario> tblUsuarios;
    @FXML private TableColumn<Usuario, String> colUsrId;
    @FXML private TableColumn<Usuario, String> colUsrNombre;
    @FXML private TableColumn<Usuario, String> colUsrCorreo;
    @FXML private TableColumn<Usuario, String> colUsrTelefono;
    @FXML private TableColumn<Usuario, String> colUsrDireccion;

    @FXML private TableView<Deposito> tblAdminDepositos;
    @FXML private TableColumn<Deposito, String> colAdmDepId;
    @FXML private TableColumn<Deposito, String> colAdmDepUsuario;
    @FXML private TableColumn<Deposito, String> colAdmDepFecha;
    @FXML private TableColumn<Deposito, String> colAdmDepMetodo;
    @FXML private TableColumn<Deposito, String> colAdmDepMonto;
    @FXML private TableColumn<Deposito, String> colAdmDepEstado;

    private final BancoDao bancoDao = new BancoDao();
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private Administrador adminActual;

    @FXML
    public void initialize() {
        cmbAdmMetodo.setItems(FXCollections.observableArrayList("EFECTIVO", "TRANSFERENCIA", "SPEI", "VENTANILLA"));
        cmbAdmMetodo.setValue("VENTANILLA");
        configurarTablas();
    }

    public void initData(Administrador admin) {
        this.adminActual = admin;
        lblAdminInfo.setText("Administrador: " + admin.getNombreCompleto() + " (" + admin.getCorreo() + ")");
        refrescarPanel();
    }

    private void configurarTablas() {
        colUsrId.setCellValueFactory(u -> new SimpleStringProperty(String.valueOf(u.getValue().getIdUsuario())));
        colUsrNombre.setCellValueFactory(u -> new SimpleStringProperty(u.getValue().getNombreCompleto()));
        colUsrCorreo.setCellValueFactory(u -> new SimpleStringProperty(u.getValue().getCorreo()));
        colUsrTelefono.setCellValueFactory(u -> new SimpleStringProperty(u.getValue().getTelefono()));
        colUsrDireccion.setCellValueFactory(u -> new SimpleStringProperty(u.getValue().getDireccion()));

        colAdmDepId.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getIdDeposito())));
        colAdmDepUsuario.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getIdUsuario())));
        colAdmDepFecha.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getFechaDeposito() != null ? d.getValue().getFechaDeposito().format(fmt) : ""
        ));
        colAdmDepMetodo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMetodoPago()));
        colAdmDepMonto.setCellValueFactory(d -> new SimpleStringProperty(String.format("$%.2f", d.getValue().getMonto())));
        colAdmDepEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
    }

    @FXML
    public void refrescarPanel() {
        try {
            List<Usuario> usuarios = bancoDao.listarUsuarios();
            tblUsuarios.setItems(FXCollections.observableArrayList(usuarios));

            List<Deposito> depositos = bancoDao.listarTodosDepositos();
            tblAdminDepositos.setItems(FXCollections.observableArrayList(depositos));
        } catch (Exception ex) {
            ex.printStackTrace();
            lblAdminEstado.setStyle("-fx-text-fill: #dc2626;");
            lblAdminEstado.setText("Error al cargar datos: " + ex.getMessage());
        }
    }

    @FXML
    private void registrarDepositoAdmin() {
        try {
            int idUsuario = Integer.parseInt(txtAdmIdUsuario.getText().trim());
            BigDecimal monto = new BigDecimal(txtAdmMonto.getText().trim());
            String metodo = cmbAdmMetodo.getValue();
            String ref = txtAdmReferencia.getText();
            Integer idAdm = adminActual != null ? adminActual.getIdAdministrador() : null;

            bancoDao.realizarDeposito(
                    idUsuario,
                    idAdm,
                    monto,
                    metodo != null ? metodo : "VENTANILLA",
                    ref != null && !ref.isBlank() ? ref.trim() : "DEP-ADMIN"
            );

            txtAdmIdUsuario.clear();
            txtAdmMonto.clear();
            txtAdmReferencia.clear();
            lblAdminEstado.setStyle("-fx-text-fill: #15803d;");
            lblAdminEstado.setText("Depósito administrativo registrado correctamente.");
            refrescarPanel();
        } catch (NumberFormatException nfe) {
            lblAdminEstado.setStyle("-fx-text-fill: #dc2626;");
            lblAdminEstado.setText("Revisa que el ID de usuario y el monto sean numéricos.");
        } catch (Exception ex) {
            ex.printStackTrace();
            lblAdminEstado.setStyle("-fx-text-fill: #dc2626;");
            lblAdminEstado.setText("Error al registrar depósito: " + ex.getMessage());
        }
    }

    @FXML
    private void cerrarSesion() {
        try {
            App.setRoot("LoginView.fxml", "SISTEMA BANCARIO", 1120, 720);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
