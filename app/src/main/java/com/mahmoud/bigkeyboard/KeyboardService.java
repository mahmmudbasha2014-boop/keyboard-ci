package com.mahmoud.bigkeyboard;

import android.content.SharedPreferences;
import android.inputmethodservice.InputMethodService;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

public class KeyboardService extends InputMethodService implements KeyPadView.Listener {

    public static final String PREFS = "keyboard_prefs";
    public static final String KEY_SIZE = "size_mode";
    public static final String KEY_VIBRATE = "vibrate";

    private KeyPadView pad;

    @Override
    public View onCreateInputView() {
        pad = new KeyPadView(this, this);
        SharedPreferences p = getSharedPreferences(PREFS, MODE_PRIVATE);
        pad.setSizeMode(p.getInt(KEY_SIZE, 0));
        pad.setVibrate(p.getBoolean(KEY_VIBRATE, true));
        return pad;
    }

    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        if (pad == null) {
            return;
        }
        SharedPreferences p = getSharedPreferences(PREFS, MODE_PRIVATE);
        pad.setSizeMode(p.getInt(KEY_SIZE, 0));
        pad.setVibrate(p.getBoolean(KEY_VIBRATE, true));
        pad.resetShift();

        int cls = info.inputType & InputType.TYPE_MASK_CLASS;
        boolean numeric = cls == InputType.TYPE_CLASS_NUMBER
                || cls == InputType.TYPE_CLASS_PHONE
                || cls == InputType.TYPE_CLASS_DATETIME;
        pad.setNumericMode(numeric);
        pad.setEnterLabel(enterLabelFor(info));
    }

    @Override
    public boolean onEvaluateFullscreenMode() {
        return false;
    }

    private String enterLabelFor(EditorInfo info) {
        if (info == null) {
            return "تم";
        }
        boolean multiline = (info.inputType & InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0;
        int action = info.imeOptions & EditorInfo.IME_MASK_ACTION;
        switch (action) {
            case EditorInfo.IME_ACTION_SEARCH:
                return "بحث";
            case EditorInfo.IME_ACTION_SEND:
                return "إرسال";
            case EditorInfo.IME_ACTION_GO:
                return "انتقال";
            case EditorInfo.IME_ACTION_NEXT:
                return "التالي";
            case EditorInfo.IME_ACTION_DONE:
                return "تم";
            default:
                return multiline ? "سطر" : "تم";
        }
    }

    @Override
    public void onText(String text) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null || text == null) {
            return;
        }
        ic.commitText(text, 1);
    }

    @Override
    public void onBackspace() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) {
            return;
        }
        ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL));
        ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DEL));
    }

    @Override
    public void onEnter() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) {
            return;
        }
        EditorInfo info = getCurrentInputEditorInfo();
        boolean multiline = info != null
                && (info.inputType & InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0;
        int action = info == null ? EditorInfo.IME_ACTION_NONE
                : (info.imeOptions & EditorInfo.IME_MASK_ACTION);
        if (!multiline && action != EditorInfo.IME_ACTION_NONE
                && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            ic.performEditorAction(action);
        } else {
            ic.commitText("\n", 1);
        }
    }
}
