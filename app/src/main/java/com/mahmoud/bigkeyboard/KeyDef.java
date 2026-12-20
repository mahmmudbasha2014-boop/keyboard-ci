package com.mahmoud.bigkeyboard;

/** One key on the pad. Plain Java so the layout can be unit-tested without Android. */
public final class KeyDef {

    public static final int T_TEXT = 0;
    public static final int T_SHIFT = 1;
    public static final int T_BACKSPACE = 2;
    public static final int T_ENTER = 3;
    public static final int T_SPACE = 4;
    public static final int T_LANG = 5;
    public static final int T_PAGE = 6;   // switch page; {@link #page} says which
    public static final int T_NONE = 7;   // placeholder, drawn but does nothing

    public final String label;      // what is drawn
    public final String output;     // what is committed; null for special keys
    public final float weight;
    public final int type;
    public final String[] variants; // long-press alternatives
    public final int page;          // for T_PAGE
    public final boolean smallLabel; // draw the label in the small font (مسافة, تم ...)

    private KeyDef(String label, String output, float weight, int type, String[] variants,
                   int page, boolean smallLabel) {
        this.label = label;
        this.output = output;
        this.weight = weight;
        this.type = type;
        this.variants = variants;
        this.page = page;
        this.smallLabel = smallLabel;
    }

    public static KeyDef text(String label, float weight, String... variants) {
        return new KeyDef(label, label, weight, T_TEXT, variants, 0, false);
    }

    public static KeyDef text(String label) {
        return text(label, 1f);
    }

    public static KeyDef special(String label, int type, float weight) {
        return new KeyDef(label, null, weight, type, null, 0, true);
    }

    public static KeyDef space(String label, float weight) {
        return new KeyDef(label, " ", weight, T_SPACE, null, 0, true);
    }

    public static KeyDef page(String label, int targetPage, float weight) {
        return new KeyDef(label, null, weight, T_PAGE, null, targetPage, true);
    }

    public boolean hasVariants() {
        return variants != null && variants.length > 0;
    }
}
