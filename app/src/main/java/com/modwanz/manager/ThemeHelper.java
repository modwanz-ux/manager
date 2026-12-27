package com.modwanz.manager;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.View;
import android.widget.Switch;

public class ThemeHelper {

    public static final String PREFS_NAME = "modwanz_prefs";
    public static final String KEY_ACCENT = "accent_color";
    public static final String KEY_THEME_MODE = "theme_mode"; // 0=system, 1=light, 2=dark
    public static final String KEY_LANGUAGE = "app_language";

    public static final int DEFAULT_ACCENT = Color.parseColor("#6AFF2E");

    public static int getAccentColor(Context c) {
        SharedPreferences p = c.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return p.getInt(KEY_ACCENT, DEFAULT_ACCENT);
    }

    public static void setAccentColor(Context c, int color) {
        c.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_ACCENT, color)
                .apply();
    }

    public static String getAccentHex(Context c) {
        return String.format("#%06X", (0xFFFFFF & getAccentColor(c)));
    }

    public static int getThemeMode(Context c) {
        return c.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getInt(KEY_THEME_MODE, 2);
    }

    public static void setThemeMode(Context c, int mode) {
        c.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_THEME_MODE, mode)
                .apply();
    }

    public static String getThemeModeLabel(Context c) {
        int m = getThemeMode(c);
        if (m == 1) return LangHelper.t(c, "Tema Terang", "Light Theme");
        if (m == 2) return LangHelper.t(c, "Tema Gelap", "Dark Theme");
        return LangHelper.t(c, "Standar Sistem", "System Default");
    }

    public static String getLanguage(Context c) {
        return c.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_LANGUAGE, "Standar Sistem");
    }

    public static void setLanguage(Context c, String lang) {
        c.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_LANGUAGE, lang)
                .apply();
    }

    public static boolean isLightMode(Context c) {
        return getThemeMode(c) == 1;
    }

    public static int getBgColor(Context c) {
        return isLightMode(c) ? Color.parseColor("#F4F4F6") : Color.parseColor("#121212");
    }

    public static int getCardColor(Context c) {
        return isLightMode(c) ? Color.parseColor("#FFFFFF") : Color.parseColor("#1C1C1C");
    }

    public static int getPrimaryTextColor(Context c) {
        return isLightMode(c) ? Color.parseColor("#121212") : Color.parseColor("#FFFFFF");
    }

    public static int getSecondaryTextColor(Context c) {
        return isLightMode(c) ? Color.parseColor("#555555") : Color.parseColor("#9E9E9E");
    }

    public static int withAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }

    public static int getContrastTextColor(int bgColor) {
        double lum = (0.299 * Color.red(bgColor) + 0.587 * Color.green(bgColor) + 0.114 * Color.blue(bgColor)) / 255.0;
        return lum > 0.55 ? Color.BLACK : Color.WHITE;
    }

    public static GradientDrawable createRoundedDrawable(int color, float radiusDp, Context c) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(radiusDp * c.getResources().getDisplayMetrics().density);
        return gd;
    }

    public static GradientDrawable createBottomRoundedDrawable(int color, float radiusDp, Context c) {
        float r = radiusDp * c.getResources().getDisplayMetrics().density;
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadii(new float[]{0, 0, 0, 0, r, r, r, r});
        return gd;
    }

    public static void applyStatusBar(Activity act) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            act.getWindow().setStatusBarColor(getBgColor(act));
            act.getWindow().setNavigationBarColor(getBgColor(act));
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            View decor = act.getWindow().getDecorView();
            int flags = decor.getSystemUiVisibility();
            if (isLightMode(act)) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            } else {
                flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            }
            decor.setSystemUiVisibility(flags);
        }
    }

    public static void tintSwitch(Switch sw, int accent) {
        if (sw == null) return;
        int trackOff = Color.parseColor("#3A3A3A");
        int thumbOff = Color.parseColor("#9E9E9E");
        int trackOn = withAlpha(accent, 110);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            ColorStateList thumbStates = new ColorStateList(
                    new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                    new int[]{accent, thumbOff}
            );
            ColorStateList trackStates = new ColorStateList(
                    new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                    new int[]{trackOn, trackOff}
            );
            sw.setThumbTintList(thumbStates);
            sw.setTrackTintList(trackStates);
        } else {
            sw.getThumbDrawable().setColorFilter(sw.isChecked() ? accent : thumbOff, PorterDuff.Mode.SRC_IN);
        }
    }
}
