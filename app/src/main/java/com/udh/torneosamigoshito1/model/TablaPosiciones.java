package com.udh.torneosamigoshito1.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Collections;

public class TablaPosiciones {

    public static List<PosicionEquipo> calcular(
            List<Equipo> equipos, List<PartidosProgramados> partidos) {

        List<PosicionEquipo> posiciones = new ArrayList<>();
        Map<Integer, PosicionEquipo> posicionesPorId = new HashMap<>();

        for (Equipo equipo : equipos) {
            PosicionEquipo posicion = new PosicionEquipo(equipo);
            posiciones.add(posicion);
            posicionesPorId.put(equipo.id, posicion);
        }

        for (PartidosProgramados partido : partidos) {
            if (partido.golesLocal == null || partido.golesVisitante == null) {
                continue;
            }

            PosicionEquipo local = posicionesPorId.get(partido.localId);
            PosicionEquipo visitante = posicionesPorId.get(partido.visitanteId);

            if (local == null || visitante == null) {
                continue;
            }

            registrarResultado(local, partido.golesLocal, partido.golesVisitante);
            registrarResultado(visitante, partido.golesVisitante, partido.golesLocal);
        }

        Collections.sort(posiciones, (primero, segundo) -> {
            int porPuntos = Integer.compare(segundo.getPuntos(), primero.getPuntos());
            if (porPuntos != 0) {
                return porPuntos;
            }

            int porDiferencia = Integer.compare(
                    segundo.getDiferenciaGoles(), primero.getDiferenciaGoles());
            if (porDiferencia != 0) {
                return porDiferencia;
            }

            return primero.equipo.getNombre().compareToIgnoreCase(segundo.equipo.getNombre());
        });

        return posiciones;
    }

    private static void registrarResultado(PosicionEquipo posicion, int favor, int contra) {
        posicion.jugados++;
        posicion.golesFavor += favor;
        posicion.golesContra += contra;

        if (favor > contra) {
            posicion.ganados++;
        } else if (favor == contra) {
            posicion.empatados++;
        } else {
            posicion.perdidos++;
        }
    }
}