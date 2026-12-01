package com.udh.torneosamigoshito1.model;

public class PosicionEquipo {

    public final Equipo equipo;
    public int jugados;
    public int ganados;
    public int empatados;
    public int perdidos;
    public int golesFavor;
    public int golesContra;

    public PosicionEquipo(Equipo equipo) {
        this.equipo = equipo;
    }

    public int getPuntos() {
        return ganados * 3 + empatados;
    }

    public int getDiferenciaGoles() {
        return golesFavor - golesContra;
    }
}