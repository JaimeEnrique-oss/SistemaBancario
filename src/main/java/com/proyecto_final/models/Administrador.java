package com.proyecto_final.models;

public class Administrador {
    private int idAdministrador;
    private String nombre;
    private String apellido;
    private String correo;
    private String telefono;
    private String estado;

    public Administrador(int idAdministrador, String nombre, String apellido,
                         String correo, String telefono, String estado) {
        this.idAdministrador = idAdministrador;
        this.nombre = nombre;
        this.apellido = apellido;
        this.correo = correo;
        this.telefono = telefono;
        this.estado = estado;
    }

    public int getIdAdministrador() { return idAdministrador; }
    public String getNombre() { return nombre; }
    public String getApellido() { return apellido; }
    public String getNombreCompleto() {
        return (nombre != null ? nombre : "") + " " + (apellido != null ? apellido : "");
    }
    public String getCorreo() { return correo; }
    public String getTelefono() { return telefono; }
    public String getEstado() { return estado; }
}
