package com.modwanz.manager;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.widget.ImageView;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class ImageLoader extends AsyncTask<String, Void, Bitmap> {

    private ImageView imageView;

    public ImageLoader(ImageView iv) {
        this.imageView = iv;
    }

    @Override
    protected Bitmap doInBackground(String... urls) {

        if (urls == null || urls.length == 0 || urls[0] == null || urls[0].trim().equals("")) {
            return null;
        }

        String link = urls[0];
        Bitmap bmp = null;

        HttpURLConnection conn = null;
        InputStream input = null;

        try {
            URL url = new URL(link);
            conn = (HttpURLConnection) url.openConnection();

            conn.setInstanceFollowRedirects(true);
            conn.setDoInput(true);
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            conn.connect();

            // 🔥 cek response biar tidak crash decode
            if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) {
                return null;
            }

            input = new BufferedInputStream(conn.getInputStream());
            bmp = BitmapFactory.decodeStream(input);

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (input != null) input.close();
            } catch (Exception ignored) {}

            if (conn != null) conn.disconnect();
        }

        return bmp;
    }

    @Override
    protected void onPostExecute(Bitmap bmp) {
        if (bmp != null && imageView != null) {
            imageView.setImageBitmap(bmp);
        }
    }
}