package com.udh.torneosamigoshito1.model;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface EstadisticaJugadorAccesoDatos {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void guardar(EstadisticaJugador estadistica);

    @Query("SELECT * FROM estadisticas_jugador WHERE partidoId = :partidoId")
    List<EstadisticaJugador> listarPorPartido(int partidoId);

    @Query("SELECT * FROM estadisticas_jugador WHERE jugadorId = :jugadorId")
    List<EstadisticaJugador> listarPorJugador(int jugadorId);
}