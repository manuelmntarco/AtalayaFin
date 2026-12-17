package com.atalayafin.app.network;

// Define la llamada a CoinGecko para obtener precios de criptomonedas.

import com.atalayafin.app.model.Activo;
import com.atalayafin.app.model.HistorialCripto;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface CoinGeckoApi {

    // Corresponde a esta URL:
    // https://api.coingecko.com/api/v3/coins/markets
    //   ?vs_currency=eur
    //   &ids=bitcoin,ethereum,solana
    //   &order=market_cap_desc
    //   &per_page=50
    @GET("coins/markets")
    Call<List<Activo>> getActivos(
            @Query("vs_currency") String moneda,
            @Query("ids")         String ids,
            @Query("order")       String orden,
            @Query("per_page")    int cantidad
    );

    // Historial de precios: un punto por dia y el precio actual al final
    // https://api.coingecko.com/api/v3/coins/bitcoin/market_chart
    //   ?vs_currency=eur&days=7&interval=daily
    @GET("coins/{id}/market_chart?interval=daily")
    Call<HistorialCripto> getHistorial(
            @Path("id")           String id,
            @Query("vs_currency") String moneda,
            @Query("days")        int dias
    );
}