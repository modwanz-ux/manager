package com.modwanz.manager;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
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
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.GridView;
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
    private static final int REQ_POST_NOTIF = 2001;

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

        UpdateNotifier.ensureChannel(this);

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
        UpdateNotifier.syncValoraNotification(this, true);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_POST_NOTIF) {
            updateNotificationStatus();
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
                if ("valora_push".equals(key) && isChecked && Build.VERSION.SDK_INT >= 33) {
                    if (ContextCompat.checkSelfPermission(SettingsActivity.this, Manifest.permission.POST_NOTIFICATIONS)
                            != PackageManager.PERMISSION_GRANTED) {
                        ActivityCompat.requestPermissions(SettingsActivity.this,
                                new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_POST_NOTIF);
                        return;
                    }
                }
                updateNotificationStatus();
            }
        });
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
                "Pilih dari " + count + " gaya antarmuka profesional",
                "Choose from " + count + " professional interface styles"));
        tvSub.setTextColor(secondaryTxt);
        tvSub.setTextSize(12f);
        tvSub.setGravity(Gravity.CENTER);
        tvSub.setPadding(0, (int)(2 * d), 0, (int)(12 * d));
        root.addView(tvSub);

        // Smooth 2-column recycled GridView for 100 live preview cards
        final GridView gridView = new GridView(this);
        gridView.setNumColumns(2);
        gridView.setHorizontalSpacing((int)(10 * d));
        gridView.setVerticalSpacing((int)(10 * d));
        gridView.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
        gridView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        gridView.setVerticalScrollBarEnabled(false);
        gridView.setSelector(android.R.color.transparent);
        gridView.setClipToPadding(false);
        gridView.setPadding(0, (int)(2 * d), 0, (int)(6 * d));
        int maxGridHeight = Math.min((int)(470 * d),
                (int)(getResources().getDisplayMetrics().heightPixels * 0.60f));
        gridView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, maxGridHeight));

        final BaseAdapter styleAdapter = new BaseAdapter() {
            @Override public int getCount() { return count; }
            @Override public Object getItem(int position) { return DisplayStyleHelper.getStyle(position); }
            @Override public long getItemId(int position) { return position; }

            @Override
            public View getView(final int idx, View convertView, ViewGroup parent) {
                LinearLayout tile;
                LinearLayout previewCanvas;
                LinearLayout miniCard;
                LinearLayout[] miniTiles;
                View[] miniDots;
                TextView tvName;
                TextView tvCheck;
                TextView tvTag;

                if (convertView == null) {
                    tile = new LinearLayout(SettingsActivity.this);
                    tile.setOrientation(LinearLayout.VERTICAL);
                    tile.setPadding((int)(9 * d), (int)(9 * d), (int)(9 * d), (int)(9 * d));

                    previewCanvas = new LinearLayout(SettingsActivity.this);
                    previewCanvas.setOrientation(LinearLayout.VERTICAL);
                    previewCanvas.setPadding((int)(7 * d), (int)(7 * d), (int)(7 * d), (int)(7 * d));
                    LinearLayout.LayoutParams prevLp = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    prevLp.bottomMargin = (int)(7 * d);
                    previewCanvas.setLayoutParams(prevLp);

                    View miniHeader = new View(SettingsActivity.this);
                    miniHeader.setBackground(ThemeHelper.createRoundedDrawable(accent, 2f, SettingsActivity.this));
                    LinearLayout.LayoutParams mhLp = new LinearLayout.LayoutParams((int)(34 * d), (int)(3.5f * d));
                    mhLp.bottomMargin = (int)(5 * d);
                    miniHeader.setLayoutParams(mhLp);
                    previewCanvas.addView(miniHeader);

                    miniCard = new LinearLayout(SettingsActivity.this);
                    miniCard.setOrientation(LinearLayout.HORIZONTAL);
                    miniCard.setGravity(Gravity.CENTER_VERTICAL);
                    miniCard.setPadding((int)(6 * d), (int)(5 * d), (int)(6 * d), (int)(5 * d));
                    LinearLayout.LayoutParams mcLp = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, (int)(26 * d));
                    mcLp.bottomMargin = (int)(5 * d);
                    miniCard.setLayoutParams(mcLp);

                    View miniIcon = new View(SettingsActivity.this);
                    miniIcon.setBackground(ThemeHelper.createRoundedDrawable(ThemeHelper.withAlpha(accent, 195), 4f, SettingsActivity.this));
                    LinearLayout.LayoutParams miLp = new LinearLayout.LayoutParams((int)(13 * d), (int)(13 * d));
                    miLp.rightMargin = (int)(6 * d);
                    miniIcon.setLayoutParams(miLp);
                    miniCard.addView(miniIcon);

                    LinearLayout miniLines = new LinearLayout(SettingsActivity.this);
                    miniLines.setOrientation(LinearLayout.VERTICAL);
                    miniLines.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

                    View line1 = new View(SettingsActivity.this);
                    line1.setBackground(ThemeHelper.createRoundedDrawable(ThemeHelper.withAlpha(primaryTxt, 185), 2f, SettingsActivity.this));
                    LinearLayout.LayoutParams l1Lp = new LinearLayout.LayoutParams((int)(46 * d), (int)(3.5f * d));
                    l1Lp.bottomMargin = (int)(3 * d);
                    line1.setLayoutParams(l1Lp);
                    miniLines.addView(line1);

                    View line2 = new View(SettingsActivity.this);
                    line2.setBackground(ThemeHelper.createRoundedDrawable(ThemeHelper.withAlpha(secondaryTxt, 130), 2f, SettingsActivity.this));
                    line2.setLayoutParams(new LinearLayout.LayoutParams((int)(30 * d), (int)(2.5f * d)));
                    miniLines.addView(line2);

                    miniCard.addView(miniLines);
                    previewCanvas.addView(miniCard);

                    LinearLayout miniTilesRow = new LinearLayout(SettingsActivity.this);
                    miniTilesRow.setOrientation(LinearLayout.HORIZONTAL);
                    miniTilesRow.setLayoutParams(new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, (int)(14 * d)));
                    miniTiles = new LinearLayout[3];
                    miniDots = new View[3];
                    for (int t = 0; t < 3; t++) {
                        LinearLayout mt = new LinearLayout(SettingsActivity.this);
                        mt.setGravity(Gravity.CENTER);
                        LinearLayout.LayoutParams mtLp = new LinearLayout.LayoutParams(
                                0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
                        if (t > 0) mtLp.leftMargin = (int)(4 * d);
                        mt.setLayoutParams(mtLp);

                        View dot = new View(SettingsActivity.this);
                        dot.setLayoutParams(new LinearLayout.LayoutParams((int)(5 * d), (int)(5 * d)));
                        mt.addView(dot);
                        miniTiles[t] = mt;
                        miniDots[t] = dot;
                        miniTilesRow.addView(mt);
                    }
                    previewCanvas.addView(miniTilesRow);
                    tile.addView(previewCanvas);

                    LinearLayout labelRow = new LinearLayout(SettingsActivity.this);
                    labelRow.setOrientation(LinearLayout.HORIZONTAL);
                    labelRow.setGravity(Gravity.CENTER_VERTICAL);
                    labelRow.setLayoutParams(new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

                    tvName = new TextView(SettingsActivity.this);
                    tvName.setTextColor(primaryTxt);
                    tvName.setTextSize(12.2f);
                    tvName.setTypeface(null, Typeface.BOLD);
                    tvName.setSingleLine(true);
                    tvName.setEllipsize(TextUtils.TruncateAt.END);
                    tvName.setLayoutParams(new LinearLayout.LayoutParams(
                            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                    labelRow.addView(tvName);

                    tvCheck = new TextView(SettingsActivity.this);
                    tvCheck.setText("✓");
                    tvCheck.setTextColor(accent);
                    tvCheck.setTextSize(13f);
                    tvCheck.setTypeface(null, Typeface.BOLD);
                    tvCheck.setPadding((int)(4 * d), 0, 0, 0);
                    labelRow.addView(tvCheck);
                    tile.addView(labelRow);

                    tvTag = new TextView(SettingsActivity.this);
                    tvTag.setTextSize(10.5f);
                    tvTag.setPadding(0, (int)(1 * d), 0, 0);
                    tile.addView(tvTag);

                    Object[] holder = new Object[]{previewCanvas, miniCard, miniTiles, miniDots, tvName, tvCheck, tvTag};
                    tile.setTag(holder);
                } else {
                    tile = (LinearLayout) convertView;
                    Object[] holder = (Object[]) tile.getTag();
                    previewCanvas = (LinearLayout) holder[0];
                    miniCard = (LinearLayout) holder[1];
                    miniTiles = (LinearLayout[]) holder[2];
                    miniDots = (View[]) holder[3];
                    tvName = (TextView) holder[4];
                    tvCheck = (TextView) holder[5];
                    tvTag = (TextView) holder[6];
                }

                DisplayStyleHelper.StyleSpec spec = DisplayStyleHelper.getStyle(idx);
                boolean active = (idx == selectedId[0]);

                GradientDrawable tileBg = new GradientDrawable();
                tileBg.setCornerRadius(14f * d);
                if (active) {
                    tileBg.setColor(DisplayStyleHelper.blendColor(sheetBg, accent, light ? 0.10f : 0.14f));
                    tileBg.setStroke(Math.max(2, Math.round(2f * d)), accent);
                } else {
                    tileBg.setColor(light ? Color.parseColor("#F8F9FB") : Color.parseColor("#161618"));
                    tileBg.setStroke(Math.max(1, Math.round(1f * d)), divider);
                }
                tile.setBackground(tileBg);

                GradientDrawable prevBg = new GradientDrawable();
                prevBg.setColor(DisplayStyleHelper.getBgColorForStyle(spec, light, accent));
                prevBg.setCornerRadius(10f * d);
                prevBg.setStroke(Math.max(1, Math.round(0.8f * d)),
                        DisplayStyleHelper.getDividerColorForStyle(spec, light, accent));
                previewCanvas.setBackground(prevBg);

                miniCard.setBackground(DisplayStyleHelper.createCardDrawableForStyle(SettingsActivity.this, spec, light, accent));
                int dotColor = spec.accentTileIcons ? accent : ThemeHelper.withAlpha(primaryTxt, 190);
                for (int t = 0; t < 3; t++) {
                    miniTiles[t].setBackground(DisplayStyleHelper.createCardDrawableForStyle(SettingsActivity.this, spec, light, accent));
                    miniDots[t].setBackground(ThemeHelper.createRoundedDrawable(dotColor, 3f, SettingsActivity.this));
                }

                tvName.setText((idx + 1) + ". " + DisplayStyleHelper.getStyleName(SettingsActivity.this, idx));
                tvCheck.setVisibility(active ? View.VISIBLE : View.GONE);
                tvTag.setText(DisplayStyleHelper.getStyleTag(SettingsActivity.this, idx));
                tvTag.setTextColor(active ? accent : secondaryTxt);

                tile.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        selectedId[0] = idx;
                        notifyDataSetChanged();
                    }
                });

                return tile;
            }
        };

        gridView.setAdapter(styleAdapter);
        gridView.setSelection(selectedId[0]);
        root.addView(gridView);

        // Bottom actions row: Reset + Apply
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
                styleAdapter.notifyDataSetChanged();
                gridView.smoothScrollToPosition(0);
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
