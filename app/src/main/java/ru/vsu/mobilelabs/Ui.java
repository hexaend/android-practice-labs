package ru.vsu.mobilelabs;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class Ui {
    private static final int INK = 0xff172c27;
    private static final int ACCENT = 0xff285e50;
    private Ui() {}

    public static int dp(Context c, int n) {
        return Math.round(c.getResources().getDisplayMetrics().density * n);
    }

    public static LinearLayout column(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    public static TextView text(Context c, String text, int sp) {
        TextView v = new TextView(c);
        v.setText(text);
        v.setTextSize(sp);
        v.setTextColor(INK);
        return v;
    }

    public static void title(LinearLayout root, String value, String subtitle) {
        TextView t = text(root.getContext(), value, 27);
        t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(t);
        add(root, text(root.getContext(), subtitle, 15), 6);
    }

    public static void add(LinearLayout root, View v, int marginTop) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(root.getContext(), marginTop);
        root.addView(v, lp);
    }

    public static Button button(Context c, String label, Runnable action) {
        Button b = new Button(c);
        b.setAllCaps(false);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(ColorStateList.valueOf(ACCENT));
        b.setOnClickListener(v -> action.run());
        return b;
    }

    public static EditText input(Context c, String hint, boolean singleLine) {
        EditText e = new EditText(c);
        e.setSingleLine(singleLine);
        e.setHint(hint);
        if (!singleLine) e.setMinLines(3);
        return e;
    }

    public static LinearLayout card(LinearLayout parent) {
        Context c = parent.getContext();
        LinearLayout l = column(c);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xffe6ede7);
        bg.setCornerRadius(dp(c, 12));
        l.setBackground(bg);
        int p = dp(c, 14);
        l.setPadding(p, p, p, p);
        add(parent, l, 10);
        return l;
    }
}
