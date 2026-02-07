package com.example.controldepresencia.network;

import com.example.controldepresencia.models.FichajeRequest;
import com.example.controldepresencia.models.LoginRequest;
import com.example.controldepresencia.models.LoginResponse;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface ApiService {

    @POST("api/auth/login")
    Call<LoginResponse> login(@Body LoginRequest loginRequest);

    @POST("api/presencia/fichar")
    Call<ResponseBody> registrarFichaje(
            @Header("Authorization") String token,
            @Body FichajeRequest fichajeRequest
    );
}