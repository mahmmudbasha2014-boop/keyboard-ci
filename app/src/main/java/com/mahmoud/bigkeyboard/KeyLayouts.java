package com.mahmoud.bigkeyboard;

import java.util.ArrayList;
import java.util.List;

/**
 * The key pages. Every page is a list of rows; a row is a list of keys.
 * Plain Java on purpose: the geometry and completeness rules are unit-tested on the JVM.
 */
public final class KeyLayouts {

    public static final int PAGE_AR = 0;
    public static final int PAGE_EN = 1;
    public static final int PAGE_SYMBOLS_AR = 2;
    public static final int PAGE_SYMBOLS_EN = 3;
    public static final int PAGE_DIACRITICS = 4;
    public static final int PAGE_NUMERIC = 5;

    /** All 28 Arabic letters plus ء ئ ؤ ة ى لا — each exactly once. */
    public static final String[] ARABIC_LETTERS = {
            "ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ",
            "ح", "ج", "ش", "س", "ي", "ب", "ل", "ا", "ت",
            "ن", "م", "ك", "ط", "ذ", "ئ", "ء", "ؤ", "ر",
            "لا", "ى", "ة", "و", "ز", "ظ", "د"
    };

    public static final String[] ENGLISH_LETTERS = {
            "q", "w", "e", "r", "t", "y", "u", "i", "o", "p",
            "a", "s", "d", "f", "g", "h", "j", "k", "l",
            "z", "x", "c", "v", "b", "n", "m"
    };

    private KeyLayouts() {
    }

