package com.jmc.proyecto_integrador;

public class Sedes {
    private String Nombre;
    private int sede;
    private String clave;

    public Sedes(String nombre, int sede, String clave) {
        Nombre = nombre;
        this.sede = sede;
        this.clave = clave;
    }

    public String getNombre() {
        return Nombre;
    }

    public void setNombre(String nombre) {
        Nombre = nombre;
    }

    public int getSede() {
        return sede;
    }

    public void setSede(int sede) {
        this.sede = sede;
    }

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }
}
