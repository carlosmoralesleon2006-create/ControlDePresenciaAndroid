package com.example.controldepresencia.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import android.util.Log;

import org.json.JSONObject;
import java.nio.charset.StandardCharsets;

public class SessionManager {

    private SharedPreferences prefs;
    private SharedPreferences.Editor editor;
    private static final String PREF_NAME = "ControlPresenciaPrefs";
    private static final String KEY_TOKEN = "jwt_token";
    private static final String KEY_USER_ROLE = "user_role"; // NUEVO

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    public void saveToken(String token) {
        editor.putString(KEY_TOKEN, token);
        editor.putString(KEY_USER_ROLE, extractRoleFromJwt(token)); // Extraemos el rol
        editor.apply();
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public String getUserRole() {
        return prefs.getString(KEY_USER_ROLE, "Empleado"); // Por defecto Empleado
    }

    public boolean isAdmin() {
        String role = getUserRole();
        return role.equals("Administrador") || role.equals("Superadministrador");
    }

    public void clearSession() {
        editor.clear();
        editor.apply();
    }

    private String extractRoleFromJwt(String token) {
        try {
            String[] split = token.split("\\.");
            if (split.length < 2) return "Empleado";

            String payloadBase64 = split[1];
            byte[] decodedBytes = Base64.decode(payloadBase64, Base64.URL_SAFE);
            String payloadJson = new String(decodedBytes, StandardCharsets.UTF_8);

            JSONObject jsonObject = new JSONObject(payloadJson);

            if (jsonObject.has("rol")) {
                return jsonObject.getString("rol");
            }
        } catch (Exception e) {
            Log.e("JWT", "Error decodificando el token: " + e.getMessage());
        }
        return "Empleado";
    }
}