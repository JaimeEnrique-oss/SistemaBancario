package com.proyecto_final.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Cuenta {
    private int idCuenta;
    private int idUsuario;
    private String numeroCuenta;
    private String tipoCuenta;
    private BigDecimal saldo;
    private LocalDateTime fechaApertura;
    private String estado;

    public Cuenta(int idCuenta, int idUsuario, String numeroCuenta, String tipoCuenta,
                  BigDecimal saldo, LocalDateTime fechaApertura, String estado) {
        this.idCuenta = idCuenta;
        this.idUsuario = idUsuario;
        this.numeroCuenta = numeroCuenta;
        this.tipoCuenta = tipoCuenta;
        this.saldo = saldo != null ? saldo : BigDecimal.ZERO;
        this.fechaApertura = fechaApertura;
        this.estado = estado;
    }

    public int getIdCuenta() { return idCuenta; }
    public int getIdUsuario() { return idUsuario; }
    public String getNumeroCuenta() { return numeroCuenta; }
    public String getTipoCuenta() { return tipoCuenta; }
    public BigDecimal getSaldo() { return saldo; }
    public LocalDateTime getFechaApertura() { return fechaApertura; }
    public String getEstado() { return estado; }
}
