package com.autoling.app;

import android.app.Activity;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private final int white = Color.WHITE;
    private final int lavender = Color.rgb(220, 202, 255);
    private LinearLayout root;
    private TextView stageText;
    private TextView timerText;
    private Button startButton;
    private CountDownTimer timer;
    private int step = 0;
    private boolean running = false;
    private static final long STEP_MS = 900L;

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(white);
        b.setAllCaps(false);
        b.setBackground(shape(Color.rgb(126, 75, 190), 18));
        return b;
    }

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(34, 20, 54));
        getWindow().setNavigationBarColor(Color.rgb(34, 20, 54));
        showHome();
    }

    private void showHome() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 28, 24, 24);
        root.setBackground(new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(26, 15, 43), Color.rgb(69, 32, 112)}
        ));
        setContentView(root);

        TextView logo = text("AUTO LING", 30, white);
        logo.setTypeface(null, Typeface.BOLD);
        logo.setGravity(Gravity.CENTER);
        root.addView(logo, new LinearLayout.LayoutParams(-1, 70));

        TextView subtitle = text("PANDUAN COMBO 4 PEDANG", 15, lavender);
        subtitle.setTypeface(null, Typeface.BOLD);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subp = new LinearLayout.LayoutParams(-1, -2);
        subp.setMargins(0, 8, 0, 22);
        root.addView(subtitle, subp);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(20, 24, 20, 24);
        panel.setGravity(Gravity.CENTER);
        panel.setBackground(shape(Color.rgb(65, 45, 88), 22));
        root.addView(panel, new LinearLayout.LayoutParams(-1, -2));

        TextView label = text("STATUS PANDUAN", 12, lavender);
        label.setTypeface(null, Typeface.BOLD);
        panel.addView(label);

        stageText = text("Siap saat lu mengaktifkan ulti", 21, white);
        stageText.setTypeface(null, Typeface.BOLD);
        stageText.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams stagep = new LinearLayout.LayoutParams(-1, -2);
        stagep.setMargins(0, 18, 0, 12);
        panel.addView(stageText, stagep);

        timerText = text("4 PEDANG", 16, lavender);
        timerText.setGravity(Gravity.CENTER);
        panel.addView(timerText);

        startButton = button("MULAI PANDUAN 4 PEDANG");
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, -2);
        bp.setMargins(0, 22, 0, 0);
        panel.addView(startButton, bp);
        startButton.setOnClickListener(v -> startSequence());

        Button reset = button("RESET");
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
        rp.setMargins(0, 12, 0, 0);
        panel.addView(reset, rp);
        reset.setOnClickListener(v -> resetSequence());

        TextView note = text(
            "Panduan berjalan di Auto Ling. Lu tetap mengendalikan Ling dan mengambil pedang di dalam game.",
            12, lavender
        );
        note.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(-1, -2);
        np.setMargins(8, 20, 8, 0);
        root.addView(note, np);

        TextView footer = text("Tanpa key • Tanpa Firebase • Tanpa akses game", 11, lavender);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(-1, -2);
        fp.setMargins(0, 20, 0, 0);
        root.addView(footer, fp);
    }

    private void startSequence() {
        if (running) return;
        running = true;
        step = 0;
        startButton.setEnabled(false);
        runStep();
    }

    private void runStep() {
        if (step >= 4) {
            running = false;
            stageText.setText("Panduan selesai");
            timerText.setText("ULANGI UNTUK LATIHAN");
            startButton.setEnabled(true);
            startButton.setText("MULAI LAGI");
            return;
        }

        final int current = step + 1;
        stageText.setText("ARAH PEDANG " + current);
        timerText.setText("SIAP...");
        timer = new CountDownTimer(STEP_MS, 100) {
            @Override
            public void onTick(long millisUntilFinished) {
                timerText.setText(String.format(java.util.Locale.getDefault(),
                    "%.1f detik", millisUntilFinished / 1000.0));
            }

            @Override
            public void onFinish() {
                step++;
                runStep();
            }
        }.start();
    }

    private void resetSequence() {
        if (timer != null) timer.cancel();
        running = false;
        step = 0;
        stageText.setText("Siap saat lu mengaktifkan ulti");
        timerText.setText("4 PEDANG");
        startButton.setEnabled(true);
        startButton.setText("MULAI PANDUAN 4 PEDANG");
    }

    @Override
    protected void onDestroy() {
        if (timer != null) timer.cancel();
        super.onDestroy();
    }
}
