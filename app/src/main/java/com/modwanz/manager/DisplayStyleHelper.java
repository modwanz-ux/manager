package com.modwanz.manager;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.view.View;

public class DisplayStyleHelper {

    public static final String KEY_DISPLAY_STYLE = "display_style";

    // Card visual types
    public static final int CARD_SOLID = 0;
    public static final int CARD_OUTLINE = 1;
    public static final int CARD_ACCENT_BORDER = 2;
    public static final int CARD_GLASS = 3;
    public static final int CARD_GRAD_DIAG = 4;
    public static final int CARD_GRAD_VERT = 5;
    public static final int CARD_NEON = 6;
    public static final int CARD_TINT = 7;
    public static final int CARD_LEFT_BAR = 8;
    public static final int CARD_TOP_BAR = 9;
    public static final int CARD_DOUBLE_FRAME = 10;
    public static final int CARD_DUOTONE = 11;
    public static final int CARD_BRUTAL = 12;

    // Background atmosphere types
    public static final int BG_DEFAULT = 0;
    public static final int BG_AMOLED = 1;
    public static final int BG_NAVY = 2;
    public static final int BG_CARBON = 3;
    public static final int BG_ESPRESSO = 4;
    public static final int BG_EMERALD = 5;
    public static final int BG_PLUM = 6;
    public static final int BG_ACCENT_WASH = 7;

    public static class StyleSpec {
        public final int id;
        public final String nameId;
        public final String nameEn;
        public final String tagId;
        public final String tagEn;
        public final float radiusDp;
        public final int cardType;
        public final int bgType;
        public final float strokeDp;
        public final float elevationDp;
        public final boolean accentTileIcons;

        public StyleSpec(int id, String nameId, String nameEn, String tagId, String tagEn,
                         float radiusDp, int cardType, int bgType, float strokeDp,
                         float elevationDp, boolean accentTileIcons) {
            this.id = id;
            this.nameId = nameId;
            this.nameEn = nameEn;
            this.tagId = tagId;
            this.tagEn = tagEn;
            this.radiusDp = radiusDp;
            this.cardType = cardType;
            this.bgType = bgType;
            this.strokeDp = strokeDp;
            this.elevationDp = elevationDp;
            this.accentTileIcons = accentTileIcons;
        }
    }

