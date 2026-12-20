package com.mahmoud.bigkeyboard;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/**
 * The whole keyboard: one custom view that draws big, widely spaced keys and turns
 * touches into text. No KeyboardView, so the key size, the gaps and the letter size
 * are ours to set.
 */
public class KeyPadView extends View {

    public interface Listener {
        void onText(String text);

        void onBackspace();

        void onEnter();
    }

    public static final String TAG = "KeyPadView";

    private static final int BG = 0xFF171020;
    private static final int KEY = 0xFF342A46;
    private static final int KEY_PRESSED = 0xFF5B4A78;
    private static final int SPECIAL = 0xFF241B31;
    private static final int ACCENT = 0xFF7A5CC4;
    private static final int LABEL = 0xFFF3EEFF;
    private static final int POPUP_BG = 0xFF2C2238;

    private final Listener listener;
    private final List<List<KeyDef>> rows = new ArrayList<>();
    private final List<Placed> placed = new ArrayList<>();
    private final List<RectF> variantCells = new ArrayList<>();

    private final Paint keyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint smallPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint popupPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Handler handler = new Handler(Looper.getMainLooper());

    private int page = KeyLayouts.PAGE_AR;
    private boolean shift;
    private boolean numericMode;
    private String enterLabel = "تم";
    private boolean vibrate = true;

    private float gapPx;
    private float keyHeightPx;
    private float padPx;
    private float cornerPx;
    private float letterSp;
    private float smallSp;

    private Placed pressed;
    private Placed popupKey;
    private int popupIndex = -1;
    private boolean repeating;

    private final Runnable longPressRunnable = new Runnable() {
        @Override
        public void run() {
            if (pressed == null) {
                return;
            }
            if (pressed.key.hasVariants()) {
                popupKey = pressed;
                popupIndex = -1;
                layoutVariants();
                haptic();
                invalidate();
            } else if (pressed.key.type == KeyDef.T_BACKSPACE) {
                repeating = true;
                handler.post(repeatRunnable);
            }
        }
    };

    private final Runnable repeatRunnable = new Runnable() {
        @Override
        public void run() {
            if (!repeating) {
                return;
            }
            listener.onBackspace();
            handler.postDelayed(this, 55);
        }
    };

    public KeyPadView(Context context, Listener listener) {
        super(context);
        this.listener = listener;
        setFocusable(false);
        labelPaint.setColor(LABEL);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        smallPaint.setColor(LABEL);
        smallPaint.setTextAlign(Paint.Align.CENTER);
        smallPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        popupPaint.setColor(POPUP_BG);
        popupPaint.setStyle(Paint.Style.FILL);
        applyMetrics(0);
        rebuild();
    }

    /** sizeMode 0 = كبير, 1 = أكبر */
    public void applyMetrics(int sizeMode) {
        float d = getResources().getDisplayMetrics().density;
        float scaled = getResources().getDisplayMetrics().scaledDensity;
        if (sizeMode == 1) {
            keyHeightPx = 64 * d;
            gapPx = 8 * d;
            padPx = 8 * d;
            letterSp = 30 * scaled;
            smallSp = 15 * scaled;
        } else {
            keyHeightPx = 56 * d;
            gapPx = 6 * d;
            padPx = 6 * d;
            letterSp = 26 * scaled;
            smallSp = 14 * scaled;
        }
        cornerPx = 14 * d;
        labelPaint.setTextSize(letterSp);
        smallPaint.setTextSize(smallSp);
        requestLayout();
        invalidate();
    }

    public void setSizeMode(int sizeMode) {
        applyMetrics(sizeMode);
    }

    public void setVibrate(boolean on) {
        vibrate = on;
    }

    public void setNumericMode(boolean on) {
        numericMode = on;
        if (on) {
            page = KeyLayouts.PAGE_NUMERIC;
        } else if (page == KeyLayouts.PAGE_NUMERIC) {
            page = KeyLayouts.PAGE_AR;
        }
        rebuild();
    }

    public void setEnterLabel(String label) {
        if (label != null && !label.equals(enterLabel)) {
            enterLabel = label;
            rebuild();
        }
    }

    public void resetShift() {
        if (shift) {
            shift = false;
            rebuild();
        }
    }

    public int getPage() {
        return page;
    }

    public boolean isShift() {
        return shift;
    }

    public void setPage(int p) {
        page = p;
        shift = false;
        rebuild();
    }

    /** Visible for tests. */
    public List<List<KeyDef>> rows() {
        return rows;
    }

    /** Visible for tests: the drawn rectangle of every key, in view coordinates. */
    public RectF rectOf(String label) {
        for (Placed p : placed) {
            if (p.key.label.equals(label)) {
                return new RectF(p.rect);
            }
        }
        return null;
    }

