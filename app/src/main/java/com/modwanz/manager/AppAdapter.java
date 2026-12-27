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

    private boolean isSupportWanzInstalled() {
        try {
            c.getPackageManager().getPackageInfo("com.modwanz.android.gms", 0);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public View getView(int pos, View convertView, ViewGroup parent) {
        VH h;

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
        h.latest.setText("Terbaru: " + m.latest);

        final int accent = ThemeHelper.getAccentColor(c);
        final int cardBg = ThemeHelper.getCardColor(c);
        final int textPrimary = ThemeHelper.getPrimaryTextColor(c);
        final int textSecondary = ThemeHelper.getSecondaryTextColor(c);

        if (h.cardContainer != null) {
            h.cardContainer.setBackground(ThemeHelper.createRoundedDrawable(cardBg, 14f, c));
        }
        h.title.setTextColor(textPrimary);
        h.desc.setTextColor(textSecondary);
        h.latest.setTextColor(accent);
        h.installed.setTextColor(accent);
        h.btnInfo.setColorFilter(accent);
        h.btnDownload.setColorFilter(accent);

        final boolean isExpanded = expandedPositions.contains(pos);
        if (h.expandDrawer != null) {
            h.expandDrawer.setVisibility(isExpanded ? View.VISIBLE : View.GONE);
            h.expandDrawer.setBackground(ThemeHelper.createBottomRoundedDrawable(ThemeHelper.withAlpha(accent, 42), 14f, c));
        }
        if (h.ivChevron != null) {
            h.ivChevron.setImageResource(isExpanded ? R.drawable.ic_chevron_up : R.drawable.ic_chevron_down);
            h.ivChevron.setColorFilter(textSecondary);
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
                        h.expandDrawer.setVisibility(nowExp ? View.VISIBLE : View.GONE);
                    }
                    if (h.ivChevron != null) {
                        h.ivChevron.setImageResource(nowExp ? R.drawable.ic_chevron_up : R.drawable.ic_chevron_down);
                    }
                }
            });
        }

        h.icon.setImageDrawable(null);  
        h.icon.setImageResource(0);  
  
        if (m.icon != null && m.icon.startsWith("http")) {  
            new ImageLoader(h.icon).execute(m.icon);  
        }

        String installedVersion = getInstalledVersion(m.packageName);
        String latestVersion = m.latest;

        if (installedVersion == null) {
            h.installed.setText("Tidak tersedia");
            h.installed.setTextColor(Color.parseColor("#e61919"));
        } else {
            if (installedVersion.equals(latestVersion)) {
                h.installed.setText("Terpasang");
                h.installed.setTextColor(Color.parseColor("#4CAF50"));
            } else {
                h.installed.setText("Update tersedia");
                h.installed.setTextColor(Color.parseColor("#F44336"));
            }
        }

        /*
        =========================================================
        TAMBAHAN LOGIKA STATUS < (TANPA MERUBAH KODE LAIN)
        =========================================================
        */
        if (m.name.equalsIgnoreCase("Rz YouTube X Premium") ||
                m.name.equalsIgnoreCase("Support Wanz")) {

            boolean allowNotification = true;

            if (m.name.equalsIgnoreCase("Rz YouTube X Premium")) {
                allowNotification = prefs.getBoolean("rzx_push", false);
            }

            if (m.name.equalsIgnoreCase("Support Wanz")) {
                allowNotification = prefs.getBoolean("supportwanz_push", false);
            }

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

                        android.app.Notification n =
                                builder
                                        .setContentTitle(m.name)
                                        .setContentText("Update tersedia")
                                        .setSmallIcon(R.drawable.ic_update)
                                        .setAutoCancel(true)
                                        .setContentIntent(pendingIntent)
                                        .build();

                        nm.notify(m.name.hashCode(), n);
                    }

                }

            }
        }

        if (installedVersion != null) {
            if (installedVersion.equals(latestVersion)) {
                h.btnDownload.setImageResource(R.drawable.ic_uninstall);
            } else {
                h.btnDownload.setImageResource(R.drawable.ic_update);
            }
        } else {
            h.btnDownload.setImageResource(R.drawable.ic_download);
        }

        h.btnDownload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String versionInstalled = getInstalledVersion(m.packageName);

                if (versionInstalled != null && versionInstalled.equals(m.latest)) {

                    Intent intent = new Intent(Intent.ACTION_DELETE);
                    intent.setData(Uri.parse("package:" + m.packageName));
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    c.startActivity(intent);

                    notifyDataSetChanged();
                    return;
                }

                if (m.apk == null || m.apk.trim().equals("")) {
                    Toast.makeText(c, "URL tidak valid", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (m.name.equalsIgnoreCase("YouTube Modwanz"))
                {
                    if (!isSupportWanzInstalled()) {
                        Toast.makeText(c, "Pasang Support Wanz terlebih dahulu", Toast.LENGTH_LONG).show();
                        return;
                    }
                }

                if (m.name.equalsIgnoreCase("Rz YouTube X Premium"))
                {
                    if (!isSupportWanzInstalled()) {
                        Toast.makeText(c, "Pasang Support Wanz terlebih dahulu", Toast.LENGTH_LONG).show();
                        return;
                    }
                }

                if (m.name.equalsIgnoreCase("Rz YouTube X Premium Lite"))
                {
                    if (!isSupportWanzInstalled()) {
                        Toast.makeText(c, "Pasang Support Wanz terlebih dahulu", Toast.LENGTH_LONG).show();
                        return;
                    }
                }

                showDownloadDialog(m.apk, m.name + ".apk", m.name, m.icon);
            }
        });

        h.btnInfo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (m.infoKey == null || m.infoKey.trim().equals("")) {
                    Toast.makeText(c, "Info tidak tersedia", Toast.LENGTH_SHORT).show();
                    return;
                }

                new LoadInfoTask(c, m.infoKey)
                        .execute("https://raw.githubusercontent.com/modwanz/modwanzmanager/refs/heads/main/crew.json");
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
  
    tvTitle.setText(appName);      
    tvStatus.setText("Mengunduh...");      
  
    if (iconUrl != null && iconUrl.startsWith("http")) {      
        new ImageLoader(icon).execute(iconUrl);      
    }      
  
    b.setView(v);      
    b.setCancelable(false);      
  
    final AlertDialog dialog = b.create();      
    currentDialog = dialog;      
  
    dialog.setOnShowListener(new DialogInterface.OnShowListener() {      
        @Override      
        public void onShow(DialogInterface d) {      
  
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);      
  
            int width = (int) (320 * c.getResources().getDisplayMetrics().density);      
            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);      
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
  
    new DownloadTask(url, fileName, pb, tvStatus, dialog).execute();      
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
        try {      
  
            URL u = new URL(url);      
            HttpURLConnection ctn = (HttpURLConnection) u.openConnection();      
            ctn.connect();      
  
            int fileLength = ctn.getContentLength();      
  
            InputStream is = new BufferedInputStream(ctn.getInputStream());      
            File out = new File(c.getExternalFilesDir(null), fileName);      
            FileOutputStream os = new FileOutputStream(out);      
  
            byte[] data = new byte[1024];      
            long total = 0;      
            int count;      
  
            cancelDownload = false;      
  
            while ((count = is.read(data)) != -1) {      
  
                if (cancelDownload) return false;      
  
                total += count;      
                publishProgress((int) ((total * 100) / fileLength));      
                os.write(data, 0, count);      
            }      
  
            os.flush();      
            os.close();      
            is.close();      
  
            return true;      
  
        } catch (Exception e) {      
            return false;      
        }      
    }      
  
    @Override      
    protected void onProgressUpdate(Integer... values) {      
        pb.setProgress(values[0]);      
        status.setText("Mengunduh " + fileName + " (" + values[0] + "%)");      
    }      
  
    @Override      
    protected void onPostExecute(Boolean result) {      
  
        dialog.dismiss();      
  
        if (result) {      
            Toast.makeText(c, "Download selesai", Toast.LENGTH_SHORT).show();      
  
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
                        "Gagal membuka installer: " + e.getMessage(),      
                        Toast.LENGTH_LONG).show();      
            }      
  
        } else {      
            Toast.makeText(c, "Gagal mengunduh", Toast.LENGTH_SHORT).show();      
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
        try {      
            URL url = new URL(urls[0]);      
            HttpURLConnection h = (HttpURLConnection) url.openConnection();      
            h.setConnectTimeout(10000);      
            h.setReadTimeout(10000);      
  
            BufferedReader br = new BufferedReader(      
                    new InputStreamReader(h.getInputStream())      
            );      
  
            StringBuilder sb = new StringBuilder();      
            String line;      
  
            while ((line = br.readLine()) != null) sb.append(line);      
            br.close();      
  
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
        }      
    }      
  
    @Override      
    protected void onPostExecute(JSONObject o) {      
  
        if (o == null) {      
            Toast.makeText(ctx, "Info tidak tersedia", Toast.LENGTH_SHORT).show();      
            return;      
        }      
  
        try {      
            AlertDialog.Builder b = new AlertDialog.Builder(ctx);      
  
            View v = LayoutInflater.from(ctx).inflate(R.layout.dialog_info, null);      
  
            TextView title = v.findViewById(R.id.info_title);      
            TextView msg   = v.findViewById(R.id.info_message);      
            ImageView img  = v.findViewById(R.id.info_icon);      
  
            title.setText(o.optString("name", "Info"));      
            msg.setText(o.optString("changelog", "Tidak ada info"));      
  
            if (o.optString("icon").startsWith("http")) {      
                new ImageLoader(img).execute(o.optString("icon"));      
            }      
  
            b.setView(v);      
  
            final AlertDialog dialog = b.create();      
  
            dialog.setOnShowListener(new DialogInterface.OnShowListener() {      
                @Override      
                public void onShow(DialogInterface d) {      
  
                    dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);      
  
                    int width = (int) (320 * ctx.getResources().getDisplayMetrics().density);      
                    dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);      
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
                    "Gagal parsing info: " + e.getMessage(),      
                    Toast.LENGTH_LONG).show();      
        }      
    }      
}

}
