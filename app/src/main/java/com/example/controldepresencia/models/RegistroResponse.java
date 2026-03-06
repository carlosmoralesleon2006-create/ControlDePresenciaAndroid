package com.example.controldepresencia.models;

import com.google.gson.annotations.SerializedName;

public class RegistroResponse {
    private int id;

    @SerializedName("nombre")
    private String nombre_completo;

    @SerializedName("nif")
    private String nif;

    @SerializedName("entrada")
    private String hora_entrada;

    @SerializedName("salida")
    private String hora_salida;

    @SerializedName("extra")
    private double horas_extra;

    // Getters
    public String getNombreCompleto() { return nombre_completo; }
    public String getNif() { return nif; }
    public String getHoraEntrada() { return hora_entrada; }
    public String getHoraSalida() { return hora_salida; }
    public double getHorasExtra() { return horas_extra; }
}