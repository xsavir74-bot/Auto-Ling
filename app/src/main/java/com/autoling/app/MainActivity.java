package com.autoling.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private final int purple = Color.rgb(111, 54, 190);
    private LinearLayout root;
    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); return d;
    }
    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color); return t;
    }
    private void buttonStyle(Button b) { b.setTextColor(Color.WHITE); b.setAllCaps(false); b.setBackground(shape(purple, 28)); }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(34, 20, 54));
        getWindow().setNavigationBarColor(Color.rgb(34, 20, 54));
        showActivation();
    }
    private void base() {
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(28, 48, 28, 28); root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{Color.rgb(26,15,43), Color.rgb(69,32,112)}));
        setContentView(root);
    }
    private void showActivation() {
        base();
        TextView logo = text("AUTO LING", 30, Color.WHITE); logo.setTypeface(null, Typeface.BOLD); logo.setGravity(Gravity.CENTER); root.addView(logo, new LinearLayout.LayoutParams(-1, 90));
        TextView sub = text("AKTIVASI APLIKASI", 14, Color.rgb(220,202,255)); sub.setGravity(Gravity.CENTER); root.addView(sub);
        EditText key = new EditText(this); key.setSingleLine(true); key.setHint("Masukkan activation key"); key.setHintTextColor(Color.LTGRAY); key.setTextColor(Color.WHITE); key.setPadding(18,8,18,8); key.setBackground(shape(Color.rgb(75,55,96), 18));
        LinearLayout.LayoutParams kp = new LinearLayout.LayoutParams(-1,58); kp.setMargins(0,36,0,16); root.addView(key,kp);
        Button activate = new Button(this); activate.setText("Aktifkan"); buttonStyle(activate); root.addView(activate,new LinearLayout.LayoutParams(-1,54));
        TextView note = text("Versi prototype • koneksi validasi key belum dipasang", 12, Color.rgb(218,204,234)); note.setGravity(Gravity.CENTER); LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,-2); np.setMargins(0,22,0,0); root.addView(note,np);
        activate.setOnClickListener(v -> Toast.makeText(this, "Validasi key server belum dikonfigurasi. Hubungkan backend admin untuk aktivasi per pengguna.", Toast.LENGTH_LONG).show());
    }
}
