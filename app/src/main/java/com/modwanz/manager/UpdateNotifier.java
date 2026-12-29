package com.modwanz.manager;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.BitmapFactory;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class UpdateNotifier {

    public static final String CHANNEL_ID = "modwanz_valora_updates";
    public static final int NOTIF_VALORA_ID = 1001;
    private static final int LEGACY_SUMMARY_ID = 9999;

    private static final String PREFS_NAME = "modwanz_prefs";
    private static final String KEY_VALORA_PUSH = "valora_push";
    private static final String KEY_VALORA_UPDATE = "valora_update";
    private static final String KEY_VALORA_LATEST = "valora_latest";
    private static final String KEY_VALORA_PKG = "valora_pkg";
    private static final String DEFAULT_VALORA_PKG = "com.valora.music";
    private static final String CREW_JSON_URL = "https://raw.githubusercontent.com/modwanz-ux/manager/refs/heads/main/crew.json";

    public static void ensureChannel(Context c) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    LangHelper.t(c, "Pembaruan Valora", "Valora Updates"),
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription(LangHelper.t(c,
                    "Notifikasi saat pembaruan Valora tersedia",
                    "Notifications when a Valora update is available"));
            channel.setShowBadge(true);
            channel.enableLights(true);
            channel.enableVibration(true);
            nm.createNotificationChannel(channel);
        }
    }

    private static String getInstalledVersion(Context c, String pkg) {
        if (pkg == null || pkg.trim().isEmpty()) return null;
        try {
            String ver = c.getPackageManager().getPackageInfo(pkg.trim(), 0).versionName;
            return ver != null ? ver.trim() : null;
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean isValoraUpdateAvailable(Context c, String pkg, String latestVersion) {
        String installed = getInstalledVersion(c, pkg);
        String latest = latestVersion != null ? latestVersion.trim() : "";
        return installed != null && !latest.isEmpty() && !installed.equals(latest);
    }

    public static void check(Context c, AppModel m, String installedVersion) {
        if (c == null || m == null || m.name == null) return;
        if (!m.name.toLowerCase().contains("valora")) return;

        String pkg = (m.packageName != null && !m.packageName.trim().isEmpty())
                ? m.packageName.trim() : DEFAULT_VALORA_PKG;
        String latest = m.latest != null ? m.latest.trim() : "";
        String installed = installedVersion != null ? installedVersion.trim() : getInstalledVersion(c, pkg);
        boolean hasUpdate = installed != null && !latest.isEmpty() && !installed.equals(latest);

        SharedPreferences prefs = c.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
                .putString(KEY_VALORA_PKG, pkg)
                .putString(KEY_VALORA_LATEST, latest)
                .putBoolean(KEY_VALORA_UPDATE, hasUpdate)
                .apply();

        syncValoraNotification(c, false);
    }

    public static void syncValoraNotification(final Context c, boolean fetchIfUnknown) {
        if (c == null) return;
        SharedPreferences prefs = c.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean pushEnabled = prefs.getBoolean(KEY_VALORA_PUSH, false);

        if (!pushEnabled) {
            cancelValoraNotification(c);
            return;
        }

        String pkg = prefs.getString(KEY_VALORA_PKG, DEFAULT_VALORA_PKG);
        String latest = prefs.getString(KEY_VALORA_LATEST, "");

        if (latest.trim().isEmpty() && fetchIfUnknown) {
            fetchAndSyncAsync(c.getApplicationContext());
            return;
        }

        boolean hasUpdate = isValoraUpdateAvailable(c, pkg, latest);
        prefs.edit().putBoolean(KEY_VALORA_UPDATE, hasUpdate).apply();

        if (hasUpdate) {
            showValoraNotification(c, latest.trim());
        } else {
            cancelValoraNotification(c);
        }
    }

    private static void fetchAndSyncAsync(final Context appCtx) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                HttpURLConnection conn = null;
                BufferedReader br = null;
                try {
                    URL url = new URL(CREW_JSON_URL + "?t=" + System.currentTimeMillis());
                    conn = (HttpURLConnection) url.openConnection();
                    conn.setUseCaches(false);
                    conn.setRequestProperty("Cache-Control", "no-cache");
                    conn.setConnectTimeout(8000);
                    conn.setReadTimeout(8000);
                    br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);

                    JSONObject root = new JSONObject(sb.toString());
                    if (root.has("apps")) {
                        JSONArray arr = root.getJSONArray("apps");
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject o = arr.getJSONObject(i);
                            String name = o.optString("name", "");
                            if (name.toLowerCase().contains("valora")) {
                                String pkg = o.optString("packageName", DEFAULT_VALORA_PKG).trim();
                                String latest = o.optString("latest", "").trim();
                                boolean hasUpdate = isValoraUpdateAvailable(appCtx, pkg, latest);
                                appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                                        .edit()
                                        .putString(KEY_VALORA_PKG, pkg)
                                        .putString(KEY_VALORA_LATEST, latest)
                                        .putBoolean(KEY_VALORA_UPDATE, hasUpdate)
                                        .apply();
                                syncValoraNotification(appCtx, false);
                                break;
                            }
                        }
                    }
                } catch (Exception ignored) {
                } finally {
                    try { if (br != null) br.close(); } catch (Exception ignored) {}
                    try { if (conn != null) conn.disconnect(); } catch (Exception ignored) {}
                }
            }
        }).start();
    }

    public static void showValoraNotification(Context c, String latestVersion) {
        if (c == null) return;
        if (Build.VERSION.SDK_INT >= 33) {
            if (c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }

        ensureChannel(c);
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;

        Intent intent = new Intent(c, MainActivity.class);
        intent.setAction("OPEN_UPDATE");
        intent.putExtra("open_app", "Valora");
        intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        int piFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            piFlags |= PendingIntent.FLAG_IMMUTABLE;
        }
        PendingIntent pendingIntent = PendingIntent.getActivity(c, NOTIF_VALORA_ID, intent, piFlags);

        String title = LangHelper.t(c, "Update Valora Tersedia", "Valora Update Available");
        String body = (latestVersion != null && !latestVersion.isEmpty())
                ? LangHelper.t(c,
                        "Versi terbaru " + latestVersion + " siap diunduh di Modwanz Manager.",
                        "Latest version " + latestVersion + " is ready to download in Modwanz Manager.")
                : LangHelper.t(c,
                        "Pembaruan baru Valora tersedia untuk diunduh.",
                        "A new Valora update is available to download.");

        Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder = new Notification.Builder(c, CHANNEL_ID);
            builder.setBadgeIconType(Notification.BADGE_ICON_SMALL);
        } else {
            builder = new Notification.Builder(c);
            builder.setPriority(Notification.PRIORITY_HIGH);
            builder.setDefaults(Notification.DEFAULT_ALL);
        }

        builder.setContentTitle(title)
                .setContentText(body)
                .setStyle(new Notification.BigTextStyle().bigText(body))
                .setSmallIcon(R.drawable.ic_update)
                .setLargeIcon(BitmapFactory.decodeResource(c.getResources(), R.mipmap.ic_launcher))
                .setNumber(1)
                .setAutoCancel(false)
                .setOngoing(false)
                .setOnlyAlertOnce(true)
                .setShowWhen(true)
                .setContentIntent(pendingIntent);

        nm.notify(NOTIF_VALORA_ID, builder.build());
    }

    public static void cancelValoraNotification(Context c) {
        if (c == null) return;
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        nm.cancel(NOTIF_VALORA_ID);
        nm.cancel(LEGACY_SUMMARY_ID);
        nm.cancel("Valora".hashCode());
    }
}
