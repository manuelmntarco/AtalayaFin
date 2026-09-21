package com.datamarkets.app.model;

// Representa el JSON crudo tal como lo devuelve la API de GNews. Es el envoltorio (contiene la lista)

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class GNewsResponse {

    @SerializedName("totalArticles")
    private int totalArticles;

    @SerializedName("articles")
    private List<GNewsItem> articles;

    public int getTotalArticles() { return totalArticles; }
    public List<GNewsItem> getArticles() { return articles; }
}
