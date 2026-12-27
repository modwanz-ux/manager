package com.modwanz.manager;

import android.os.AsyncTask;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

import org.json.JSONArray;
import org.json.JSONObject;

public class FetchJsonTask extends AsyncTask<String, Void, ArrayList<AppModel>> {

    public interface Listener {
        void onLoaded(ArrayList<AppModel> list);
        void onError(String err);
    }

    private Listener listener;

    public FetchJsonTask(Listener l) {
        this.listener = l;
    }

    @Override
    protected ArrayList<AppModel> doInBackground(String... urls) {

        if (urls == null || urls.length == 0 || urls[0] == null || urls[0].trim().equals("")) {
            return null;
        }

        HttpURLConnection c = null;
        InputStream is = null;
        BufferedReader br = null;

        try {
            URL url = new URL(urls[0]);
            c = (HttpURLConnection) url.openConnection();
            c.setConnectTimeout(10000);
            c.setReadTimeout(10000);
            c.connect();

            // 🔥 cek response
            if (c.getResponseCode() != HttpURLConnection.HTTP_OK) {
                return null;
            }

            is = c.getInputStream();
            br = new BufferedReader(new InputStreamReader(is));

            StringBuilder sb = new StringBuilder();
            String line;

            while ((line = br.readLine()) != null) {
                sb.append(line);
            }

            JSONArray arr = new JSONArray(sb.toString());
            ArrayList<AppModel> list = new ArrayList<AppModel>();

            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);

                AppModel m = new AppModel();
                m.name        = o.optString("name", "Unknown");
                m.description = o.optString("description", "");
                m.latest      = o.optString("latest", "-");
                m.installed   = o.optString("installed", "");
                m.icon        = o.optString("icon", "");
                m.apk         = o.optString("apk", "");
                m.packageName = o.optString("package", "");

                list.add(m);
            }

            return list;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            try {
                if (br != null) br.close();
            } catch (Exception ignored) {}

            try {
                if (is != null) is.close();
            } catch (Exception ignored) {}

            if (c != null) c.disconnect();
        }
    }

    @Override
    protected void onPostExecute(ArrayList<AppModel> result) {
        if (listener == null) return;

        if (result == null) {
            listener.onError("Gagal memuat JSON");
        } else {
            listener.onLoaded(result);
        }
    }
}