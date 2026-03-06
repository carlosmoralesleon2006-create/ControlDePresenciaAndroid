package com.example.controldepresencia.network;

import com.example.controldepresencia.models.EmailRequest;
import com.example.controldepresencia.models.FichajeRequest;
import com.example.controldepresencia.models.HorasExtraResponse;
import com.example.controldepresencia.models.LoginRequest;
import com.example.controldepresencia.models.LoginResponse;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface ApiService {

    @POST("api/auth/login")
    Call<LoginResponse> login(@Body LoginRequest loginRequest);

    @POST("api/presencia/fichar")
    Call<ResponseBody> registrarFichaje(
            @Header("Authorization") String token,
            @Body FichajeRequest fichajeRequest
    );

    @POST("api/presencia/incidencia")
    Call<ResponseBody> reportarIncidencia(
            @Header("Authorization") String token,
            @Body com.example.controldepresencia.models.IncidenciaRequest request
    );

    @POST("api/auth/recuperar")
    Call<ResponseBody> solicitarRecuperacion(@Body EmailRequest request);
    @GET("api/admin/empleados")
    Call<List<com.example.controldepresencia.models.Empleado>> obtenerListaEmpleados(
            @Header("Authorization") String token
    );

    @GET("api/admin/registros")
    Call<List<com.example.controldepresencia.models.RegistroResponse>> obtenerRegistrosAdmin(
            @Header("Authorization") String token,
            @Query("empleado_id") Integer empleadoId,
            @Query("fecha") String fecha
    );

    @POST("api/user/update-fcm-token")
    Call<ResponseBody> updateFcmToken(
            @Header("Authorization") String token,
            @Body com.example.controldepresencia.models.FcmTokenRequest fcmTokenRequest
    );

    @GET("api/presencia/mis-horas")
    Call<HorasExtraResponse> obtenerMisHoras(@Header("Authorization") String token);



}