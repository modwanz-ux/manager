package com.modwanz.manager;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.view.View;
import android.view.ViewGroup;
import android.app.AlertDialog;

public class LogsActivity extends Activity {

    ImageView githubIcon;
    TextView tvGPL;
    LinearLayout cardGithub;
    LinearLayout cardHeader;
    ImageView btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try { getActionBar().hide(); } catch (Exception e) {}

        setContentView(R.layout.activity_logs);

        githubIcon = findViewById(R.id.githubIcon);
        tvGPL = findViewById(R.id.tvGPL);
        cardGithub = findViewById(R.id.cardGithub);
        cardHeader = findViewById(R.id.cardHeader);
        btnBack = findViewById(R.id.btnBack);

        applyTheme();

        View.OnClickListener ghClick = new View.OnClickListener() {
            @Override
            public void onClick(View v) { openGithub(); }
        };
        if (githubIcon != null) githubIcon.setOnClickListener(ghClick);
        if (tvGPL != null) tvGPL.setOnClickListener(ghClick);
        if (cardGithub != null) cardGithub.setOnClickListener(ghClick);

        if (cardHeader != null) {
            cardHeader.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) { showAboutPopup(); }
            });
        }
        if (btnBack != null) {
            btnBack.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) { finish(); }
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyTheme();
    }

    private void applyTheme() {
        ThemeHelper.applyStatusBar(this);
        int bg = ThemeHelper.getBgColor(this);
        int card = ThemeHelper.getCardColor(this);
        int primaryTxt = ThemeHelper.getPrimaryTextColor(this);
        int secondaryTxt = ThemeHelper.getSecondaryTextColor(this);
        int divider = ThemeHelper.getDividerColor(this);
        int accent = ThemeHelper.getAccentColor(this);
        int contrastOnAccent = ThemeHelper.getContrastTextColor(accent);

        View root = findViewById(R.id.rootLogs);
        if (root != null) {
            root.setBackgroundColor(bg);
            themeLogsTree(root, card, primaryTxt, secondaryTxt, divider, accent);
        }

        if (btnBack != null) btnBack.setColorFilter(primaryTxt);
        TextView tvTitle = findViewById(R.id.tvLogsTitle);
        if (tvTitle != null) tvTitle.setTextColor(primaryTxt);

        if (cardHeader != null) {
            cardHeader.setBackground(ThemeHelper.createRoundedDrawable(accent, 14f, this));
            TextView tvName = findViewById(R.id.tvAppName);
            TextView tvVer = findViewById(R.id.tvVersion);
            if (tvName != null) tvName.setTextColor(contrastOnAccent);
            if (tvVer != null) tvVer.setTextColor(ThemeHelper.withAlpha(contrastOnAccent, 210));
        }

        if (cardGithub != null) {
            cardGithub.setBackground(ThemeHelper.createRoundedDrawable(card, 14f, this));
        }
        if (githubIcon != null) githubIcon.setColorFilter(primaryTxt);
        if (tvGPL != null) tvGPL.setTextColor(primaryTxt);
    }

    private void themeLogsTree(View v, int card, int primaryTxt, int secondaryTxt, int divider, int accent) {
        if (v == cardHeader || v == cardGithub) return;
        if (v instanceof LinearLayout) {
            LinearLayout ll = (LinearLayout) v;
            if (ll.getBackground() != null && ll.getId() != R.id.rootLogs) {
                ll.setBackground(ThemeHelper.createRoundedDrawable(card, 14f, this));
            }
            for (int i = 0; i < ll.getChildCount(); i++) {
                themeLogsTree(ll.getChildAt(i), card, primaryTxt, secondaryTxt, divider, accent);
            }
        } else if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                themeLogsTree(vg.getChildAt(i), card, primaryTxt, secondaryTxt, divider, accent);
            }
        } else if (v instanceof TextView) {
            TextView tv = (TextView) v;
            int id = tv.getId();
            if (id == R.id.tvLogsTitle || id == R.id.tvGPL) return;
            if (tv.getTypeface() != null && tv.getTypeface().isBold()) {
                tv.setTextColor(accent);
            } else {
                tv.setTextColor(secondaryTxt);
            }
        } else if (v.getLayoutParams() != null && v.getLayoutParams().height <= 4 && !(v instanceof ImageView)) {
            v.setBackgroundColor(divider);
        }
    }

    private void showAboutPopup() {
        try {
            AlertDialog.Builder builder = new AlertDialog.Builder(this, ThemeHelper.getDialogTheme(this));
            View view = getLayoutInflater().inflate(R.layout.dialog_logs_popup, null);
            builder.setView(view);
            builder.setCancelable(true);
            AlertDialog dialog = builder.create();
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            }
            dialog.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openGithub() {
        LinkHelper.openUrl(this, "https://raw.githubusercontent.com/modwanz/modwanzmanager/refs/heads/main/LICENSE");
    }

    public void openTwitter(View v) { LinkHelper.openUrl(this, "https://x.com/modwanz"); }
    public void openTikTok(View v) { LinkHelper.openUrl(this, "https://tiktok.com/@project.wanz"); }
    public void openInstagram(View v) { LinkHelper.openUrl(this, "https://instagram.com/wanz.nation"); }
}
