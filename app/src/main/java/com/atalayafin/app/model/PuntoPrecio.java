package com.atalayafin.app.model;

// Un punto del grafico de evolucion: un precio en una fecha (milisegundos UTC).

public class PuntoPrecio {

    private final long fecha;
    private final double precio;

    public PuntoPrecio(long fecha, double precio) {
        this.fecha = fecha;
        this.precio = precio;
    }

    public long getFecha()    { return fecha; }
    public double getPrecio() { return precio; }
}
