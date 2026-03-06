package com.example.controldepresencia.models;

import com.google.gson.annotations.SerializedName;

public class HorasExtraResponse {
    @SerializedName("total_horas_extra")
    private double totalHorasExtra;

    @SerializedName("conteo_registros")
    private int conteoRegistros;


    public double  getTotal_horas_extra() {
        return totalHorasExtra;
    }
}

