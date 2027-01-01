package com.example.agecalculator;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.*;

import java.time.LocalDate;
import java.time.Period;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int PINK = Color.rgb(232, 62, 128);
    private final int PALE = Color.rgb(250, 220, 233);
    private final int DARK = Color.rgb(55, 55, 55);
    private EditText dd, mm, yyyy;
    private TextView ageYears, ageMonths, ageDays, nextMonths, nextDays;
    private TextView totalYears, totalMonths, totalDays, todayDate, weekday;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(PINK);
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        buildScreen();
        showToday();
    }

    private GradientDrawable shape(int color, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        if (stroke > 0) d.setStroke(dp(1), stroke);
        return d;
    }
    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        t.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        return t;
    }
    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }
    private LinearLayout horizontal() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }
    private LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w < 0 ? w : dp(w), h < 0 ? h : dp(h));
    }
    private void addGap(LinearLayout parent, int h) {
        View v = new View(this); parent.addView(v, lp(1,h));
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Color.WHITE);
        LinearLayout root = vertical();
        root.setPadding(dp(16), 0, dp(16), dp(20));
        scroll.addView(root);

        TextView header = text("Age Calculator", 27, Color.WHITE, true);
        header.setGravity(Gravity.CENTER);
        header.setBackgroundColor(PINK);
        header.setPadding(dp(8), dp(15), dp(8), dp(15));
        LinearLayout.LayoutParams hp = lp(-1, 62);
        hp.leftMargin = -dp(16); hp.rightMargin = -dp(16);
        root.addView(header, hp);

        addGap(root, 18);
        LinearLayout dateHead = horizontal();
        dateHead.addView(text("Today's Date", 21, Color.BLACK, true), new LinearLayout.LayoutParams(0, -2, 1));
        weekday = text("", 18, PINK, false); dateHead.addView(weekday);
        root.addView(dateHead);
        addGap(root, 8);
        LinearLayout dateBox = horizontal();
        dateBox.setPadding(dp(14), dp(14), dp(14), dp(14));
        dateBox.setBackground(shape(Color.WHITE, 0xFFE3E3E3, 15));
        todayDate = text("", 27, DARK, true);
        todayDate.setGravity(Gravity.CENTER);
        dateBox.addView(todayDate, new LinearLayout.LayoutParams(-1, dp(58)));
        root.addView(dateBox, lp(-1, 90));

        addGap(root, 16);
        root.addView(text("Date of Birth", 21, Color.BLACK, true));
        addGap(root, 8);
        LinearLayout dobBox = horizontal();
        dobBox.setPadding(dp(12), dp(8), dp(12), dp(8));
        dobBox.setBackground(shape(Color.WHITE, 0xFFE3E3E3, 15));
        dd = input("DD", 2); mm = input("MM", 2); yyyy = input("YYYY", 4);
        dobBox.addView(dd, new LinearLayout.LayoutParams(0, dp(56), 1));
        addDash(dobBox);
        dobBox.addView(mm, new LinearLayout.LayoutParams(0, dp(56), 1));
        addDash(dobBox);
        dobBox.addView(yyyy, new LinearLayout.LayoutParams(0, dp(56), 1.45f));
        root.addView(dobBox, lp(-1, 78));

        addGap(root, 16);
        LinearLayout actions = horizontal();
        actions.setGravity(Gravity.CENTER);
        Button clear = button("Clear", false);
        Button calc = button("Calculate", true);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0, dp(62), 1);
        bp.rightMargin = dp(10); actions.addView(clear, bp);
        LinearLayout.LayoutParams bp2 = new LinearLayout.LayoutParams(0, dp(62), 1);
        bp2.leftMargin = dp(10); actions.addView(calc, bp2);
        root.addView(actions);
        clear.setOnClickListener(v -> reset());
        calc.setOnClickListener(v -> calculate());

        addGap(root, 22);
        View line = new View(this); line.setBackgroundColor(0xFFDDDDDD);
        root.addView(line, lp(-1, 1));
        addGap(root, 18);
        root.addView(text("Your Age", 21, Color.BLACK, true));
        addGap(root, 10);
        LinearLayout ageCard = resultCard();
        addResultColumn(ageCard, "YEARS", ageYears = valueText());
        addResultColumn(ageCard, "MONTHS", ageMonths = valueText());
        addResultColumn(ageCard, "DAYS", ageDays = valueText());
        root.addView(ageCard, lp(-1, 142));

        addGap(root, 20);
        root.addView(text("Next Birthday", 21, Color.BLACK, true));
        addGap(root, 10);
        LinearLayout nextCard = resultCard();
        addResultColumn(nextCard, "MONTHS", nextMonths = valueText());
        addResultColumn(nextCard, "DAYS", nextDays = valueText());
        root.addView(nextCard, lp(-1, 142));

        addGap(root, 20);
        root.addView(text("Extras", 21, Color.BLACK, true));
        addGap(root, 10);
        LinearLayout extra = vertical();
        extra.setPadding(dp(18), dp(12), dp(18), dp(12));
        extra.setBackground(shape(PALE, 0xFFE9B6CB, 15));
        totalYears = text("Total Years: —", 19, DARK, false);
        totalMonths = text("Total Months: —", 19, DARK, false);
        totalDays = text("Total Days: —", 19, DARK, false);
        extra.addView(totalYears); addGap(extra, 14);
        extra.addView(totalMonths); addGap(extra, 14);
        extra.addView(totalDays);
        root.addView(extra, lp(-1, 160));

        setContentView(scroll);
    }

    private EditText input(String hint, int max) {
        EditText e = new EditText(this);
        e.setSingleLine(true); e.setGravity(Gravity.CENTER);
        e.setTextSize(21); e.setTextColor(DARK); e.setHint(hint);
        e.setHintTextColor(0xFF999999);
        e.setInputType(InputType.TYPE_CLASS_NUMBER);
        e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(max)});
        e.setBackground(shape(0xFFF7F7F7, 0xFFDDDDDD, 14));
        e.setPadding(dp(3), 0, dp(3), 0);
        return e;
    }
    private void addDash(LinearLayout p) {
        TextView dash = text("-", 24, 0xFF777777, true);
        dash.setGravity(Gravity.CENTER); p.addView(dash, lp(18, -1));
    }
    private Button button(String label, boolean filled) {
        Button b = new Button(this);
        b.setText(label); b.setTextSize(19); b.setAllCaps(false);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setTextColor(filled ? Color.WHITE : PINK);
        b.setBackground(shape(filled ? PINK : Color.WHITE, PINK, 16));
        return b;
    }
    private LinearLayout resultCard() {
        LinearLayout l = horizontal();
        l.setGravity(Gravity.CENTER);
        l.setPadding(dp(8), dp(10), dp(8), dp(10));
        l.setBackground(shape(PALE, 0xFFE9B6CB, 18));
        return l;
    }
    private TextView valueText() {
        TextView t = text("00", 40, DARK, false);
        t.setGravity(Gravity.CENTER); return t;
    }
    private void addResultColumn(LinearLayout card, String label, TextView value) {
        LinearLayout col = vertical(); col.setGravity(Gravity.CENTER);
        TextView lab = text(label, 16, PINK, false); lab.setGravity(Gravity.CENTER);
        col.addView(lab); addGap(col, 10); col.addView(value);
        card.addView(col, new LinearLayout.LayoutParams(0, -1, 1));
    }

    private void showToday() {
        LocalDate now = LocalDate.now();
        todayDate.setText(now.format(DateTimeFormatter.ofPattern("dd  -  MM  -  yyyy")));
        weekday.setText(now.getDayOfWeek().getDisplayName(java.time.format.TextStyle.FULL, Locale.ENGLISH));
    }
    private void calculate() {
        String a = dd.getText().toString().trim();
        String b = mm.getText().toString().trim();
        String c = yyyy.getText().toString().trim();
        if (a.isEmpty() || b.isEmpty() || c.length() != 4) {
            Toast.makeText(this, "Enter date of birth", Toast.LENGTH_SHORT).show(); return;
        }
        try {
            LocalDate birth = LocalDate.of(Integer.parseInt(c), Integer.parseInt(b), Integer.parseInt(a));
            LocalDate today = LocalDate.now();
            if (birth.isAfter(today)) {
                Toast.makeText(this, "Date of birth cannot be in the future", Toast.LENGTH_SHORT).show(); return;
            }
            Period age = Period.between(birth, today);
            ageYears.setText(String.format(Locale.ENGLISH, "%02d", age.getYears()));
            ageMonths.setText(String.format(Locale.ENGLISH, "%02d", age.getMonths()));
            ageDays.setText(String.format(Locale.ENGLISH, "%02d", age.getDays()));

            LocalDate next = safeBirthday(birth, today.getYear());
            if (!next.isAfter(today)) next = safeBirthday(birth, today.getYear() + 1);
            Period until = Period.between(today, next);
            nextMonths.setText(String.format(Locale.ENGLISH, "%02d", until.getMonths()));
            nextDays.setText(String.format(Locale.ENGLISH, "%02d", until.getDays()));

            long days = ChronoUnit.DAYS.between(birth, today);
            long months = (long)age.getYears() * 12 + age.getMonths();
            totalYears.setText("Total Years: " + age.getYears());
            totalMonths.setText("Total Months: " + months);
            totalDays.setText("Total Days: " + days);

            View current = getCurrentFocus();
            if (current != null) {
                ((InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE))
                    .hideSoftInputFromWindow(current.getWindowToken(), 0);
                current.clearFocus();
            }
        } catch (Exception ex) {
            Toast.makeText(this, "Enter a valid date (DD-MM-YYYY)", Toast.LENGTH_SHORT).show();
        }
    }
    private LocalDate safeBirthday(LocalDate birth, int year) {
        int day = Math.min(birth.getDayOfMonth(), java.time.Month.of(birth.getMonthValue()).length(java.time.Year.isLeap(year)));
        return LocalDate.of(year, birth.getMonthValue(), day);
    }

    private void reset() {
        dd.setText(""); mm.setText(""); yyyy.setText("");
        ageYears.setText("00"); ageMonths.setText("00"); ageDays.setText("00");
        nextMonths.setText("00"); nextDays.setText("00");
        totalYears.setText("Total Years: —");
        totalMonths.setText("Total Months: —");
        totalDays.setText("Total Days: —");
        dd.requestFocus();
    }
}