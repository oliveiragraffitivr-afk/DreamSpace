package com.dreamspace.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private int page = 0;
    private LinearLayout root;
    private int white = Color.WHITE;
    private int muted = Color.rgb(190, 198, 220);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                             WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        showHome();
    }

    private GradientDrawable panel(int color, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(radius);
        d.setStroke(2, stroke);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.CENTER);
        t.setPadding(12, 8, 12, 8);
        return t;
    }

    private Button button(String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label); b.setTextColor(white);
        b.setAllCaps(false);
        b.setBackground(panel(Color.argb(105, 100, 125, 180), 42, Color.argb(95,255,255,255)));
        b.setOnClickListener(v -> action.run());
        return b;
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER);
        return l;
    }

    private void base(String heading, String subtitle) {
        root = column();
        root.setPadding(28, 18, 28, 18);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(10,17,43), Color.rgb(28,35,77), Color.rgb(7,12,29)}));
        setContentView(root);
        TextView title = text(heading, 30, white, true);
        root.addView(title);
        root.addView(text(subtitle, 13, muted, false));
    }

    private void showHome() {
        page = 0;
        base("DREAM SPACE", "A calmer home for your Quest");
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        row.setPadding(0, 22, 0, 12);
        String[][] items = {{"Apps","apps"},{"Settings","settings"},{"Environments","env"},{"Info","info"}};
        for (String[] item : items) {
            LinearLayout bubble = column();
            bubble.setBackground(panel(Color.argb(90, 155, 180, 235), 100, Color.argb(120,255,255,255)));
            TextView icon = text(item[0].equals("Apps") ? "▦" : item[0].equals("Settings") ? "⚙" : item[0].equals("Environments") ? "◉" : "ⓘ", 30, white, true);
            bubble.addView(icon);
            bubble.addView(text(item[0], 12, white, true));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(145,145);
            p.setMargins(10,0,10,0);
            row.addView(bubble,p);
            bubble.setOnClickListener(v -> {
                if(item[1].equals("settings")) showSettings();
                else if(item[1].equals("apps")) showApps();
                else if(item[1].equals("env")) showEnvironment();
                else showInfo();
            });
        }
        root.addView(row);
        LinearLayout volume = column();
        volume.setBackground(panel(Color.argb(75, 120,145,205), 32, Color.argb(80,255,255,255)));
        volume.setPadding(20,10,20,12);
        volume.addView(text("MASTER VOLUME", 13, white, true));
        SeekBar seek = new SeekBar(this);
        seek.setMax(100); seek.setProgress(60);
        volume.addView(seek, new LinearLayout.LayoutParams(520,55));
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s,int p,boolean user) {
                if(user) {
                    android.media.AudioManager am=(android.media.AudioManager)getSystemService(AUDIO_SERVICE);
                    int max=am.getStreamMaxVolume(android.media.AudioManager.STREAM_MUSIC);
                    am.setStreamVolume(android.media.AudioManager.STREAM_MUSIC, Math.round(max*p/100f), 0);
                }
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        root.addView(volume);
        root.addView(text("Dream Space Beta 0.1  •  Original Quest OS remains installed", 11, muted, false));
    }

    private void showSettings() {
        base("SETTINGS", "Quick controls");
        root.addView(button("Open Quest / Android Settings", () -> {
            try { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
            catch(Exception e) { Toast.makeText(this,"Settings unavailable on this device",Toast.LENGTH_SHORT).show(); }
        }));
        root.addView(button("Hand tracking settings", () -> {
            try { startActivity(new Intent("com.oculus.systemux.handtracking.SETTINGS")); }
            catch(Exception e) { Toast.makeText(this,"Use the headset's own Settings app",Toast.LENGTH_SHORT).show(); }
        }));
        root.addView(button("Back to Dream Space", this::showHome));
        root.addView(button("Recovery: choose original Home app", () -> {
            new AlertDialog.Builder(this).setTitle("Switch back")
                .setMessage("Open Android's Home app settings and select the original Quest home if it is listed. You can also uninstall Dream Space from the headset's app settings.")
                .setPositiveButton("Open settings", (d,w) -> {
                    try { startActivity(new Intent(Settings.ACTION_HOME_SETTINGS)); }
                    catch(Exception e) { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
                }).setNegativeButton("Cancel",null).show();
        }));
    }

    private void showApps() {
        base("APP LAUNCHER", "Apps available to this launcher");
        ScrollView scroll = new ScrollView(this);
        LinearLayout list = column();
        try {
            android.content.pm.PackageManager pm = getPackageManager();
            Intent query = new Intent(Intent.ACTION_MAIN);
            query.addCategory(Intent.CATEGORY_LAUNCHER);
            for (android.content.pm.ResolveInfo ri : pm.queryIntentActivities(query,0)) {
                String name = ri.loadLabel(pm).toString();
                String pkg = ri.activityInfo.packageName;
                list.addView(button(name, () -> {
                    Intent launch = pm.getLaunchIntentForPackage(pkg);
                    if(launch != null) startActivity(launch);
                }));
            }
        } catch(Exception e) {
            list.addView(text("Could not load installed apps on this device.",14,white,false));
        }
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(-1,0,1));
        root.addView(button("Back",this::showHome));
    }

    private void showEnvironment() {
        base("ENVIRONMENTS", "Choose a Dream Space look");
        root.addView(text("The beta includes a deep-space glass theme.",16,white,false));
        root.addView(button("Deep Space (current)",this::showHome));
        root.addView(button("Back",this::showHome));
    }

    private void showInfo() {
        base("ABOUT DREAM SPACE", "Dream Space Beta 0.1");
        root.addView(text("A Vision-inspired floating glass launcher concept for Meta Quest.",16,white,false));
        root.addView(text("This app does not root the headset, flash firmware, or replace system partitions.",14,muted,false));
        root.addView(button("Back",this::showHome));
    }

    @Override public void onBackPressed() { showHome(); }
}
