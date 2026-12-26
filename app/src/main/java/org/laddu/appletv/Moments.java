package org.laddu.appletv;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.View;
import java.time.ZonedDateTime;

final class Moments extends View {
    private static final int GOLD=0xffffda89, CREAM=0xfffff8e8, DARK=0xf01b2136;
    private static final int[] COLORS={0xffff7e86,0xff77e9d5,GOLD,0xff9bcbff};
    private final SharedPreferences prefs;
    private final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path shape=new Path();
    private final float[] sparks=new float[32*4];
    private final Runnable tick=this::update;
    private EventClock clock;
    private String occasion,heading,timer,year,reminder;
    private long start;
    private int dismissed;
    private boolean active,motion;
    private Shader sky;

    Moments(Context context) {
        super(context);
        prefs=context.getSharedPreferences("laddu",Context.MODE_PRIVATE);
        ink.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        ink.setTextAlign(Paint.Align.CENTER);
        ink.setStrokeCap(Paint.Cap.ROUND);
        for (int j=0;j<32;j++) {
            double angle=j*Math.PI/16;
            float r=(j%2==0 ? 1 : .66f);
            float x=(float)Math.cos(angle)*r,y=(float)Math.sin(angle)*r;
            sparks[4*j]=x*.82f;
            sparks[4*j+1]=y*.82f;
            sparks[4*j+2]=x;
            sparks[4*j+3]=y;
        }
    }

    void play() {
        pause();
        active=prefs.getBoolean("celebrations",true);
        motion=ValueAnimator.areAnimatorsEnabled();
        start=SystemClock.uptimeMillis();
        if (active) update();
    }

    void pause() {
        active=false;
        removeCallbacks(tick);
        setVisibility(INVISIBLE);
    }

    boolean isFullScreen() {
        return active && clock!=null && clock.full() && dismissed!=clock.year;
    }

    boolean dismiss() {
        if (!isFullScreen()) return false;
        dismissed=clock.year;
        removeCallbacks(tick);
        update();
        return true;
    }

    private void update() {
        ZonedDateTime now=ZonedDateTime.now();
        Birthdays nearest=Birthdays.next(now,prefs.getStringSet("birthdays",java.util.Collections.emptySet()));
        EventClock previous=clock;
        clock=new EventClock(now,nearest.date);
        if (clock.days==0 && (previous==null || previous.days!=0)) start=SystemClock.uptimeMillis();
        String name=nearest.names;
        occasion=clock.days==0 ? (name.isEmpty() ? "Happy Birthday!" : "Happy Birthday, "+name+"!")
                : (name.isEmpty() ? "Birthday" : name+"’s birthday")+" in "+clock.days+
                    (clock.days==1 ? " day" : " days");
        year=Integer.toString(clock.year);
        heading="New Year "+year;
        timer=clock.timeText();
        reminder=heading+"    "+timer;
        boolean show=isFullScreen() || clock.days>=0 || clock.seconds>0;
        setVisibility(show ? VISIBLE : INVISIBLE);
        if (show) invalidate();
        long interval=clock.seconds>0 || clock.fireworks ? 1000 : 60000;
        postDelayed(tick, interval-System.currentTimeMillis()%interval+5);
    }

    @Override protected void onSizeChanged(int w,int h,int oldWidth,int oldHeight) {
        if (h>0) sky=new LinearGradient(0,0,0,h,0xff0b122a,0xff19374b,Shader.TileMode.CLAMP);
    }

    @Override protected void onDraw(Canvas c) {
        if (!active || clock==null) return;
        boolean full=isFullScreen();
        if (full) {
            ink.setShader(sky);
            ink.setAlpha(255);
            c.drawRect(0,0,getWidth(),getHeight(),ink);
            ink.setShader(null);
        }
        float unit=Math.min(getHeight()/1080f,getWidth()/1300f);
        if (unit<=0) return;
        c.save();
        c.scale(unit,unit);
        float w=getWidth()/unit,h=getHeight()/unit;
        float t=motion ? (SystemClock.uptimeMillis()-start)/1000f : 1.6f;
        if (full) {
            if (clock.fireworks) {
                for (int i=0;i<8;i++) burst(c,w,h,t,i);
                text(c,"Happy New Year!",w/2,h*.38f,110,w*.84f,CREAM);
                text(c,year,w/2,h*.58f,266,w*.77f,GOLD);
            } else {
                text(c,heading,w/2,h*.23f,76,w*.8f,GOLD);
                text(c,timer,w/2,h*.505f,374,w*.84f,CREAM);
                ink.setColor(0x443acac8);
                c.drawRoundRect(w*.22f,h*.75f,w*.78f,h*.75f+10,5,5,ink);
                ink.setColor(GOLD);
                c.drawRoundRect(w*.22f,h*.75f,w*(.22f+.56f*(301-clock.seconds)/300),h*.75f+10,5,5,ink);
            }
            text(c,"Press Back to return to your apps",w/2,h*.88f,32,w*.8f,CREAM);
        } else {
            if (clock.seconds>0) chip(c,reminder,w*.93f,h*.18f);
            if (clock.days>0) chip(c,occasion,w*.93f,h*.18f+(clock.seconds>0 ? 98 : 0));
            if (clock.days==0) birthday(c,w,h,t);
        }
        c.restore();
        if (motion && (full ? clock.fireworks : clock.days==0 && t<18)) postInvalidateDelayed(33);
    }