    private void rebuild() {
        rows.clear();
        rows.addAll(KeyLayouts.page(page, shift, enterLabel));
        requestLayout();
        if (getWidth() > 0) {
            layoutKeys();
        }
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int n = rows.size();
        int height = (int) (padPx * 2 + n * keyHeightPx + Math.max(0, n - 1) * gapPx);
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        layoutKeys();
        dumpKeys();
    }

    private void layoutKeys() {
        placed.clear();
        float width = getWidth() - 2 * padPx;
        float y = padPx;
        for (List<KeyDef> row : rows) {
            float weightSum = 0;
            for (KeyDef k : row) {
                weightSum += k.weight;
            }
            float gaps = gapPx * (row.size() - 1);
            float unit = (width - gaps) / weightSum;
            float x = padPx;
            for (KeyDef k : row) {
                float kw = unit * k.weight;
                placed.add(new Placed(k, new RectF(x, y, x + kw, y + keyHeightPx)));
                x += kw + gapPx;
            }
            y += keyHeightPx + gapPx;
        }
    }

    /** Debug build only: every key's centre in screen coordinates, so a device test can tap it. */
    private void dumpKeys() {
        if (!BuildConfig.DEBUG) {
            return;
        }
        int[] loc = new int[2];
        getLocationOnScreen(loc);
        StringBuilder sb = new StringBuilder();
        sb.append("size=").append(getWidth()).append("x").append(getHeight())
                .append(" origin=").append(loc[0]).append(",").append(loc[1])
                .append(" rows=").append(rows.size())
                .append(" keyH=").append((int) keyHeightPx)
                .append(" gap=").append((int) gapPx);
        Log.i("KeyPadDump", sb.toString());
        for (Placed p : placed) {
            if (p.key.type != KeyDef.T_TEXT) {
                continue;
            }
            Log.i("KeyPadDump", "KEY " + p.key.label + " "
                    + (int) (p.rect.centerX() + loc[0]) + " " + (int) (p.rect.centerY() + loc[1]));
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawColor(BG);
        for (Placed p : placed) {
            boolean isPressed = p == pressed && popupKey == null;
            int fill;
            if (isPressed) {
                fill = KEY_PRESSED;
            } else if (p.key.type == KeyDef.T_ENTER) {
                fill = ACCENT;
            } else if (p.key.type == KeyDef.T_SHIFT && shift) {
                fill = ACCENT;
            } else if (p.key.type == KeyDef.T_TEXT) {
                fill = KEY;
            } else {
                fill = SPECIAL;
            }
            keyPaint.setColor(fill);
            keyPaint.setStyle(Paint.Style.FILL);
            canvas.drawRoundRect(p.rect, cornerPx, cornerPx, keyPaint);
            drawLabel(canvas, p);
        }
        if (popupKey != null) {
            drawVariants(canvas);
        }
    }

    private void drawLabel(Canvas canvas, Placed p) {
        Paint paint = p.key.smallLabel ? smallPaint : labelPaint;
        float size = paint.getTextSize();
        String text = p.key.label;
        float available = p.rect.width() - 8 * getResources().getDisplayMetrics().density;
        float measured = paint.measureText(text);
        if (measured > available && available > 0) {
            paint.setTextSize(size * (available / measured));
        }
        Paint.FontMetrics fm = paint.getFontMetrics();
        float baseline = p.rect.centerY() - (fm.ascent + fm.descent) / 2f;
        canvas.drawText(text, p.rect.centerX(), baseline, paint);
        paint.setTextSize(size);
    }

    /** Where the long-press strip sits, in view coordinates. Shared by drawing and hit-testing. */
    private void layoutVariants() {
        variantCells.clear();
        if (popupKey == null) {
            return;
        }
        String[] variants = popupKey.key.variants;
        float cell = Math.max(popupKey.rect.width(), keyHeightPx * 0.92f);
        float totalW = cell * variants.length;
        float left = popupKey.rect.centerX() - totalW / 2f;
        if (left < padPx) {
            left = padPx;
        }
        float maxRight = getWidth() - padPx;
        if (left + totalW > maxRight) {
            left = maxRight - totalW;
        }
        float top = popupKey.rect.top - keyHeightPx - gapPx * 2;
        if (top < padPx) {
            top = padPx;
        }
        for (int i = 0; i < variants.length; i++) {
            variantCells.add(new RectF(left + i * cell, top, left + (i + 1) * cell, top + keyHeightPx));
        }
    }

    private void drawVariants(Canvas canvas) {
        if (variantCells.isEmpty()) {
            layoutVariants();
        }
        String[] variants = popupKey.key.variants;
        RectF box = new RectF(variantCells.get(0));
        for (RectF c : variantCells) {
            box.union(c);
        }
        float cell = variantCells.get(0).width();
        popupPaint.setColor(POPUP_BG);
        canvas.drawRoundRect(box, cornerPx, cornerPx, popupPaint);
        for (int i = 0; i < variants.length; i++) {
            RectF c = variantCells.get(i);
            if (i == popupIndex) {
                popupPaint.setColor(ACCENT);
                canvas.drawRoundRect(new RectF(c.left + 3, c.top + 3, c.right - 3, c.bottom - 3),
                        cornerPx, cornerPx, popupPaint);
            }
            float size = labelPaint.getTextSize();
            labelPaint.setTextSize(Math.min(size, cell * 0.62f));
            Paint.FontMetrics fm = labelPaint.getFontMetrics();
            canvas.drawText(variants[i], c.centerX(),
                    c.centerY() - (fm.ascent + fm.descent) / 2f, labelPaint);
            labelPaint.setTextSize(size);
        }
    }

    private void haptic() {
        if (vibrate) {
            performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        }
    }

    private Placed hit(float x, float y) {
        for (Placed p : placed) {
            if (p.rect.contains(x, y)) {
                return p;
            }
        }
        return null;
    }

    private int variantAt(float x, float y) {
        for (int i = 0; i < variantCells.size(); i++) {
            RectF r = variantCells.get(i);
            if (x >= r.left && x <= r.right && y >= r.top && y <= r.bottom) {
                return i;
            }
        }
        // finger above or below the strip: nearest cell by x
        if (!variantCells.isEmpty() && y < popupKey.rect.top) {
            int best = 0;
            float bestD = Float.MAX_VALUE;
            for (int i = 0; i < variantCells.size(); i++) {
                float d = Math.abs(variantCells.get(i).centerX() - x);
                if (d < bestD) {
                    bestD = d;
                    best = i;
                }
            }
            return best;
        }
        return -1;
    }

    private void resetPress() {
        pressed = null;
        popupKey = null;
        popupIndex = -1;
        repeating = false;
        handler.removeCallbacks(longPressRunnable);
        handler.removeCallbacks(repeatRunnable);
        invalidate();
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        switch (ev.getActionMasked()) {
            case MotionEvent.ACTION_DOWN: {
                Placed p = hit(ev.getX(), ev.getY());
                if (p == null) {
                    return false;
                }
                pressed = p;
                popupKey = null;
                popupIndex = -1;
                haptic();
                invalidate();
                handler.postDelayed(longPressRunnable, 380);
                return true;
            }
            case MotionEvent.ACTION_MOVE: {
                if (popupKey != null) {
                    popupIndex = variantAt(ev.getX(), ev.getY());
                    invalidate();
                    return true;
                }
                Placed p = hit(ev.getX(), ev.getY());
                if (p != pressed) {
                    pressed = p;
                    invalidate();
                }
                return true;
            }
            case MotionEvent.ACTION_UP: {
                handler.removeCallbacks(longPressRunnable);
                if (popupKey != null) {
                    if (popupIndex >= 0) {
                        fireText(popupKey.key.variants[popupIndex]);
                    }
                    resetPress();
                    return true;
                }
                Placed p = pressed;
                boolean wasRepeating = repeating;
                resetPress();
                if (p != null && !wasRepeating) {
                    fire(p.key);
                }
                return true;
            }
            case MotionEvent.ACTION_CANCEL: {
                resetPress();
                return true;
            }
            default:
                return super.onTouchEvent(ev);
        }
    }

    private void fire(KeyDef key) {
        switch (key.type) {
            case KeyDef.T_TEXT:
                fireText(key.output);
                break;
            case KeyDef.T_SPACE:
                listener.onText(" ");
                break;
            case KeyDef.T_BACKSPACE:
                listener.onBackspace();
                break;
            case KeyDef.T_ENTER:
                listener.onEnter();
                break;
            case KeyDef.T_SHIFT:
                shift = !shift;
                rebuild();
                break;
            case KeyDef.T_LANG:
                if (page == KeyLayouts.PAGE_EN || page == KeyLayouts.PAGE_SYMBOLS_EN) {
                    page = KeyLayouts.PAGE_AR;
                } else {
                    page = KeyLayouts.PAGE_EN;
                }
                shift = false;
                rebuild();
                break;
            case KeyDef.T_PAGE:
                page = key.page;
                shift = false;
                rebuild();
                break;
            default:
                break;
        }
    }

    private void fireText(String text) {
        if (text == null) {
            return;
        }
        listener.onText(text);
        if (shift && page == KeyLayouts.PAGE_EN) {
            shift = false;
            rebuild();
        }
    }

    private static final class Placed {
        final KeyDef key;
        final RectF rect;

        Placed(KeyDef key, RectF rect) {
            this.key = key;
            this.rect = rect;
        }
    }
}
