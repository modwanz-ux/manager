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

    // Card visual types (20 distinct renderers)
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
    public static final int CARD_BOTTOM_BAR = 13;
    public static final int CARD_RIGHT_BAR = 14;
    public static final int CARD_GRAD_REV = 15;
    public static final int CARD_DOUBLE_ACCENT = 16;
    public static final int CARD_SOFT_GLOW = 17;
    public static final int CARD_INSET_BEVEL = 18;
    public static final int CARD_DASHED = 19;

    // Background atmosphere types (16 palettes)
    public static final int BG_DEFAULT = 0;
    public static final int BG_AMOLED = 1;
    public static final int BG_NAVY = 2;
    public static final int BG_CARBON = 3;
    public static final int BG_ESPRESSO = 4;
    public static final int BG_EMERALD = 5;
    public static final int BG_PLUM = 6;
    public static final int BG_ACCENT_WASH = 7;
    public static final int BG_CRIMSON = 8;
    public static final int BG_OCEAN = 9;
    public static final int BG_AMBER = 10;
    public static final int BG_INDIGO = 11;
    public static final int BG_ROSE = 12;
    public static final int BG_OLIVE = 13;
    public static final int BG_STEEL = 14;
    public static final int BG_OBSIDIAN_GOLD = 15;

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
        new StyleSpec(0, "Klasik Modwanz", "Classic Modwanz", "Standar", "Default", 14f, CARD_SOLID, BG_DEFAULT, 0.0f, 0f, false),
        new StyleSpec(1, "AMOLED Murni", "Pure AMOLED", "OLED Hitam", "True Black", 14f, CARD_OUTLINE, BG_AMOLED, 1.0f, 0f, false),
        new StyleSpec(2, "Material You", "Material You", "Dinamis", "Dynamic", 20f, CARD_TINT, BG_ACCENT_WASH, 0.8f, 0f, true),
        new StyleSpec(3, "Kaca Buram", "Frosted Glass", "Glass", "Glass", 18f, CARD_GLASS, BG_NAVY, 1.1f, 2f, false),
        new StyleSpec(4, "Neon Cyber", "Cyber Neon", "Neon", "Neon", 12f, CARD_NEON, BG_AMOLED, 1.8f, 0f, true),
        new StyleSpec(5, "Minimalis Garis", "Minimal Outline", "Garis Tipis", "Hairline", 10f, CARD_OUTLINE, BG_DEFAULT, 1.1f, 0f, false),
        new StyleSpec(6, "Kapsul Halus", "Soft Pill", "Bulat Lembut", "Pillowy", 26f, CARD_SOLID, BG_DEFAULT, 0.0f, 3f, false),
        new StyleSpec(7, "Tegas Geometris", "Sharp Geometric", "Tajam", "Sharp", 4f, CARD_OUTLINE, BG_CARBON, 1.2f, 0f, false),
        new StyleSpec(8, "Aksen Samping", "Side Accent Bar", "Garis Kiri", "Left Bar", 14f, CARD_LEFT_BAR, BG_DEFAULT, 0.0f, 1f, false),
        new StyleSpec(9, "Aksen Atas", "Top Accent Strip", "Garis Atas", "Top Strip", 14f, CARD_TOP_BAR, BG_DEFAULT, 0.0f, 1f, false),
        new StyleSpec(10, "Gradasi Aurora", "Aurora Gradient", "Gradasi", "Gradient", 18f, CARD_GRAD_DIAG, BG_NAVY, 0.9f, 2f, true),
        new StyleSpec(11, "Biru Tengah Malam", "Midnight Slate", "Elegan", "Sleek", 16f, CARD_SOLID, BG_NAVY, 0.9f, 2f, false),
        new StyleSpec(12, "Karbon Grafit", "Carbon Graphite", "Metalik", "Metallic", 12f, CARD_GRAD_VERT, BG_CARBON, 1.0f, 1f, false),
        new StyleSpec(13, "Hangat Espresso", "Warm Espresso", "Hangat", "Warm", 18f, CARD_SOLID, BG_ESPRESSO, 0.8f, 1f, false),
        new StyleSpec(14, "Hutan Zamrud", "Emerald Mist", "Alami", "Organic", 16f, CARD_SOLID, BG_EMERALD, 0.9f, 1f, false),
        new StyleSpec(15, "Beludru Ungu", "Velvet Plum", "Mewah", "Luxury", 18f, CARD_GRAD_VERT, BG_PLUM, 1.0f, 2f, false),
        new StyleSpec(16, "Kartu Melayang", "Floating Elevation", "Bayangan", "Elevated", 16f, CARD_SOLID, BG_DEFAULT, 0.6f, 6f, false),
        new StyleSpec(17, "Bingkai Ganda", "Double Frame", "Editorial", "Framed", 14f, CARD_DOUBLE_FRAME, BG_CARBON, 1.0f, 0f, false),
        new StyleSpec(18, "Pastel Lembut", "Soft Pastel", "Pastel", "Pastel", 22f, CARD_TINT, BG_DEFAULT, 1.0f, 0f, true),
        new StyleSpec(19, "Gradasi Vertikal", "Vertical Sheen", "Kilau 3D", "Glossy", 16f, CARD_GRAD_VERT, BG_DEFAULT, 0.8f, 3f, false),
        new StyleSpec(20, "Monokrom Zen", "Zen Monochrome", "Tenang", "Calm", 8f, CARD_SOLID, BG_AMOLED, 0.7f, 0f, false),
        new StyleSpec(21, "Brutalis Modern", "Neo Brutalist", "Kontras", "Bold", 2f, CARD_BRUTAL, BG_DEFAULT, 2.0f, 0f, true),
        new StyleSpec(22, "Duotone Premium", "Premium Duotone", "Dua Nada", "Duotone", 16f, CARD_DUOTONE, BG_PLUM, 0.9f, 2f, true),
        new StyleSpec(23, "Kapsul Neon", "Neon Capsule", "Futuristik", "Futuristic", 24f, CARD_ACCENT_BORDER, BG_ACCENT_WASH, 1.5f, 2f, true),
        new StyleSpec(24, "Studio Pro", "Pro Studio", "Presisi", "Precision", 10f, CARD_ACCENT_BORDER, BG_CARBON, 1.1f, 3f, false),
        new StyleSpec(25, "Bordeaux Elegan", "Bordeaux Royale", "Anggur", "Wine", 16f, CARD_SOLID, BG_CRIMSON, 0.9f, 2f, false),
        new StyleSpec(26, "Samudra Dalam", "Abyssal Ocean", "Laut Dalam", "Deep Sea", 16f, CARD_GRAD_VERT, BG_OCEAN, 1.0f, 2f, false),
        new StyleSpec(27, "Amber Asap", "Smoked Amber", "Emas Hangat", "Warm Gold", 14f, CARD_SOLID, BG_AMBER, 0.9f, 1f, false),
        new StyleSpec(28, "Indigo Kerajaan", "Royal Indigo", "Indigo", "Indigo", 18f, CARD_GRAD_DIAG, BG_INDIGO, 1.0f, 2f, true),
        new StyleSpec(29, "Mawar Senja", "Dusk Rose", "Romantis", "Soft Rose", 20f, CARD_SOLID, BG_ROSE, 0.8f, 1f, false),
        new StyleSpec(30, "Zaitun Klasik", "Classic Olive", "Organik", "Earthy", 14f, CARD_SOLID, BG_OLIVE, 0.9f, 1f, false),
        new StyleSpec(31, "Baja Arktik", "Arctic Steel", "Dingin", "Cool Steel", 12f, CARD_GRAD_VERT, BG_STEEL, 1.0f, 2f, false),
        new StyleSpec(32, "Obsidian Emas", "Obsidian Gold", "Eksklusif", "Exclusive", 14f, CARD_DOUBLE_FRAME, BG_OBSIDIAN_GOLD, 1.1f, 2f, true),
        new StyleSpec(33, "Kaca Samudra", "Ocean Glass", "Glass Teal", "Teal Glass", 20f, CARD_GLASS, BG_OCEAN, 1.1f, 2f, true),
        new StyleSpec(34, "Kaca Beludru", "Plum Glass", "Glass Ungu", "Plum Glass", 20f, CARD_GLASS, BG_PLUM, 1.1f, 2f, false),
        new StyleSpec(35, "Kaca Zamrud", "Emerald Glass", "Glass Hijau", "Green Glass", 18f, CARD_GLASS, BG_EMERALD, 1.1f, 2f, true),
        new StyleSpec(36, "Kaca Arktik", "Arctic Glass", "Glass Es", "Ice Glass", 22f, CARD_GLASS, BG_STEEL, 1.2f, 3f, false),
        new StyleSpec(37, "Kaca Mawar", "Rose Glass", "Glass Mawar", "Rose Glass", 20f, CARD_GLASS, BG_ROSE, 1.1f, 2f, true),
        new StyleSpec(38, "Kaca Indigo", "Indigo Glass", "Glass Biru", "Indigo Glass", 18f, CARD_GLASS, BG_INDIGO, 1.1f, 2f, true),
        new StyleSpec(39, "Kaca Karbon", "Carbon Glass", "Glass Gelap", "Dark Glass", 16f, CARD_GLASS, BG_CARBON, 1.1f, 2f, false),
        new StyleSpec(40, "AMOLED Neon", "AMOLED Glow", "OLED Neon", "OLED Glow", 18f, CARD_NEON, BG_AMOLED, 1.6f, 0f, true),
        new StyleSpec(41, "AMOLED Kapsul", "AMOLED Pill", "OLED Bulat", "OLED Pill", 26f, CARD_ACCENT_BORDER, BG_AMOLED, 1.2f, 0f, true),
        new StyleSpec(42, "AMOLED Tajam", "AMOLED Edge", "OLED Tajam", "OLED Sharp", 4f, CARD_OUTLINE, BG_AMOLED, 1.2f, 0f, false),
        new StyleSpec(43, "AMOLED Samping", "AMOLED Side", "OLED Garis", "OLED Bar", 14f, CARD_LEFT_BAR, BG_AMOLED, 0.0f, 0f, true),
        new StyleSpec(44, "AMOLED Atas", "AMOLED Top", "OLED Strip", "OLED Strip", 14f, CARD_TOP_BAR, BG_AMOLED, 0.0f, 0f, false),
        new StyleSpec(45, "AMOLED Bawah", "AMOLED Bottom", "Garis Bawah", "Bottom Bar", 14f, CARD_BOTTOM_BAR, BG_AMOLED, 0.0f, 0f, true),
        new StyleSpec(46, "AMOLED Ganda", "AMOLED Double", "OLED Bingkai", "OLED Frame", 14f, CARD_DOUBLE_ACCENT, BG_AMOLED, 1.2f, 0f, true),
        new StyleSpec(47, "AMOLED Minimal", "AMOLED Pure", "Ultra Bersih", "Ultra Clean", 16f, CARD_SOLID, BG_AMOLED, 0.6f, 0f, false),
        new StyleSpec(48, "AMOLED Duotone", "AMOLED Duotone", "OLED Gradasi", "OLED Duo", 16f, CARD_DUOTONE, BG_AMOLED, 1.0f, 0f, true),
        new StyleSpec(49, "AMOLED Bevel", "AMOLED Bevel", "OLED 3D", "OLED Bevel", 12f, CARD_INSET_BEVEL, BG_AMOLED, 1.0f, 1f, false),
        new StyleSpec(50, "Aksen Bawah", "Bottom Accent Bar", "Garis Bawah", "Bottom Bar", 14f, CARD_BOTTOM_BAR, BG_DEFAULT, 0.0f, 1f, false),
        new StyleSpec(51, "Aksen Kanan", "Right Accent Bar", "Garis Kanan", "Right Bar", 14f, CARD_RIGHT_BAR, BG_DEFAULT, 0.0f, 1f, true),
        new StyleSpec(52, "Bar Samping Navy", "Navy Side Bar", "Eksekutif", "Executive", 16f, CARD_LEFT_BAR, BG_NAVY, 0.0f, 2f, true),
        new StyleSpec(53, "Bar Atas Karbon", "Carbon Top Bar", "Dashboard", "Dashboard", 12f, CARD_TOP_BAR, BG_CARBON, 0.0f, 2f, false),
        new StyleSpec(54, "Bar Bawah Zamrud", "Emerald Bottom Bar", "Segar", "Fresh Bar", 16f, CARD_BOTTOM_BAR, BG_EMERALD, 0.0f, 1f, true),
        new StyleSpec(55, "Bar Kanan Indigo", "Indigo Right Bar", "Modern", "Modern Bar", 16f, CARD_RIGHT_BAR, BG_INDIGO, 0.0f, 2f, true),
        new StyleSpec(56, "Bar Samping Espresso", "Espresso Side Bar", "Klasik Hangat", "Warm Bar", 16f, CARD_LEFT_BAR, BG_ESPRESSO, 0.0f, 1f, false),
        new StyleSpec(57, "Cetak Biru", "Blueprint Dashed", "Teknis", "Blueprint", 10f, CARD_DASHED, BG_NAVY, 1.2f, 0f, true),
        new StyleSpec(58, "Sketsa Garis", "Sketch Dashed", "Sketsa", "Sketch", 14f, CARD_DASHED, BG_DEFAULT, 1.2f, 0f, false),
        new StyleSpec(59, "Sketsa Karbon", "Carbon Dashed", "Arsitek", "Architect", 8f, CARD_DASHED, BG_CARBON, 1.2f, 0f, true),
        new StyleSpec(60, "Sketsa Zamrud", "Emerald Dashed", "Botani", "Botanic", 16f, CARD_DASHED, BG_EMERALD, 1.2f, 0f, true),
        new StyleSpec(61, "Bingkai Aksen", "Accent Double Frame", "Ganda Aksen", "Dual Accent", 14f, CARD_DOUBLE_ACCENT, BG_DEFAULT, 1.1f, 0f, true),
        new StyleSpec(62, "Bingkai Navy", "Navy Double Frame", "Resmi", "Formal", 14f, CARD_DOUBLE_FRAME, BG_NAVY, 1.0f, 1f, false),
        new StyleSpec(63, "Bingkai Indigo", "Indigo Dual Frame", "Premium", "Dual Indigo", 16f, CARD_DOUBLE_ACCENT, BG_INDIGO, 1.1f, 1f, true),
        new StyleSpec(64, "Bingkai Espresso", "Espresso Frame", "Butik", "Boutique", 14f, CARD_DOUBLE_FRAME, BG_ESPRESSO, 1.0f, 0f, false),
        new StyleSpec(65, "Bingkai Bordeaux", "Bordeaux Frame", "Klasik Mewah", "Grand", 16f, CARD_DOUBLE_ACCENT, BG_CRIMSON, 1.1f, 1f, true),
        new StyleSpec(66, "Bevel Industri", "Industrial Bevel", "3D Halus", "Beveled", 10f, CARD_INSET_BEVEL, BG_CARBON, 1.0f, 2f, false),
        new StyleSpec(67, "Bevel Baja", "Steel Bevel", "Logam", "Metallic 3D", 12f, CARD_INSET_BEVEL, BG_STEEL, 1.0f, 3f, false),
        new StyleSpec(68, "Bevel Obsidian", "Obsidian Bevel", "Pahat", "Sculpted", 14f, CARD_INSET_BEVEL, BG_OBSIDIAN_GOLD, 1.0f, 2f, true),
        new StyleSpec(69, "Bevel Klasik", "Classic Bevel", "Timbul", "Embossed", 14f, CARD_INSET_BEVEL, BG_DEFAULT, 1.0f, 2f, false),
        new StyleSpec(70, "Brutalis OLED", "OLED Brutalist", "Tajam Kontras", "High Impact", 0f, CARD_BRUTAL, BG_AMOLED, 2.2f, 0f, true),
        new StyleSpec(71, "Brutalis Baja", "Steel Brutalist", "Poster", "Editorial", 4f, CARD_BRUTAL, BG_STEEL, 2.0f, 0f, false),
        new StyleSpec(72, "Brutalis Amber", "Amber Brutalist", "Retro", "Retro Bold", 4f, CARD_BRUTAL, BG_AMBER, 2.0f, 0f, true),
        new StyleSpec(73, "Kubus Presisi", "Precision Cube", "Sudut 0dp", "Zero Radius", 0f, CARD_ACCENT_BORDER, BG_CARBON, 1.2f, 0f, true),
        new StyleSpec(74, "Kubus Minimal", "Minimal Cube", "Datar", "Flat Cube", 0f, CARD_OUTLINE, BG_DEFAULT, 1.0f, 0f, false),
        new StyleSpec(75, "Cahaya Lembut", "Soft Aura Glow", "Aura", "Soft Glow", 18f, CARD_SOFT_GLOW, BG_DEFAULT, 1.0f, 2f, true),
        new StyleSpec(76, "Aura Samudra", "Ocean Aura", "Aura Teal", "Teal Aura", 20f, CARD_SOFT_GLOW, BG_OCEAN, 1.1f, 2f, true),
        new StyleSpec(77, "Aura Indigo", "Indigo Aura", "Aura Biru", "Indigo Aura", 20f, CARD_SOFT_GLOW, BG_INDIGO, 1.1f, 2f, true),
        new StyleSpec(78, "Aura Beludru", "Velvet Aura", "Aura Ungu", "Plum Aura", 22f, CARD_SOFT_GLOW, BG_PLUM, 1.1f, 2f, true),
        new StyleSpec(79, "Aura Zamrud", "Emerald Aura", "Aura Hijau", "Green Aura", 20f, CARD_SOFT_GLOW, BG_EMERALD, 1.1f, 2f, true),
        new StyleSpec(80, "Gradasi Senja", "Sunset Reverse", "Gradasi Balik", "Reverse Grad", 18f, CARD_GRAD_REV, BG_CRIMSON, 0.9f, 2f, true),
        new StyleSpec(81, "Gradasi Samudra", "Ocean Gradient", "Gradasi Laut", "Sea Grad", 18f, CARD_GRAD_DIAG, BG_OCEAN, 0.9f, 2f, true),
        new StyleSpec(82, "Gradasi Zamrud", "Emerald Gradient", "Gradasi Hutan", "Forest Grad", 18f, CARD_GRAD_REV, BG_EMERALD, 0.9f, 2f, false),
        new StyleSpec(83, "Gradasi Amber", "Amber Gradient", "Gradasi Emas", "Gold Grad", 16f, CARD_GRAD_DIAG, BG_AMBER, 0.9f, 2f, true),
        new StyleSpec(84, "Gradasi Mawar", "Rose Gradient", "Gradasi Mawar", "Rose Grad", 20f, CARD_GRAD_REV, BG_ROSE, 0.9f, 2f, true),
        new StyleSpec(85, "Gradasi Zaitun", "Olive Gradient", "Gradasi Alam", "Olive Grad", 16f, CARD_GRAD_DIAG, BG_OLIVE, 0.9f, 1f, false),
        new StyleSpec(86, "Duotone Samudra", "Ocean Duotone", "Dua Nada", "Sea Duo", 16f, CARD_DUOTONE, BG_OCEAN, 0.9f, 2f, true),
        new StyleSpec(87, "Duotone Karbon", "Carbon Duotone", "Gelap Halus", "Dark Duo", 14f, CARD_DUOTONE, BG_CARBON, 0.9f, 2f, true),
        new StyleSpec(88, "Duotone Bordeaux", "Bordeaux Duotone", "Mewah", "Wine Duo", 16f, CARD_DUOTONE, BG_CRIMSON, 0.9f, 2f, true),
        new StyleSpec(89, "Duotone Espresso", "Espresso Duotone", "Kopi Hangat", "Coffee Duo", 18f, CARD_DUOTONE, BG_ESPRESSO, 0.9f, 1f, false),
        new StyleSpec(90, "Kapsul Awan", "Cloud Capsule", "Ultra Bulat", "Cloud Pill", 28f, CARD_SOLID, BG_STEEL, 0.7f, 4f, false),
        new StyleSpec(91, "Kapsul Pastel", "Pastel Capsule", "Lembut Bulat", "Pastel Pill", 26f, CARD_TINT, BG_ACCENT_WASH, 1.0f, 1f, true),
        new StyleSpec(92, "Kapsul Samudra", "Ocean Capsule", "Bulat Laut", "Sea Pill", 26f, CARD_ACCENT_BORDER, BG_OCEAN, 1.2f, 2f, true),
        new StyleSpec(93, "Kapsul Mawar", "Rose Capsule", "Bulat Mawar", "Rose Pill", 26f, CARD_TINT, BG_ROSE, 1.0f, 2f, true),
        new StyleSpec(94, "Neon Indigo", "Neon Indigo", "Cyber Biru", "Cyber Blue", 14f, CARD_NEON, BG_INDIGO, 1.8f, 0f, true),
        new StyleSpec(95, "Neon Zamrud", "Neon Emerald", "Cyber Hijau", "Cyber Green", 14f, CARD_NEON, BG_EMERALD, 1.8f, 0f, true),
        new StyleSpec(96, "Neon Bordeaux", "Neon Crimson", "Cyber Merah", "Cyber Red", 14f, CARD_NEON, BG_CRIMSON, 1.8f, 0f, true),
        new StyleSpec(97, "Material Zamrud", "Material Emerald", "Monet Hijau", "Soft Monet", 22f, CARD_TINT, BG_EMERALD, 0.8f, 1f, true),
        new StyleSpec(98, "Material Indigo", "Material Indigo", "Monet Biru", "Blue Monet", 22f, CARD_TINT, BG_INDIGO, 0.8f, 1f, true),
        new StyleSpec(99, "Modwanz Signature", "Modwanz Signature", "Edisi Khusus", "Signature", 18f, CARD_SOFT_GLOW, BG_OBSIDIAN_GOLD, 1.4f, 4f, true)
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
            case BG_ACCENT_WASH: {
                int base = light ? Color.parseColor("#F6F7F9") : Color.parseColor("#101114");
                return blendColor(base, accent, light ? 0.08f : 0.09f);
            }
            case BG_CRIMSON:
                return light ? Color.parseColor("#FAF0F3") : Color.parseColor("#1A0E12");
            case BG_OCEAN:
                return light ? Color.parseColor("#ECF6F9") : Color.parseColor("#0A171C");
            case BG_AMBER:
                return light ? Color.parseColor("#FAF5EB") : Color.parseColor("#18140D");
            case BG_INDIGO:
                return light ? Color.parseColor("#EFEFFA") : Color.parseColor("#0E1024");
            case BG_ROSE:
                return light ? Color.parseColor("#FAF1F6") : Color.parseColor("#191116");
            case BG_OLIVE:
                return light ? Color.parseColor("#F3F6EE") : Color.parseColor("#13160E");
            case BG_STEEL:
                return light ? Color.parseColor("#EDF2F7") : Color.parseColor("#11161C");
            case BG_OBSIDIAN_GOLD:
                return light ? Color.parseColor("#F6F4EF") : Color.parseColor("#0F0E0C");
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
            case BG_ACCENT_WASH: {
                int base = light ? Color.parseColor("#FFFFFF") : Color.parseColor("#1A1C22");
                return blendColor(base, accent, light ? 0.10f : 0.14f);
            }
            case BG_CRIMSON:
                return light ? Color.parseColor("#FFFFFF") : Color.parseColor("#28151C");
            case BG_OCEAN:
                return light ? Color.parseColor("#FFFFFF") : Color.parseColor("#11252D");
            case BG_AMBER:
                return light ? Color.parseColor("#FFFDF8") : Color.parseColor("#261F14");
            case BG_INDIGO:
                return light ? Color.parseColor("#FFFFFF") : Color.parseColor("#171A38");
            case BG_ROSE:
                return light ? Color.parseColor("#FFFFFF") : Color.parseColor("#271A22");
            case BG_OLIVE:
                return light ? Color.parseColor("#FFFFFF") : Color.parseColor("#1E2417");
            case BG_STEEL:
                return light ? Color.parseColor("#FFFFFF") : Color.parseColor("#1A222C");
            case BG_OBSIDIAN_GOLD:
                return light ? Color.parseColor("#FFFDF9") : Color.parseColor("#1B1915");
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
            case BG_CRIMSON:
                return light ? Color.parseColor("#EBD4DC") : Color.parseColor("#42232E");
            case BG_OCEAN:
                return light ? Color.parseColor("#CDE3EB") : Color.parseColor("#1E3C48");
            case BG_AMBER:
                return light ? Color.parseColor("#E8DEC8") : Color.parseColor("#3D3220");
            case BG_INDIGO:
                return light ? Color.parseColor("#D4D6F0") : Color.parseColor("#292E5C");
            case BG_ROSE:
                return light ? Color.parseColor("#EAD6E1") : Color.parseColor("#402A37");
            case BG_OLIVE:
                return light ? Color.parseColor("#DCE3D1") : Color.parseColor("#313A25");
            case BG_STEEL:
                return light ? Color.parseColor("#D2DCE6") : Color.parseColor("#2A3645");
            case BG_OBSIDIAN_GOLD:
                return light ? Color.parseColor("#E4DFD3") : Color.parseColor("#342F25");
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
                        : ThemeHelper.withAlpha(blendColor(card, Color.WHITE, 0.14f), 165);
                int glassStroke = light
                        ? Color.argb(170, 255, 255, 255)
                        : Color.argb(95, 210, 225, 255);
                GradientDrawable gd = new GradientDrawable(
                        GradientDrawable.Orientation.TL_BR,
                        new int[]{glassFill, blendColor(glassFill, accent, 0.09f)}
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
            case CARD_GRAD_REV: {
                int cStart = blendColor(card, accent, light ? 0.15f : 0.23f);
                int cEnd = card;
                GradientDrawable gd = new GradientDrawable(
                        GradientDrawable.Orientation.BL_TR,
                        new int[]{cStart, cEnd}
                );
                gd.setCornerRadius(r);
                gd.setStroke(Math.max(1, strokePx), ThemeHelper.withAlpha(accent, 100));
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
            case CARD_BOTTOM_BAR: {
                GradientDrawable bar = new GradientDrawable();
                bar.setColor(accent);
                bar.setCornerRadius(r);
                GradientDrawable body = new GradientDrawable();
                body.setColor(card);
                body.setCornerRadius(r);
                LayerDrawable ld = new LayerDrawable(new Drawable[]{bar, body});
                ld.setLayerInset(1, 0, 0, 0, Math.round(3f * d));
                return ld;
            }
            case CARD_RIGHT_BAR: {
                GradientDrawable bar = new GradientDrawable();
                bar.setColor(accent);
                bar.setCornerRadius(r);
                GradientDrawable body = new GradientDrawable();
                body.setColor(card);
                body.setCornerRadius(r);
                LayerDrawable ld = new LayerDrawable(new Drawable[]{bar, body});
                ld.setLayerInset(1, 0, 0, Math.round(4f * d), 0);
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
            case CARD_DOUBLE_ACCENT: {
                GradientDrawable outer = new GradientDrawable();
                outer.setColor(ThemeHelper.withAlpha(accent, 22));
                outer.setCornerRadius(r);
                outer.setStroke(Math.max(1, Math.round(1.2f * d)), ThemeHelper.withAlpha(accent, 180));
                GradientDrawable inner = new GradientDrawable();
                inner.setColor(card);
                inner.setCornerRadius(Math.max(2f, r - 3f * d));
                inner.setStroke(Math.max(1, Math.round(0.8f * d)), ThemeHelper.withAlpha(accent, 85));
                LayerDrawable ld = new LayerDrawable(new Drawable[]{outer, inner});
                int inset = Math.round(3f * d);
                ld.setLayerInset(1, inset, inset, inset, inset);
                return ld;
            }
            case CARD_SOFT_GLOW: {
                int center = blendColor(card, accent, light ? 0.12f : 0.20f);
                GradientDrawable gd = new GradientDrawable(
                        GradientDrawable.Orientation.TOP_BOTTOM,
                        new int[]{center, card}
                );
                gd.setCornerRadius(r);
                gd.setStroke(Math.max(1, strokePx), ThemeHelper.withAlpha(accent, light ? 120 : 145));
                return gd;
            }
            case CARD_INSET_BEVEL: {
                GradientDrawable rim = new GradientDrawable(
                        GradientDrawable.Orientation.TOP_BOTTOM,
                        new int[]{
                                light ? Color.parseColor("#FFFFFF") : Color.argb(65, 255, 255, 255),
                                light ? Color.parseColor("#C8CED8") : Color.argb(140, 0, 0, 0)
                        }
                );
                rim.setCornerRadius(r);
                GradientDrawable body = new GradientDrawable();
                body.setColor(card);
                body.setCornerRadius(Math.max(2f, r - 1.5f * d));
                LayerDrawable ld = new LayerDrawable(new Drawable[]{rim, body});
                int inset = Math.max(1, Math.round(1.4f * d));
                ld.setLayerInset(1, inset, inset, inset, inset);
                return ld;
            }
            case CARD_DASHED: {
                GradientDrawable gd = new GradientDrawable();
                gd.setColor(ThemeHelper.withAlpha(card, light ? 235 : 175));
                gd.setCornerRadius(r);
                gd.setStroke(Math.max(1, strokePx), ThemeHelper.withAlpha(accent, light ? 155 : 170), 6f * d, 4f * d);
                return gd;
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
        int alpha = (s.cardType == CARD_NEON || s.cardType == CARD_TINT || s.cardType == CARD_SOFT_GLOW) ? 54 : 42;
        return ThemeHelper.createBottomRoundedDrawable(ThemeHelper.withAlpha(accent, alpha), s.radiusDp, c);
    }
}
