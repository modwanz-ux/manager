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
        try {
            Intent i = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://raw.githubusercontent.com/modwanz/modwanzmanager/refs/heads/main/LICENSE"));

            if (i.resolveActivity(getPackageManager()) != null) {
                startActivity(i);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void openTwitter(View v) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse("https://x.com/modwanz"));
            if (i.resolveActivity(getPackageManager()) != null) {
                startActivity(i);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void openTikTok(View v) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse("https://tiktok.com/@project.wanz"));
            if (i.resolveActivity(getPackageManager()) != null) {
                startActivity(i);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void openInstagram(View v) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse("https://instagram.com/wanz.nation"));
            if (i.resolveActivity(getPackageManager()) != null) {
                startActivity(i);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}