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
import android.widget.ScrollView;
import android.os.Handler;
import android.os.Looper;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.app.AlertDialog;
import android.graphics.Color;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import java.io.File;


public class SettingsActivity extends Activity {

ImageView btnBack;
SwipeRefreshLayout swipeRefreshSettings;
ScrollView scrollSettings;
boolean isRefreshingUi = false;
Switch swChromeTabs, swVancedPush, swFirebase;

SharedPreferences prefs;
private static final String PREFS_NAME = "modwanz_prefs";

private static final String CHANNEL_ID = "modwanz_push_channel";

private static final int NOTIF_VALORA = 1001;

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
    swFirebase = findViewById(R.id.swFirebase);

    swChromeTabs.setChecked(prefs.getBoolean("chrome_tabs", false));
    swVancedPush.setChecked(prefs.getBoolean("valora_push", false));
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
    setSwitchListener(swVancedPush, "valora_push", "Notifikasi Push Valora");
    setSwitchListener(swFirebase, "firebase", "Analisis Firebase");

    updateNotificationStatus();
    setupAppearanceSection();
    setupSettingsRefresh();
}

private void updateNotificationStatus() {
    boolean valoraPush = prefs.getBoolean("valora_push", false);
    boolean valoraUpdate = prefs.getBoolean("valora_update", false);

    if (valoraPush && valoraUpdate) {
        showNotification("Valora", "Update tersedia", NOTIF_VALORA);
    } else {
        cancelNotification(NOTIF_VALORA);
    }

    NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
    if (!valoraPush && manager != null) {
        manager.cancel(SUMMARY_ID);
    }
}

private void setSwitchListener(final Switch s, final String key, final String label) {
    if (s == null) return;

    s.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
        @Override
        public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
            if (isRefreshingUi) return;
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
                    .addLine("Valora"))
            .setGroup(GROUP_MODWANZ)
            .setGroupSummary(true);

    manager.notify(SUMMARY_ID, summary.build());
}

public void setUpdateStatus(String app, boolean update) {
    if (app != null && app.toLowerCase().contains("valora")) {
        prefs.edit().putBoolean("valora_update", update).apply();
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
    LinkHelper.openUrl(this, url);
}

public void openInstagram(View v) { openLink("https://instagram.com/modwanz"); }
public void openTelegram(View v) { openLink("https://t.me/modwanz"); }
public void openFacebook(View v) { openLink("https://facebook.com/modwanz"); }
public void openWhatsApp(View v) { openLink("https://whatsapp.com/channel/0029VbCTXxT0VycBrYm8cN3m"); }
public void openGithub(View v) { openLink("https://github.com/modwanz"); }
public void openYouTube(View v) { openLink("https://youtube.com/@modwanz"); }

public void openYoutube(View v) { openYouTube(v); }
public void openWhatsapp(View v) { openWhatsApp(v); }


private void setupAppearanceSection() {
    View rowClear = findViewById(R.id.rowClearDownloads);
    if (rowClear != null) {
        rowClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int count = 0;
                File dir = getExternalFilesDir(null);
                if (dir != null && dir.exists()) {
                    File[] files = dir.listFiles();
                    if (files != null) {
                        for (File f : files) {
                            if (f.getName().endsWith(".apk") && f.delete()) count++;
                        }
                    }
                }
                Toast.makeText(SettingsActivity.this,
                        count > 0 ? count + " file APK dihapus" : "Tidak ada file unduhan",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    View rowTheme = findViewById(R.id.rowTheme);
    if (rowTheme != null) {
        rowTheme.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) { showThemeDialog(); }
        });
    }

    View rowAccent = findViewById(R.id.rowAccentColor);
    if (rowAccent != null) {
        rowAccent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) { showAccentColorDialog(); }
        });
    }

    View rowLang = findViewById(R.id.rowLanguage);
    if (rowLang != null) {
        rowLang.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) { showLanguageDialog(); }
        });
    }

    applySettingsTheme();
}

