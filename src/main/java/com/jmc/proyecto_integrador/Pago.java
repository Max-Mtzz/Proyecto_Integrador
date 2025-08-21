package com.jmc.proyecto_integrador;

public class Pago {
    private int id;
    private String estado;
    private int monto;
    private String sede;
    private String cliente;

    public Pago(int id, String estado, int monto, String sede, String cliente) {
        this.id = id;
        this.estado = estado;
        this.monto = monto;
        this.sede = sede;
        this.cliente = cliente;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public int getMonto() {
        return monto;
    }

    public void setMonto(int monto) {
        this.monto = monto;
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