    public static List<List<KeyDef>> page(int page, boolean shift, String enterLabel) {
        List<List<KeyDef>> rows = new ArrayList<>();
        switch (page) {
            case PAGE_AR:
                rows.add(row(
                        KeyDef.text("ض"), KeyDef.text("ص"), KeyDef.text("ث"), KeyDef.text("ق"),
                        KeyDef.text("ف"), KeyDef.text("غ"), KeyDef.text("ع"), KeyDef.text("ه"),
                        KeyDef.text("خ")));
                rows.add(row(
                        KeyDef.text("ح"), KeyDef.text("ج"), KeyDef.text("ش"), KeyDef.text("س"),
                        KeyDef.text("ي", 1f, "ئ", "ى"), KeyDef.text("ب"), KeyDef.text("ل"),
                        KeyDef.text("ا", 1f, "أ", "إ", "آ"), KeyDef.text("ت", 1f, "ث")));
                rows.add(row(
                        KeyDef.text("ن"), KeyDef.text("م"), KeyDef.text("ك"), KeyDef.text("ط", 1f, "ظ"),
                        KeyDef.text("ذ", 1f, "د"), KeyDef.text("ئ", 1f, "ء", "ؤ"),
                        KeyDef.text("ء"), KeyDef.text("ؤ"), KeyDef.text("ر", 1f, "ز")));
                rows.add(row(
                        KeyDef.text("؟"), KeyDef.text("د"), KeyDef.text("ز"), KeyDef.text("ظ"),
                        KeyDef.text("و", 1f, "ؤ"), KeyDef.text("ة", 1f, "ه"),
                        KeyDef.text("ى"), KeyDef.text("لا", 1f, "ل"),
                        KeyDef.special("⌫", KeyDef.T_BACKSPACE, 1.4f)));
                rows.add(bottomRow(KeyDef.page("؟123", PAGE_SYMBOLS_AR, 1.35f),
                        KeyDef.text("،"), enterLabel));
                break;

            case PAGE_EN:
                rows.add(row(
                        KeyDef.text("1"), KeyDef.text("2"), KeyDef.text("3"), KeyDef.text("4"),
                        KeyDef.text("5"), KeyDef.text("6"), KeyDef.text("7"), KeyDef.text("8"),
                        KeyDef.text("9"), KeyDef.text("0")));
                rows.add(row(
                        KeyDef.text("q"), KeyDef.text("w"), KeyDef.text("e"), KeyDef.text("r"),
                        KeyDef.text("t"), KeyDef.text("y"), KeyDef.text("u"), KeyDef.text("i"),
                        KeyDef.text("o"), KeyDef.text("p")));
                rows.add(row(
                        KeyDef.text("a", 1f, "á", "à", "â", "ä"), KeyDef.text("s", 1f, "š"),
                        KeyDef.text("d"), KeyDef.text("f"), KeyDef.text("g"),
                        KeyDef.text("h"), KeyDef.text("j"), KeyDef.text("k"),
                        KeyDef.text("l")));
                rows.add(row(
                        KeyDef.special("⇧", KeyDef.T_SHIFT, 1.4f),
                        KeyDef.text("z"), KeyDef.text("x", 1f, "ç"), KeyDef.text("c"),
                        KeyDef.text("v"), KeyDef.text("b"), KeyDef.text("n", 1f, "ñ"),
                        KeyDef.text("m"),
                        KeyDef.special("⌫", KeyDef.T_BACKSPACE, 1.4f)));
                rows.add(bottomRow(KeyDef.page("?123", PAGE_SYMBOLS_EN, 1.35f),
                        KeyDef.text(","), enterLabel));
                break;

            case PAGE_SYMBOLS_AR:
                rows.add(row(
                        KeyDef.text("1"), KeyDef.text("2"), KeyDef.text("3"), KeyDef.text("4"),
                        KeyDef.text("5"), KeyDef.text("6"), KeyDef.text("7"), KeyDef.text("8"),
                        KeyDef.text("9"), KeyDef.text("0")));
                rows.add(row(
                        KeyDef.text("@"), KeyDef.text("#"), KeyDef.text("$"), KeyDef.text("%"),
                        KeyDef.text("&"), KeyDef.text("*"), KeyDef.text("-"), KeyDef.text("+"),
                        KeyDef.text("("), KeyDef.text(")")));
                rows.add(row(
                        KeyDef.page("أبج", PAGE_AR, 1.35f), KeyDef.text("!"), KeyDef.text("؟"),
                        KeyDef.text("/"), KeyDef.text(":"), KeyDef.text("«"), KeyDef.text("»"),
                        KeyDef.text("؛"),
                        KeyDef.special("⌫", KeyDef.T_BACKSPACE, 1.4f)));
                rows.add(bottomRow(KeyDef.page("حَرَكات", PAGE_DIACRITICS, 1.6f),
                        KeyDef.text("،"), enterLabel));
                break;

            case PAGE_SYMBOLS_EN:
                rows.add(row(
                        KeyDef.text("1"), KeyDef.text("2"), KeyDef.text("3"), KeyDef.text("4"),
                        KeyDef.text("5"), KeyDef.text("6"), KeyDef.text("7"), KeyDef.text("8"),
                        KeyDef.text("9"), KeyDef.text("0")));
                rows.add(row(
                        KeyDef.text("@"), KeyDef.text("#"), KeyDef.text("$"), KeyDef.text("%"),
                        KeyDef.text("&"), KeyDef.text("*"), KeyDef.text("-"), KeyDef.text("+"),
                        KeyDef.text("("), KeyDef.text(")")));
                rows.add(row(
                        KeyDef.page("abc", PAGE_EN, 1.35f), KeyDef.text("!"), KeyDef.text("?"),
                        KeyDef.text("/"), KeyDef.text(":"), KeyDef.text("\""), KeyDef.text(";"),
                        KeyDef.text("'"),
                        KeyDef.special("⌫", KeyDef.T_BACKSPACE, 1.4f)));
                rows.add(bottomRow(KeyDef.page("?123", PAGE_SYMBOLS_EN, 1.35f),
                        KeyDef.text(","), enterLabel));
                break;

            case PAGE_DIACRITICS:
                rows.add(row(
                        KeyDef.text("\u064E"), KeyDef.text("\u064F"), KeyDef.text("\u0650"),
                        KeyDef.text("\u0651"), KeyDef.text("\u0652"), KeyDef.text("\u064B"),
                        KeyDef.text("\u064C"), KeyDef.text("\u064D"), KeyDef.text("\u0653")));
                rows.add(row(
                        KeyDef.page("؟123", PAGE_SYMBOLS_AR, 1.35f), KeyDef.text("\u0670"),
                        KeyDef.text("\u06E1"), KeyDef.text("ﷺ"), KeyDef.text("«"),
                        KeyDef.text("»"), KeyDef.text("("), KeyDef.text(")"),
                        KeyDef.special("⌫", KeyDef.T_BACKSPACE, 1.4f)));
                rows.add(bottomRow(KeyDef.page("أبج", PAGE_AR, 1.35f),
                        KeyDef.text("،"), enterLabel));
                break;

            case PAGE_NUMERIC:
                rows.add(row(KeyDef.text("1"), KeyDef.text("2"), KeyDef.text("3")));
                rows.add(row(KeyDef.text("4"), KeyDef.text("5"), KeyDef.text("6")));
                rows.add(row(KeyDef.text("7"), KeyDef.text("8"), KeyDef.text("9")));
                rows.add(row(KeyDef.text("."), KeyDef.text("0"),
                        KeyDef.special("⌫", KeyDef.T_BACKSPACE, 1f)));
                break;

            default:
                throw new IllegalArgumentException("unknown page " + page);
        }
        if (shift && page == PAGE_EN) {
            List<List<KeyDef>> upper = new ArrayList<>();
            for (List<KeyDef> r : rows) {
                List<KeyDef> out = new ArrayList<>();
                for (KeyDef k : r) {
                    if (k.type == KeyDef.T_TEXT) {
                        out.add(KeyDef.text(k.label.toUpperCase(), k.weight));
                    } else if (k.type == KeyDef.T_SHIFT) {
                        out.add(KeyDef.special("⇪", KeyDef.T_SHIFT, k.weight));
                    } else {
                        out.add(k);
                    }
                }
                upper.add(out);
            }
            return upper;
        }
        return rows;
    }

    /** shift | , | space | . | enter | lang */
    private static List<KeyDef> bottomRow(KeyDef symbolsKey, KeyDef comma, String enterLabel) {
        List<KeyDef> row = new ArrayList<>();
        row.add(symbolsKey);
        row.add(comma);
        row.add(KeyDef.space("مسافة", 4.2f));
        row.add(KeyDef.text(".", 1f));
        row.add(KeyDef.special(enterLabel, KeyDef.T_ENTER, 1.9f));
        row.add(KeyDef.special("🌐", KeyDef.T_LANG, 1.3f));
        return row;
    }

    private static List<KeyDef> row(KeyDef... keys) {
        List<KeyDef> r = new ArrayList<>();
        for (KeyDef k : keys) {
            r.add(k);
        }
        return r;
    }
}
