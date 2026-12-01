package com.udh.torneosamigoshito1.controller;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.udh.torneosamigoshito1.R;
import com.udh.torneosamigoshito1.model.AppDatabase;
import com.udh.torneosamigoshito1.model.Equipo;
import com.udh.torneosamigoshito1.model.PartidosProgramados;
import com.udh.torneosamigoshito1.view.PartidoAdapter;

import java.util.ArrayList;
import java.util.HashMap;

import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import androidx.appcompat.app.AlertDialog;

public class ListaPartidosActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_partidos);

        RecyclerView lista = findViewById(R.id.rvPartidos);
        lista.setLayoutManager(new LinearLayoutManager(this));

        AppDatabase.IO.execute(() -> {
            try {
                AppDatabase db = AppDatabase.getInstance(this);

                HashMap<Integer, String> nombres = new HashMap<>();
                for (Equipo equipo : db.equipoDao().listar()) {
                    nombres.put(equipo.id, equipo.getNombre());
                }

                ArrayList<String> resumenes = new ArrayList<>();
                ArrayList<PartidosProgramados> partidosVisibles = new ArrayList<>();

                for (PartidosProgramados partido : db.partidoDao().listar()) {
                    String local = nombres.get(partido.localId);
                    String visitante = nombres.get(partido.visitanteId);

                    if (local == null || visitante == null) {
                        continue;
                    }

                    String resultado = "Sin resultado";
                    if (partido.golesLocal != null && partido.golesVisitante != null) {
                        resultado = partido.golesLocal + " - " + partido.golesVisitante;
                    }

                    partidosVisibles.add(partido);
                    resumenes.add(local + " vs. " + visitante
                            + "\nCancha: " + partido.cancha
                            + "\nFecha y hora: " + partido.fechaHora
                            + "\nResultado: " + resultado);
                }

                runOnUiThread(() -> {
                    lista.setAdapter(new PartidoAdapter(resumenes, posicion -> {
                        PartidosProgramados partido = partidosVisibles.get(posicion);
                        mostrarDialogoResultado(partido);
                    }));
                    if (resumenes.isEmpty()) {
                        Toast.makeText(this, "No hay partidos programados",
                                Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (RuntimeException e) {
                android.util.Log.e("ListaPartidos", "Error al cargar los partidos", e);
                runOnUiThread(() -> Toast.makeText(this,
                        "No se pudieron cargar los partidos", Toast.LENGTH_SHORT).show());
            }
        });
    }
    private void mostrarDialogoResultado(PartidosProgramados partido) {
        EditText golesLocal = new EditText(this);
        golesLocal.setHint("Goles del local");
        golesLocal.setInputType(InputType.TYPE_CLASS_NUMBER);

        EditText golesVisitante = new EditText(this);
        golesVisitante.setHint("Goles del visitante");
        golesVisitante.setInputType(InputType.TYPE_CLASS_NUMBER);

        if (partido.golesLocal != null) {
            golesLocal.setText(String.valueOf(partido.golesLocal));
        }
        if (partido.golesVisitante != null) {
            golesVisitante.setText(String.valueOf(partido.golesVisitante));
        }

        LinearLayout campos = new LinearLayout(this);
        campos.setOrientation(LinearLayout.VERTICAL);
        campos.addView(golesLocal);
        campos.addView(golesVisitante);

        AlertDialog dialogo = new AlertDialog.Builder(this)
                .setTitle("Registrar resultado")
                .setView(campos)
                .setNegativeButton("Cerrar", null)
                .setNeutralButton("Estadísticas", (ventana, opcion) -> elegirJugador(partido))
                .setPositiveButton("Guardar", null)
                .show();

        dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(boton -> {
            int local;
            int visitante;

            try {
                local = Integer.parseInt(golesLocal.getText().toString().trim());
                visitante = Integer.parseInt(golesVisitante.getText().toString().trim());
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Ingresa los goles de ambos equipos",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (local < 0 || visitante < 0) {
                Toast.makeText(this, "Los goles no pueden ser negativos",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            boton.setEnabled(false);

            AppDatabase.IO.execute(() -> {
                try {
                    AppDatabase db = AppDatabase.getInstance(this);

                    HashMap<Integer, Integer> golesPorJugador = new HashMap<>();
                    for (var estadistica : db.estadisticaJugadorDao()
                            .listarPorPartido(partido.id)) {
                        golesPorJugador.put(estadistica.jugadorId, estadistica.goles);
                    }

                    long golesAsignadosLocal = 0;
                    for (var jugador : db.jugadorDao().listarPorEquipo(partido.localId)) {
                        Integer goles = golesPorJugador.get(jugador.id);
                        golesAsignadosLocal += goles == null ? 0 : goles;
                    }

                    long golesAsignadosVisitante = 0;
                    for (var jugador : db.jugadorDao().listarPorEquipo(partido.visitanteId)) {
                        Integer goles = golesPorJugador.get(jugador.id);
                        golesAsignadosVisitante += goles == null ? 0 : goles;
                    }

                    boolean localInsuficiente = local < golesAsignadosLocal;
                    boolean visitanteInsuficiente = visitante < golesAsignadosVisitante;

                    if (localInsuficiente || visitanteInsuficiente) {
                        runOnUiThread(() -> {
                            boton.setEnabled(true);
                            if (localInsuficiente) {
                                golesLocal.setError("El equipo local ya tiene más goles asignados");
                            }
                            if (visitanteInsuficiente) {
                                golesVisitante.setError("El visitante ya tiene más goles asignados");
                            }
                        });
                        return;
                    }

                    int actualizados = db.partidoDao()
                            .guardarResultado(partido.id, local, visitante);

                    runOnUiThread(() -> {
                        dialogo.dismiss();
                        String mensaje = actualizados == 1
                                ? "Resultado guardado"
                                : "No se encontro el partido";
                        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
                        recreate();
                    });
                } catch (RuntimeException e) {
                    runOnUiThread(() -> {
                        boton.setEnabled(true);
                        Toast.makeText(this, "No se pudo guardar el resultado",
                                Toast.LENGTH_SHORT).show();
                    });
                }
            });
        });

    }
    private void elegirJugador(PartidosProgramados partido) {
        if (partido.golesLocal == null || partido.golesVisitante == null) {
            Toast.makeText(this, "Guarda primero el marcador del partido",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        AppDatabase.IO.execute(() -> {
            try {
                AppDatabase db = AppDatabase.getInstance(this);
                ArrayList<com.udh.torneosamigoshito1.model.Jugador> jugadores = new ArrayList<>();
                jugadores.addAll(db.jugadorDao().listarPorEquipo(partido.localId));
                jugadores.addAll(db.jugadorDao().listarPorEquipo(partido.visitanteId));

                String[] opciones = new String[jugadores.size()];
                for (int i = 0; i < jugadores.size(); i++) {
                    com.udh.torneosamigoshito1.model.Jugador jugador = jugadores.get(i);
                    String lado = jugador.equipoId == partido.localId ? "Local" : "Visitante";
                    opciones[i] = jugador.nombre + " (" + lado + ")";
                }

                runOnUiThread(() -> {
                    if (jugadores.isEmpty()) {
                        Toast.makeText(this, "Agrega jugadores a los equipos del partido",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    new AlertDialog.Builder(this)
                            .setTitle("Selecciona un jugador")
                            .setItems(opciones, (dialogo, indice) ->
                                    registrarGolesJugador(partido, jugadores.get(indice)))
                            .setNegativeButton("Cerrar", null)
                            .show();
                });
            } catch (RuntimeException e) {
                runOnUiThread(() -> Toast.makeText(this, "No se pudieron cargar los jugadores",
                        Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void registrarGolesJugador(
            PartidosProgramados partido, com.udh.torneosamigoshito1.model.Jugador jugador) {

        EditText campoGoles = new EditText(this);
        campoGoles.setHint("Goles anotados. Escribe 0 si no anotó");
        campoGoles.setInputType(InputType.TYPE_CLASS_NUMBER);

        AlertDialog dialogo = new AlertDialog.Builder(this)
                .setTitle(jugador.nombre)
                .setView(campoGoles)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Guardar", null)
                .show();

        dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(boton -> {
            int goles;
            try {
                goles = Integer.parseInt(campoGoles.getText().toString().trim());
            } catch (NumberFormatException e) {
                campoGoles.setError("Ingresa la cantidad de goles");
                return;
            }

            int maximo = jugador.equipoId == partido.localId
                    ? partido.golesLocal : partido.golesVisitante;

            if (goles < 0 || goles > maximo) {
                campoGoles.setError("Ingresa un valor entre 0 y " + maximo);
                return;
            }

            boton.setEnabled(false);
            AppDatabase.IO.execute(() -> {
                try {
                    AppDatabase db = AppDatabase.getInstance(this);
                    var estadisticasDao = db.estadisticaJugadorDao();

                    java.util.HashSet<Integer> idsDelEquipo = new java.util.HashSet<>();
                    for (var compañero : db.jugadorDao().listarPorEquipo(jugador.equipoId)) {
                        idsDelEquipo.add(compañero.id);
                    }

                    long golesDeOtros = 0;
                    for (var estadistica : estadisticasDao.listarPorPartido(partido.id)) {
                        if (estadistica.jugadorId != jugador.id
                                && idsDelEquipo.contains(estadistica.jugadorId)) {
                            golesDeOtros += estadistica.goles;
                        }
                    }

                    if (golesDeOtros + goles > maximo) {
                        runOnUiThread(() -> {
                            boton.setEnabled(true);
                            campoGoles.setError(
                                    "La suma de goles del equipo supera el marcador");
                        });
                        return;
                    }

                    estadisticasDao.guardar(
                            new com.udh.torneosamigoshito1.model.EstadisticaJugador(
                                    partido.id, jugador.id, goles));
                    runOnUiThread(() -> {
                        dialogo.dismiss();
                        Toast.makeText(this, "Estadística guardada", Toast.LENGTH_SHORT).show();
                    });
                } catch (RuntimeException e) {
                    runOnUiThread(() -> {
                        boton.setEnabled(true);
                        Toast.makeText(this, "No se pudo guardar la estadística",
                                Toast.LENGTH_SHORT).show();
                    });
                }
            });
        });
    }
}