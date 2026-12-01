package com.udh.torneosamigoshito1.controller;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;

public class AvisoPartidos extends BroadcastReceiver {

    public static final String EXTRA_PARTIDO_ID = "partidoId";
    public static final String EXTRA_MENSAJE = "mensaje";
    private static final String CANAL = "proximos_partidos";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        int partidoId = intent.getIntExtra(EXTRA_PARTIDO_ID, -1);
        String mensaje = intent.getStringExtra(EXTRA_MENSAJE);
        if (partidoId == -1 || mensaje == null) {
            return;
        }

        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel canal = new NotificationChannel(
                    CANAL, "Próximos partidos", NotificationManager.IMPORTANCE_DEFAULT
            );
            manager.createNotificationChannel(canal);
        }

        Intent abrirPartidos = new Intent(context, ListaPartidosActivity.class);
        PendingIntent alTocar = PendingIntent.getActivity(
                context, partidoId, abrirPartidos, PendingIntent.FLAG_IMMUTABLE
        );

        manager.notify(partidoId, new NotificationCompat.Builder(context, CANAL)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Próximo partido")
                .setContentText(mensaje)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(mensaje))
                .setDefaults(NotificationCompat.DEFAULT_SOUND)
                .setContentIntent(alTocar)
                .setAutoCancel(true)
                .build());
    }
}