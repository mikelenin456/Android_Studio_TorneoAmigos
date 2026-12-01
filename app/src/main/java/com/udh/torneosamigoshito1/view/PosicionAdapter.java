package com.udh.torneosamigoshito1.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.udh.torneosamigoshito1.model.PosicionEquipo;

import java.util.List;

public class PosicionAdapter extends RecyclerView.Adapter<PosicionAdapter.PosicionViewHolder> {

    private final List<PosicionEquipo> posiciones;

    public PosicionAdapter(List<PosicionEquipo> posiciones) {
        this.posiciones = posiciones;
    }

    @NonNull
    @Override
    public PosicionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View fila = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_2, parent, false);
        return new PosicionViewHolder(fila);
    }

    @Override
    public void onBindViewHolder(@NonNull PosicionViewHolder holder, int indice) {
        PosicionEquipo posicion = posiciones.get(indice);

        int puntos = posicion.getPuntos();
        holder.encabezado.setText((indice + 1) + ". " + posicion.equipo.getNombre()
                + " | " + puntos + (puntos == 1 ? " punto" : " puntos"));

        holder.estadisticas.setText(
                "Partidos jugados: " + posicion.jugados
                        + "\nGanados: " + posicion.ganados
                        + " · Empatados: " + posicion.empatados
                        + " · Perdidos: " + posicion.perdidos
                        + "\nGoles a favor: " + posicion.golesFavor
                        + " · Goles en contra: " + posicion.golesContra
                        + "\nDiferencia de goles: " + posicion.getDiferenciaGoles());
    }

    @Override
    public int getItemCount() {
        return posiciones.size();
    }

    static class PosicionViewHolder extends RecyclerView.ViewHolder {

        final TextView encabezado;
        final TextView estadisticas;

        PosicionViewHolder(@NonNull View fila) {
            super(fila);
            encabezado = fila.findViewById(android.R.id.text1);
            estadisticas = fila.findViewById(android.R.id.text2);
        }
    }
}