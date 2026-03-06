package com.example.controldepresencia.adapters; // Cambia el paquete si no lo metiste en la carpeta adapters

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.controldepresencia.R;
import com.example.controldepresencia.models.RegistroResponse;

import java.util.List;

public class RegistroAdapter extends RecyclerView.Adapter<RegistroAdapter.ViewHolder> {

    private List<RegistroResponse> registros;

    public RegistroAdapter(List<RegistroResponse> registros) {
        this.registros = registros;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_registro, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RegistroResponse registro = registros.get(position);

        holder.tvNombre.setText(registro.getNombreCompleto());
        holder.tvNif.setText("NIF: " + registro.getNif());

        String entrada = registro.getHoraEntrada();
        String salida = registro.getHoraSalida();

        if (salida == null || salida.isEmpty() || salida.equals("En curso...") || salida.equals("---")) {
            holder.tvHoras.setText("Entrada: " + entrada + " | TRABAJANDO");
            holder.tvHoras.setTextColor(android.graphics.Color.parseColor("#2E7D32"));
            holder.parentLayout.setBackgroundColor(android.graphics.Color.parseColor("#F1F8E9"));
        } else {
            holder.tvHoras.setText("In: " + entrada + " - Out: " + salida);
            holder.tvHoras.setTextColor(android.graphics.Color.BLACK);
            holder.parentLayout.setBackgroundColor(android.graphics.Color.WHITE);
        }

        if (registro.getHorasExtra() > 0) {
            holder.tvExtras.setText("+" + registro.getHorasExtra() + " h");
            holder.tvExtras.setVisibility(View.VISIBLE);
        } else {
            holder.tvExtras.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return registros != null ? registros.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvNif, tvHoras, tvExtras;
        LinearLayout parentLayout;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreAdmin);
            tvNif = itemView.findViewById(R.id.tvNifAdmin);
            tvHoras = itemView.findViewById(R.id.tvHorasAdmin);
            tvExtras = itemView.findViewById(R.id.tvExtrasAdmin);
            parentLayout = itemView.findViewById(R.id.parentLayout); // <--- Y esto
        }
    }
}