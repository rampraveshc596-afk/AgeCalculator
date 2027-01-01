package com.example.agecalculator;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

public class MainActivity extends Activity {
    final int pink = Color.rgb(232, 62, 125), pale = Color.rgb(249, 218, 230), dark = Color.rgb(55,55,55);
    EditText day, month, year;
    TextView ageY, ageM, ageD, nextM, nextD, extras;
    LinearLayout page;

    GradientDrawable shape(int color, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius);
        if (stroke != 0) d.setStroke(2, stroke); return d;
    }
    TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD); return t;
    }
    void gap(int h) { View v = new View(this); page.addView(v, new LinearLayout.LayoutParams(1,h)); }
    LinearLayout row() { LinearLayout r = new LinearLayout(this); r.setGravity(Gravity.CENTER_VERTICAL); r.setOrientation(LinearLayout.HORIZONTAL); return r; }
    EditText field(String hint, int width) {
        EditText e = new EditText(this); e.setSingleLine(true); e.setTextSize(23); e.setGravity(Gravity.CENTER);
        e.setHint(hint); e.setHintTextColor(Color.GRAY); e.setTextColor(dark);
        e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER); e.setSelectAllOnFocus(false);
        e.setBackground(shape(Color.rgb(246,246,246), Color.LTGRAY, 24));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(width, 76); p.setMargins(5,0,5,0); e.setLayoutParams(p); return e;
    }
    LinearLayout panel() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setPadding(14,12,14,12);
        l.setBackground(shape(pale, Color.rgb(239,180,204), 28)); return l;
    }
    void metric(LinearLayout parent, String label, TextView value, int weight) {
        LinearLayout cell = new LinearLayout(this); cell.setGravity(Gravity.CENTER); cell.setOrientation(LinearLayout.VERTICAL);
        cell.addView(text(label,19,pink,false)); cell.addView(value);
        parent.addView(cell, new LinearLayout.LayoutParams(0,-2,weight));
    }
    TextView number() { TextView t=text("00",46,dark,false); t.setGravity(Gravity.CENTER); return t; }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(pink); getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(0);
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true);
        page = new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL); page.setPadding(20,0,20,24); page.setBackgroundColor(Color.WHITE);
        scroll.addView(page); setContentView(scroll);

        TextView header=text("Age Calculator",27,Color.WHITE,true); header.setGravity(Gravity.CENTER);
        header.setBackgroundColor(pink); header.setPadding(8,17,8,17);
        page.addView(header, new LinearLayout.LayoutParams(-1,-2));

        gap(22); page.addView(text("Today's Date",21,Color.BLACK,true));
        LocalDate today=LocalDate.now();
        TextView todayLine=text(String.format(Locale.US,"%02d  -  %02d  -  %04d",today.getDayOfMonth(),today.getMonthValue(),today.getYear()),25,dark,true);
        todayLine.setGravity(Gravity.CENTER); todayLine.setPadding(8,18,8,18); todayLine.setBackground(shape(Color.WHITE,Color.LTGRAY,22));
        page.addView(todayLine);
        gap(18); page.addView(text("Date of Birth",21,Color.BLACK,true));
        LinearLayout inputs=row(); inputs.setPadding(4,10,4,10); inputs.setBackground(shape(Color.WHITE,Color.LTGRAY,22));
        day=field("DD",72); month=field("MM",78); year=field("YYYY",112);
        inputs.addView(day); inputs.addView(text("-",22,Color.GRAY,true)); inputs.addView(month); inputs.addView(text("-",22,Color.GRAY,true)); inputs.addView(year);
        page.addView(inputs);
        gap(20);
        LinearLayout buttons=row(); buttons.setGravity(Gravity.CENTER);
        Button clear=new Button(this), calc=new Button(this); clear.setText("Clear"); calc.setText("Calculate");
        clear.setTextColor(pink); clear.setBackground(shape(Color.WHITE,pink,25));
        calc.setTextColor(Color.WHITE); calc.setBackground(shape(pink,0,25));
        LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,66,1); bp.setMargins(6,0,12,0); buttons.addView(clear,bp);
        LinearLayout.LayoutParams bp2=new LinearLayout.LayoutParams(0,66,1); bp2.setMargins(12,0,6,0); buttons.addView(calc,bp2); page.addView(buttons);

        gap(22); View line=new View(this); line.setBackgroundColor(Color.LTGRAY); page.addView(line,new LinearLayout.LayoutParams(-1,2));
        gap(18); page.addView(text("Your Age",21,Color.BLACK,true)); gap(10);
        LinearLayout age=panel(); LinearLayout ar=row(); ageY=number(); ageM=number(); ageD=number();
        metric(ar,"YEARS",ageY,1); metric(ar,"MONTHS",ageM,1); metric(ar,"DAYS",ageD,1); age.addView(ar); page.addView(age);
        gap(20); page.addView(text("Next Birthday",21,Color.BLACK,true)); gap(10);
        LinearLayout next=panel(); LinearLayout nr=row(); nextM=number(); nextD=number();
        metric(nr,"MONTHS",nextM,1); metric(nr,"DAYS",nextD,1); next.addView(nr); page.addView(next);
        gap(20); page.addView(text("Extras",21,Color.BLACK,true)); gap(10);
        LinearLayout ex=panel(); extras=text("Total Years: —\n\nTotal Months: —\n\nTotal Days: —",19,dark,false); ex.addView(extras); page.addView(ex);

        clear.setOnClickListener(v -> { day.setText(""); month.setText(""); year.setText(""); reset(); });
        calc.setOnClickListener(v -> calculate());
    }
    void reset() { ageY.setText("00"); ageM.setText("00"); ageD.setText("00"); nextM.setText("00"); nextD.setText("00"); extras.setText("Total Years: —\n\nTotal Months: —\n\nTotal Days: —"); }
    void calculate() {
        try {
            int dd=Integer.parseInt(day.getText().toString()), mm=Integer.parseInt(month.getText().toString()), yy=Integer.parseInt(year.getText().toString());
            LocalDate dob=LocalDate.of(yy,mm,dd), today=LocalDate.now();
            if (dob.isAfter(today)) throw new Exception();
            Period p=Period.between(dob,today);
            ageY.setText(String.format(Locale.US,"%02d",p.getYears())); ageM.setText(String.format(Locale.US,"%02d",p.getMonths())); ageD.setText(String.format(Locale.US,"%02d",p.getDays()));
            LocalDate birthday;
            try { birthday=LocalDate.of(today.getYear(),mm,dd); } catch(Exception ex) { birthday=LocalDate.of(today.getYear(),mm,1).plusMonths(1).minusDays(1); }
            if (!birthday.isAfter(today)) birthday=birthday.plusYears(1);
            Period n=Period.between(today,birthday);
            nextM.setText(String.format(Locale.US,"%02d",n.getMonths())); nextD.setText(String.format(Locale.US,"%02d",n.getDays()));
            long totalDays=ChronoUnit.DAYS.between(dob,today), totalMonths=ChronoUnit.MONTHS.between(dob,today);
            extras.setText("Total Years: "+p.getYears()+"\n\nTotal Months: "+totalMonths+"\n\nTotal Days: "+totalDays);
            ((InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(year.getWindowToken(),0);
        } catch(Exception e) { Toast.makeText(this,"कृपया सही जन्मतिथि DD-MM-YYYY में भरें।",Toast.LENGTH_LONG).show(); }
    }
}