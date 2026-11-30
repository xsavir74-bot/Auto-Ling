package com.autoling.app;

import android.graphics.Bitmap;
import android.graphics.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Screen-space visual candidate detector. It is deliberately conservative about
 * what it claims: colored effects are candidates, not confirmed Ling swords.
 * Coordinates and angles are returned in the 320px-wide analysis space.
 */
public final class SwordCandidateDetector {
    public static final class Candidate {
        public final float centerX, centerY, angleDegrees;
        public final int left, top, right, bottom, pixels;
        public final double score;
        Candidate(float cx,float cy,float angle,int l,int t,int r,int b,int count,double score) {
            centerX=cx; centerY=cy; angleDegrees=angle;
            left=l; top=t; right=r; bottom=b; pixels=count; this.score=score;
        }
    }
    private static final int WIDTH=320;
    private SwordCandidateDetector() {}

    public static List<Candidate> findCandidates(Bitmap source) {
        int height=Math.max(1,source.getHeight()*WIDTH/source.getWidth());
        Bitmap small=Bitmap.createScaledBitmap(source,WIDTH,height,true);
        int[] colors=new int[WIDTH*height];
        small.getPixels(colors,0,WIDTH,0,0,WIDTH,height);
        if(small!=source) small.recycle();

        boolean[] raw=new boolean[colors.length];
        for(int y=Math.max(2,height/12);y<Math.min(height-2,height*11/12);y++) {
            for(int x=2;x<WIDTH-2;x++) {
                int c=colors[y*WIDTH+x];
                int r=Color.red(c),g=Color.green(c),b=Color.blue(c);
                int hi=Math.max(r,Math.max(g,b)),lo=Math.min(r,Math.min(g,b));
                // Keep saturated red, blue, purple, cyan and gold VFX candidates.
                raw[y*WIDTH+x]=hi>=145 && hi-lo>=34;
            }
        }

        // One-pixel dilation reconnects fragmented glow strokes before components.
        boolean[] mask=new boolean[raw.length];
        for(int y=1;y<height-1;y++) for(int x=1;x<WIDTH-1;x++) {
            int p=y*WIDTH+x;
            if(raw[p]||raw[p-1]||raw[p+1]||raw[p-WIDTH]||raw[p+WIDTH]
                    ||raw[p-WIDTH-1]||raw[p-WIDTH+1]||raw[p+WIDTH-1]||raw[p+WIDTH+1])
                mask[p]=true;
        }

        boolean[] seen=new boolean[mask.length];
        int[] queue=new int[mask.length];
        List<Candidate> found=new ArrayList<>();
        for(int start=0;start<mask.length;start++) {
            if(!mask[start]||seen[start]) continue;
            int head=0,tail=0;
            queue[tail++]=start; seen[start]=true;
            int minX=WIDTH,minY=height,maxX=-1,maxY=-1,count=0;
            double sx=0,sy=0,sxx=0,syy=0,sxy=0;
            while(head<tail) {
                int p=queue[head++],x=p%WIDTH,y=p/WIDTH;
                count++; sx+=x; sy+=y; sxx+=(double)x*x; syy+=(double)y*y; sxy+=(double)x*y;
                minX=Math.min(minX,x); maxX=Math.max(maxX,x);
                minY=Math.min(minY,y); maxY=Math.max(maxY,y);
                for(int dy=-1;dy<=1;dy++) for(int dx=-1;dx<=1;dx++) {
                    if(dx==0&&dy==0) continue;
                    int nx=x+dx,ny=y+dy;
                    if(nx<1||nx>=WIDTH-1||ny<1||ny>=height-1) continue;
                    int np=ny*WIDTH+nx;
                    if(mask[np]&&!seen[np]) { seen[np]=true; queue[tail++]=np; }
                }
            }
            int bw=maxX-minX+1,bh=maxY-minY+1;
            int longest=Math.max(bw,bh),shortest=Math.max(1,Math.min(bw,bh));
            // Broad enough for angled/partly occluded swords, but reject large blobs.
            if(count<5||count>1400||longest<5||longest>88) continue;
            double mx=sx/count,my=sy/count;
            double xx=sxx/count-mx*mx,yy=syy/count-my*my,xy=sxy/count-mx*my;
            double trace=xx+yy;
            double disc=Math.sqrt(Math.max(0,(xx-yy)*(xx-yy)+4*xy*xy));
            double major=(trace+disc)/2.0,minor=Math.max(0.08,(trace-disc)/2.0);
            double elongation=major/minor;
            double aspect=(double)longest/shortest;
            if(aspect<1.45||elongation<1.8) continue;
            double angle=Math.toDegrees(0.5*Math.atan2(2*xy,xx-yy));
            // Score favors elongated coherent marks, not simply the largest effect.
            double score=Math.sqrt(count)*Math.min(10.0,Math.sqrt(elongation))*Math.min(3.0,aspect);
            found.add(new Candidate((float)mx,(float)my,(float)angle,
                minX,minY,maxX,maxY,count,score));
        }
        Collections.sort(found,new Comparator<Candidate>() {
            @Override public int compare(Candidate a,Candidate b) {
                return Double.compare(b.score,a.score);
            }
        });
        List<Candidate> result=new ArrayList<>();
        for(Candidate c:found) {
            boolean duplicate=false;
            for(Candidate k:result) {
                if(Math.hypot(c.centerX-k.centerX,c.centerY-k.centerY)<18) {
                    duplicate=true; break;
                }
            }
            if(!duplicate) result.add(c);
            if(result.size()==16) break;
        }
        return result;
    }
}
