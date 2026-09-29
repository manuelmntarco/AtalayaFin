package com.atalayafin.app.network;

// Crea y reutiliza las conexiones Retrofit a CoinGecko y al backend propio. Tiene un cliente
// HTTP compartido con logs para depuracion.

import com.atalayafin.app.BuildConfig;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static final String BASE_URL_COINGECKO = "https://api.coingecko.com/api/v3/";

    // Backend propio: la URL depende del tipo de build (debug/release) y se define
    // en app/build.gradle.kts, que puede tomarla de gradle.properties
    private static final String BASE_URL_BACKEND = BuildConfig.BASE_URL;

    // Instancias únicas (patrón Singleton)
    private static Retrofit retrofitCoinGecko = null;
    private static Retrofit retrofitBackend   = null;

    // Cliente HTTP compartido con logs para depuración
    private static OkHttpClient getHttpClient() {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        // BODY registra peticiones y respuestas completas (contraseñas y tokens incluidos):
        // útil para depurar, pero en release no debe salir nada al log del móvil
        logging.setLevel(BuildConfig.DEBUG
                ? HttpLoggingInterceptor.Level.BODY
                : HttpLoggingInterceptor.Level.NONE);

        return new OkHttpClient.Builder()
                .addInterceptor(logging)
                .build();
    }

    // Instancia de Retrofit para CoinGecko
    private static Retrofit getClientCoinGecko() {
        if (retrofitCoinGecko == null) {
            retrofitCoinGecko = new Retrofit.Builder()
                    .baseUrl(BASE_URL_COINGECKO)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(getHttpClient())
                    .build();
        }
        return retrofitCoinGecko;
    }

    // Instancia de Retrofit para el backend propio
    private static Retrofit getClientBackend() {
        if (retrofitBackend == null) {
            retrofitBackend = new Retrofit.Builder()
                    .baseUrl(BASE_URL_BACKEND)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(getHttpClient())
                    .build();
        }
        return retrofitBackend;
    }

    // ── Métodos públicos que usa el resto del código ──────

    public static CoinGeckoApi getCoinGeckoApi() {
        return getClientCoinGecko().create(CoinGeckoApi.class);
    }

    public static UsuariosApi getUsuariosApi() {
        return getClientBackend().create(UsuariosApi.class);
    }

    public static SeguimientoApi getSeguimientoApi() {
        return getClientBackend().create(SeguimientoApi.class);
    }

    public static ActivosApi getActivosApi() {
        return getClientBackend().create(ActivosApi.class);
    }
}