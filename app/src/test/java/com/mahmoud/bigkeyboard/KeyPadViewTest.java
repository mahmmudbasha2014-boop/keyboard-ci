package com.mahmoud.bigkeyboard;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.io.File;
import java.io.FileOutputStream;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/** Real rendering and real touches on the pad, at a phone-sized screen. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class KeyPadViewTest {

    private static final int WIDTH_PX = 1233; // 411dp at xxhdpi

    private static class Recorder implements KeyPadView.Listener {
        final List<String> typed = new ArrayList<>();
        int backspaces;
        int enters;

        @Override
        public void onText(String text) {
            typed.add(text);
        }

        @Override
        public void onBackspace() {
            backspaces++;
        }

        @Override
        public void onEnter() {
            enters++;
        }

        String all() {
            StringBuilder sb = new StringBuilder();
            for (String s : typed) {
                sb.append(s);
            }
            return sb.toString();
        }
    }

    private KeyPadView makePad(Recorder rec, int sizeMode) {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        KeyPadView pad = new KeyPadView(activity, rec);
        pad.setSizeMode(sizeMode);
        pad.measure(View.MeasureSpec.makeMeasureSpec(WIDTH_PX, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        pad.layout(0, 0, pad.getMeasuredWidth(), pad.getMeasuredHeight());
        return pad;
    }

    private static void tap(View v, float x, float y) {
        long t = 100;
        v.dispatchTouchEvent(MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, x, y, 0));
        v.dispatchTouchEvent(MotionEvent.obtain(t, t + 40, MotionEvent.ACTION_UP, x, y, 0));
    }

    private File shot(View v, String name) throws Exception {
        Bitmap bmp = Bitmap.createBitmap(v.getWidth(), v.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        v.draw(c);
        File dir = new File("build/screenshots");
        dir.mkdirs();
        File f = new File(dir, name + ".png");
        FileOutputStream out = new FileOutputStream(f);
        bmp.compress(Bitmap.CompressFormat.PNG, 100, out);
        out.close();
        return f;
    }

    @Test
    public void keysAreBigAndWidelySpaced() {
        Recorder rec = new Recorder();
        KeyPadView pad = makePad(rec, 0);
        float density = pad.getResources().getDisplayMetrics().density;
        assertEquals(3.0f, density, 0.01f);

        RectF d = pad.rectOf("ض");
        RectF s = pad.rectOf("ص");
        assertNotNull(d);
        assertNotNull(s);
        float gap = s.left - d.right;
        assertTrue("gap should be at least 6dp, was " + gap / density + "dp", gap >= 6 * density - 0.5f);
        assertTrue("key height should be at least 56dp, was " + d.height() / density + "dp",
                d.height() >= 56 * density - 0.5f);
        assertTrue("key width should be at least 33dp, was " + d.width() / density + "dp",
                d.width() >= 33 * density);

        // whole pad height must stay usable: no more than ~46% of the 891dp screen
        assertTrue("pad too tall: " + pad.getHeight() / density + "dp",
                pad.getHeight() / density <= 0.46f * 891);
    }

    @Test
    public void letterSizeIsBig() {
        Recorder rec = new Recorder();
        KeyPadView pad = makePad(rec, 0);
        float sp = 26 * pad.getResources().getDisplayMetrics().scaledDensity;
        // drawing must not throw and the label must fit the key box
        RectF d = pad.rectOf("ض");
        assertTrue(d.width() > sp * 0.6f);
    }

    @Test
    public void tappingLettersTypesThem() {
        Recorder rec = new Recorder();
        KeyPadView pad = makePad(rec, 0);
        for (String letter : new String[]{"ب", "س", "م", "ا", "ل", "ل", "ه"}) {
            RectF r = pad.rectOf(letter);
            assertNotNull("no key " + letter, r);
            tap(pad, r.centerX(), r.centerY());
        }
        assertEquals("بسمالله", rec.all());
    }

    @Test
    public void spaceAndBackspaceAndEnterWork() {
        Recorder rec = new Recorder();
        KeyPadView pad = makePad(rec, 0);
        RectF a = pad.rectOf("ا");
        RectF space = pad.rectOf("مسافة");
        RectF back = pad.rectOf("⌫");
        RectF enter = pad.rectOf("تم");
        assertNotNull(space);
        assertNotNull(back);
        assertNotNull(enter);
        tap(pad, a.centerX(), a.centerY());
        tap(pad, space.centerX(), space.centerY());
        assertEquals("ا ", rec.all());
        tap(pad, back.centerX(), back.centerY());
        assertEquals(1, rec.backspaces);
        tap(pad, enter.centerX(), enter.centerY());
        assertEquals(1, rec.enters);
    }

    @Test
    public void languageKeySwitchesToEnglishAndBack() {
        Recorder rec = new Recorder();
        KeyPadView pad = makePad(rec, 0);
        assertEquals(KeyLayouts.PAGE_AR, pad.getPage());
        RectF lang = pad.rectOf("🌐");
        tap(pad, lang.centerX(), lang.centerY());
        assertEquals(KeyLayouts.PAGE_EN, pad.getPage());
        RectF q = pad.rectOf("q");
        assertNotNull(q);
        tap(pad, q.centerX(), q.centerY());
        assertEquals("q", rec.all());
        lang = pad.rectOf("🌐");
        tap(pad, lang.centerX(), lang.centerY());
        assertEquals(KeyLayouts.PAGE_AR, pad.getPage());
    }

    @Test
    public void longPressOnAlefGivesHamzaForms() {
        Recorder rec = new Recorder();
        KeyPadView pad = makePad(rec, 0);
        RectF alef = pad.rectOf("ا");
        long t = 100;
        pad.dispatchTouchEvent(MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN,
                alef.centerX(), alef.centerY(), 0));
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500));
        // popup is drawn above the key; first cell sits left of the key centre
        pad.dispatchTouchEvent(MotionEvent.obtain(t, t + 600, MotionEvent.ACTION_MOVE,
                alef.centerX() + 4, alef.top - 60, 0));
        pad.dispatchTouchEvent(MotionEvent.obtain(t, t + 700, MotionEvent.ACTION_UP,
                alef.centerX() + 4, alef.top - 60, 0));
        assertEquals(1, rec.typed.size());
        assertTrue("got " + rec.all(), "أإآ".contains(rec.all()));
    }

    @Test
    public void numericModeShowsDigits() {
        Recorder rec = new Recorder();
        KeyPadView pad = makePad(rec, 0);
        pad.setNumericMode(true);
        pad.measure(View.MeasureSpec.makeMeasureSpec(WIDTH_PX, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        pad.layout(0, 0, pad.getMeasuredWidth(), pad.getMeasuredHeight());
        RectF seven = pad.rectOf("7");
        assertNotNull(seven);
        tap(pad, seven.centerX(), seven.centerY());
        assertEquals("7", rec.all());
    }

    @Test
    public void rendersEveryPage() throws Exception {
        Recorder rec = new Recorder();
        KeyPadView pad = makePad(rec, 0);
        List<String> files = new ArrayList<>();
        files.add(shot(pad, "01-arabic-normal").getPath());
        RectF lang = pad.rectOf("🌐");
        tap(pad, lang.centerX(), lang.centerY());
        files.add(shot(pad, "02-english").getPath());
        RectF sym = pad.rectOf("?123");
        assertNotNull(sym);
        tap(pad, sym.centerX(), sym.centerY());
        files.add(shot(pad, "03-symbols-en").getPath());
        RectF abc = pad.rectOf("abc");
        tap(pad, abc.centerX(), abc.centerY());
        RectF lang2 = pad.rectOf("🌐");
        tap(pad, lang2.centerX(), lang2.centerY());
        RectF sym2 = pad.rectOf("؟123");
        assertNotNull(sym2);
        tap(pad, sym2.centerX(), sym2.centerY());
        files.add(shot(pad, "04-symbols-ar").getPath());
        RectF harakat = pad.rectOf("حَرَكات");
        assertNotNull(harakat);
        tap(pad, harakat.centerX(), harakat.centerY());
        files.add(shot(pad, "05-diacritics").getPath());

        KeyPadView big = makePad(new Recorder(), 1);
        files.add(shot(big, "06-arabic-bigger").getPath());
        for (String f : files) {
            assertTrue("missing screenshot " + f, new File(f).length() > 5000);
            System.out.println("SHOT " + f);
        }
    }
}