    public static final StyleSpec[] STYLES = new StyleSpec[]{
        // 1
        new StyleSpec(0, "Klasik Modwanz", "Classic Modwanz", "Standar", "Default",
                14f, CARD_SOLID, BG_DEFAULT, 0f, 0f, false),
        // 2
        new StyleSpec(1, "AMOLED Murni", "Pure AMOLED", "OLED Hitam", "True Black",
                14f, CARD_OUTLINE, BG_AMOLED, 1.0f, 0f, false),
        // 3
        new StyleSpec(2, "Material You", "Material You", "Dinamis", "Dynamic",
                20f, CARD_TINT, BG_ACCENT_WASH, 0.8f, 0f, true),
        // 4
        new StyleSpec(3, "Kaca Buram", "Frosted Glass", "Glass", "Glass",
                18f, CARD_GLASS, BG_NAVY, 1.1f, 2f, false),
        // 5
        new StyleSpec(4, "Neon Cyber", "Cyber Neon", "Neon", "Neon",
                12f, CARD_NEON, BG_AMOLED, 1.8f, 0f, true),
        // 6
        new StyleSpec(5, "Minimalis Garis", "Minimal Outline", "Garis Tipis", "Hairline",
                10f, CARD_OUTLINE, BG_DEFAULT, 1.1f, 0f, false),
        // 7
        new StyleSpec(6, "Kapsul Halus", "Soft Pill", "Bulat Lembut", "Pillowy",
                26f, CARD_SOLID, BG_DEFAULT, 0f, 3f, false),
        // 8
        new StyleSpec(7, "Tegas Geometris", "Sharp Geometric", "Tajam", "Sharp",
                4f, CARD_OUTLINE, BG_CARBON, 1.2f, 0f, false),
        // 9
        new StyleSpec(8, "Aksen Samping", "Side Accent Bar", "Garis Kiri", "Left Bar",
                14f, CARD_LEFT_BAR, BG_DEFAULT, 0f, 1f, false),
        // 10
        new StyleSpec(9, "Aksen Atas", "Top Accent Strip", "Garis Atas", "Top Strip",
                14f, CARD_TOP_BAR, BG_DEFAULT, 0f, 1f, false),
        // 11
        new StyleSpec(10, "Gradasi Aurora", "Aurora Gradient", "Gradasi", "Gradient",
                18f, CARD_GRAD_DIAG, BG_NAVY, 0.9f, 2f, true),
        // 12
        new StyleSpec(11, "Biru Tengah Malam", "Midnight Slate", "Elegan", "Sleek",
                16f, CARD_SOLID, BG_NAVY, 0.9f, 2f, false),
        // 13
        new StyleSpec(12, "Karbon Grafit", "Carbon Graphite", "Metalik", "Metallic",
                12f, CARD_GRAD_VERT, BG_CARBON, 1.0f, 1f, false),
        // 14
        new StyleSpec(13, "Hangat Espresso", "Warm Espresso", "Hangat", "Warm",
                18f, CARD_SOLID, BG_ESPRESSO, 0.8f, 1f, false),
        // 15
        new StyleSpec(14, "Hutan Zamrud", "Emerald Mist", "Alami", "Organic",
                16f, CARD_SOLID, BG_EMERALD, 0.9f, 1f, false),
        // 16
        new StyleSpec(15, "Beludru Ungu", "Velvet Plum", "Mewah", "Luxury",
                18f, CARD_GRAD_VERT, BG_PLUM, 1.0f, 2f, false),
        // 17
        new StyleSpec(16, "Kartu Melayang", "Floating Elevation", "Bayangan", "Elevated",
                16f, CARD_SOLID, BG_DEFAULT, 0.6f, 6f, false),
        // 18
        new StyleSpec(17, "Bingkai Ganda", "Double Frame", "Editorial", "Framed",
                14f, CARD_DOUBLE_FRAME, BG_CARBON, 1.0f, 0f, false),
        // 19
        new StyleSpec(18, "Pastel Lembut", "Soft Pastel", "Pastel", "Pastel",
                22f, CARD_TINT, BG_DEFAULT, 1.0f, 0f, true),
        // 20
        new StyleSpec(19, "Gradasi Vertikal", "Vertical Sheen", "Kilau 3D", "Glossy",
                16f, CARD_GRAD_VERT, BG_DEFAULT, 0.8f, 3f, false),
        // 21
        new StyleSpec(20, "Monokrom Zen", "Zen Monochrome", "Tenang", "Calm",
                8f, CARD_SOLID, BG_AMOLED, 0.7f, 0f, false),
        // 22
        new StyleSpec(21, "Brutalis Modern", "Neo Brutalist", "Kontras", "Bold",
                2f, CARD_BRUTAL, BG_DEFAULT, 2.0f, 0f, true),
        // 23
        new StyleSpec(22, "Duotone Premium", "Premium Duotone", "Dua Nada", "Duotone",
                16f, CARD_DUOTONE, BG_PLUM, 0.9f, 2f, true),
        // 24
        new StyleSpec(23, "Kapsul Neon", "Neon Capsule", "Futuristik", "Futuristic",
                24f, CARD_ACCENT_BORDER, BG_ACCENT_WASH, 1.5f, 2f, true),
        // 25
        new StyleSpec(24, "Studio Pro", "Pro Studio", "Presisi", "Precision",
                10f, CARD_ACCENT_BORDER, BG_CARBON, 1.1f, 3f, false)
    };

    public static int getCount() {
        return STYLES.length;
    }

    public static int getStyleId(Context c) {
        int id = c.getSharedPreferences(ThemeHelper.PREFS_NAME, Context.MODE_PRIVATE)
                .getInt(KEY_DISPLAY_STYLE, 0);
        if (id < 0 || id >= STYLES.length) return 0;
        return id;
    }

    public static void setStyleId(Context c, int id) {
        if (id < 0 || id >= STYLES.length) id = 0;
        c.getSharedPreferences(ThemeHelper.PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_DISPLAY_STYLE, id)
                .apply();
    }

