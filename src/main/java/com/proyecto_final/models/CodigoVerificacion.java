package com.proyecto_final.models;

import java.time.LocalDateTime;

public class CodigoVerificacion {
    private int idCodigo;
    private int idUsuario;
    private String codigo;
    private String tipoCodigo;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaExpiracion;
    private String estado;

    public CodigoVerificacion(int idCodigo, int idUsuario, String codigo, String tipoCodigo,
                              LocalDateTime fechaCreacion, LocalDateTime fechaExpiracion, String estado) {
        this.idCodigo = idCodigo;
        this.idUsuario = idUsuario;
        this.codigo = codigo;
        this.tipoCodigo = tipoCodigo;
        this.fechaCreacion = fechaCreacion;
        this.fechaExpiracion = fechaExpiracion;
        this.estado = estado;
    }

    public int getIdCodigo() { return idCodigo; }
    public int getIdUsuario() { return idUsuario; }
    public String getCodigo() { return codigo; }
    public String getTipoCodigo() { return tipoCodigo; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public LocalDateTime getFechaExpiracion() { return fechaExpiracion; }
    public String getEstado() { return estado; }
}
