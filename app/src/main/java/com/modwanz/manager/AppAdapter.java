package com.modwanz.manager;

import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.AsyncTask;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.os.Build;
import android.view.animation.DecelerateInterpolator;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class AppAdapter extends BaseAdapter {

    private Context c;
    private ArrayList<AppModel> data;
    private boolean cancelDownload = false;
    private AlertDialog currentDialog;
    private SharedPreferences prefs;
    private java.util.HashSet<Integer> expandedPositions = new java.util.HashSet<Integer>();

    public AppAdapter(Context c, ArrayList<AppModel> d) {
        this.c = c;
        this.data = d != null ? d : new ArrayList<AppModel>();
        prefs = c.getSharedPreferences("modwanz_prefs", Context.MODE_PRIVATE);
    }

    @Override
    public int getCount() { return data.size(); }

    @Override
    public Object getItem(int pos) { return data.get(pos); }

    @Override
    public long getItemId(int pos) { return pos; }

    static class VH {
        ImageView icon;
        TextView title, desc, latest, installed;
        ImageView btnInfo, btnDownload, ivChevron;
        View cardContainer, rowHeader, expandDrawer;
    }

    private String getInstalledVersion(String pkg) {
        try {
            return c.getPackageManager().getPackageInfo(pkg, 0).versionName;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Animasi micro-press halus untuk semua icon aksi (info, download, update, uninstall)
     */
    private void animateIconTap(final View v) {
        if (v == null) return;
        v.animate().cancel();
        v.animate()
                .scaleX(0.84f)
                .scaleY(0.84f)
                .setDuration(65)
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        v.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(95)
                                .setInterpolator(new DecelerateInterpolator())
                                .start();
                    }
                }).start();
    }

    /**
     * Pergantian icon aksi (uninstall <-> download <-> update) yang sangat cepat & smooth
     * tanpa merender ulang seluruh daftar kartu.
     */
    private void setActionIconSmooth(final ImageView btn, final int targetResId, boolean animate) {
        if (btn == null) return;
        Object currentTag = btn.getTag(R.id.btn_download);
        int currentResId = (currentTag instanceof Integer) ? (Integer) currentTag : 0;

        if (currentResId == targetResId) {
            return;
        }
        btn.setTag(R.id.btn_download, targetResId);

        if (!animate || currentResId == 0) {
            btn.animate().cancel();
            btn.setAlpha(1f);
            btn.setScaleX(1f);
            btn.setScaleY(1f);
            btn.setImageResource(targetResId);
            return;
        }

        btn.animate().cancel();
        btn.animate()
                .alpha(0f)
                .scaleX(0.65f)
                .scaleY(0.65f)
                .setDuration(75)
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        btn.setImageResource(targetResId);
                        btn.animate()
                                .alpha(1f)
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(115)
                                .setInterpolator(new DecelerateInterpolator())
                                .start();
                    }
                })
                .start();
    }

    /**
     * Update status terpasang & icon aksi secara in-place (0ms rebuild, tanpa flicker)
     */
    public void updateCardStateSmooth(View cardView, AppModel m, boolean animate) {
        if (cardView == null || m == null) return;
        Object tag = cardView.getTag();
        if (!(tag instanceof VH)) return;
        VH h = (VH) tag;

        String installedVersion = getInstalledVersion(m.packageName);
        String latestVersion = m.latest;

        final String newText;
        final int newColor;
        final int targetIcon;

        h.latest.setText(LangHelper.t(c, "Terbaru: ", "Latest: ") + m.latest);

        if (installedVersion == null) {
            newText = LangHelper.t(c, "Tidak tersedia", "Unavailable");
            newColor = Color.parseColor("#e61919");
            targetIcon = R.drawable.ic_download;
        } else if (installedVersion.equals(latestVersion)) {
            newText = LangHelper.t(c, "Terpasang", "Installed");
            newColor = Color.parseColor("#4CAF50");
            targetIcon = R.drawable.ic_uninstall;
        } else {
            newText = LangHelper.t(c, "Update tersedia", "Update available");
            newColor = Color.parseColor("#F44336");
            targetIcon = R.drawable.ic_update;
        }

        CharSequence oldText = h.installed.getText();
        if (animate && oldText != null && !newText.equals(oldText.toString())) {
            h.installed.animate().cancel();
            h.installed.setAlpha(0.35f);
            h.installed.setText(newText);
            h.installed.setTextColor(newColor);
            h.installed.animate().alpha(1f).setDuration(140).start();
        } else {
            h.installed.setText(newText);
            h.installed.setTextColor(newColor);
        }

        setActionIconSmooth(h.btnDownload, targetIcon, animate);
    }

    /**
     * Update tema & aksen warna pada kartu yang sudah ada tanpa merender ulang icon
     */
    public void applyThemeToCard(View cardView) {
        if (cardView == null) return;
        Object tag = cardView.getTag();
        if (!(tag instanceof VH)) return;
        VH h = (VH) tag;

        int accent = ThemeHelper.getAccentColor(c);
        int cardBg = ThemeHelper.getCardColor(c);
        int textPrimary = ThemeHelper.getPrimaryTextColor(c);
        int textSecondary = ThemeHelper.getSecondaryTextColor(c);

        if (h.cardContainer != null) {
            h.cardContainer.setBackground(ThemeHelper.createRoundedDrawable(cardBg, 14f, c));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                h.cardContainer.setClipToOutline(true);
            }
        }
        if (h.expandDrawer != null) {
            h.expandDrawer.setBackground(ThemeHelper.createBottomRoundedDrawable(ThemeHelper.withAlpha(accent, 42), 14f, c));
        }
        h.title.setTextColor(textPrimary);
        h.desc.setTextColor(textSecondary);
        h.latest.setTextColor(accent);
        h.btnInfo.setColorFilter(accent);
        h.btnDownload.setColorFilter(accent);
        if (h.ivChevron != null) {
            h.ivChevron.setColorFilter(textSecondary);
        }
    }

    /**
     * Animasi buka/tutup drawer kartu yang halus (seperti referensi) tanpa bayangan klik
     */
    private void animateDrawer(final View drawer, boolean expand) {
        Object running = drawer.getTag(R.id.expandDrawer);
        if (running instanceof ValueAnimator) {
            ((ValueAnimator) running).cancel();
        }

        if (expand) {
            int widthSpec = View.MeasureSpec.makeMeasureSpec(
                    drawer.getWidth() > 0 ? drawer.getWidth() : ((View) drawer.getParent()).getWidth(),
                    View.MeasureSpec.EXACTLY);
            int heightSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
            drawer.measure(widthSpec, heightSpec);
            final int targetHeight = drawer.getMeasuredHeight();

            drawer.getLayoutParams().height = 0;
            drawer.setVisibility(View.VISIBLE);

            ValueAnimator anim = ValueAnimator.ofInt(0, targetHeight);
            anim.setDuration(180);
            anim.setInterpolator(new DecelerateInterpolator());
            anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    drawer.getLayoutParams().height = (Integer) animation.getAnimatedValue();
                    drawer.requestLayout();
                }
            });
            anim.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    drawer.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;
                    drawer.requestLayout();
                    drawer.setTag(R.id.expandDrawer, null);
                }
            });
            drawer.setTag(R.id.expandDrawer, anim);
            anim.start();
        } else {
            final int initialHeight = drawer.getHeight();
            if (initialHeight <= 0) {
                drawer.setVisibility(View.GONE);
                return;
            }
            ValueAnimator anim = ValueAnimator.ofInt(initialHeight, 0);
            anim.setDuration(160);
            anim.setInterpolator(new DecelerateInterpolator());
            anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    drawer.getLayoutParams().height = (Integer) animation.getAnimatedValue();
                    drawer.requestLayout();
                }
            });
            anim.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    drawer.setVisibility(View.GONE);
                    drawer.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;
                    drawer.setTag(R.id.expandDrawer, null);
                }
            });
            drawer.setTag(R.id.expandDrawer, anim);
            anim.start();
        }
    }

    @Override
    public View getView(final int pos, View convertView, ViewGroup parent) {
        final VH h;

        if (convertView == null) {
            convertView = LayoutInflater.from(c).inflate(R.layout.item_app, parent, false);
            h = new VH();
            h.icon = convertView.findViewById(R.id.app_icon);
            h.title = convertView.findViewById(R.id.app_title);
            h.desc = convertView.findViewById(R.id.app_desc);
            h.latest = convertView.findViewById(R.id.app_latest);
            h.installed = convertView.findViewById(R.id.app_installed);
            h.btnInfo = convertView.findViewById(R.id.btn_info);
            h.btnDownload = convertView.findViewById(R.id.btn_download);
            h.ivChevron = convertView.findViewById(R.id.ivChevron);
            h.cardContainer = convertView.findViewById(R.id.cardContainer);
            h.rowHeader = convertView.findViewById(R.id.rowHeader);
            h.expandDrawer = convertView.findViewById(R.id.expandDrawer);
            convertView.setTag(h);
        } else {
            h = (VH) convertView.getTag();
        }

        final AppModel m = data.get(pos);

        h.title.setText(m.name);
        h.desc.setText(m.description);
        h.latest.setText(LangHelper.t(c, "Terbaru: ", "Latest: ") + m.latest);

        applyThemeToCard(convertView);

        final boolean isExpanded = expandedPositions.contains(pos);
        if (h.expandDrawer != null) {
            h.expandDrawer.setVisibility(isExpanded ? View.VISIBLE : View.GONE);
        }
        if (h.ivChevron != null) {
            h.ivChevron.setImageResource(R.drawable.ic_chevron_down);
            h.ivChevron.setRotation(isExpanded ? 180f : 0f);
        }
        if (h.rowHeader != null) {
            h.rowHeader.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (expandedPositions.contains(pos)) {
                        expandedPositions.remove(pos);
                    } else {
                        expandedPositions.add(pos);
                    }
                    boolean nowExp = expandedPositions.contains(pos);
                    if (h.expandDrawer != null) {
                        animateDrawer(h.expandDrawer, nowExp);
                    }
                    if (h.ivChevron != null) {
                        h.ivChevron.animate()
                                .rotation(nowExp ? 180f : 0f)
                                .setDuration(180)
                                .setInterpolator(new DecelerateInterpolator())
                                .start();
                    }
                }
            });
        }

        if (m.icon != null && m.icon.startsWith("http")) {
            ImageLoader.load(h.icon, m.icon);
        } else {
            h.icon.setImageDrawable(null);
        }

        updateCardStateSmooth(convertView, m, false);

        /* Notifikasi Push Valora */
        String installedVersion = getInstalledVersion(m.packageName);
        String latestVersion = m.latest;

        if (m.name != null && m.name.toLowerCase().contains("valora")) {
            boolean allowNotification = prefs.getBoolean("valora_push", false);
            android.app.NotificationManager nm =
                    (android.app.NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);

            if (!allowNotification) {
                if (nm != null) {
                    nm.cancel(m.name.hashCode());
                }
            } else {
                if (installedVersion != null && !installedVersion.equals(latestVersion)) {
                    if (nm != null) {
                        String CHANNEL_ID = "modwanz_push_channel";
                        android.app.Notification.Builder builder;
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                            builder = new android.app.Notification.Builder(c, CHANNEL_ID);
                        } else {
                            builder = new android.app.Notification.Builder(c);
                        }

                        Intent intent = new Intent(c, MainActivity.class);
                        intent.putExtra("open_app", m.name);

                        PendingIntent pendingIntent = PendingIntent.getActivity(
                                c,
                                m.name.hashCode(),
                                intent,
                                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                        );

                        android.app.Notification n = builder
                                .setContentTitle(m.name)
                                .setContentText(LangHelper.t(c, "Update tersedia", "Update available"))
                                .setSmallIcon(R.drawable.ic_update)
                                .setAutoCancel(true)
                                .setContentIntent(pendingIntent)
                                .build();

                        nm.notify(m.name.hashCode(), n);
                    }
                }
            }
        }

        h.btnDownload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                animateIconTap(v);
                String versionInstalled = getInstalledVersion(m.packageName);

                if (versionInstalled != null && versionInstalled.equals(m.latest)) {
                    try {
                        Intent intent = new Intent(Intent.ACTION_DELETE);
                        intent.setData(Uri.parse("package:" + m.packageName));
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        c.startActivity(intent);
                    } catch (Exception ex1) {
                        try {
                            Intent fallback = new Intent(Intent.ACTION_UNINSTALL_PACKAGE);
                            fallback.setData(Uri.parse("package:" + m.packageName));
                            fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            c.startActivity(fallback);
                        } catch (Exception ex2) {
                            Toast.makeText(c, LangHelper.t(c, "Gagal membuka dialog uninstall", "Failed to open uninstall dialog"), Toast.LENGTH_SHORT).show();
                        }
                    }
                    return;
                }

                if (m.apk == null || m.apk.trim().equals("")) {
                    Toast.makeText(c, LangHelper.t(c, "URL tidak valid", "Invalid URL"), Toast.LENGTH_SHORT).show();
                    return;
                }
                showDownloadDialog(m.apk, m.name + ".apk", m.name, m.icon);
            }
        });

        h.btnInfo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                animateIconTap(v);
                if (m.infoKey == null || m.infoKey.trim().equals("")) {
                    Toast.makeText(c, LangHelper.t(c, "Info tidak tersedia", "Info unavailable"), Toast.LENGTH_SHORT).show();
                    return;
                }

                new LoadInfoTask(c, m.infoKey)
                        .executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR,
                                "https://raw.githubusercontent.com/modwanz/modwanzmanager/refs/heads/main/crew.json");
            }
        });

        return convertView;
    }

    private void showDownloadDialog(final String url, final String fileName, final String appName, final String iconUrl) {
        if (currentDialog != null && currentDialog.isShowing()) {
            currentDialog.dismiss();
        }

        AlertDialog.Builder b = new AlertDialog.Builder(c);
        View v = LayoutInflater.from(c).inflate(R.layout.dialog_download, null);

        final TextView tvTitle = v.findViewById(R.id.tvTitle);
        final TextView tvStatus = v.findViewById(R.id.tvStatus);
        final ProgressBar pb = v.findViewById(R.id.progressBar);
        final TextView btnCancel = v.findViewById(R.id.btnCancel);
        final ImageView icon = v.findViewById(R.id.dialogIcon);

        int dlgPrimary = ThemeHelper.getPrimaryTextColor(c);
        int dlgSecondary = ThemeHelper.getSecondaryTextColor(c);
        int dlgAccent = ThemeHelper.getAccentColor(c);
        v.setBackground(ThemeHelper.createDialogDrawable(c));
        tvTitle.setText(appName);
        tvTitle.setTextColor(dlgPrimary);
        TextView tvMsg = v.findViewById(R.id.tvMsg);
        if (tvMsg != null) {
            tvMsg.setText(LangHelper.t(c, "Mohon untuk TIDAK keluar dari aplikasi saat proses ini!", "Please do NOT leave the app during this process!"));
            tvMsg.setTextColor(dlgSecondary);
        }
        tvStatus.setText(LangHelper.t(c, "Mengunduh...", "Downloading..."));
        tvStatus.setTextColor(dlgPrimary);
        btnCancel.setText(LangHelper.t(c, "BATAL", "CANCEL"));
        btnCancel.setTextColor(dlgAccent);

        if (iconUrl != null && iconUrl.startsWith("http")) {
            ImageLoader.load(icon, iconUrl);
        }

        b.setView(v);
        b.setCancelable(false);

        final AlertDialog dialog = b.create();
        currentDialog = dialog;

        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface d) {
                if (dialog.getWindow() != null) {
                    dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
                    int width = (int) (320 * c.getResources().getDisplayMetrics().density);
                    dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
                }
            }
        });

        dialog.show();

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                cancelDownload = true;
                dialog.dismiss();
            }
        });

        new DownloadTask(url, fileName, pb, tvStatus, dialog)
                .executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
    }

    class DownloadTask extends AsyncTask<Void, Integer, Boolean> {

        String url, fileName;
        ProgressBar pb;
        TextView status;
        AlertDialog dialog;

        public DownloadTask(String u, String f, ProgressBar p, TextView s, AlertDialog d) {
            url = u;
            fileName = f;
            pb = p;
            status = s;
            dialog = d;
        }

        @Override
        protected Boolean doInBackground(Void... voids) {
            HttpURLConnection ctn = null;
            InputStream is = null;
            FileOutputStream os = null;
            try {
                URL u = new URL(url);
                ctn = (HttpURLConnection) u.openConnection();
                ctn.setConnectTimeout(10000);
                ctn.setReadTimeout(15000);
                ctn.connect();

                int fileLength = ctn.getContentLength();

                is = new BufferedInputStream(ctn.getInputStream());
                File out = new File(c.getExternalFilesDir(null), fileName);
                os = new FileOutputStream(out);

                byte[] buffer = new byte[8192];
                long total = 0;
                int count;
                int lastProgress = -1;

                cancelDownload = false;

                while ((count = is.read(buffer)) != -1) {
                    if (cancelDownload) return false;

                    total += count;
                    os.write(buffer, 0, count);

                    if (fileLength > 0) {
                        int progress = (int) ((total * 100) / fileLength);
                        if (progress != lastProgress) {
                            lastProgress = progress;
                            publishProgress(progress);
                        }
                    }
                }

                os.flush();
                return true;
            } catch (Exception e) {
                return false;
            } finally {
                try { if (os != null) os.close(); } catch (Exception ignored) {}
                try { if (is != null) is.close(); } catch (Exception ignored) {}
                try { if (ctn != null) ctn.disconnect(); } catch (Exception ignored) {}
            }
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            pb.setProgress(values[0]);
            status.setText(LangHelper.t(c, "Mengunduh ", "Downloading ") + fileName + " (" + values[0] + "%)");
        }

        @Override
        protected void onPostExecute(Boolean result) {
            try {
                if (dialog != null && dialog.isShowing()) dialog.dismiss();
            } catch (Exception ignored) {}

            if (result) {
                Toast.makeText(c, LangHelper.t(c, "Download selesai", "Download complete"), Toast.LENGTH_SHORT).show();
                try {
                    File file = new File(c.getExternalFilesDir(null), fileName);
                    Uri uri = FileProvider.getUriForFile(
                            c,
                            c.getPackageName() + ".provider",
                            file
                    );

                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setDataAndType(uri, "application/vnd.android.package-archive");
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                    c.startActivity(intent);
                    notifyDataSetChanged();
                } catch (Exception e) {
                    Toast.makeText(c,
                            LangHelper.t(c, "Gagal membuka installer: ", "Failed to open installer: ") + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                }
            } else if (!cancelDownload) {
                Toast.makeText(c, LangHelper.t(c, "Gagal mengunduh", "Download failed"), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private class LoadInfoTask extends AsyncTask<String, Void, JSONObject> {

        Context ctx;
        String key;

        public LoadInfoTask(Context c, String k) {
            ctx = c;
            key = k;
        }

        @Override
        protected JSONObject doInBackground(String... urls) {
            HttpURLConnection h = null;
            BufferedReader br = null;
            try {
                URL url = new URL(urls[0]);
                h = (HttpURLConnection) url.openConnection();
                h.setConnectTimeout(8000);
                h.setReadTimeout(8000);

                br = new BufferedReader(new InputStreamReader(h.getInputStream(), "UTF-8"));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);

                JSONObject root = new JSONObject(sb.toString());
                if (root.has("apps")) {
                    JSONArray arr = root.getJSONArray("apps");
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject o = arr.getJSONObject(i);
                        if (o.optString("infoKey", "").equals(key)) {
                            return o;
                        }
                    }
                }
                return null;
            } catch (Exception e) {
                return null;
            } finally {
                try { if (br != null) br.close(); } catch (Exception ignored) {}
                try { if (h != null) h.disconnect(); } catch (Exception ignored) {}
            }
        }

        @Override
        protected void onPostExecute(JSONObject o) {
            if (o == null) {
                Toast.makeText(ctx, LangHelper.t(c, "Info tidak tersedia", "Info unavailable"), Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                AlertDialog.Builder b = new AlertDialog.Builder(ctx);
                View v = LayoutInflater.from(ctx).inflate(R.layout.dialog_info, null);

                TextView title = v.findViewById(R.id.info_title);
                TextView msg   = v.findViewById(R.id.info_message);
                ImageView img  = v.findViewById(R.id.info_icon);

                v.setBackground(ThemeHelper.createDialogDrawable(ctx));
                title.setText(o.optString("name", "Info"));
                title.setTextColor(ThemeHelper.getPrimaryTextColor(ctx));
                msg.setText(o.optString("changelog", LangHelper.t(ctx, "Tidak ada info", "No info available")));
                msg.setTextColor(ThemeHelper.getSecondaryTextColor(ctx));
                TextView btnOk = v.findViewById(R.id.info_ok);
                if (btnOk != null) btnOk.setTextColor(ThemeHelper.getAccentColor(ctx));

                if (o.optString("icon").startsWith("http")) {
                    ImageLoader.load(img, o.optString("icon"));
                }

                b.setView(v);
                final AlertDialog dialog = b.create();

                dialog.setOnShowListener(new DialogInterface.OnShowListener() {
                    @Override
                    public void onShow(DialogInterface d) {
                        if (dialog.getWindow() != null) {
                            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
                            int width = (int) (320 * ctx.getResources().getDisplayMetrics().density);
                            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
                        }
                    }
                });

                dialog.show();

                v.findViewById(R.id.info_ok).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        dialog.dismiss();
                    }
                });
            } catch (Exception e) {
                Toast.makeText(ctx,
                        LangHelper.t(ctx, "Gagal parsing info: ", "Failed to parse info: ") + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        }
    }
}
