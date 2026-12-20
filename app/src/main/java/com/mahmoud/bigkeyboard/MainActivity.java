package com.mahmoud.bigkeyboard;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

/** Setup screen: turns the keyboard on, lets him try it, and sets the key size. */
public class MainActivity extends Activity {

    private SharedPreferences prefs;
    private EditText test;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(KeyboardService.PREFS, MODE_PRIVATE);
        getWindow().setBackgroundDrawableResource(android.R.color.black);
        setContentView(buildUi());

        if (getIntent().getBooleanExtra("focus_test", false)) {
            test.post(new Runnable() {
                @Override
                public void run() {
                    test.requestFocus();
                    getWindow().setSoftInputMode(
                            WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
                    InputMethodManager imm = (InputMethodManager)
                            getSystemService(INPUT_METHOD_SERVICE);
                    if (imm != null) {
                        imm.showSoftInput(test, InputMethodManager.SHOW_FORCED);
                    }
                }
            });
        }
    }

    private int dp(float v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                getResources().getDisplayMetrics());
    }

    private TextView text(String s, float sp, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(0xFFF1ECFF);
        if (bold) {
            t.setTypeface(t.getTypeface(), android.graphics.Typeface.BOLD);
        }
        t.setPadding(0, dp(6), 0, dp(6));
        return t;
    }

    private Button button(String label, int bg, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(17);
        b.setAllCaps(false);
        b.setTextColor(0xFFF6F1FF);
        GradientDrawable d = new GradientDrawable();
        d.setColor(bg);
        d.setCornerRadius(dp(14));
        b.setBackground(d);
        b.setOnClickListener(l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(56));
        lp.topMargin = dp(10);
        b.setLayoutParams(lp);
        return b;
    }

    private View buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF171020);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.setPadding(dp(20), dp(28), dp(20), dp(28));
        scroll.addView(root);

        TextView title = text("كيبورد كبير", 30, true);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView sub = text("حروف كبيرة، أزرار واسعة، ومسافات مريحة بينها. عربي وإنجليزي.", 16, false);
        sub.setGravity(Gravity.CENTER);
        root.addView(sub);

        root.addView(text("١) فعّل الكيبورد", 19, true));
        root.addView(button("افتح إعدادات الكيبورد", 0xFF3A2C50, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));
                } catch (Exception e) {
                    startActivity(new Intent(Settings.ACTION_SETTINGS));
                }
            }
        }));
        root.addView(text("دور على «كيبورد كبير» في القائمة وشغّله.", 15, false));

        root.addView(text("٢) اختاره كلوحة المفاتيح", 19, true));
        root.addView(button("اختار لوحة المفاتيح", 0xFF3A2C50, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                InputMethodManager imm = (InputMethodManager)
                        getSystemService(INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.showInputMethodPicker();
                }
            }
        }));

        root.addView(text("٣) جرّبه هنا", 19, true));
        test = new EditText(this);
        test.setHint("اكتب هنا وجرّب الأزرار…");
        test.setHintTextColor(0xFF8E82A6);
        test.setTextColor(0xFFF1ECFF);
        test.setTextSize(20);
        test.setGravity(Gravity.RIGHT);
        test.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        GradientDrawable box = new GradientDrawable();
        box.setColor(0xFF241B31);
        box.setCornerRadius(dp(14));
        box.setStroke(dp(1), 0xFF4A3B5E);
        test.setBackground(box);
        test.setPadding(dp(14), dp(14), dp(14), dp(14));
        LinearLayout.LayoutParams testLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(140));
        testLp.topMargin = dp(10);
        test.setLayoutParams(testLp);
        root.addView(test);

        root.addView(text("حجم الأزرار", 19, true));
        LinearLayout sizes = new LinearLayout(this);
        sizes.setOrientation(LinearLayout.HORIZONTAL);
        sizes.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        final Button big = button("كبير", 0xFF3A2C50, null);
        final Button bigger = button("أكبر", 0xFF3A2C50, null);
        LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(0, dp(56), 1f);
        half.topMargin = dp(10);
        half.leftMargin = dp(4);
        half.rightMargin = dp(4);
        big.setLayoutParams(half);
        bigger.setLayoutParams(half);
        sizes.addView(big);
        sizes.addView(bigger);
        root.addView(sizes);

        final int[] mode = {prefs.getInt(KeyboardService.KEY_SIZE, 0)};
        final Runnable paint = new Runnable() {
            @Override
            public void run() {
                big.setBackground(tinted(mode[0] == 0));
                bigger.setBackground(tinted(mode[0] == 1));
            }
        };
        big.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mode[0] = 0;
                prefs.edit().putInt(KeyboardService.KEY_SIZE, 0).apply();
                paint.run();
            }
        });
        bigger.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mode[0] = 1;
                prefs.edit().putInt(KeyboardService.KEY_SIZE, 1).apply();
                paint.run();
            }
        });
        paint.run();

        Switch vib = new Switch(this);
        vib.setText("اهتزاز خفيف عند الضغط");
        vib.setTextColor(0xFFF1ECFF);
        vib.setTextSize(16);
        vib.setChecked(prefs.getBoolean(KeyboardService.KEY_VIBRATE, true));
        vib.setOnCheckedChangeListener((btn, checked) ->
                prefs.edit().putBoolean(KeyboardService.KEY_VIBRATE, checked).apply());
        LinearLayout.LayoutParams vibLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        vibLp.topMargin = dp(16);
        vib.setLayoutParams(vibLp);
        root.addView(vib);

        root.addView(text("ملاحظة: تغيير الحجم بيظهر أول ما تقفل الكيبورد وتفتحه تاني.", 14, false));
        return scroll;
    }

    private GradientDrawable tinted(boolean active) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(active ? 0xFF7A5CC4 : 0xFF3A2C50);
        d.setCornerRadius(dp(14));
        return d;
    }
}
