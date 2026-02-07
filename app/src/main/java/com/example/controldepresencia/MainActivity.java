package com.example.controldepresencia;


import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import com.example.controldepresencia.models.FichajeRequest;
import com.example.controldepresencia.network.ApiClient;
import com.example.controldepresencia.network.ApiService;
import com.example.controldepresencia.utils.SessionManager;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private TextView tvCoordenadas;
    private Button btnEntrada, btnSalida;
    private FusedLocationProviderClient fusedLocationClient;
    private SessionManager sessionManager;
    private double currentLat, currentLng;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvCoordenadas = findViewById(R.id.tvCoordenadas);
        btnEntrada = findViewById(R.id.btnEntrada);
        btnSalida = findViewById(R.id.btnSalida);

        sessionManager = new SessionManager(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        solicitarPermisosYObtenerUbicacion();

        btnEntrada.setOnClickListener(v -> enviarFichaje("entrada"));
        btnSalida.setOnClickListener(v -> enviarFichaje("salida"));
    }

    private void solicitarPermisosYObtenerUbicacion() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                currentLat = location.getLatitude();
                currentLng = location.getLongitude();
                tvCoordenadas.setText("Lat: " + currentLat + " | Lng: " + currentLng);
            } else {
                tvCoordenadas.setText("No se pudo obtener la ubicación. Activa el GPS.");
            }
        });
    }

    private void enviarFichaje(String tipo) {
        String token = sessionManager.getToken();
        if (token == null) return;

        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        FichajeRequest request = new FichajeRequest(currentLat, currentLng, tipo);

        apiService.registrarFichaje(token, request).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(MainActivity.this, "Fichaje de " + tipo + " correcto", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this, "Error: Estás fuera del radio permitido", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            solicitarPermisosYObtenerUbicacion();
        }
    }
}