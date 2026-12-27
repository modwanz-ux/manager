package com.modwanz.manager;

import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TaskStackBuilder;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.Toast;

public class SettingsActivity extends Activity {

ImageView btnBack;
Switch swChromeTabs, swVancedPush, swMicroGPush, swFirebase;

SharedPreferences prefs;
private static final String PREFS_NAME = "modwanz_prefs";

private static final String CHANNEL_ID = "modwanz_push_channel";

private static final int NOTIF_RZX = 1001;
private static final int NOTIF_SUPPORTWANZ = 1002;

private static final String GROUP_MODWANZ = "modwanz_group";
private static final int SUMMARY_ID = 9999;

@Override
protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);

    try {
        if (getActionBar() != null) {
            getActionBar().hide();
        }
    } catch (Exception ignored) {}

    setContentView(R.layout.activity_settings);

    prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

    createNotificationChannel();

    btnBack = findViewById(R.id.btnBack);
    swChromeTabs = findViewById(R.id.swChromeTabs);
    swVancedPush = findViewById(R.id.swVancedPush);
    swMicroGPush = findViewById(R.id.swMicroGPush);
    swFirebase = findViewById(R.id.swFirebase);

    swChromeTabs.setChecked(prefs.getBoolean("chrome_tabs", false));
    swVancedPush.setChecked(prefs.getBoolean("rzx_push", false));
    swMicroGPush.setChecked(prefs.getBoolean("supportwanz_push", false));
    swFirebase.setChecked(prefs.getBoolean("firebase", false));

    if (btnBack != null) {
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    setSwitchListener(swChromeTabs, "chrome_tabs", "Chrome Custom Tabs");
    setSwitchListener(swVancedPush, "rzx_push", "Notif Rz YouTube X Premium");
    setSwitchListener(swMicroGPush, "supportwanz_push", "Notif Support Wanz");
    setSwitchListener(swFirebase, "firebase", "Analisis Firebase");

    updateNotificationStatus();
}

private void updateNotificationStatus() {

    boolean rzxPush = prefs.getBoolean("rzx_push", false);
    boolean supportPush = prefs.getBoolean("supportwanz_push", false);

    boolean rzxUpdate = prefs.getBoolean("rzx_update", false);
    boolean supportUpdate = prefs.getBoolean("supportwanz_update", false);

    if (rzxPush && rzxUpdate) {
        showNotification("Rz YouTube X Premium", "Update tersedia", NOTIF_RZX);
    } else {
        cancelNotification(NOTIF_RZX);
    }

    if (supportPush && supportUpdate) {
        showNotification("Support Wanz", "Update tersedia", NOTIF_SUPPORTWANZ);
    } else {
        cancelNotification(NOTIF_SUPPORTWANZ);
    }


    NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

    if (!rzxPush && !supportPush) {
        manager.cancel(SUMMARY_ID);
    }
}

private void setSwitchListener(final Switch s, final String key, final String label) {
    if (s == null) return;

    s.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
        @Override
        public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
            prefs.edit().putBoolean(key, isChecked).apply();
            Toast.makeText(SettingsActivity.this, label + ": " + (isChecked ? "ON" : "OFF"), Toast.LENGTH_SHORT).show();
            updateNotificationStatus();
        }
    });
}

private void showNotification(String title, String message, int id) {

    NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

    Notification.Builder builder;

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        builder = new Notification.Builder(this, CHANNEL_ID);
    } else {
        builder = new Notification.Builder(this);
    }

    Intent intent = new Intent(this, MainActivity.class);
    intent.setAction("OPEN_UPDATE");

    TaskStackBuilder stackBuilder = TaskStackBuilder.create(this);
    stackBuilder.addParentStack(MainActivity.class);
    stackBuilder.addNextIntent(intent);

    PendingIntent pendingIntent = stackBuilder.getPendingIntent(
            id,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
    );

    builder.setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(android.R.drawable.stat_notify_more)
            .setOngoing(true)
            .setAutoCancel(false)
            .setGroup(GROUP_MODWANZ)
            .setContentIntent(pendingIntent);

    manager.notify(id, builder.build());

    Notification.Builder summary;

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        summary = new Notification.Builder(this, CHANNEL_ID);
    } else {
        summary = new Notification.Builder(this);
    }

    summary.setContentTitle("Modwanz")
            .setContentText("Notifikasi aplikasi")
            .setSmallIcon(android.R.drawable.stat_notify_more)
            .setStyle(new Notification.InboxStyle()
                    .addLine("Rz YouTube X Premium")
                    .addLine("Support Wanz"))
            .setGroup(GROUP_MODWANZ)
            .setGroupSummary(true);

    manager.notify(SUMMARY_ID, summary.build());
}

public void setUpdateStatus(String app, boolean update) {

    if (app.equals("rzx")) {
        prefs.edit().putBoolean("rzx_update", update).apply();
    }

    if (app.equals("support")) {
        prefs.edit().putBoolean("supportwanz_update", update).apply();
    }

    updateNotificationStatus();
}

private void cancelNotification(int id) {
    NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
    manager.cancel(id);
}

private void createNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Modwanz Push",
                NotificationManager.IMPORTANCE_DEFAULT
        );

        channel.setDescription("Push Notification Modwanz");

        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        manager.createNotificationChannel(channel);
    }
}

public void openCustomUrl(View v) {
    openLink("https://github.com/modwanz");
}

private void openLink(String url) {
    try {
        Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        startActivity(i);
    } catch (Exception e) {
        Toast.makeText(this, "Tidak dapat membuka link", Toast.LENGTH_SHORT).show();
    }
}

public void openInstagram(View v) { openLink("https://instagram.com/modwanz"); }
public void openTelegram(View v) { openLink("https://t.me/modwanz"); }
public void openFacebook(View v) { openLink("https://facebook.com/modwanz"); }
public void openWhatsApp(View v) { openLink("https://whatsapp.com/channel/0029VbCTXxT0VycBrYm8cN3m"); }
public void openGithub(View v) { openLink("https://github.com/modwanz"); }
public void openYouTube(View v) { openLink("https://youtube.com/@modwanz"); }

public void openYoutube(View v) { openYouTube(v); }
public void openWhatsapp(View v) { openWhatsApp(v); }

}