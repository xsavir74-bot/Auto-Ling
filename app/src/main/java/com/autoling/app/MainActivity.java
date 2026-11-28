package com.autoling.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private final int purple = Color.rgb(142, 82, 220);
    private final int white = Color.WHITE;
    private LinearLayout root;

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

    private void addMenu(String label, String detail, String message) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(18, 15, 18, 15);
        card.setBackground(shape(Color.rgb(65, 45, 88), 20));

        TextView title = text(label, 17, white);
        title.setTypeface(null, Typeface.BOLD);
        card.addView(title);

        TextView subtitle = text(detail, 12, Color.rgb(220, 205, 240));
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = 5;
        card.addView(subtitle, sp);

        card.setOnClickListener(v ->
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        );

        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
        cp.setMargins(0, 10, 0, 0);
        root.addView(card, cp);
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
        root.setPadding(24, 35, 24, 24);
        root.setBackground(new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(26, 15, 43), Color.rgb(69, 32, 112)}
        ));
        setContentView(root);

        TextView logo = text("AUTO LING", 30, white);
        logo.setTypeface(null, Typeface.BOLD);
        logo.setGravity(Gravity.CENTER);
        root.addView(logo, new LinearLayout.LayoutParams(-1, 75));

        TextView welcome = text("Selamat datang!", 19, white);
        welcome.setTypeface(null, Typeface.BOLD);
        welcome.setGravity(Gravity.CENTER);
        root.addView(welcome);

        TextView description = text(
            "Aplikasi pendamping dengan tampilan sederhana.",
            13, Color.rgb(220, 202, 255)
        );
        description.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(-1, -2);
        dp.setMargins(0, 7, 0, 22);
        root.addView(description, dp);

        LinearLayout status = new LinearLayout(this);
        status.setOrientation(LinearLayout.VERTICAL);
        status.setPadding(18, 17, 18, 17);
        status.setBackground(shape(Color.rgb(82, 54, 112), 20));

        TextView statusTitle = text("STATUS APLIKASI", 12, Color.rgb(220, 202, 255));
        status.addView(statusTitle);
        TextView statusValue = text("Berjalan", 21, white);
        statusValue.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams vp = new LinearLayout.LayoutParams(-1, -2);
        vp.topMargin = 5;
        status.addView(statusValue, vp);
        root.addView(status, new LinearLayout.LayoutParams(-1, -2));

        TextView menuTitle = text("MENU UTAMA", 14, Color.rgb(220, 202, 255));
        menuTitle.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(-1, -2);
        mp.topMargin = 25;
        root.addView(menuTitle, mp);

        addMenu("Catatan Match", "Simpan pengingat atau catatan permainan.",
            "Fitur catatan match sedang disiapkan.");
        addMenu("Pengaturan", "Pengaturan tampilan aplikasi.",
            "Pengaturan tambahan sedang disiapkan.");

        TextView footer = text("Auto Ling • Prototype", 11, Color.rgb(200, 180, 220));
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(-1, -2);
        fp.topMargin = 25;
        root.addView(footer, fp);
    }
}
