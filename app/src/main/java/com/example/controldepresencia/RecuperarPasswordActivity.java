package com.example.controldepresencia;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.controldepresencia.models.EmailRequest;
import com.example.controldepresencia.network.ApiClient;
import com.example.controldepresencia.network.ApiService;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RecuperarPasswordActivity extends AppCompatActivity {

    private EditText etEmail;
    private Button btnEnviar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recuperar_password);

        etEmail = findViewById(R.id.etEmailRecuperar);
        btnEnviar = findViewById(R.id.btnEnviarRecuperar);

        btnEnviar.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            if (!email.isEmpty() && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                enviarSolicitud(email);
            } else {
                Toast.makeText(this, "Por favor, introduce un email válido", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void enviarSolicitud(String email) {
        btnEnviar.setEnabled(false); // Evitar spam de clics
        ApiService apiService = ApiClient.getClient().create(ApiService.class);

        apiService.solicitarRecuperacion(new EmailRequest(email)).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                Toast.makeText(RecuperarPasswordActivity.this,
                        "📩 Si el correo está registrado, recibirás el enlace pronto.",
                        Toast.LENGTH_LONG).show();
                finish();
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                btnEnviar.setEnabled(true);
                Toast.makeText(RecuperarPasswordActivity.this, "Error de conexión", Toast.LENGTH_SHORT).show();
            }
        });
    }
}