package com.example.apuntesapp;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface ApiService {

    @GET("get")
    Call<TraduccionRespuesta> traducir(
            @Query("q") String texto,
            @Query("langpair") String langPair
    );
}
