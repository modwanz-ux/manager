package com.modwanz.manager;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.util.LruCache;
import android.widget.ImageView;

import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;

public class ImageLoader extends AsyncTask<String, Void, Bitmap> {

    private static final LruCache<String, Bitmap> MEMORY_CACHE;

    static {
        final int maxMemory = (int) (Runtime.getRuntime().maxMemory() / 1024);
        final int cacheSize = Math.max(4 * 1024, maxMemory / 8);
        MEMORY_CACHE = new LruCache<String, Bitmap>(cacheSize) {
            @Override
            protected int sizeOf(String key, Bitmap bitmap) {
                return bitmap == null ? 0 : bitmap.getByteCount() / 1024;
            }
        };
    }

    private final WeakReference<ImageView> imageRef;
    private final String targetUrl;

    public ImageLoader(ImageView img) {
        this(img, null);
    }

    private ImageLoader(ImageView img, String url) {
        this.imageRef = new WeakReference<ImageView>(img);
        this.targetUrl = url;
    }

    public static void load(ImageView img, String url) {
        if (img == null || url == null || !url.startsWith("http")) return;

        img.setTag(url);
        Bitmap cached = MEMORY_CACHE.get(url);
        if (cached != null && !cached.isRecycled()) {
            img.animate().cancel();
            img.setAlpha(1f);
            img.setImageBitmap(cached);
            return;
        }

        img.setImageDrawable(null);
        new ImageLoader(img, url).executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, url);
    }

    @Override
    protected Bitmap doInBackground(String... urls) {
        if (urls == null || urls.length == 0 || urls[0] == null) return null;
        String urlStr = urls[0];

        Bitmap cached = MEMORY_CACHE.get(urlStr);
        if (cached != null && !cached.isRecycled()) {
            return cached;
        }

        HttpURLConnection conn = null;
        InputStream in = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(6000);
            conn.setReadTimeout(6000);
            conn.setUseCaches(true);
            conn.connect();

            in = conn.getInputStream();
            Bitmap bmp = BitmapFactory.decodeStream(in);
            if (bmp != null) {
                MEMORY_CACHE.put(urlStr, bmp);
            }
            return bmp;
        } catch (Exception e) {
            return null;
        } finally {
            try { if (in != null) in.close(); } catch (Exception ignored) {}
            try { if (conn != null) conn.disconnect(); } catch (Exception ignored) {}
        }
    }

    @Override
    protected void onPostExecute(Bitmap bmp) {
        ImageView img = imageRef.get();
        if (img == null || bmp == null) return;

        if (targetUrl != null) {
            Object tag = img.getTag();
            if (tag == null || !targetUrl.equals(tag)) return;
        }

        img.setAlpha(0f);
        img.setImageBitmap(bmp);
        img.animate().alpha(1f).setDuration(120).start();
    }
}
