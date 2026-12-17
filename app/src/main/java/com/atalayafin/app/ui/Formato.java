package com.atalayafin.app.ui;

// Formato unico de precios y variaciones para todas las pantallas, al estilo español
// (73.765,00 €). Usa siempre la configuracion de España, sea cual sea el idioma del movil.

import android.widget.TextView;

import com.atalayafin.app.R;

import java.util.Locale;

public final class Formato {

    private static final Locale ES = new Locale("es", "ES");

    private Formato() {}

    // 73765 → "73.765,00 €"
    public static String precio(double valor) {
        return String.format(ES, "%,.2f €", valor);
    }

    // 750.4 → "+750,40 €"
    public static String cambio(double valor) {
        return String.format(ES, "%+,.2f €", valor);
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
