package com.example.controldepresencia.models;

public class Empleado {
    private int id;
    private String nombre;
    private String apellidos;
    private String nif;

    // Constructor
    public Empleado(int id, String nombre, String apellidos, String nif) {
        this.id = id;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.nif = nif;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getApellidos() { return apellidos; }
    public String getNif() { return nif; }

    public String getNombreCompleto() {
        return nombre + " " + apellidos;
    }
}