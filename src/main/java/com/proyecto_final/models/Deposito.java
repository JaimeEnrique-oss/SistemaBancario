package com.proyecto_final.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Deposito {
    private int idDeposito;
    private int idUsuario;
    private Integer idAdministrador;
    private BigDecimal monto;
    private LocalDateTime fechaDeposito;
    private String metodoPago;
    private String referencia;
    private String estado;

    public Deposito(int idDeposito, int idUsuario, Integer idAdministrador, BigDecimal monto,
                    LocalDateTime fechaDeposito, String metodoPago, String referencia, String estado) {
        this.idDeposito = idDeposito;
        this.idUsuario = idUsuario;
        this.idAdministrador = idAdministrador;
        this.monto = monto != null ? monto : BigDecimal.ZERO;
        this.fechaDeposito = fechaDeposito;
        this.metodoPago = metodoPago;
        this.referencia = referencia;
        this.estado = estado;
    }

    public int getIdDeposito() { return idDeposito; }
    public int getIdUsuario() { return idUsuario; }
    public Integer getIdAdministrador() { return idAdministrador; }
    public BigDecimal getMonto() { return monto; }
    public LocalDateTime getFechaDeposito() { return fechaDeposito; }
    public String getMetodoPago() { return metodoPago; }
    public String getReferencia() { return referencia; }
    public String getEstado() { return estado; }
}
