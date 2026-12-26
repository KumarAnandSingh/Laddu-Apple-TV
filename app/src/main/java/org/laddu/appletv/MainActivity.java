package org.laddu.appletv;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextClock;
import android.widget.TextView;

public final class MainActivity extends Activity {
    private Gallery gallery;
    private FrameLayout chrome;
    private AppDock dock;
    private boolean resumed, idle;
    private int wakeKey = KeyEvent.KEYCODE_UNKNOWN;
    private boolean wakeTouch;
    private final Runnable resumeRotation = this::resumeArt;
    private final Runnable hide = () -> {
        idle = true;
        chrome.animate().alpha(0).setDuration(450).start();
        chrome.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        gallery.pause();
        chrome.postDelayed(resumeRotation,65000);
    };

    private void resumeArt() {
        if (resumed && idle) gallery.play();
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        FrameLayout scene = new FrameLayout(this);
        gallery = new Gallery(this);
        scene.addView(gallery,-1,-1);
        scene.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob) -> {
            if (r<=l || b<=t || (r-l==or-ol && b-t==ob-ot)) return;
            if (dock != null) {
                dock.close();
                chrome.removeCallbacks(hide);
                chrome.removeCallbacks(resumeRotation);
                scene.removeView(chrome);
            }
            int w = r-l, h = b-t;
            DockLayout d = new DockLayout(w,h);
            chrome = new FrameLayout(this);
            chrome.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
            chrome.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{0x740a101c,0x100a101c,0xd90a101c}));
            scene.addView(chrome,-1,-1);
            TextClock time = new TextClock(this);
            time.setFormat12Hour("h:mm a");
            time.setFormat24Hour("HH:mm");
            place(time,w,Math.round(h*.08f),76*d.unit);
            TextClock date = new TextClock(this);
            date.setFormat12Hour("EEE, MMM d");
            date.setFormat24Hour("EEE, MMM d");
            place(date,w,Math.round(h*.08f+101*d.unit),31*d.unit);
            TextView title = new TextView(this);
            title.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
            place(title,w,Math.round(h*.59f),62*d.unit);
            dock = new AppDock(this);
            dock.configure(d,title);
            FrameLayout.LayoutParams bounds = new FrameLayout.LayoutParams(w-2*d.left,d.height);
            bounds.leftMargin = d.left;
            bounds.topMargin = d.top;
            chrome.addView(dock,bounds);
            if (resumed) {
                dock.refresh();
                resetIdle();
            }
        });
        setContentView(scene);
    }

    private void place(TextView text, int width, int top, float size) {
        text.setTextSize(TypedValue.COMPLEX_UNIT_PX,size);
        text.setTextColor(0xffffffff);
        text.setSingleLine();
        text.setEllipsize(TextUtils.TruncateAt.END);
        text.setShadowLayer(size*.12f,0,size*.04f,0x990a101c);
        FrameLayout.LayoutParams bounds = new FrameLayout.LayoutParams(Math.round(width*.86f),-2);
        bounds.leftMargin = Math.round(width*.07f);
        bounds.topMargin = top;
        chrome.addView(text,bounds);
    }

    private void resetIdle() {
        if (!resumed || chrome == null) return;
        if (idle) {
            chrome.removeCallbacks(resumeRotation);
            idle = false;
            chrome.animate().alpha(1).setDuration(180).start();
            chrome.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
            gallery.play();
        }
        chrome.removeCallbacks(hide);
        chrome.postDelayed(hide,20000);
    }

    @Override protected void onResume() {
        super.onResume();
        resumed = true;
        gallery.play();
        if (dock != null) dock.refresh();
        resetIdle();
    }

    @Override protected void onPause() {
        resumed = false;
        wakeKey = KeyEvent.KEYCODE_UNKNOWN;
        wakeTouch = false;
        if (chrome != null) {
            chrome.removeCallbacks(hide);
            chrome.removeCallbacks(resumeRotation);
        }
        gallery.pause();
        super.onPause();
    }

    @Override protected void onDestroy() {
        if (dock != null) dock.close();
        gallery.close();
        super.onDestroy();
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        resetIdle();
    }

    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        int code = event.getKeyCode();
        boolean down = event.getAction()==KeyEvent.ACTION_DOWN;
        if (down && event.getRepeatCount()==0) wakeKey = KeyEvent.KEYCODE_UNKNOWN;
        if (down && idle && (KeyEvent.isGamepadButton(code) || code==KeyEvent.KEYCODE_ENTER ||
                code==KeyEvent.KEYCODE_BACK || (code>=KeyEvent.KEYCODE_DPAD_UP && code<=KeyEvent.KEYCODE_DPAD_CENTER))) {
            wakeKey = code;
        }
        if (down) resetIdle();
        if (wakeKey!=KeyEvent.KEYCODE_UNKNOWN && wakeKey==code) {
            if (!down) wakeKey = KeyEvent.KEYCODE_UNKNOWN;
            return true;
        }
        if (down && dock!=null) {
            if (code==KeyEvent.KEYCODE_DPAD_LEFT) return dock.move(-1);
            if (code==KeyEvent.KEYCODE_DPAD_RIGHT) return dock.move(1);
        }
        return super.dispatchKeyEvent(event);
    }

    @Override public boolean dispatchTouchEvent(MotionEvent event) {
        if (event.getActionMasked()==MotionEvent.ACTION_DOWN) wakeTouch = idle;
        resetIdle();
        return wakeTouch || super.dispatchTouchEvent(event);
    }
}
