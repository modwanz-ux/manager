package com.modwanz.manager;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

public class UpdateNotifier {

    public static void check(Context c, AppModel m, String installedVersion) {

        SharedPreferences prefs =
                c.getSharedPreferences("modwanz_prefs", Context.MODE_PRIVATE);

        boolean allowNotification = false;

        if (m.name.equalsIgnoreCase("Rz YouTube X Premium")) {
            allowNotification = prefs.getBoolean("rzx_push", false);
        }

        if (m.name.equalsIgnoreCase("Support Wanz")) {
            allowNotification = prefs.getBoolean("supportwanz_push", false);
        }

        NotificationManager nm =
                (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);

        if (nm == null) return;

        if (!allowNotification) {
            nm.cancel(m.name.hashCode());
            prefs.edit().putBoolean("notif_" + m.name, false).apply();
            return;
        }

        if (installedVersion == null) {
            nm.cancel(m.name.hashCode());
            prefs.edit().putBoolean("notif_" + m.name, false).apply();
            return;
        }

        if (installedVersion.equals(m.latest)) {
            nm.cancel(m.name.hashCode());
            prefs.edit().putBoolean("notif_" + m.name, false).apply();
            return;
        }

        boolean shown = prefs.getBoolean("notif_" + m.name, false);

        if (shown) return;

        String CHANNEL_ID = "modwanz_push_channel";

        Notification.Builder builder;

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            builder = new Notification.Builder(c, CHANNEL_ID);
        } else {
            builder = new Notification.Builder(c);
        }

        Intent intent = new Intent(c, MainActivity.class);
        intent.putExtra("open_app", m.name);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                c,
                m.name.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Notification n =
                builder
                        .setContentTitle(m.name)
                        .setContentText("Update tersedia")
                        .setSmallIcon(R.drawable.ic_update)
                        .setAutoCancel(true)
                        .setContentIntent(pendingIntent)
                        .build();

        if (android.os.Build.VERSION.SDK_INT >= 33) {
            if (c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }

        nm.notify(m.name.hashCode(), n);

        prefs.edit().putBoolean("notif_" + m.name, true).apply();
    }
}