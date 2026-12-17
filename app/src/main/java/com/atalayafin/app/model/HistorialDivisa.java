package com.atalayafin.app.model;

// Respuesta de Frankfurter con los cambios oficiales del Banco Central Europeo.

import com.google.gson.annotations.SerializedName;

import java.util.SortedMap;

public class HistorialDivisa {

    // Fecha (yyyy-MM-dd) → { moneda → cambio }, ordenado por fecha
    @SerializedName("rates")
    private SortedMap<String, SortedMap<String, Double>> cambios;

    public SortedMap<String, SortedMap<String, Double>> getCambios() { return cambios; }
}
