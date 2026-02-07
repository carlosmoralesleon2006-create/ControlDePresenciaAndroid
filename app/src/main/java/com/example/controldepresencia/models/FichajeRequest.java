package com.example.controldepresencia.models;

public class FichajeRequest {
    private double lat;
    private double lng;
    private String tipo;

    public FichajeRequest(double lat, double lng, String tipo) {
        this.lat = lat;
        this.lng = lng;
        this.tipo = tipo;
    }
}