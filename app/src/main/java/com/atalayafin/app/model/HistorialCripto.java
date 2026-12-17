package com.atalayafin.app.model;

// Respuesta de CoinGecko con el historial de una criptomoneda.

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class HistorialCripto {

    // Lista de pares [fecha en milisegundos, precio]
    @SerializedName("prices")
    private List<List<Double>> precios;

    public List<List<Double>> getPrecios() { return precios; }
}
