package com.modwanz.manager;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.view.View;
import android.content.Intent;
import android.net.Uri;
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
        applyLanguage();

        githubIcon = findViewById(R.id.githubIcon);
        tvGPL = findViewById(R.id.tvGPL);
        cardGithub = findViewById(R.id.cardGithub);
        cardHeader = findViewById(R.id.cardHeader);
        btnBack = findViewById(R.id.btnBack);

        if (githubIcon != null) {
            githubIcon.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openGithub();
                }
            });
        }

        if (tvGPL != null) {
            tvGPL.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openGithub();
                }
            });
        }

        if (cardGithub != null) {
            cardGithub.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openGithub();
                }
            });
        }

        if (cardHeader != null) {
            cardHeader.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showAboutPopup();
                }
            });
        }

        if (btnBack != null) {
            btnBack.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
        }
    }

    private void showAboutPopup() {
        try {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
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
        if (tvVer != null) tvVer.setText(LangHelper.t(this, "Versi 1.4 - ridwanz", "Version 1.4 - ridwanz"));
    }

    private void openGithub() {
        LinkHelper.openUrl(this, "https://raw.githubusercontent.com/modwanz/modwanzmanager/refs/heads/main/LICENSE");
    }
}