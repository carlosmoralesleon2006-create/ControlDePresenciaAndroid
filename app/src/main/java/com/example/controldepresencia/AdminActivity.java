package com.example.controldepresencia;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.controldepresencia.adapters.RegistroAdapter;
import com.example.controldepresencia.models.Empleado;
import com.example.controldepresencia.models.RegistroResponse;
import com.example.controldepresencia.network.ApiClient;
import com.example.controldepresencia.network.ApiService;
import com.example.controldepresencia.utils.SessionManager;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminActivity extends AppCompatActivity {

    private MapView mMap;
    private RecyclerView recyclerView;
    private RegistroAdapter adapter;
    private ApiService apiService;
    private SessionManager sessionManager;

    private Integer filtroEmpleadoId = null;
    private String filtroFecha = null;
    private List<Empleado> listaEmpleados = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (sessionManager.getToken() == null) {
            irALogin();
            return;
        }

        Context ctx = getApplicationContext();
        Configuration.getInstance().load(ctx, PreferenceManager.getDefaultSharedPreferences(ctx));
        Configuration.getInstance().setUserAgentValue(getPackageName());

        setContentView(R.layout.activity_admin);

        apiService = ApiClient.getClient().create(ApiService.class);
        recyclerView = findViewById(R.id.recyclerAdmin);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        Button btnFiltrarEmpleado = findViewById(R.id.btnFiltrarEmpleado);
        Button btnFiltrarFecha = findViewById(R.id.btnFiltrarFecha);
        ImageButton btnLimpiar = findViewById(R.id.btnLimpiarFiltros);

        btnFiltrarFecha.setOnClickListener(v -> mostrarCalendario());
        btnFiltrarEmpleado.setOnClickListener(v -> obtenerListaEmpleadosYMostrarSelector());
        btnLimpiar.setOnClickListener(v -> {
            filtroEmpleadoId = null;
            filtroFecha = null;
            cargarDatosConFiltros();
            Toast.makeText(this, "Filtros limpiados", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnCerrarSesionAdmin).setOnClickListener(v -> {
            sessionManager.clearSession();
            irALogin();
        });

        configurarMapa();
        cargarDatosConFiltros();
    }

    private void irALogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void configurarMapa() {
        mMap = findViewById(R.id.mapAdmin);
        mMap.setTileSource(TileSourceFactory.MAPNIK);
        mMap.setMultiTouchControls(true);

        GeoPoint ubicacionEmpresa = new GeoPoint(40.416775, -3.703790); // Ajustar a tu empresa
        mMap.getController().setZoom(15.0);
        mMap.getController().setCenter(ubicacionEmpresa);

        Marker startMarker = new Marker(mMap);
        startMarker.setPosition(ubicacionEmpresa);
        startMarker.setTitle("Centro de Trabajo");
        mMap.getOverlays().add(startMarker);
    }

    private void mostrarCalendario() {
        final Calendar c = Calendar.getInstance();
        DatePickerDialog datePicker = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            filtroFecha = String.format("%d-%02d-%02d", year, (month + 1), dayOfMonth);
            cargarDatosConFiltros();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        datePicker.show();
    }

    private void obtenerListaEmpleadosYMostrarSelector() {
        String token = "Bearer " + sessionManager.getToken();
        apiService.obtenerListaEmpleados(token).enqueue(new Callback<List<Empleado>>() {
            @Override
            public void onResponse(Call<List<Empleado>> call, Response<List<Empleado>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaEmpleados = response.body();
                    mostrarDialogoEmpleados();
                }
            }
            @Override
            public void onFailure(Call<List<Empleado>> call, Throwable t) {
                Toast.makeText(AdminActivity.this, "Error al obtener empleados", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void mostrarDialogoEmpleados() {
        String[] nombres = new String[listaEmpleados.size()];
        for (int i = 0; i < listaEmpleados.size(); i++) {
            nombres[i] = listaEmpleados.get(i).getNombre() + " " + listaEmpleados.get(i).getApellidos();
        }

        new AlertDialog.Builder(this)
                .setTitle("Filtrar por Empleado")
                .setItems(nombres, (dialog, which) -> {
                    filtroEmpleadoId = listaEmpleados.get(which).getId();
                    cargarDatosConFiltros();
                }).show();
    }

    private void cargarDatosConFiltros() {
        String token = "Bearer " + sessionManager.getToken();

        apiService.obtenerRegistrosAdmin(token, filtroEmpleadoId, filtroFecha)
                .enqueue(new Callback<List<RegistroResponse>>() {
                    @Override
                    public void onResponse(Call<List<RegistroResponse>> call, Response<List<RegistroResponse>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<RegistroResponse> lista = response.body();
                            adapter = new RegistroAdapter(lista);
                            recyclerView.setAdapter(adapter);
                            Toast.makeText(AdminActivity.this, "Datos actualizados", Toast.LENGTH_SHORT).show();
                        }
                    }
                    @Override
                    public void onFailure(Call<List<RegistroResponse>> call, Throwable t) {
                        Log.e("API_ERROR", t.getMessage());
                    }
                });
    }

    @Override
    protected void onResume() { super.onResume(); mMap.onResume(); }

    @Override
    protected void onPause() { super.onPause(); mMap.onPause(); }
}