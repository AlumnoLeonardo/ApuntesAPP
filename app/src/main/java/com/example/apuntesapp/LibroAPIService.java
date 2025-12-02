package com.example.apuntesapp;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * LibroAPIService
 * Interface Retrofit para consumir Google Books API.
 */
public interface LibroAPIService {

    /**
     * Endpoint: https://www.googleapis.com/books/v1/volumes?q=intitle:titulo
     */
    @GET("volumes")
    Call<ModeloLibro.LibroRespuesta> buscarLibrosPorTitulo(
            @Query("q") String query,
            @Query("maxResults") int maxResults
    );
}
