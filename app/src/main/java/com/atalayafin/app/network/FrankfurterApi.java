package com.atalayafin.app.network;

// Define la llamada a Frankfurter, que publica los cambios de divisas del Banco Central
// Europeo. Es gratuita y no necesita clave. Hay un cambio por dia laborable.

import com.atalayafin.app.model.HistorialDivisa;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface FrankfurterApi {

    // Cambios desde una fecha hasta hoy
    // https://api.frankfurter.dev/v1/2026-12-07..?base=EUR&symbols=USD
    @GET("v1/{desde}..")
    Call<HistorialDivisa> getHistorial(
            @Path("desde")    String desde,
            @Query("base")    String base,
            @Query("symbols") String destino
    );
}
