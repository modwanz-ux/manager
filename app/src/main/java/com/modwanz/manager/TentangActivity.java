package com.modwanz.manager;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.view.View;
import android.app.AlertDialog;

public class TentangActivity extends Activity {

    ImageView githubIcon;
    TextView tvGPL;
    LinearLayout cardGithub;
    LinearLayout cardHeader;
    ImageView btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try { getActionBar().hide(); } catch (Exception e) {}

        setContentView(R.layout.activity_tentang);

        githubIcon = findViewById(R.id.githubIcon);
        tvGPL = findViewById(R.id.tvGPL);
        cardGithub = findViewById(R.id.cardGithub);
        cardHeader = findViewById(R.id.cardHeader);
        btnBack = findViewById(R.id.btnBack);

        applyLanguage();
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
        applyLanguage();
        applyTheme();
    }

    private void applyLanguage() {
        TextView t1 = findViewById(R.id.tvTentangTitle);
        TextView t2 = findViewById(R.id.tvTeamTitle);
        TextView t3 = findViewById(R.id.tvDevTitle);
        TextView t4 = findViewById(R.id.tvContribTitle);
        TextView tvVer = findViewById(R.id.tvVersion);
        if (t1 != null) t1.setText(LangHelper.t(this, "Tentang", "About"));
        if (t2 != null) t2.setText(LangHelper.t(this, "TIM MODWANZ", "MODWANZ TEAM"));
        if (t3 != null) t3.setText(LangHelper.t(this, "PENGEMBANG MANAGER", "MANAGER DEVELOPERS"));
        if (t4 != null) t4.setText(LangHelper.t(this, "KONTRIBUTOR LAIN", "OTHER CONTRIBUTORS"));
        if (tvVer != null) tvVer.setText(LangHelper.t(this, "Versi 1.7 - ridwanz", "Version 1.7 - ridwanz"));
    }

    private void applyTheme() {
        ThemeHelper.applyStatusBar(this);
        int bg = ThemeHelper.getBgColor(this);
        int card = ThemeHelper.getCardColor(this);
        int primaryTxt = ThemeHelper.getPrimaryTextColor(this);
        int secondaryTxt = ThemeHelper.getSecondaryTextColor(this);
        int accent = ThemeHelper.getAccentColor(this);

        View root = findViewById(R.id.rootTentang);
        if (root != null) root.setBackgroundColor(bg);
        if (btnBack != null) btnBack.setColorFilter(primaryTxt);

        TextView t1 = findViewById(R.id.tvTentangTitle);
        if (t1 != null) t1.setTextColor(primaryTxt);

        if (cardHeader != null) {
            cardHeader.setBackground(ThemeHelper.createRoundedDrawable(accent, 14f, this));
            int headerTxt = ThemeHelper.getContrastTextColor(accent);
            TextView tvName = findViewById(R.id.tvAppName);
            TextView tvVer = findViewById(R.id.tvVersion);
            if (tvName != null) tvName.setTextColor(headerTxt);
            if (tvVer != null) tvVer.setTextColor(ThemeHelper.withAlpha(headerTxt, 210));
        }

        int[] cardIds = new int[]{R.id.cardTentang1, R.id.cardTentang2, R.id.cardTentang3, R.id.cardGithub};
        for (int id : cardIds) {
            View c = findViewById(id);
            if (c != null) c.setBackground(ThemeHelper.createRoundedDrawable(card, 14f, this));
        }

        int[] titleIds = new int[]{R.id.tvTeamTitle, R.id.tvDevTitle, R.id.tvContribTitle};
        for (int id : titleIds) {
            TextView tv = findViewById(id);
            if (tv != null) tv.setTextColor(accent);
        }

        int[] bodyIds = new int[]{R.id.tvTeamBody, R.id.tvDevBody, R.id.tvContribBody};
        for (int id : bodyIds) {
            TextView tv = findViewById(id);
            if (tv != null) tv.setTextColor(secondaryTxt);
        }

        if (githubIcon != null) githubIcon.setColorFilter(primaryTxt);
        if (tvGPL != null) tvGPL.setTextColor(primaryTxt);
    }

    private void showAboutPopup() {
        try {
            AlertDialog.Builder builder = new AlertDialog.Builder(this, ThemeHelper.getDialogTheme(this));
            View view = getLayoutInflater().inflate(R.layout.dialog_about_popup, null);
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
}
