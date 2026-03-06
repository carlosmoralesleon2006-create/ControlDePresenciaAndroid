package com.example.controldepresencia;


import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.controldepresencia.models.FichajeRequest;
import com.example.controldepresencia.models.HorasExtraResponse;
import com.example.controldepresencia.network.ApiClient;
import com.example.controldepresencia.network.ApiService;
import com.example.controldepresencia.utils.SessionManager;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.util.Locale;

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
    private android.nfc.NfcAdapter nfcAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        nfcAdapter = android.nfc.NfcAdapter.getDefaultAdapter(this);
        if (nfcAdapter == null) {
            android.util.Log.w("NFC", "Este dispositivo no soporta NFC.");
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvCoordenadas = findViewById(R.id.tvCoordenadas);

        android.widget.LinearLayout btnEntradaLayout = findViewById(R.id.btnEntradaLayout);
        android.widget.LinearLayout btnSalidaLayout = findViewById(R.id.btnSalidaLayout);
        android.widget.Button btnIrIncidencia = findViewById(R.id.btnIrIncidencia);

        sessionManager = new SessionManager(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        solicitarPermisosYObtenerUbicacion();

        btnEntradaLayout.setOnClickListener(v -> enviarFichaje("entrada"));
        btnSalidaLayout.setOnClickListener(v -> enviarFichaje("salida"));

        btnIrIncidencia.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(MainActivity.this, IncidenciaActivity.class);
            startActivity(intent);
        });
        findViewById(R.id.btnCerrarSesion).setOnClickListener(v -> {
            sessionManager.clearSession();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
        cargarHorasExtra();
    }

    private String obtenerMensajeError(okhttp3.ResponseBody errorBody) {
        if (errorBody == null) return "Error sin respuesta del servidor";

        try {
            String errorString = errorBody.string();

            com.google.gson.JsonObject jsonObject = new com.google.gson.Gson()
                    .fromJson(errorString, com.google.gson.JsonObject.class);

            if (jsonObject.has("msg")) {
                return jsonObject.get("msg").getAsString();
            }

            return errorString;
        } catch (Exception e) {
            android.util.Log.e("PARSING_ERROR", "Fallo al leer errorBody", e);
            return "Error en el formato de respuesta";
        }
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

        apiService.registrarFichaje("Bearer " + token, request).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(MainActivity.this, "✅ Fichaje correcto", Toast.LENGTH_SHORT).show();
                } else {
                    String mensajeLimpio = obtenerMensajeError(response.errorBody());

                    Toast.makeText(MainActivity.this, "❌ " + mensajeLimpio, Toast.LENGTH_LONG).show();

                    android.util.Log.e("API_ERROR", mensajeLimpio);
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                String errorMsg = "Error de conexión";
                if (t.getMessage().contains("Unable to resolve host")) {
                    errorMsg = "No tienes conexión a Internet";
                }
                Toast.makeText(MainActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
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

    private String formatearHoras(double horasDecimales) {
        int horas = (int) horasDecimales;
        int minutos = (int) Math.round((horasDecimales - horas) * 60);

        if (minutos == 60) {
            horas++;
            minutos = 0;
        }

        return String.format(Locale.getDefault(), "%dh %02dmin", horas, minutos);
    }

    private void cargarHorasExtra() {
        String token = sessionManager.getToken();
        if (token == null) {
            Log.e("DEBUG_API", "No hay token en la sesión");
            return;
        }

        String authHeader = "Bearer " + token;

        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        TextView tvHoras = findViewById(R.id.tvTotalHorasExtra);

        apiService.obtenerMisHoras(authHeader).enqueue(new Callback<HorasExtraResponse>() {
            @Override
            public void onResponse(Call<HorasExtraResponse> call, Response<HorasExtraResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    double total = response.body().getTotal_horas_extra();

                    String tiempoFormateado = formatearHoras(total);

                    runOnUiThread(() -> {
                        tvHoras.setText(tiempoFormateado);
                        Log.d("DEBUG_API", "Mostrando tiempo: " + tiempoFormateado);
                    });
                }else {
                    Log.e("DEBUG_API", "ERROR SERVIDOR: Código " + response.code());
                    if (response.code() == 401) {
                        Log.e("DEBUG_API", "El token ha caducado o es inválido");
                    }
                }
            }

            @Override
            public void onFailure(Call<HorasExtraResponse> call, Throwable t) {
                Log.e("DEBUG_API", "FALLO CRÍTICO: " + t.getMessage());
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (nfcAdapter != null) {
            android.os.Bundle options = new android.os.Bundle();
            options.putInt(android.nfc.NfcAdapter.EXTRA_READER_PRESENCE_CHECK_DELAY, 250);

            nfcAdapter.enableReaderMode(this, tag -> {
                byte[] idBytes = tag.getId();
                String tagId = bytesToHex(idBytes);

                android.util.Log.d("NFC_TAG", "El ID de esta pegatina es: " + tagId);

                String idAutorizado = "9E464A32";

                runOnUiThread(() -> {
                    if (tagId.equals(idAutorizado)) {
                        android.widget.Toast.makeText(MainActivity.this,
                                "Pegatina correcta ✅ Fichando...",
                                android.widget.Toast.LENGTH_SHORT).show();

                        enviarFichaje("entrada");
                    } else {
                        android.widget.Toast.makeText(MainActivity.this,
                                "Pegatina no reconocida ❌ ID: " + tagId,
                                android.widget.Toast.LENGTH_LONG).show();
                    }
                });
            }, android.nfc.NfcAdapter.FLAG_READER_NFC_A |
                    android.nfc.NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK, options);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (nfcAdapter != null) {
            nfcAdapter.disableReaderMode(this);
        }
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }
}