package su.xash.engine;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.SurfaceView;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;

public class ResolutionHelper {
    private static final int MIN = 160, MAX = 4096;

    static void setup(final Activity a, final SurfaceView s, ViewGroup layout) {
        SharedPreferences p = a.getSharedPreferences("res", 0);
        apply(a, s, p.getInt("w", 0), p.getInt("h", 0));
    }

    static int clamp(int v) {
        return Math.max(MIN, Math.min(MAX, v));
    }

    static void apply(final Activity a, final SurfaceView s, final int w, final int h) {
        a.runOnUiThread(() -> {
            if (w <= 0 || h <= 0) {
                s.getHolder().setSizeFromLayout();
            } else {
                s.getHolder().setFixedSize(clamp(w), clamp(h));
            }
        });
    }

    static void restart(final Activity a) {
        Intent i = a.getPackageManager().getLaunchIntentForPackage(a.getPackageName());
        if (i == null) return;
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        a.startActivity(i);
        new Handler(Looper.getMainLooper()).postDelayed(
            () -> android.os.Process.killProcess(android.os.Process.myPid()), 300);
    }

    public static void showDialog(final Activity a, final SurfaceView s) {
        final SharedPreferences p = a.getSharedPreferences("res", 0);
        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(48, 24, 48, 0);
        final EditText ew = new EditText(a);
        final EditText eh = new EditText(a);
        ew.setHint("Width");
        eh.setHint("Height");
        ew.setInputType(InputType.TYPE_CLASS_NUMBER);
        eh.setInputType(InputType.TYPE_CLASS_NUMBER);
        int cw = p.getInt("w", 0), ch = p.getInt("h", 0);
        if (cw > 0 && ch > 0) {
            ew.setText(String.valueOf(cw));
            eh.setText(String.valueOf(ch));
        }
        box.addView(ew);
        box.addView(eh);
        new AlertDialog.Builder(a)
            .setTitle("Resolution (" + MIN + " - " + MAX + ")")
            .setView(box)
            .setPositiveButton("Apply", (d, i) -> {
                int w = 0, h = 0;
                try {
                    w = Integer.parseInt(ew.getText().toString().trim());
                    h = Integer.parseInt(eh.getText().toString().trim());
                } catch (Exception e) {
                }
                if (w > 0 && h > 0) {
                    w = clamp(w);
                    h = clamp(h);
                } else {
                    w = 0;
                    h = 0;
                }
                p.edit().putInt("w", w).putInt("h", h).apply();
                restart(a);
            })
            .setNeutralButton("Native", (d, i) -> {
                p.edit().putInt("w", 0).putInt("h", 0).apply();
                restart(a);
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
}
