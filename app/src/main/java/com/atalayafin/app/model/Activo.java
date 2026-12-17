package com.atalayafin.app.model;

// Representa un activo financiero. Guarda simbolo, nombre, precio, variacion, max, ...
// Las anotaciones @serializedName permiten que GSON convierta automáticamente el JSON
// de CoinGecko en este objeto.

import com.google.gson.annotations.SerializedName;

public class Activo {

    @SerializedName("id")
    private String id;

    @SerializedName("symbol")
    private String simbolo;

    @SerializedName("name")
    private String nombre;

    @SerializedName("image")
    private String imagenUrl;

    @SerializedName("current_price")
    private double precioActual;

    @SerializedName("price_change_24h")
    private double cambio24h;

    @SerializedName("price_change_percentage_24h")
    private double variacion24h;

    @SerializedName("market_cap")
    private long capitalizacion;

    @SerializedName("high_24h")
    private double maximo24h;

    @SerializedName("low_24h")
    private double minimo24h;

    @SerializedName("last_updated")
    private String ultimaActualizacion;

    // Estos campos no vienen en el JSON de CoinGecko, que solo da criptomonedas en euros
    private String tipo = "cripto";
    private String moneda = "EUR";

    // true si el precio es de muestra (datos de la BBDD) y no una cotizacion real
    private boolean deEjemplo = false;

    // Constructor vacío necesario para Gson
    public Activo() {}

    // Getters
    public String getId()                  { return id; }
    public String getSimbolo()             { return simbolo; }
    public String getNombre()              { return nombre; }
    public String getImagenUrl()           { return imagenUrl; }
    public double getPrecioActual()        { return precioActual; }
    public double getCambio24h()           { return cambio24h; }
    public double getVariacion24h()        { return variacion24h; }
    public long getCapitalizacion()        { return capitalizacion; }
    public double getMaximo24h()           { return maximo24h; }
    public double getMinimo24h()           { return minimo24h; }
    public String getUltimaActualizacion() { return ultimaActualizacion; }
    public String getTipo()                { return tipo; }
    public String getMoneda()              { return moneda; }
    public boolean isDeEjemplo()           { return deEjemplo; }

    public void setId(String id)           { this.id = id; }
    // Setters para MockData
    public void setSimbolo(String simbolo)          { this.simbolo = simbolo; }
    public void setNombre(String nombre)             { this.nombre = nombre; }
    public void setPrecioActual(double precioActual) { this.precioActual = precioActual; }
    public void setVariacion24h(double variacion24h) { this.variacion24h = variacion24h; }
    public void setCambio24h(double cambio24h)       { this.cambio24h = cambio24h; }
    public void setMaximo24h(double maximo24h)       { this.maximo24h = maximo24h; }
    public void setMinimo24h(double minimo24h)       { this.minimo24h = minimo24h; }
    public void setTipo(String tipo)                 { this.tipo = tipo; }
    public void setMoneda(String moneda)             { this.moneda = moneda; }
    public void setDeEjemplo(boolean deEjemplo)      { this.deEjemplo = deEjemplo; }
}