    public static StyleSpec getStyle(int id) {
        if (id < 0 || id >= STYLES.length) return STYLES[0];
        return STYLES[id];
    }

    public static StyleSpec getCurrentStyle(Context c) {
        return getStyle(getStyleId(c));
    }

    public static String getStyleName(Context c, int id) {
        StyleSpec s = getStyle(id);
        return LangHelper.t(c, s.nameId, s.nameEn);
    }

    public static String getStyleTag(Context c, int id) {
        StyleSpec s = getStyle(id);
        return LangHelper.t(c, s.tagId, s.tagEn);
    }

    public static String getCurrentStyleName(Context c) {
        return getStyleName(c, getStyleId(c));
    }

    public static int blendColor(int base, int overlay, float ratio) {
        float inv = 1f - ratio;
        int r = Math.round(Color.red(base) * inv + Color.red(overlay) * ratio);
        int g = Math.round(Color.green(base) * inv + Color.green(overlay) * ratio);
        int b = Math.round(Color.blue(base) * inv + Color.blue(overlay) * ratio);
        return Color.rgb(
                Math.max(0, Math.min(255, r)),
                Math.max(0, Math.min(255, g)),
                Math.max(0, Math.min(255, b))
        );
    }

    public static int getBgColorForStyle(StyleSpec s, boolean light, int accent) {
        switch (s.bgType) {
            case BG_AMOLED:
                return light ? Color.parseColor("#FFFFFF") : Color.parseColor("#000000");
            case BG_NAVY:
                return light ? Color.parseColor("#EEF2F8") : Color.parseColor("#0B1020");
            case BG_CARBON:
                return light ? Color.parseColor("#ECEEF2") : Color.parseColor("#16181D");
            case BG_ESPRESSO:
                return light ? Color.parseColor("#F7F3EE") : Color.parseColor("#161311");
            case BG_EMERALD:
                return light ? Color.parseColor("#EEF6F2") : Color.parseColor("#0C1612");
            case BG_PLUM:
                return light ? Color.parseColor("#F4EFFA") : Color.parseColor("#150F1D");
            case BG_ACCENT_WASH:
                int base = light ? Color.parseColor("#F6F7F9") : Color.parseColor("#101114");
                return blendColor(base, accent, light ? 0.08f : 0.09f);
            case BG_DEFAULT:
            default:
                return light ? Color.parseColor("#F4F5F7") : Color.parseColor("#121212");
        }
    }

    public static int getCardColorForStyle(StyleSpec s, boolean light, int accent) {
        switch (s.bgType) {
            case BG_AMOLED:
                return light ? Color.parseColor("#F7F8FA") : Color.parseColor("#0C0C0E");
            case BG_NAVY:
                return light ? Color.parseColor("#FFFFFF") : Color.parseColor("#141C30");
            case BG_CARBON:
                return light ? Color.parseColor("#FFFFFF") : Color.parseColor("#21242B");
            case BG_ESPRESSO:
                return light ? Color.parseColor("#FFFDF9") : Color.parseColor("#221D19");
            case BG_EMERALD:
                return light ? Color.parseColor("#FFFFFF") : Color.parseColor("#14231D");
            case BG_PLUM:
                return light ? Color.parseColor("#FFFFFF") : Color.parseColor("#21182E");
            case BG_ACCENT_WASH:
                int base = light ? Color.parseColor("#FFFFFF") : Color.parseColor("#1A1C22");
                return blendColor(base, accent, light ? 0.10f : 0.14f);
            case BG_DEFAULT:
            default:
                return light ? Color.parseColor("#FFFFFF") : Color.parseColor("#1C1C1C");
        }
    }

    public static int getDividerColorForStyle(StyleSpec s, boolean light, int accent) {
        switch (s.bgType) {
            case BG_AMOLED:
                return light ? Color.parseColor("#DCE0E6") : Color.parseColor("#242428");
            case BG_NAVY:
                return light ? Color.parseColor("#D5DFEE") : Color.parseColor("#243152");
            case BG_CARBON:
                return light ? Color.parseColor("#D7DBE2") : Color.parseColor("#303540");
            case BG_ESPRESSO:
                return light ? Color.parseColor("#E5DDD3") : Color.parseColor("#352D26");
            case BG_EMERALD:
                return light ? Color.parseColor("#D1E5DB") : Color.parseColor("#21392F");
            case BG_PLUM:
                return light ? Color.parseColor("#E0D4EE") : Color.parseColor("#342647");
            case BG_ACCENT_WASH:
                return ThemeHelper.withAlpha(accent, light ? 75 : 85);
            case BG_DEFAULT:
            default:
                return light ? Color.parseColor("#E0E2E6") : Color.parseColor("#2A2A2A");
        }
    }

