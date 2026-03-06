package com.example.controldepresencia;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.controldepresencia.models.FcmTokenRequest;
import com.example.controldepresencia.models.LoginResponse;
import com.example.controldepresencia.models.LoginRequest;
import com.example.controldepresencia.network.ApiClient;
import com.example.controldepresencia.network.ApiService;
import com.example.controldepresencia.utils.SessionManager;
import com.google.firebase.messaging.FirebaseMessaging;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etNif, etPassword;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);

        if (sessionManager.getToken() != null) {
            irAPantallaPrincipal();
            return;
        }

        setContentView(R.layout.activity_login);

        etNif = findViewById(R.id.etNif);
        etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> {
            String nif = etNif.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            if (!nif.isEmpty() && !pass.isEmpty()) {
                ejecutarLogin(nif, pass);
            } else {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            }
        });
        TextView tvOlvidaste = findViewById(R.id.tvOlvidastePassword);
        tvOlvidaste.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RecuperarPasswordActivity.class);
            startActivity(intent);
        });
    }

    private void ejecutarLogin(String nif, String password) {
        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        LoginRequest request = new LoginRequest(nif, password);

        apiService.login(request).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(@NonNull Call<LoginResponse> call, @NonNull Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String token = response.body().getAccessToken();
                    sessionManager.saveToken(token);

                    FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            String tokenFCM = task.getResult();
                            enviarTokenAlServidor(tokenFCM);
                        }
                    });

                    irAPantallaPrincipal();

                } else {
                    Toast.makeText(LoginActivity.this, "NIF o contraseña incorrectos", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<LoginResponse> call, @NonNull Throwable t) {
                Toast.makeText(LoginActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void irAPantallaPrincipal() {
        Intent intent;
        if (sessionManager.isAdmin()) {
            intent = new Intent(LoginActivity.this, AdminActivity.class);
        } else {
            intent = new Intent(LoginActivity.this, MainActivity.class);
        }
        startActivity(intent);
        finish();
    }

    private void enviarTokenAlServidor(String fcmToken) {
        String jwt = sessionManager.getToken();
        if (jwt == null) return;

        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        apiService.updateFcmToken("Bearer " + jwt, new FcmTokenRequest(fcmToken))
                .enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        Log.d("FCM", "Token guardado");
                    }
                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {}
                });
    }
}