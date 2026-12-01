package com.udh.torneosamigoshito1.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;

@Entity(
        tableName = "estadisticas_jugador",
        primaryKeys = {"partidoId", "jugadorId"},
        foreignKeys = {
                @ForeignKey(
                        entity = PartidosProgramados.class,
                        parentColumns = "id",
                        childColumns = "partidoId",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = Jugador.class,
                        parentColumns = "id",
                        childColumns = "jugadorId",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {@Index("jugadorId")}
)
public class EstadisticaJugador {

    public int partidoId;
    public int jugadorId;
    public int goles;

    public EstadisticaJugador(int partidoId, int jugadorId, int goles) {
        this.partidoId = partidoId;
        this.jugadorId = jugadorId;
        this.goles = goles;
    }
}