    public static int getBgColor(Context c) {
        return getBgColorForStyle(getCurrentStyle(c), ThemeHelper.isLightMode(c), ThemeHelper.getAccentColor(c));
    }

    public static int getCardColor(Context c) {
        return getCardColorForStyle(getCurrentStyle(c), ThemeHelper.isLightMode(c), ThemeHelper.getAccentColor(c));
    }

    public static int getDividerColor(Context c) {
        return getDividerColorForStyle(getCurrentStyle(c), ThemeHelper.isLightMode(c), ThemeHelper.getAccentColor(c));
    }

    public static Drawable createCardDrawableForStyle(Context c, StyleSpec s, boolean light, int accent) {
        float d = c.getResources().getDisplayMetrics().density;
        float r = s.radiusDp * d;
        int card = getCardColorForStyle(s, light, accent);
        int bg = getBgColorForStyle(s, light, accent);
        int div = getDividerColorForStyle(s, light, accent);
        int strokePx = s.strokeDp > 0f ? Math.max(1, Math.round(s.strokeDp * d)) : 0;

        switch (s.cardType) {
            case CARD_OUTLINE: {
                GradientDrawable gd = new GradientDrawable();
                gd.setColor(s.bgType == BG_AMOLED ? card : ThemeHelper.withAlpha(card, light ? 235 : 130));
                gd.setCornerRadius(r);
                gd.setStroke(Math.max(1, strokePx), div);
                return gd;
            }
            case CARD_ACCENT_BORDER: {
                GradientDrawable gd = new GradientDrawable();
                gd.setColor(card);
                gd.setCornerRadius(r);
                gd.setStroke(Math.max(1, strokePx), ThemeHelper.withAlpha(accent, light ? 150 : 175));
                return gd;
            }
            case CARD_NEON: {
                GradientDrawable gd = new GradientDrawable();
                gd.setColor(blendColor(card, accent, light ? 0.05f : 0.08f));
                gd.setCornerRadius(r);
                gd.setStroke(Math.max(2, strokePx), ThemeHelper.withAlpha(accent, 225));
                return gd;
            }
            case CARD_GLASS: {
                int glassFill = light
                        ? Color.argb(195, 255, 255, 255)
                        : Color.argb(155, 34, 46, 74);
                int glassStroke = light
                        ? Color.argb(160, 255, 255, 255)
                        : Color.argb(90, 180, 205, 255);
                GradientDrawable gd = new GradientDrawable(
                        GradientDrawable.Orientation.TL_BR,
                        new int[]{glassFill, blendColor(glassFill, accent, 0.08f)}
                );
                gd.setCornerRadius(r);
                gd.setStroke(Math.max(1, strokePx), glassStroke);
                return gd;
            }
            case CARD_GRAD_DIAG: {
                int cStart = card;
                int cEnd = blendColor(card, accent, light ? 0.14f : 0.22f);
                GradientDrawable gd = new GradientDrawable(
                        GradientDrawable.Orientation.TL_BR,
                        new int[]{cStart, cEnd}
                );
                gd.setCornerRadius(r);
                gd.setStroke(Math.max(1, strokePx), ThemeHelper.withAlpha(accent, 95));
                return gd;
            }
            case CARD_GRAD_VERT: {
                int top = light ? blendColor(card, Color.WHITE, 0.35f) : blendColor(card, Color.WHITE, 0.07f);
                int bottom = light ? blendColor(card, bg, 0.35f) : blendColor(card, Color.BLACK, 0.18f);
                GradientDrawable gd = new GradientDrawable(
                        GradientDrawable.Orientation.TOP_BOTTOM,
                        new int[]{top, bottom}
                );
                gd.setCornerRadius(r);
                if (strokePx > 0) gd.setStroke(strokePx, div);
                return gd;
            }
            case CARD_TINT: {
                int tintFill = blendColor(card, accent, light ? 0.12f : 0.16f);
                GradientDrawable gd = new GradientDrawable();
                gd.setColor(tintFill);
                gd.setCornerRadius(r);
                if (strokePx > 0) gd.setStroke(strokePx, ThemeHelper.withAlpha(accent, light ? 90 : 105));
                return gd;
            }
            case CARD_LEFT_BAR: {
                GradientDrawable bar = new GradientDrawable();
                bar.setColor(accent);
                bar.setCornerRadius(r);

                GradientDrawable body = new GradientDrawable();
                body.setColor(card);
                body.setCornerRadius(r);

                LayerDrawable ld = new LayerDrawable(new Drawable[]{bar, body});
                ld.setLayerInset(1, Math.round(4f * d), 0, 0, 0);
                return ld;
            }
            case CARD_TOP_BAR: {
                GradientDrawable bar = new GradientDrawable();
                bar.setColor(accent);
                bar.setCornerRadius(r);

                GradientDrawable body = new GradientDrawable();
                body.setColor(card);
                body.setCornerRadius(r);

                LayerDrawable ld = new LayerDrawable(new Drawable[]{bar, body});
                ld.setLayerInset(1, 0, Math.round(3f * d), 0, 0);
                return ld;
            }
            case CARD_DOUBLE_FRAME: {
                GradientDrawable outer = new GradientDrawable();
                outer.setColor(Color.TRANSPARENT);
                outer.setCornerRadius(r);
                outer.setStroke(Math.max(1, Math.round(1f * d)), ThemeHelper.withAlpha(accent, 110));

                GradientDrawable inner = new GradientDrawable();
                inner.setColor(card);
                inner.setCornerRadius(Math.max(2f, r - 3f * d));
                inner.setStroke(Math.max(1, Math.round(0.8f * d)), div);

                LayerDrawable ld = new LayerDrawable(new Drawable[]{outer, inner});
                int inset = Math.round(3f * d);
                ld.setLayerInset(1, inset, inset, inset, inset);
                return ld;
            }
            case CARD_DUOTONE: {
                int left = blendColor(card, accent, light ? 0.16f : 0.24f);
                int right = card;
                GradientDrawable gd = new GradientDrawable(
                        GradientDrawable.Orientation.LEFT_RIGHT,
                        new int[]{left, right}
                );
                gd.setCornerRadius(r);
                if (strokePx > 0) gd.setStroke(strokePx, ThemeHelper.withAlpha(accent, 100));
                return gd;
            }
            case CARD_BRUTAL: {
                GradientDrawable gd = new GradientDrawable();
                gd.setColor(card);
                gd.setCornerRadius(r);
                int boldStroke = light ? Color.parseColor("#141414") : Color.parseColor("#E6E6E6");
                gd.setStroke(Math.max(2, strokePx), boldStroke);
                return gd;
            }
            case CARD_SOLID:
            default: {
                GradientDrawable gd = new GradientDrawable();
                gd.setColor(card);
                gd.setCornerRadius(r);
                if (strokePx > 0) gd.setStroke(strokePx, div);
                return gd;
            }
        }
    }

    public static void applyCardStyle(View v, Context c) {
        if (v == null) return;
        StyleSpec s = getCurrentStyle(c);
        boolean light = ThemeHelper.isLightMode(c);
        int accent = ThemeHelper.getAccentColor(c);
        v.setBackground(createCardDrawableForStyle(c, s, light, accent));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            float d = c.getResources().getDisplayMetrics().density;
            v.setElevation(s.elevationDp * d);
            v.setClipToOutline(true);
        }
    }

    public static GradientDrawable createDrawerDrawable(Context c, int accent) {
        StyleSpec s = getCurrentStyle(c);
        int alpha = (s.cardType == CARD_NEON || s.cardType == CARD_TINT) ? 54 : 42;
        return ThemeHelper.createBottomRoundedDrawable(ThemeHelper.withAlpha(accent, alpha), s.radiusDp, c);
    }
}
