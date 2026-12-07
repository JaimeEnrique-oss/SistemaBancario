package com.proyecto_final.controllers;

import com.proyecto_final.App;
import com.proyecto_final.dao.BancoDao;
import com.proyecto_final.models.Cuenta;
import com.proyecto_final.models.Deposito;
import com.proyecto_final.models.Transferencia;
import com.proyecto_final.models.Usuario;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ClienteDashboardController {

    @FXML private Label lblTitular;
    @FXML private Label lblNumeroCuenta;
    @FXML private Label lblTipoCuenta;
    @FXML private Label lblSaldo;
    @FXML private Label lblEstadoOperacion;
    @FXML private Label lblCodigoGenerado;

    @FXML private TextField txtDepMonto;
    @FXML private ComboBox<String> cmbDepMetodo;
    @FXML private TextField txtDepReferencia;

    @FXML private TextField txtTrDestino;
    @FXML private TextField txtTrMonto;
    @FXML private TextField txtTrConcepto;
    @FXML private TextField txtTrCodigo;

    @FXML private TableView<Deposito> tblDepositos;
    @FXML private TableColumn<Deposito, String> colDepFecha;
    @FXML private TableColumn<Deposito, String> colDepMetodo;
    @FXML private TableColumn<Deposito, String> colDepReferencia;
    @FXML private TableColumn<Deposito, String> colDepMonto;
    @FXML private TableColumn<Deposito, String> colDepEstado;

    @FXML private TableView<Transferencia> tblTransferencias;
    @FXML private TableColumn<Transferencia, String> colTrFecha;
    @FXML private TableColumn<Transferencia, String> colTrOrigen;
    @FXML private TableColumn<Transferencia, String> colTrDestino;
    @FXML private TableColumn<Transferencia, String> colTrConcepto;
    @FXML private TableColumn<Transferencia, String> colTrMonto;
    @FXML private TableColumn<Transferencia, String> colTrEstado;

    private final BancoDao bancoDao = new BancoDao();
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private Usuario usuarioActual;
    private Cuenta cuentaActual;

    @FXML
    public void initialize() {
        cmbDepMetodo.setItems(FXCollections.observableArrayList("EFECTIVO", "TRANSFERENCIA", "SPEI", "TARJETA"));
        cmbDepMetodo.setValue("EFECTIVO");

        configurarTablas();
    }

    public void initData(Usuario usuario) {
        this.usuarioActual = usuario;
        lblTitular.setText("Cliente: " + usuario.getNombreCompleto() + " (" + usuario.getCorreo() + ")");
        refrescarDatos();
    }

    private void configurarTablas() {
        colDepFecha.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getFechaDeposito() != null ? d.getValue().getFechaDeposito().format(fmt) : ""
        ));
        colDepMetodo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getMetodoPago() != null ? d.getValue().getMetodoPago() : ""
        ));
        colDepReferencia.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getReferencia() != null ? d.getValue().getReferencia() : ""
        ));
        colDepMonto.setCellValueFactory(d -> new SimpleStringProperty(
                String.format("$%.2f", d.getValue().getMonto() != null ? d.getValue().getMonto() : BigDecimal.ZERO)
        ));
        colDepEstado.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getEstado() != null ? d.getValue().getEstado() : ""
        ));

        colTrFecha.setCellValueFactory(t -> new SimpleStringProperty(
                t.getValue().getFechaTransferencia() != null ? t.getValue().getFechaTransferencia().format(fmt) : ""
        ));
        colTrOrigen.setCellValueFactory(t -> new SimpleStringProperty(
                t.getValue().getCuentaOrigenNum() != null ? t.getValue().getCuentaOrigenNum() : ""
        ));
        colTrDestino.setCellValueFactory(t -> new SimpleStringProperty(
                t.getValue().getCuentaDestinoNum() != null ? t.getValue().getCuentaDestinoNum() : ""
        ));
        colTrConcepto.setCellValueFactory(t -> new SimpleStringProperty(
                t.getValue().getConcepto() != null ? t.getValue().getConcepto() : ""
        ));
        colTrMonto.setCellValueFactory(t -> new SimpleStringProperty(
                String.format("$%.2f", t.getValue().getMonto() != null ? t.getValue().getMonto() : BigDecimal.ZERO)
        ));
        colTrEstado.setCellValueFactory(t -> new SimpleStringProperty(
                t.getValue().getEstado() != null ? t.getValue().getEstado() : ""
        ));
    }

    @FXML
    public void refrescarDatos() {
        if (usuarioActual == null) return;
        try {
            cuentaActual = bancoDao.obtenerCuentaPorUsuario(usuarioActual.getIdUsuario());
            if (cuentaActual != null) {
                lblNumeroCuenta.setText(cuentaActual.getNumeroCuenta());
                lblTipoCuenta.setText(cuentaActual.getTipoCuenta());
                lblSaldo.setText(String.format("$%.2f", cuentaActual.getSaldo()));

                List<Transferencia> transferencias = bancoDao.obtenerTransferenciasPorCuenta(cuentaActual.getIdCuenta());
                tblTransferencias.setItems(FXCollections.observableArrayList(transferencias));
            } else {
                lblNumeroCuenta.setText("Sin cuenta");
                lblTipoCuenta.setText("-");
                lblSaldo.setText("$0.00");
                tblTransferencias.setItems(FXCollections.observableArrayList());
            }

            List<Deposito> depositos = bancoDao.obtenerDepositosPorUsuario(usuarioActual.getIdUsuario());
            tblDepositos.setItems(FXCollections.observableArrayList(depositos));
        } catch (Exception ex) {
            ex.printStackTrace();
            mostrarError("Error al cargar datos de cuenta: " + ex.getMessage());
        }
    }

    @FXML
    private void abrirDeposito() {
        try {
            BigDecimal monto = new BigDecimal(txtDepMonto.getText().trim());
            String metodo = cmbDepMetodo.getValue();
            String ref = txtDepReferencia.getText();
            bancoDao.realizarDeposito(
                    usuarioActual.getIdUsuario(),
                    null,
                    monto,
                    metodo != null ? metodo : "EFECTIVO",
                    ref != null && !ref.isBlank() ? ref.trim() : "DEP"
            );
            txtDepMonto.clear();
            txtDepReferencia.clear();
            mostrarExito("Depósito realizado con éxito.");
            refrescarDatos();
        } catch (NumberFormatException nfe) {
            mostrarError("Ingresa un monto válido para el depósito.");
        } catch (Exception ex) {
            ex.printStackTrace();
            mostrarError("Error en depósito: " + ex.getMessage());
        }
    }

    @FXML
    private void generarCodigoTransferencia() {
        try {
            String codigo = bancoDao.generarCodigoParaUsuario(usuarioActual.getIdUsuario(), "TRANSFERENCIA");
            lblCodigoGenerado.setText("Código generado: " + codigo);
            txtTrCodigo.setText(codigo);
            mostrarExito("Código de verificación generado (vigente 10 min).");
        } catch (Exception ex) {
            ex.printStackTrace();
            mostrarError("No se pudo generar el código: " + ex.getMessage());
        }
    }

    @FXML
    private void abrirTransferencia() {
        if (cuentaActual == null) {
            mostrarError("No tienes una cuenta activa para transferir.");
            return;
        }
        String destino = txtTrDestino.getText();
        String concepto = txtTrConcepto.getText();
        String codigo = txtTrCodigo.getText();

        if (destino == null || destino.isBlank()) {
            mostrarError("Ingresa el número de cuenta destino.");
            return;
        }
        if (codigo == null || codigo.isBlank()) {
            mostrarError("Genera e ingresa el código de verificación.");
            return;
        }

        try {
            BigDecimal monto = new BigDecimal(txtTrMonto.getText().trim());
            boolean valido = bancoDao.validarYConsumirCodigo(usuarioActual.getIdUsuario(), codigo, "TRANSFERENCIA");
            if (!valido) {
                mostrarError("El código es inválido o ya expiró.");
                return;
            }

            bancoDao.realizarTransferencia(
                    cuentaActual.getIdCuenta(),
                    destino.trim(),
                    monto,
                    concepto != null && !concepto.isBlank() ? concepto.trim() : "TRANSFERENCIA"
            );

            txtTrDestino.clear();
            txtTrMonto.clear();
            txtTrConcepto.clear();
            txtTrCodigo.clear();
            lblCodigoGenerado.setText("");
            mostrarExito("Transferencia completada correctamente.");
            refrescarDatos();
        } catch (NumberFormatException nfe) {
            mostrarError("Ingresa un monto válido para transferir.");
        } catch (Exception ex) {
            ex.printStackTrace();
            mostrarError("Error en transferencia: " + ex.getMessage());
        }
    }

    @FXML
    private void cerrarSesion() {
        try {
            App.setRoot("LoginView.fxml", "SISTEMA BANCARIO", 1120, 720);
        } catch (Exception ex) {
            ex.printStackTrace();
            mostrarError("Error al regresar al login: " + ex.getMessage());
        }
    }

    private void mostrarExito(String msg) {
        lblEstadoOperacion.setStyle("-fx-text-fill: #15803d;");
        lblEstadoOperacion.setText(msg);
    }

    private void mostrarError(String msg) {
        lblEstadoOperacion.setStyle("-fx-text-fill: #dc2626;");
        lblEstadoOperacion.setText(msg);
    }
}
