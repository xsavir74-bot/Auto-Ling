package com.autoling.app;

import android.graphics.Bitmap;
import android.graphics.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Experimental screen-space candidate finder.
 * It only reports bright, saturated, elongated visual components; it does NOT
 * confirm that a component is a Ling sword. No touch/gesture is performed here.
 */
public final class SwordCandidateDetector {
    public static final class Candidate {
        public final float centerX, centerY, angleDegrees;
        public final int left, top, right, bottom, pixels;
        public final double score;
        Candidate(float cx, float cy, float angle, int l, int t, int r, int b,
                  int count, double score) {
            centerX=cx; centerY=cy; angleDegrees=angle;
            left=l; top=t; right=r; bottom=b; pixels=count; this.score=score;
        }
    }

    private static final int WIDTH = 320;
    private SwordCandidateDetector() {}

    public static List<Candidate> findCandidates(Bitmap source) {
        int height = Math.max(1, source.getHeight() * WIDTH / source.getWidth());
        Bitmap small = Bitmap.createScaledBitmap(source, WIDTH, height, true);
        int[] pixels = new int[WIDTH * height];
        small.getPixels(pixels, 0, WIDTH, 0, 0, WIDTH, height);
        if (small != source) small.recycle();

        boolean[] mask = new boolean[pixels.length];
        for (int y=0; y<height; y++) {
            for (int x=0; x<WIDTH; x++) {
                if (x < 8 || x >= WIDTH-8 || y < height/10 || y >= height*9/10) continue;
                int c=pixels[y*WIDTH+x];
                int r=Color.red(c), g=Color.green(c), b=Color.blue(c);
                int hi=Math.max(r,Math.max(g,b)), lo=Math.min(r,Math.min(g,b));
                int chroma=hi-lo;
                // Broad hue coverage for different Ling skins/effects.
                mask[y*WIDTH+x] = hi >= 158 && chroma >= 48;
            }
        }

        boolean[] seen = new boolean[mask.length];
        int[] queue = new int[mask.length];
        List<Candidate> found = new ArrayList<>();
        for (int start=0; start<mask.length; start++) {
            if (!mask[start] || seen[start]) continue;
            int head=0, tail=0;
            queue[tail++]=start; seen[start]=true;
            int minX=WIDTH, minY=height, maxX=-1, maxY=-1, count=0;
            double sumX=0, sumY=0, sumXX=0, sumYY=0, sumXY=0;
            while (head<tail) {
                int p=queue[head++], x=p%WIDTH, y=p/WIDTH;
                count++; sumX+=x; sumY+=y; sumXX+=x*x; sumYY+=y*y; sumXY+=x*y;
                if(x<minX)minX=x; if(x>maxX)maxX=x;
                if(y<minY)minY=y; if(y>maxY)maxY=y;
                for(int dy=-1;dy<=1;dy++) for(int dx=-1;dx<=1;dx++) {
                    if(dx==0 && dy==0) continue;
                    int nx=x+dx, ny=y+dy;
                    if(nx<0 || nx>=WIDTH || ny<0 || ny>=height) continue;
                    int np=ny*WIDTH+nx;
                    if(mask[np] && !seen[np]) { seen[np]=true; queue[tail++]=np; }
                }
            }
            int bw=maxX-minX+1, bh=maxY-minY+1, longest=Math.max(bw,bh), shortest=Math.max(1,Math.min(bw,bh));
            if(count<4 || count>180 || longest>42 || longest<4) continue;
            double mx=sumX/count, my=sumY/count;
            double xx=sumXX/count-mx*mx, yy=sumYY/count-my*my, xy=sumXY/count-mx*my;
            double trace=xx+yy;
            double disc=Math.sqrt(Math.max(0,(xx-yy)*(xx-yy)+4*xy*xy));
            double major=(trace+disc)/2.0, minor=Math.max(0.01,(trace-disc)/2.0);
            double elongation=major/minor;
            if((double)longest/shortest < 1.30 || elongation < 1.65) continue;
            double angle=Math.toDegrees(0.5*Math.atan2(2*xy,xx-yy));
            double score=count*Math.min(8.0,Math.sqrt(elongation));
            found.add(new Candidate((float)mx,(float)my,(float)angle,minX,minY,maxX,maxY,count,score));
        }
        Collections.sort(found, new Comparator<Candidate>() {
            @Override public int compare(Candidate a,Candidate b) {
                return Double.compare(b.score,a.score);
            }
        });
        List<Candidate> result=new ArrayList<>();
        for(Candidate c:found) {
            boolean duplicate=false;
            for(Candidate kept:result) {
                if(Math.hypot(c.centerX-kept.centerX,c.centerY-kept.centerY)<14) {
                    duplicate=true; break;
                }
            }
            if(!duplicate) result.add(c);
            if(result.size()==12) break;
        }
        return result;
    }
}
