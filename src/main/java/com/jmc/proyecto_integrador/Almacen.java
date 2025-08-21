package com.jmc.proyecto_integrador;

public class Almacen {
        private String id;
    private String estado;
    private int precio;
    private String sede;
    private String cliente;

    public Almacen(String id, String estado, int precio, String sede, String cliente) {
        this.id = id;
        this.estado = estado;
        this.precio = precio;
        this.sede = sede;
        this.cliente = cliente;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public int getPrecio() {
        return precio;
    }

    public void setPrecio(int precio) {
        this.precio = precio;
    }

    public String getSede() {
        return sede;
    }

    public void setSede(String sede) {
        this.sede = sede;
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }
}
