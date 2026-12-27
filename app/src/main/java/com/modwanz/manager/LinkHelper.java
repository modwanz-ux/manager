package com.modwanz.manager;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.widget.Toast;
import androidx.browser.customtabs.CustomTabColorSchemeParams;
import androidx.browser.customtabs.CustomTabsIntent;

public class LinkHelper {

    public static void openUrl(Context context, String url) {
        if (context == null || url == null || url.trim().isEmpty()) return;
        SharedPreferences prefs = context.getSharedPreferences(ThemeHelper.PREFS_NAME, Context.MODE_PRIVATE);
        boolean useCustomTabs = prefs.getBoolean("chrome_tabs", false);
        Uri uri = Uri.parse(url);

        if (useCustomTabs) {
            try {
                int bg = ThemeHelper.getBgColor(context);
                CustomTabColorSchemeParams params = new CustomTabColorSchemeParams.Builder()
                        .setToolbarColor(bg)
                        .setNavigationBarColor(bg)
                        .build();

                CustomTabsIntent customTabsIntent = new CustomTabsIntent.Builder()
                        .setDefaultColorSchemeParams(params)
                        .setShowTitle(true)
                        .setUrlBarHidingEnabled(true)
                        .build();

                // Prefer Chrome if installed, otherwise let Android pick any Custom Tabs provider
                try {
                    context.getPackageManager().getPackageInfo("com.android.chrome", 0);
                    customTabsIntent.intent.setPackage("com.android.chrome");
                } catch (Exception ignored) {}

                customTabsIntent.launchUrl(context, uri);
                return;
            } catch (Exception ignored) {
                // Fall back to standard browser
            }
        }

        try {
            Intent i = new Intent(Intent.ACTION_VIEW, uri);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(i);
        } catch (Exception e) {
            Toast.makeText(context, "Tidak dapat membuka tautan", Toast.LENGTH_SHORT).show();
        }
    }
}
