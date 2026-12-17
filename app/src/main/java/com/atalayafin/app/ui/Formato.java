package com.atalayafin.app.ui;

// Formato unico de precios y variaciones para todas las pantallas, al estilo español
// (73.765,00 €). Usa siempre la configuracion de España, sea cual sea el idioma del movil.

import android.widget.TextView;

import com.atalayafin.app.R;

import java.util.Locale;

public final class Formato {

    private static final Locale ES = new Locale("es", "ES");

    private Formato() {}

    // 73765, EUR → "73.765,00 €"
    public static String precio(double valor, String moneda) {
        return String.format(ES, "%,." + decimales(moneda) + "f %s", valor, signo(moneda));
    }

    // 750.4, EUR → "+750,40 €"
    public static String cambio(double valor, String moneda) {
        return String.format(ES, "%+,." + decimales(moneda) + "f %s", valor, signo(moneda));
    }

    // Etiqueta del eje vertical: cuanto mas estrecho es el rango, mas decimales
    public static String eje(double valor, double rango) {
        int decimales = rango < 0.05 ? 4 : rango < 1 ? 3 : rango < 20 ? 2 : 0;
        return String.format(ES, "%,." + decimales + "f", valor);
    }

    // Lo que no esta en euros son cambios de divisas, que se expresan con 4 decimales
    private static int decimales(String moneda) {
        return "EUR".equals(moneda) ? 2 : 4;
    }

    private static String signo(String moneda) {
        switch (moneda) {
            case "EUR": return "€";
            case "USD": return "$";
            default:    return moneda;
        }
    }

    // 0.58 → "▲ +0,58 %"
    public static String variacion(double porcentaje) {
        return String.format(ES, "%s %+.2f %%", porcentaje >= 0 ? "▲" : "▼", porcentaje);
    }

    // Verde si sube, rojo si baja
    public static void colorearVariacion(TextView vista, double porcentaje) {
        vista.setTextColor(vista.getContext().getColor(
                porcentaje >= 0 ? R.color.variacion_positiva : R.color.variacion_negativa));
    }
}
