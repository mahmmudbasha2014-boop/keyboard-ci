package com.mahmoud.bigkeyboard;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Pure JVM checks on the key data: nothing missing, nothing twice. */
public class LayoutTest {

    private List<KeyDef> textKeys(int page) {
        List<KeyDef> out = new ArrayList<>();
        for (List<KeyDef> row : KeyLayouts.page(page, false, "تم")) {
            for (KeyDef k : row) {
                if (k.type == KeyDef.T_TEXT) {
                    out.add(k);
                }
            }
        }
        return out;
    }

    @Test
    public void arabicPageHasEveryLetterExactlyOnce() {
        Set<String> allowed = new HashSet<>();
        for (String letter : KeyLayouts.ARABIC_LETTERS) {
            allowed.add(letter);
        }
        Set<String> seen = new HashSet<>();
        for (KeyDef k : textKeys(KeyLayouts.PAGE_AR)) {
            if (!allowed.contains(k.output)) {
                continue;
            }
            assertTrue("duplicate letter " + k.label, seen.add(k.output));
        }
        for (String letter : KeyLayouts.ARABIC_LETTERS) {
            assertTrue("missing " + letter, seen.contains(letter));
        }
        assertEquals(34, seen.size());
    }

    @Test
    public void englishPageHasTheWholeAlphabet() {
        Set<String> seen = new HashSet<>();
        for (KeyDef k : textKeys(KeyLayouts.PAGE_EN)) {
            if (k.output.length() == 1 && Character.isLetter(k.output.charAt(0))) {
                seen.add(k.output);
            }
        }
        for (String letter : KeyLayouts.ENGLISH_LETTERS) {
            assertTrue("missing " + letter, seen.contains(letter));
        }
        assertEquals(26, seen.size());
    }

    @Test
    public void englishShiftPageIsUppercase() {
        Set<String> seen = new HashSet<>();
        for (List<KeyDef> row : KeyLayouts.page(KeyLayouts.PAGE_EN, true, "Done")) {
            for (KeyDef k : row) {
                if (k.type == KeyDef.T_TEXT && k.output.length() == 1
                        && Character.isLetter(k.output.charAt(0))) {
                    seen.add(k.output);
                }
            }
        }
        assertTrue(seen.contains("Q"));
        assertTrue(seen.contains("M"));
        assertEquals(26, seen.size());
    }

    @Test
    public void everyPageHasBottomRowWithSpaceEnterAndLanguage() {
        int[] pages = {KeyLayouts.PAGE_AR, KeyLayouts.PAGE_EN, KeyLayouts.PAGE_SYMBOLS_AR,
                KeyLayouts.PAGE_SYMBOLS_EN, KeyLayouts.PAGE_DIACRITICS};
        for (int page : pages) {
            List<List<KeyDef>> rows = KeyLayouts.page(page, false, "تم");
            List<KeyDef> bottom = rows.get(rows.size() - 1);
            boolean space = false, enter = false, lang = false;
            for (KeyDef k : bottom) {
                space |= k.type == KeyDef.T_SPACE;
                enter |= k.type == KeyDef.T_ENTER;
                lang |= k.type == KeyDef.T_LANG;
            }
            assertTrue("page " + page + " has no space key", space);
            assertTrue("page " + page + " has no enter key", enter);
            assertTrue("page " + page + " has no language key", lang);
        }
    }

    @Test
    public void digitsAreReachable() {
        Set<String> symbols = new HashSet<>();
        for (KeyDef k : textKeys(KeyLayouts.PAGE_SYMBOLS_AR)) {
            symbols.add(k.output);
        }
        for (int i = 0; i <= 9; i++) {
            assertTrue("missing digit " + i, symbols.contains(String.valueOf(i)));
        }
    }

    @Test
    public void numericPageIsACalculatorPad() {
        Set<String> keys = new HashSet<>();
        for (KeyDef k : textKeys(KeyLayouts.PAGE_NUMERIC)) {
            keys.add(k.output);
        }
        for (int i = 0; i <= 9; i++) {
            assertTrue(keys.contains(String.valueOf(i)));
        }
        assertTrue(keys.contains("."));
    }

    @Test
    public void everyTextKeyCommitsSomething() {
        int[] pages = {KeyLayouts.PAGE_AR, KeyLayouts.PAGE_EN, KeyLayouts.PAGE_SYMBOLS_AR,
                KeyLayouts.PAGE_SYMBOLS_EN, KeyLayouts.PAGE_DIACRITICS, KeyLayouts.PAGE_NUMERIC};
        for (int page : pages) {
            for (KeyDef k : textKeys(page)) {
                assertNotNull("null output on page " + page, k.output);
                assertTrue("empty output on page " + page, k.output.length() > 0);
                assertTrue("zero weight on page " + page, k.weight > 0);
            }
        }
    }
}
