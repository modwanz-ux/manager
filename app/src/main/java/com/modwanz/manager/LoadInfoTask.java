package com.modwanz.manager;

import android.app.AlertDialog;
import android.content.Context;
import android.os.AsyncTask;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class LoadInfoTask extends AsyncTask<String, Void, JSONObject> {

    private Context context;
    private String infoKey;

    public LoadInfoTask(Context context, String infoKey) {
        this.context = context;
        this.infoKey = infoKey;
    }

    @Override
    protected JSONObject doInBackground(String... urlx) {

        if (urlx == null || urlx.length == 0 || urlx[0] == null || urlx[0].trim().equals("")) {
            return null;
        }

        HttpURLConnection c = null;
        BufferedReader br = null;

        try {
            URL url = new URL(urlx[0]);
            c = (HttpURLConnection) url.openConnection();
            c.setConnectTimeout(10000);
            c.setReadTimeout(10000);
            c.connect();

            // 🔥 cek response
            if (c.getResponseCode() != HttpURLConnection.HTTP_OK) {
                return null;
            }

            br = new BufferedReader(new InputStreamReader(c.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;

            while ((line = br.readLine()) != null) {
                sb.append(line);
            }

            JSONObject root = new JSONObject(sb.toString());

            if (root.has("apps")) {

                JSONArray arr = root.getJSONArray("apps");

                for (int i = 0; i < arr.length(); i++) {
                    JSONObject app = arr.getJSONObject(i);

                    if (app.optString("infoKey", "").equals(infoKey)) {
                        return app;
                    }
                }
            }

            if (root.has("info")) {
                JSONObject infoBlock = root.getJSONObject("info");

                if (infoBlock.has(infoKey)) {
                    return infoBlock.getJSONObject(infoKey);
                }
            }

            return null;

        } catch (Exception e) {
            return null;
        } finally {
            try {
                if (br != null) br.close();
            } catch (Exception ignored) {}

            if (c != null) c.disconnect();
        }
    }

    @Override
    protected void onPostExecute(JSONObject o) {

        if (context == null) return;

        if (o == null) {
            new AlertDialog.Builder(context)
                    .setTitle("Error JSON")
                    .setMessage("Tidak ada data info untuk key '" + infoKey + "'")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        try {
            String title = o.optString("title", o.optString("name", "Tidak ada judul"));
            String message = o.optString("message", o.optString("changelog", "Tidak ada info"));
            String iconUrl = o.optString("icon", "");

            View layout = LayoutInflater.from(context).inflate(R.layout.dialog_info, null);

            TextView t = layout.findViewById(R.id.info_title);
            TextView m = layout.findViewById(R.id.info_message);
            ImageView img = layout.findViewById(R.id.info_icon);

            t.setText(title);
            m.setText(message);

            if (iconUrl != null && iconUrl.length() > 5) {
                new ImageLoader(img).execute(iconUrl);
            }

            new AlertDialog.Builder(context)
                    .setView(layout)
                    .setPositiveButton("OK", null)
                    .show();

        } catch (Exception e) {
            new AlertDialog.Builder(context)
                    .setMessage("Gagal parsing info: " + e.getMessage())
                    .setPositiveButton("OK", null)
                    .show();
        }
    }
}