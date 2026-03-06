package com.example.controldepresencia;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.controldepresencia.models.IncidenciaRequest;
import com.example.controldepresencia.network.ApiClient;
import com.example.controldepresencia.network.ApiService;
import com.example.controldepresencia.utils.SessionManager;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class IncidenciaActivity extends AppCompatActivity {

    private EditText etDescripcion;
    private Button btnEnviar;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_incidencia);

        etDescripcion = findViewById(R.id.etDescripcion);
        btnEnviar = findViewById(R.id.btnEnviarIncidencia);
        sessionManager = new SessionManager(this);

        btnEnviar.setOnClickListener(v -> {
            String desc = etDescripcion.getText().toString().trim();
            if (!desc.isEmpty()) {
                enviarIncidencia(desc);
            } else {
                Toast.makeText(this, "Por favor, describe la incidencia", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void enviarIncidencia(String descripcion) {
        String token = "Bearer " + sessionManager.getToken();
        ApiService apiService = ApiClient.getClient().create(ApiService.class);

        apiService.reportarIncidencia(token, new IncidenciaRequest(descripcion))
                .enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(IncidenciaActivity.this, "Incidencia enviada correctamente", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(IncidenciaActivity.this, "Error al enviar", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                        Toast.makeText(IncidenciaActivity.this, "Error de red", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}