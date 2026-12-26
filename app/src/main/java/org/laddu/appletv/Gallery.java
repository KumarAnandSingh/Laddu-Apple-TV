package org.laddu.appletv;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.FrameLayout;
import android.widget.ImageView;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class Gallery extends FrameLayout {
    private static final int COUNT = 8;
    private final ExecutorService loader = Executors.newSingleThreadExecutor();
    private final Runnable rotate = this::next;
    private ImageView current;
    private boolean active, loading;
    private int index;

    Gallery(Context context) {
        super(context);
        setBackgroundColor(0xff162437);
        index = (int) (System.currentTimeMillis() / 60000 % COUNT);
    }

    void play() {
        if (active) return;
        active = true;
        if (current == null) next();
        else postDelayed(rotate, 60000);
    }

    void pause() {
        active = false;
        removeCallbacks(rotate);
    }

    void close() {
        pause();
        loader.shutdownNow();
    }

    private void next() {
        if (!active || loading) return;
        loading = true;
        int start = index;
        loader.execute(() -> {
            for (int i = 0; i < COUNT && !Thread.currentThread().isInterrupted(); i++) {
                int candidate = (start + i) % COUNT;
                String file = String.format(Locale.ROOT, "gallery/%02d.jpg", candidate + 1);
                try (InputStream input = getResources().getAssets().open(file)) {
                    Bitmap image = BitmapFactory.decodeStream(input);
                    if (image != null) {
                        post(() -> show(image, candidate));
                        return;
                    }
                } catch (IOException ignored) {
                    // Keep the last frame visible if a custom build omits an image.
                }
            }
            post(() -> {
                loading = false;
                if (active) postDelayed(rotate, 60000);
            });
        });
    }

    private void show(Bitmap image, int candidate) {
        loading = false;
        if (!active) return;
        index = (candidate + 1) % COUNT;
        ImageView previous = current;
        current = new ImageView(getContext());
        current.setScaleType(ImageView.ScaleType.CENTER_CROP);
        current.setImageBitmap(image);
        addView(current, -1, -1);
        if (previous != null) {
            current.setAlpha(0f);
            current.animate().alpha(1).setDuration(950).withEndAction(() -> removeView(previous)).start();
        }
        postDelayed(rotate, 60000);
    }
}