private void applySettingsTheme() {
    ThemeHelper.applyStatusBar(this);
    int bg = ThemeHelper.getBgColor(this);
    int accent = ThemeHelper.getAccentColor(this);

    View root = findViewById(R.id.rootSettings);
    if (root != null) root.setBackgroundColor(bg);

    TextView h1 = findViewById(R.id.tvHeaderPerilaku);
    TextView h2 = findViewById(R.id.tvHeaderPenampilan);
    if (h1 != null) h1.setTextColor(accent);
    if (h2 != null) h2.setTextColor(accent);

    TextView tvThemeVal = findViewById(R.id.tvThemeValue);
    TextView tvAccentVal = findViewById(R.id.tvAccentValue);
    TextView tvLangVal = findViewById(R.id.tvLanguageValue);
    if (tvThemeVal != null) tvThemeVal.setText(ThemeHelper.getThemeModeLabel(this));
    if (tvAccentVal != null) tvAccentVal.setText(ThemeHelper.getAccentHex(this));
    if (tvLangVal != null) tvLangVal.setText(ThemeHelper.getLanguage(this));

    ThemeHelper.tintSwitch(swChromeTabs, accent);
    ThemeHelper.tintSwitch(swVancedPush, accent);
    ThemeHelper.tintSwitch(swFirebase, accent);

    if (swipeRefreshSettings != null) {
        swipeRefreshSettings.setColorSchemeColors(accent);
        swipeRefreshSettings.setProgressBackgroundColorSchemeColor(ThemeHelper.getCardColor(this));
    }
}

private void setupSettingsRefresh() {
    swipeRefreshSettings = findViewById(R.id.swipeRefreshSettings);
    scrollSettings = findViewById(R.id.scroll);
    if (swipeRefreshSettings == null) return;

    swipeRefreshSettings.setColorSchemeColors(ThemeHelper.getAccentColor(this));
    swipeRefreshSettings.setProgressBackgroundColorSchemeColor(ThemeHelper.getCardColor(this));

    swipeRefreshSettings.setOnChildScrollUpCallback(new SwipeRefreshLayout.OnChildScrollUpCallback() {
        @Override
        public boolean canChildScrollUp(SwipeRefreshLayout parent, View child) {
            return scrollSettings != null && scrollSettings.getScrollY() > 0;
        }
    });

    swipeRefreshSettings.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
        @Override
        public void onRefresh() {
            isRefreshingUi = true;
            if (swChromeTabs != null) swChromeTabs.setChecked(prefs.getBoolean("chrome_tabs", false));
            if (swVancedPush != null) swVancedPush.setChecked(prefs.getBoolean("valora_push", false));
            if (swFirebase != null) swFirebase.setChecked(prefs.getBoolean("firebase", false));
            isRefreshingUi = false;

            applySettingsTheme();
            updateNotificationStatus();

            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (swipeRefreshSettings != null) {
                        swipeRefreshSettings.setRefreshing(false);
                    }
                    Toast.makeText(SettingsActivity.this, "Pengaturan diperbarui", Toast.LENGTH_SHORT).show();
                }
            }, 300);
        }
    });
}

private void showThemeDialog() {
    final String[] labels = new String[]{"Standar Sistem", "Tema Terang", "Tema Gelap"};
    showBottomRadioDialog("Tema", labels, ThemeHelper.getThemeMode(this), new OnRadioPicked() {
        @Override
        public void onPicked(int index) {
            ThemeHelper.setThemeMode(SettingsActivity.this, index);
            applySettingsTheme();
            Toast.makeText(SettingsActivity.this, "Tema: " + labels[index], Toast.LENGTH_SHORT).show();
        }
    });
}

private void showLanguageDialog() {
    final String[] langs = new String[]{"Standar Sistem", "Bahasa Indonesia", "English"};
    String cur = ThemeHelper.getLanguage(this);
    int idx = 0;
    for (int i = 0; i < langs.length; i++) {
        if (langs[i].equals(cur)) { idx = i; break; }
    }
    showBottomRadioDialog("Bahasa", langs, idx, new OnRadioPicked() {
        @Override
        public void onPicked(int index) {
            ThemeHelper.setLanguage(SettingsActivity.this, langs[index]);
            applySettingsTheme();
            Toast.makeText(SettingsActivity.this, "Bahasa: " + langs[index], Toast.LENGTH_SHORT).show();
        }
    });
}

private interface OnRadioPicked { void onPicked(int index); }

