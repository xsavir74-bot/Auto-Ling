package com.autoling.app;

import android.graphics.Bitmap;
import android.graphics.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Lightweight diagnostic line detector. It reports geometric candidates only;
 * it does not classify a line as a Ling sword. */
public final class FrameAnalyzer {
    public static final class Line {
        public final double angle;
        public final int votes;
        Line(double angle, int votes) { this.angle = angle; this.votes = votes; }
    }

    private FrameAnalyzer() {}

    public static List<Line> findLineCandidates(Bitmap source) {
        final int targetW = 320;
        final int targetH = Math.max(1, source.getHeight() * targetW / source.getWidth());
        Bitmap small = Bitmap.createScaledBitmap(source, targetW, targetH, true);
        int w = small.getWidth(), h = small.getHeight();
        int[] pixels = new int[w * h];
        small.getPixels(pixels, 0, w, 0, 0, w, h);
        if (small != source) small.recycle();

        int diag = (int)Math.ceil(Math.hypot(w, h));
        int rhoBins = diag * 2 + 1;
        int[][] acc = new int[180][rhoBins];
        double[] cos = new double[180], sin = new double[180];
        for (int t = 0; t < 180; t++) {
            double a = Math.toRadians(t);
            cos[t] = Math.cos(a); sin[t] = Math.sin(a);
        }

        // Sobel edge magnitude, sampled every second pixel to keep this inexpensive.
        for (int y = 1; y < h - 1; y += 2) {
            for (int x = 1; x < w - 1; x += 2) {
                int gx = luminance(pixels[y*w+x+1]) + 2*luminance(pixels[(y-1)*w+x+1])
                    + luminance(pixels[(y+1)*w+x+1]) - luminance(pixels[y*w+x-1])
                    - 2*luminance(pixels[(y-1)*w+x-1]) - luminance(pixels[(y+1)*w+x-1]);
                int gy = luminance(pixels[(y+1)*w+x]) + 2*luminance(pixels[(y+1)*w+x-1])
                    + luminance(pixels[(y+1)*w+x+1]) - luminance(pixels[(y-1)*w+x])
                    - 2*luminance(pixels[(y-1)*w+x-1]) - luminance(pixels[(y-1)*w+x+1]);
                if (Math.abs(gx) + Math.abs(gy) < 230) continue;
                for (int t = 0; t < 180; t += 2) {
                    int rho = (int)Math.round(x*cos[t] + y*sin[t]) + diag;
                    if (rho >= 0 && rho < rhoBins) acc[t][rho]++;
                }
            }
        }

        List<Line> lines = new ArrayList<>();
        for (int t = 0; t < 180; t += 2) {
            for (int r = 2; r < rhoBins - 2; r++) {
                int votes = acc[t][r];
                if (votes < 18) continue;
                boolean peak = true;
                for (int dt = -2; dt <= 2 && peak; dt += 2) {
                    for (int dr = -2; dr <= 2; dr++) {
                        if (dt == 0 && dr == 0) continue;
                        int tt = (t + dt + 180) % 180;
                        if (acc[tt][r + dr] > votes) { peak = false; break; }
                    }
                }
                if (peak) lines.add(new Line(t, votes));
            }
        }
        Collections.sort(lines, (a, b) -> Integer.compare(b.votes, a.votes));
        List<Line> result = new ArrayList<>();
        for (Line line : lines) {
            boolean duplicate = false;
            for (Line kept : result) {
                int d = Math.abs((int)line.angle - (int)kept.angle);
                d = Math.min(d, 180 - d);
                if (d < 8 && Math.abs(line.votes - kept.votes) < 12) {
                    duplicate = true; break;
                }
            }
            if (!duplicate) result.add(line);
            if (result.size() == 8) break;
        }
        return result;
    }

    private static int luminance(int color) {
        return (77*Color.red(color) + 150*Color.green(color) + 29*Color.blue(color)) >> 8;
    }
}