    private void text(Canvas c,String s,float x,float y,float size,float max,int color) {
        ink.setColor(color);
        ink.setTextSize(size);
        float width=ink.measureText(s);
        if (width>max) ink.setTextSize(size*max/width);
        c.drawText(s,x,y-(ink.ascent()+ink.descent())/2,ink);
    }

    private void chip(Canvas c,String s,float right,float top) {
        ink.setColor(DARK);
        ink.setTextSize(40);
        float width=Math.min(700,ink.measureText(s)+84);
        c.drawRoundRect(right-width,top,right,top+82,41,41,ink);
        text(c,s,right-width/2,top+41,40,width-60,GOLD);
    }

    private void birthday(Canvas c,float w,float h,float t) {
        t=Math.min(t,18);
        c.save();
        c.translate(w/2,.407f*h);
        ink.setColor(DARK);
        c.drawRoundRect(-446,-115,446,115,56,56,ink);
        for (int side=-1;side<=1;side+=2) {
            for (int j=0;j<2;j++) {
                float x=side*(405+72*j),y=(float)(-50+60*j+15*Math.sin(t*2+j+side));
                ink.setColor(CREAM);
                ink.setStrokeWidth(2);
                c.drawLine(x,y,x-side*14,110,ink);
                ink.setColor(COLORS[(side+1)+j]);
                c.drawOval(x-41,y-51,x+41,y+51,ink);
                ink.setColor(0x88ffffff);
                c.drawOval(x-26,y-34,x-16,y-13,ink);
            }
            popper(c,side,t);
        }
        text(c,occasion,0,45,57,560,CREAM);
        ink.setColor(GOLD);
        c.drawRoundRect(-72,-17,72,-10,4,4,ink);
        ink.setColor(0xfff48e82);
        c.drawRoundRect(-59,-72,59,-17,9,9,ink);
        ink.setColor(CREAM);
        c.drawRect(-59,-43,59,-36,ink);
        for (int j=-3;j<=3;j++) c.drawCircle(16*j,-68,11,ink);
        for (int j=-1;j<=1;j++) {
            int x=j*29;
            ink.setColor(COLORS[j+2]);
            c.drawRect(x-4,-103,x+4,-76,ink);
            ink.setColor(GOLD);
            c.drawOval(x-6,-124+(float)Math.sin(11*t+j)*3,x+6,-106,ink);
        }
        c.restore();
    }

    private void popper(Canvas c,int side,float t) {
        c.save();
        c.scale(side,1);
        c.translate(333,74);
        c.scale(-1,1);
        ink.setColor(GOLD);
        shape.reset();
        shape.moveTo(32,32);
        shape.lineTo(-30,-6);
        shape.lineTo(-6,-30);
        shape.close();
        c.drawPath(shape,ink);
        for (int i=0;i<18;i++) {
            float u=(t/2+i*.012f)%1;
            float x=-16-u*(25+47*(i%6)),y=-22-u*(300+39*(i%5))+405*u*u;
            ink.setColor(COLORS[i%4]);
            ink.setAlpha((int)(255*(1-u)));
            c.drawRect(x,y,x+6,y+12,ink);
        }
        c.restore();
    }

    private void burst(Canvas c,float w,float h,float t,int i) {
        float u=(t*.43f+i*.27f)%1;
        float x=w*(i%2==0 ? .13f+.064f*(i/2) : .87f-.064f*(i/2));
        float y=h*(.14f+.18f*((i*3)%4));
        ink.setColor(COLORS[(i+i/2)%4]);
        ink.setStrokeWidth(4);
        if (u<.25f) {
            float rise=h-(h-y)*u*4;
            c.drawLine(x,rise,x,rise+52,ink);
            return;
        }
        float f=(u-.25f)/.75f, radius=(165+i%3*27)*f*(2-f);
        ink.setAlpha((int)(255*(1-f)));
        c.save();
        c.translate(x,y+80*f*f);
        c.rotate(i*39);
        c.scale(radius,radius);
        ink.setStrokeWidth(4/Math.max(1,radius));
        c.drawLines(sparks,ink);
        c.restore();
    }
}