private void showBottomRadioDialog(String title, String[] options, int selectedIdx, final OnRadioPicked cb) {
    final int accent = ThemeHelper.getAccentColor(this);
    float d = getResources().getDisplayMetrics().density;

    LinearLayout root = new LinearLayout(this);
    root.setOrientation(LinearLayout.VERTICAL);
    root.setBackgroundColor(Color.parseColor("#121212"));
    root.setPadding((int)(20*d), (int)(18*d), (int)(20*d), (int)(18*d));

    TextView tvTitle = new TextView(this);
    tvTitle.setText(title);
    tvTitle.setTextColor(Color.WHITE);
    tvTitle.setTextSize(19f);
    tvTitle.setGravity(Gravity.CENTER);
    tvTitle.setPadding(0, 0, 0, (int)(14*d));
    root.addView(tvTitle);

    final RadioGroup rg = new RadioGroup(this);
    rg.setOrientation(RadioGroup.VERTICAL);
    for (int i = 0; i < options.length; i++) {
        RadioButton rb = new RadioButton(this);
        rb.setId(1000 + i);
        rb.setText("   " + options[i]);
        rb.setTextColor(Color.WHITE);
        rb.setTextSize(15f);
        rb.setPadding((int)(4*d), (int)(12*d), (int)(4*d), (int)(12*d));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            rb.setButtonTintList(android.content.res.ColorStateList.valueOf(accent));
        }
        rg.addView(rb);
    }
    rg.check(1000 + selectedIdx);
    root.addView(rg);

    Button btnSave = new Button(this);
    btnSave.setText("SIMPAN");
    btnSave.setTextColor(ThemeHelper.getContrastTextColor(accent));
    btnSave.setBackground(ThemeHelper.createRoundedDrawable(accent, 8f, this));
    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, (int)(46*d));
    lp.topMargin = (int)(16*d);
    btnSave.setLayoutParams(lp);
    root.addView(btnSave);

    final AlertDialog dialog = new AlertDialog.Builder(this).setView(root).create();
    btnSave.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            int checked = rg.getCheckedRadioButtonId() - 1000;
            if (checked >= 0 && checked < options.length) cb.onPicked(checked);
            dialog.dismiss();
        }
    });

    dialog.show();
    Window w = dialog.getWindow();
    if (w != null) {
        w.setBackgroundDrawableResource(android.R.color.transparent);
        w.setGravity(Gravity.BOTTOM);
        w.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
    }
}

private void showAccentColorDialog() {
    View view = getLayoutInflater().inflate(R.layout.dialog_accent_picker, null);
    final ColorWheelView wheel = view.findViewById(R.id.colorWheel);
    final EditText etHex = view.findViewById(R.id.etHexColor);
    final TextView btnReset = view.findViewById(R.id.btnResetColor);
    final Button btnSave = view.findViewById(R.id.btnSaveColor);
    ImageView btnClose = view.findViewById(R.id.btnClosePicker);

    final int[] picked = new int[]{ThemeHelper.getAccentColor(this)};
    final boolean[] updatingHex = new boolean[]{false};

    Runnable refreshButtons = new Runnable() {
        @Override
        public void run() {
            btnReset.setTextColor(picked[0]);
            btnSave.setBackground(ThemeHelper.createRoundedDrawable(picked[0], 8f, SettingsActivity.this));
            btnSave.setTextColor(ThemeHelper.getContrastTextColor(picked[0]));
        }
    };

    wheel.setColor(picked[0]);
    etHex.setText(String.format("#%06X", (0xFFFFFF & picked[0])));
    refreshButtons.run();

    wheel.setOnColorChangeListener(new ColorWheelView.OnColorChangeListener() {
        @Override
        public void onColorChanged(int color) {
            picked[0] = color;
            updatingHex[0] = true;
            etHex.setText(String.format("#%06X", (0xFFFFFF & color)));
            updatingHex[0] = false;
            refreshButtons.run();
        }
    });

    etHex.addTextChangedListener(new TextWatcher() {
        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
        @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
        @Override
        public void afterTextChanged(Editable s) {
            if (updatingHex[0]) return;
            String txt = s.toString().trim();
            if (txt.matches("^#[0-9A-Fa-f]{6}$")) {
                picked[0] = Color.parseColor(txt);
                wheel.setColor(picked[0]);
                refreshButtons.run();
            }
        }
    });

    final AlertDialog dialog = new AlertDialog.Builder(this).setView(view).create();

    btnClose.setOnClickListener(new View.OnClickListener() {
        @Override public void onClick(View v) { dialog.dismiss(); }
    });

    btnReset.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            picked[0] = ThemeHelper.DEFAULT_ACCENT;
            wheel.setColor(picked[0]);
            updatingHex[0] = true;
            etHex.setText("#6AFF2E");
            updatingHex[0] = false;
            refreshButtons.run();
        }
    });

    btnSave.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            ThemeHelper.setAccentColor(SettingsActivity.this, picked[0]);
            applySettingsTheme();
            dialog.dismiss();
            Toast.makeText(SettingsActivity.this, "Aksen warna disimpan!", Toast.LENGTH_SHORT).show();
        }
    });

    dialog.show();
    if (dialog.getWindow() != null) {
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
    }
}

}
