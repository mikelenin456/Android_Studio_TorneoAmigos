package com.udh.torneosamigoshito1.controller;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.udh.torneosamigoshito1.R;
import com.udh.torneosamigoshito1.model.AppDatabase;
import com.udh.torneosamigoshito1.model.PosicionEquipo;
import com.udh.torneosamigoshito1.model.TablaPosiciones;
import com.udh.torneosamigoshito1.view.PosicionAdapter;

import java.util.List;

public class TablaPosicionesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tabla_posiciones);

        RecyclerView lista = findViewById(R.id.rvPosiciones);
        lista.setLayoutManager(new LinearLayoutManager(this));

        AppDatabase.IO.execute(() -> {
            try {
                AppDatabase db = AppDatabase.getInstance(this);
                List<PosicionEquipo> posiciones = TablaPosiciones.calcular(
                        db.equipoDao().listar(),
                        db.partidoDao().listar()
                );

                runOnUiThread(() -> lista.setAdapter(new PosicionAdapter(posiciones)));
            } catch (RuntimeException e) {
                runOnUiThread(() -> Toast.makeText(
                        this, "No se pudo cargar la tabla de posiciones", Toast.LENGTH_SHORT
                ).show());
            }
        });
    }
}