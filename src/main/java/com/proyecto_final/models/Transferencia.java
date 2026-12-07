package com.proyecto_final.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transferencia {
    private int idTransferencia;
    private int idCuentaOrigen;
    private int idCuentaDestino;
    private String cuentaOrigenNum;
    private String cuentaDestinoNum;
    private BigDecimal monto;
    private LocalDateTime fechaTransferencia;
    private String concepto;
    private String estado;

    public Transferencia(int idTransferencia, int idCuentaOrigen, int idCuentaDestino,
                         String cuentaOrigenNum, String cuentaDestinoNum, BigDecimal monto,
                         LocalDateTime fechaTransferencia, String concepto, String estado) {
        this.idTransferencia = idTransferencia;
        this.idCuentaOrigen = idCuentaOrigen;
        this.idCuentaDestino = idCuentaDestino;
        this.cuentaOrigenNum = cuentaOrigenNum;
        this.cuentaDestinoNum = cuentaDestinoNum;
        this.monto = monto != null ? monto : BigDecimal.ZERO;
        this.fechaTransferencia = fechaTransferencia;
        this.concepto = concepto;
        this.estado = estado;
    }

    public int getIdTransferencia() { return idTransferencia; }
    public int getIdCuentaOrigen() { return idCuentaOrigen; }
    public int getIdCuentaDestino() { return idCuentaDestino; }
    public String getCuentaOrigenNum() { return cuentaOrigenNum; }
    public String getCuentaDestinoNum() { return cuentaDestinoNum; }
    public BigDecimal getMonto() { return monto; }
    public LocalDateTime getFechaTransferencia() { return fechaTransferencia; }
    public String getConcepto() { return concepto; }
    public String getEstado() { return estado; }
}
