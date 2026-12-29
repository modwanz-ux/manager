package com.modwanz.manager;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class GithubLive {

    private static final String OWNER = "modwanz-ux";
    private static final String REPO = "manager";
    private static final String BRANCH = "main";

    /**
     * Mengambil file JSON langsung dari GitHub Contents API (tanpa delay cache 5 menit
     * dari raw.githubusercontent.com), dengan fallback otomatis ke raw URL jika API limit.
     */
    public static String fetchText(String filePath) {
        String apiUrl = "https://api.github.com/repos/" + OWNER + "/" + REPO
                + "/contents/" + filePath + "?ref=" + BRANCH + "&t=" + System.currentTimeMillis();
        String result = httpGet(apiUrl, true);
        if (result != null && !result.trim().isEmpty()) {
            return result;
        }
        String rawUrl = "https://raw.githubusercontent.com/" + OWNER + "/" + REPO
                + "/" + BRANCH + "/" + filePath + "?t=" + System.currentTimeMillis();
        return httpGet(rawUrl, false);
    }

    private static String httpGet(String urlStr, boolean isGithubApi) {
        HttpURLConnection c = null;
        BufferedReader br = null;
        try {
            URL url = new URL(urlStr);
            c = (HttpURLConnection) url.openConnection();
            c.setUseCaches(false);
            c.setRequestProperty("Cache-Control", "no-cache");
            c.setRequestProperty("Pragma", "no-cache");
            c.setRequestProperty("User-Agent", "ModwanzManager");
            if (isGithubApi) {
                c.setRequestProperty("Accept", "application/vnd.github.raw+json");
            }
            c.setConnectTimeout(8000);
            c.setReadTimeout(8000);

            int code = c.getResponseCode();
            if (code < 200 || code >= 300) {
                return null;
            }

            br = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append('\n');
            }
            return sb.toString();
        } catch (Exception e) {
            return null;
        } finally {
            try { if (br != null) br.close(); } catch (Exception ignored) {}
            try { if (c != null) c.disconnect(); } catch (Exception ignored) {}
        }
    }
}
