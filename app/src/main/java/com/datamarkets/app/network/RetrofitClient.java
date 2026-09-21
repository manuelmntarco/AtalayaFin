package com.datamarkets.app.network;

// Otra centralita, como ApiClient. En este caso es solo para GNews. Podria estar en ApiClient.

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static final String BASE_URL = "https://gnews.io/api/v4/";
    private static RetrofitClient instance;
    private final GNewsApiService apiService;

    private RetrofitClient() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(GNewsApiService.class);
    }

    public static synchronized RetrofitClient getInstance() {
        if (instance == null) {
            instance = new RetrofitClient();
        }
        return instance;
    }

    public GNewsApiService getApiService() {
        return apiService;
    }
}