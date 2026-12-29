package com.modwanz.manager;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TaskStackBuilder;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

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

        setSwitchListener(swChromeTabs, "chrome_tabs", "Chrome Custom Tabs", "Chrome Custom Tabs");
        setSwitchListener(swVancedPush, "valora_push", "Notifikasi Push Valora", "Valora Push Notifications");
        setSwitchListener(swFirebase, "firebase", "Analisis Firebase", "Firebase Analytics");

        updateNotificationStatus();
        setupAppearanceSection();
        setupSettingsRefresh();
        applySettingsLanguage();
    }

    private void updateNotificationStatus() {
        boolean valoraPush = prefs.getBoolean("valora_push", false);
        boolean valoraUpdate = prefs.getBoolean("valora_update", false);

        if (valoraPush && valoraUpdate) {
            showNotification("Valora", LangHelper.t(this, "Update tersedia", "Update available"), NOTIF_VALORA);
        } else {
            cancelNotification(NOTIF_VALORA);
        }

        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (!valoraPush && manager != null) {
            manager.cancel(SUMMARY_ID);
        }
    }

    private void setSwitchListener(final Switch s, final String key, final String labelId, final String labelEn) {
        if (s == null) return;

        s.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isRefreshingUi) return;
                prefs.edit().putBoolean(key, isChecked).apply();
                String lbl = LangHelper.t(SettingsActivity.this, labelId, labelEn);
                Toast.makeText(SettingsActivity.this, lbl + ": " + (isChecked ? "ON" : "OFF"), Toast.LENGTH_SHORT).show();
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
                .setContentText(LangHelper.t(this, "Notifikasi aplikasi", "App notifications"))
                .setSmallIcon(android.R.drawable.stat_notify_more)
                .setStyle(new Notification.InboxStyle().addLine("Valora"))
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
        if (manager != null) manager.cancel(id);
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
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }

    public void openCustomUrl(View v) { openLink("https://github.com/modwanz"); }
    private void openLink(String url) { LinkHelper.openUrl(this, url); }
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
                    String msg = count > 0
                            ? LangHelper.t(SettingsActivity.this, count + " file APK dihapus", count + " APK file(s) deleted")
                            : LangHelper.t(SettingsActivity.this, "Tidak ada file unduhan", "No downloaded files");
                    Toast.makeText(SettingsActivity.this, msg, Toast.LENGTH_SHORT).show();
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

        View rowDisplayStyle = findViewById(R.id.rowDisplayStyle);
        if (rowDisplayStyle != null) {
            rowDisplayStyle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) { showDisplayStyleDialog(); }
            });
        }

        applySettingsTheme();
    }

    private void setTextById(int id, String text) {
        TextView tv = findViewById(id);
        if (tv != null) tv.setText(text);
    }

    private void applySettingsLanguage() {
        setTextById(R.id.tvSettingsTitle, LangHelper.t(this, "Pengaturan", "Settings"));
        setTextById(R.id.tvHeaderPerilaku, LangHelper.t(this, "PERILAKU", "BEHAVIOR"));
        setTextById(R.id.tvChromeTabsTitle, LangHelper.t(this, "Gunakan Chrome Custom Tabs", "Use Chrome Custom Tabs"));
        setTextById(R.id.tvChromeTabsDesc, LangHelper.t(this, "Tautan akan terbuka di Chrome Custom Tabs", "Links will open in Chrome Custom Tabs"));
        setTextById(R.id.tvValoraPushTitle, LangHelper.t(this, "Notifikasi Push Valora", "Valora Push Notifications"));
        setTextById(R.id.tvValoraPushDesc, LangHelper.t(this, "Terima notifikasi push saat pembaruan Valora dirilis", "Receive push notifications when a Valora update is released"));
        setTextById(R.id.tvFirebaseTitle, LangHelper.t(this, "Analisis Firebase", "Firebase Analytics"));
        setTextById(R.id.tvFirebaseDesc, LangHelper.t(this, "Mengumpulkan informasi tentang performa aplikasi dan catatan crash", "Collect app performance information and crash reports"));
        setTextById(R.id.tvClearDownloadsTitle, LangHelper.t(this, "Hapus file yang diunduh", "Clear downloaded files"));

        setTextById(R.id.tvHeaderPenampilan, LangHelper.t(this, "PENAMPILAN", "APPEARANCE"));
        setTextById(R.id.tvThemeTitle, LangHelper.t(this, "Tema", "Theme"));
        setTextById(R.id.tvThemeValue, ThemeHelper.getThemeModeLabel(this));
        setTextById(R.id.tvAccentTitle, LangHelper.t(this, "Aksen Warna", "Accent Color"));
        setTextById(R.id.tvAccentValue, ThemeHelper.getAccentHex(this));
        setTextById(R.id.tvLanguageTitle, LangHelper.t(this, "Bahasa", "Language"));
        setTextById(R.id.tvLanguageValue, LangHelper.getLanguageDisplayLabel(this));
        setTextById(R.id.tvDisplayStyleTitle, LangHelper.t(this, "Gaya Tampilan", "Display Style"));
        setTextById(R.id.tvDisplayStyleValue, DisplayStyleHelper.getCurrentStyleName(this));
    }

    private void applySettingsTheme() {
        ThemeHelper.applyStatusBar(this);
        int bg = ThemeHelper.getBgColor(this);
        int primaryTxt = ThemeHelper.getPrimaryTextColor(this);
        int secondaryTxt = ThemeHelper.getSecondaryTextColor(this);
        int accent = ThemeHelper.getAccentColor(this);

        View root = findViewById(R.id.rootSettings);
        if (root != null) root.setBackgroundColor(bg);

        if (btnBack != null) btnBack.setColorFilter(primaryTxt);
        View div = findViewById(R.id.dividerSettings);
        if (div != null) div.setBackgroundColor(ThemeHelper.getDividerColor(this));

        TextView h1 = findViewById(R.id.tvHeaderPerilaku);
        TextView h2 = findViewById(R.id.tvHeaderPenampilan);
        if (h1 != null) h1.setTextColor(accent);
        if (h2 != null) h2.setTextColor(accent);

        int[] primaryIds = new int[]{
            R.id.tvSettingsTitle, R.id.tvChromeTabsTitle, R.id.tvValoraPushTitle,
            R.id.tvFirebaseTitle, R.id.tvClearDownloadsTitle,
            R.id.tvThemeTitle, R.id.tvAccentTitle, R.id.tvLanguageTitle,
            R.id.tvDisplayStyleTitle
        };
        for (int id : primaryIds) {
            TextView tv = findViewById(id);
            if (tv != null) tv.setTextColor(primaryTxt);
        }

        int[] secondaryIds = new int[]{
            R.id.tvChromeTabsDesc, R.id.tvValoraPushDesc, R.id.tvFirebaseDesc,
            R.id.tvThemeValue, R.id.tvAccentValue, R.id.tvLanguageValue,
            R.id.tvDisplayStyleValue
        };
        for (int id : secondaryIds) {
            TextView tv = findViewById(id);
            if (tv != null) tv.setTextColor(secondaryTxt);
        }

        setTextById(R.id.tvThemeValue, ThemeHelper.getThemeModeLabel(this));
        setTextById(R.id.tvAccentValue, ThemeHelper.getAccentHex(this));
        setTextById(R.id.tvLanguageValue, LangHelper.getLanguageDisplayLabel(this));
        setTextById(R.id.tvDisplayStyleValue, DisplayStyleHelper.getCurrentStyleName(this));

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
                applySettingsLanguage();
                updateNotificationStatus();

                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (swipeRefreshSettings != null) {
                            swipeRefreshSettings.setRefreshing(false);
                        }
                        Toast.makeText(SettingsActivity.this,
                                LangHelper.t(SettingsActivity.this, "Pengaturan diperbarui", "Settings refreshed"),
                                Toast.LENGTH_SHORT).show();
                    }
                }, 300);
            }
        });
    }

    private void showThemeDialog() {
        final String[] labels = new String[]{
                LangHelper.t(this, "Standar Sistem", "System Default"),
                LangHelper.t(this, "Tema Terang", "Light Theme"),
                LangHelper.t(this, "Tema Gelap", "Dark Theme")
        };
        showBottomRadioDialog(LangHelper.t(this, "Tema", "Theme"), labels, ThemeHelper.getThemeMode(this), new OnRadioPicked() {
            @Override
            public void onPicked(int index) {
                ThemeHelper.setThemeMode(SettingsActivity.this, index);
                applySettingsTheme();
                applySettingsLanguage();
                Toast.makeText(SettingsActivity.this,
                        LangHelper.t(SettingsActivity.this, "Tema: ", "Theme: ") + labels[index],
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showLanguageDialog() {
        final String[] storedKeys = new String[]{"Standar Sistem", "Bahasa Indonesia", "English"};
        final String[] displayLabels = new String[]{
                LangHelper.t(this, "Standar Sistem", "System Default"),
                "Bahasa Indonesia",
                "English"
        };
        String cur = ThemeHelper.getLanguage(this);
        int idx = 0;
        if ("Bahasa Indonesia".equalsIgnoreCase(cur) || "id".equalsIgnoreCase(cur)) {
            idx = 1;
        } else if ("English".equalsIgnoreCase(cur) || "en".equalsIgnoreCase(cur)) {
            idx = 2;
        }
        showBottomRadioDialog(LangHelper.t(this, "Bahasa", "Language"), displayLabels, idx, new OnRadioPicked() {
            @Override
            public void onPicked(int index) {
                ThemeHelper.setLanguage(SettingsActivity.this, storedKeys[index]);
                applySettingsLanguage();
                applySettingsTheme();
                Toast.makeText(SettingsActivity.this,
                        LangHelper.t(SettingsActivity.this, "Bahasa: ", "Language: ") + LangHelper.getLanguageDisplayLabel(SettingsActivity.this),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDisplayStyleDialog() {
        final float d = getResources().getDisplayMetrics().density;
        final boolean light = ThemeHelper.isLightMode(this);
        final int accent = ThemeHelper.getAccentColor(this);
        final int sheetBg = ThemeHelper.getCardColor(this);
        final int primaryTxt = ThemeHelper.getPrimaryTextColor(this);
        final int secondaryTxt = ThemeHelper.getSecondaryTextColor(this);
        final int divider = ThemeHelper.getDividerColor(this);

        final int[] selectedId = new int[]{DisplayStyleHelper.getStyleId(this)};
        final int count = DisplayStyleHelper.getCount();
        final LinearLayout[] tileViews = new LinearLayout[count];
        final TextView[] checkViews = new TextView[count];
        final TextView[] tagViews = new TextView[count];

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(ThemeHelper.createTopRoundedDrawable(sheetBg, 22f, this));
        root.setPadding((int)(16 * d), (int)(10 * d), (int)(16 * d), (int)(16 * d));

        // Drag handle pill
        View handle = new View(this);
        handle.setBackground(ThemeHelper.createRoundedDrawable(ThemeHelper.withAlpha(secondaryTxt, 95), 4f, this));
        LinearLayout.LayoutParams handleLp = new LinearLayout.LayoutParams((int)(38 * d), (int)(4 * d));
        handleLp.gravity = Gravity.CENTER_HORIZONTAL;
        handleLp.bottomMargin = (int)(12 * d);
        handle.setLayoutParams(handleLp);
        root.addView(handle);

        // Title & subtitle
        TextView tvTitle = new TextView(this);
        tvTitle.setText(LangHelper.t(this, "Gaya Tampilan", "Display Style"));
        tvTitle.setTextColor(primaryTxt);
        tvTitle.setTextSize(19f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setGravity(Gravity.CENTER);
        root.addView(tvTitle);

        TextView tvSub = new TextView(this);
        tvSub.setText(LangHelper.t(this,
                "Pilih dari 25 gaya antarmuka profesional",
                "Choose from 25 professional interface styles"));
        tvSub.setTextColor(secondaryTxt);
        tvSub.setTextSize(12f);
        tvSub.setGravity(Gravity.CENTER);
        tvSub.setPadding(0, (int)(2 * d), 0, (int)(12 * d));
        root.addView(tvSub);

        // Scrollable 2-column visual style grid
        ScrollView sv = new ScrollView(this);
        sv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        sv.setVerticalScrollBarEnabled(false);
        int maxGridHeight = Math.min((int)(460 * d),
                (int)(getResources().getDisplayMetrics().heightPixels * 0.60f));
        LinearLayout.LayoutParams svLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, maxGridHeight);
        sv.setLayoutParams(svLp);

        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        grid.setPadding(0, (int)(2 * d), 0, (int)(4 * d));

        final Runnable refreshSelection = new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < count; i++) {
                    boolean active = (i == selectedId[0]);
                    GradientDrawable bg = new GradientDrawable();
                    bg.setCornerRadius(14f * d);
                    if (active) {
                        bg.setColor(DisplayStyleHelper.blendColor(sheetBg, accent, light ? 0.10f : 0.14f));
                        bg.setStroke(Math.max(2, Math.round(2f * d)), accent);
                    } else {
                        bg.setColor(light ? Color.parseColor("#F8F9FB") : Color.parseColor("#161618"));
                        bg.setStroke(Math.max(1, Math.round(1f * d)), divider);
                    }
                    if (tileViews[i] != null) tileViews[i].setBackground(bg);
                    if (checkViews[i] != null) checkViews[i].setVisibility(active ? View.VISIBLE : View.GONE);
                    if (tagViews[i] != null) tagViews[i].setTextColor(active ? accent : secondaryTxt);
                }
            }
        };

        for (int rowIdx = 0; rowIdx < count; rowIdx += 2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rowLp.bottomMargin = (int)(10 * d);
            row.setLayoutParams(rowLp);

            for (int col = 0; col < 2; col++) {
                final int idx = rowIdx + col;
                if (idx >= count) {
                    View spacer = new View(this);
                    LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(0, 1, 1f);
                    spLp.leftMargin = (int)(5 * d);
                    spacer.setLayoutParams(spLp);
                    row.addView(spacer);
                    continue;
                }

                DisplayStyleHelper.StyleSpec spec = DisplayStyleHelper.getStyle(idx);

                LinearLayout tile = new LinearLayout(this);
                tile.setOrientation(LinearLayout.VERTICAL);
                tile.setPadding((int)(9 * d), (int)(9 * d), (int)(9 * d), (int)(9 * d));
                LinearLayout.LayoutParams tileLp = new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                if (col == 0) {
                    tileLp.rightMargin = (int)(5 * d);
                } else {
                    tileLp.leftMargin = (int)(5 * d);
                }
                tile.setLayoutParams(tileLp);
                tileViews[idx] = tile;

                // Mini live screen preview
                LinearLayout previewCanvas = new LinearLayout(this);
                previewCanvas.setOrientation(LinearLayout.VERTICAL);
                previewCanvas.setPadding((int)(7 * d), (int)(7 * d), (int)(7 * d), (int)(7 * d));
                int prevBgColor = DisplayStyleHelper.getBgColorForStyle(spec, light, accent);
                GradientDrawable prevBg = new GradientDrawable();
                prevBg.setColor(prevBgColor);
                prevBg.setCornerRadius(10f * d);
                prevBg.setStroke(Math.max(1, Math.round(0.8f * d)),
                        DisplayStyleHelper.getDividerColorForStyle(spec, light, accent));
                previewCanvas.setBackground(prevBg);
                LinearLayout.LayoutParams prevLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                prevLp.bottomMargin = (int)(7 * d);
                previewCanvas.setLayoutParams(prevLp);

                // Mini section label bar
                View miniHeader = new View(this);
                miniHeader.setBackground(ThemeHelper.createRoundedDrawable(accent, 2f, this));
                LinearLayout.LayoutParams mhLp = new LinearLayout.LayoutParams((int)(34 * d), (int)(3.5f * d));
                mhLp.bottomMargin = (int)(5 * d);
                miniHeader.setLayoutParams(mhLp);
                previewCanvas.addView(miniHeader);

                // Mini app card rendered with the actual style drawable
                LinearLayout miniCard = new LinearLayout(this);
                miniCard.setOrientation(LinearLayout.HORIZONTAL);
                miniCard.setGravity(Gravity.CENTER_VERTICAL);
                miniCard.setPadding((int)(6 * d), (int)(5 * d), (int)(6 * d), (int)(5 * d));
                miniCard.setBackground(DisplayStyleHelper.createCardDrawableForStyle(this, spec, light, accent));
                LinearLayout.LayoutParams mcLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, (int)(26 * d));
                mcLp.bottomMargin = (int)(5 * d);
                miniCard.setLayoutParams(mcLp);

                View miniIcon = new View(this);
                miniIcon.setBackground(ThemeHelper.createRoundedDrawable(ThemeHelper.withAlpha(accent, 195), 4f, this));
                LinearLayout.LayoutParams miLp = new LinearLayout.LayoutParams((int)(13 * d), (int)(13 * d));
                miLp.rightMargin = (int)(6 * d);
                miniIcon.setLayoutParams(miLp);
                miniCard.addView(miniIcon);

                LinearLayout miniLines = new LinearLayout(this);
                miniLines.setOrientation(LinearLayout.VERTICAL);
                miniLines.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

                View line1 = new View(this);
                line1.setBackground(ThemeHelper.createRoundedDrawable(ThemeHelper.withAlpha(primaryTxt, 185), 2f, this));
                LinearLayout.LayoutParams l1Lp = new LinearLayout.LayoutParams((int)(46 * d), (int)(3.5f * d));
                l1Lp.bottomMargin = (int)(3 * d);
                line1.setLayoutParams(l1Lp);
                miniLines.addView(line1);

                View line2 = new View(this);
                line2.setBackground(ThemeHelper.createRoundedDrawable(ThemeHelper.withAlpha(secondaryTxt, 130), 2f, this));
                line2.setLayoutParams(new LinearLayout.LayoutParams((int)(30 * d), (int)(2.5f * d)));
                miniLines.addView(line2);

                miniCard.addView(miniLines);
                previewCanvas.addView(miniCard);

                // Mini bottom social/support tiles row
                LinearLayout miniTilesRow = new LinearLayout(this);
                miniTilesRow.setOrientation(LinearLayout.HORIZONTAL);
                miniTilesRow.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, (int)(14 * d)));
                for (int t = 0; t < 3; t++) {
                    LinearLayout mt = new LinearLayout(this);
                    mt.setGravity(Gravity.CENTER);
                    mt.setBackground(DisplayStyleHelper.createCardDrawableForStyle(this, spec, light, accent));
                    LinearLayout.LayoutParams mtLp = new LinearLayout.LayoutParams(
                            0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
                    if (t > 0) mtLp.leftMargin = (int)(4 * d);
                    mt.setLayoutParams(mtLp);

                    View dot = new View(this);
                    int dotColor = spec.accentTileIcons ? accent : ThemeHelper.withAlpha(primaryTxt, 190);
                    dot.setBackground(ThemeHelper.createRoundedDrawable(dotColor, 3f, this));
                    dot.setLayoutParams(new LinearLayout.LayoutParams((int)(5 * d), (int)(5 * d)));
                    mt.addView(dot);
                    miniTilesRow.addView(mt);
                }
                previewCanvas.addView(miniTilesRow);
                tile.addView(previewCanvas);

                // Name + check row
                LinearLayout labelRow = new LinearLayout(this);
                labelRow.setOrientation(LinearLayout.HORIZONTAL);
                labelRow.setGravity(Gravity.CENTER_VERTICAL);
                labelRow.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

                TextView tvName = new TextView(this);
                tvName.setText((idx + 1) + ". " + DisplayStyleHelper.getStyleName(this, idx));
                tvName.setTextColor(primaryTxt);
                tvName.setTextSize(12.2f);
                tvName.setTypeface(null, Typeface.BOLD);
                tvName.setSingleLine(true);
                tvName.setEllipsize(TextUtils.TruncateAt.END);
                tvName.setLayoutParams(new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                labelRow.addView(tvName);

                TextView tvCheck = new TextView(this);
                tvCheck.setText("✓");
                tvCheck.setTextColor(accent);
                tvCheck.setTextSize(13f);
                tvCheck.setTypeface(null, Typeface.BOLD);
                tvCheck.setPadding((int)(4 * d), 0, 0, 0);
                checkViews[idx] = tvCheck;
                labelRow.addView(tvCheck);
                tile.addView(labelRow);

                // Tag subtitle
                TextView tvTag = new TextView(this);
                tvTag.setText(DisplayStyleHelper.getStyleTag(this, idx));
                tvTag.setTextColor(secondaryTxt);
                tvTag.setTextSize(10.5f);
                tvTag.setPadding(0, (int)(1 * d), 0, 0);
                tagViews[idx] = tvTag;
                tile.addView(tvTag);

                tile.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        selectedId[0] = idx;
                        refreshSelection.run();
                    }
                });

                row.addView(tile);
            }
            grid.addView(row);
        }

        sv.addView(grid);
        root.addView(sv);

        refreshSelection.run();

        // Bottom actions row: Reset + Save
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams actLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        actLp.topMargin = (int)(12 * d);
        actions.setLayoutParams(actLp);

        Button btnReset = new Button(this);
        btnReset.setText(LangHelper.t(this, "ATUR ULANG", "RESET"));
        btnReset.setTextColor(accent);
        btnReset.setTextSize(13f);
        GradientDrawable resetBg = new GradientDrawable();
        resetBg.setColor(Color.TRANSPARENT);
        resetBg.setCornerRadius(10f * d);
        resetBg.setStroke(Math.max(1, Math.round(1.2f * d)), ThemeHelper.withAlpha(accent, 140));
        btnReset.setBackground(resetBg);
        LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(0, (int)(44 * d), 1f);
        resetLp.rightMargin = (int)(8 * d);
        btnReset.setLayoutParams(resetLp);
        actions.addView(btnReset);

        Button btnSave = new Button(this);
        btnSave.setText(LangHelper.t(this, "TERAPKAN", "APPLY"));
        btnSave.setTextColor(ThemeHelper.getContrastTextColor(accent));
        btnSave.setTextSize(13f);
        btnSave.setTypeface(null, Typeface.BOLD);
        btnSave.setBackground(ThemeHelper.createRoundedDrawable(accent, 10f, this));
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(0, (int)(44 * d), 1.35f);
        btnSave.setLayoutParams(saveLp);
        actions.addView(btnSave);

        root.addView(actions);

        final AlertDialog dialog = new AlertDialog.Builder(this).setView(root).create();

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedId[0] = 0;
                refreshSelection.run();
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DisplayStyleHelper.setStyleId(SettingsActivity.this, selectedId[0]);
                applySettingsTheme();
                applySettingsLanguage();
                dialog.dismiss();
                Toast.makeText(SettingsActivity.this,
                        LangHelper.t(SettingsActivity.this, "Gaya Tampilan: ", "Display Style: ")
                                + DisplayStyleHelper.getCurrentStyleName(SettingsActivity.this),
                        Toast.LENGTH_SHORT).show();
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

    private interface OnRadioPicked { void onPicked(int index); }

    private void showBottomRadioDialog(String title, String[] options, int selectedIdx, final OnRadioPicked cb) {
        final int accent = ThemeHelper.getAccentColor(this);
        float d = getResources().getDisplayMetrics().density;

        int sheetBg = ThemeHelper.getCardColor(this);
        int sheetTxt = ThemeHelper.getPrimaryTextColor(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(ThemeHelper.createTopRoundedDrawable(sheetBg, 18f, this));
        root.setPadding((int)(20*d), (int)(18*d), (int)(20*d), (int)(18*d));

        TextView tvTitle = new TextView(this);
        tvTitle.setText(title);
        tvTitle.setTextColor(sheetTxt);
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
            rb.setTextColor(sheetTxt);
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
        btnSave.setText(LangHelper.t(this, "SIMPAN", "SAVE"));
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
        final TextView tvPickerTitle = view.findViewById(R.id.tvPickerTitle);
        ImageView btnClose = view.findViewById(R.id.btnClosePicker);

        int dlgTxt = ThemeHelper.getPrimaryTextColor(this);
        View rootDlg = view.findViewById(R.id.rootAccentDialog);
        if (rootDlg != null) rootDlg.setBackground(ThemeHelper.createDialogDrawable(this));
        View divHex = view.findViewById(R.id.dividerHex);
        if (divHex != null) divHex.setBackgroundColor(ThemeHelper.getDividerColor(this));
        if (tvPickerTitle != null) {
            tvPickerTitle.setText(LangHelper.t(this, "Aksen Warna", "Accent Color"));
            tvPickerTitle.setTextColor(dlgTxt);
        }
        if (etHex != null) {
            etHex.setTextColor(dlgTxt);
            etHex.setHintTextColor(ThemeHelper.getSecondaryTextColor(this));
        }
        if (btnClose != null) btnClose.setColorFilter(dlgTxt);
        if (btnReset != null) btnReset.setText(LangHelper.t(this, "ATUR ULANG", "RESET"));
        if (btnSave != null) btnSave.setText(LangHelper.t(this, "SIMPAN", "SAVE"));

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
                Toast.makeText(SettingsActivity.this,
                        LangHelper.t(SettingsActivity.this, "Aksen warna disimpan!", "Accent color saved!"),
                        Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
    }
}
