package com.modwanz.manager;

import android.content.Context;
import java.util.Locale;

public class LangHelper {

    public static boolean isEnglish(Context c) {
        if (c == null) return false;
        String lang = ThemeHelper.getLanguage(c);
        if ("English".equalsIgnoreCase(lang) || "en".equalsIgnoreCase(lang)) {
            return true;
        }
        if ("Bahasa Indonesia".equalsIgnoreCase(lang) || "id".equalsIgnoreCase(lang)) {
            return false;
        }
        // Standar Sistem / System Default
        String sysLang = Locale.getDefault().getLanguage();
        return !("id".equalsIgnoreCase(sysLang) || "in".equalsIgnoreCase(sysLang));
    }

    public static String t(Context c, String idText, String enText) {
        return isEnglish(c) ? enText : idText;
    }

    public static String getLanguageDisplayLabel(Context c) {
        String raw = ThemeHelper.getLanguage(c);
        if ("English".equalsIgnoreCase(raw) || "en".equalsIgnoreCase(raw)) {
            return "English";
        }
        if ("Bahasa Indonesia".equalsIgnoreCase(raw) || "id".equalsIgnoreCase(raw)) {
            return "Bahasa Indonesia";
        }
        return t(c, "Standar Sistem", "System Default");
    }
}
