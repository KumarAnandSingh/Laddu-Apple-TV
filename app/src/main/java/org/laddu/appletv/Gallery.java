package org.laddu.appletv;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.FrameLayout;
import android.widget.ImageView;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class Gallery extends FrameLayout {
    private final ExecutorService loader = Executors.newSingleThreadExecutor();
    private final Runnable rotate = this::next;
    private final SharedPreferences settings, starts;
    private ImageView current;
    private String visible, shownMode;
    private boolean active, first = true;
    private volatile int generation;

    Gallery(Context context) {
        super(context);
        setBackgroundColor(0xff162437);
        settings = context.getSharedPreferences("gallery",Context.MODE_PRIVATE);
        starts = context.getSharedPreferences("gallery_starts",Context.MODE_PRIVATE);
    }

    private String mode() {
        return settings.getBoolean("guest",false) ? "Art" : settings.getString("album","Auto");
    }

    void play() {
        if (active) return;
        active = true;
        if (!mode().equals(shownMode)) reload();
        else if (current == null || ("Auto".equals(shownMode)
                && !ArtCatalog.paths("Auto",LocalDateTime.now(),Collections.emptyList()).contains(visible))) next();
        else postDelayed(rotate,60000);
    }

    void reload() {
        generation++;
        removeCallbacks(rotate);
        if ("Photos".equals(shownMode)) {
            removeAllViews();
            current = null;
            visible = null;
        }
        if (active) next();
    }

    void pause() {
        active = false;
        generation++;
        removeCallbacks(rotate);
    }

    void close() {
        pause();
        loader.shutdownNow();
    }

    private void next() {
        if (!active) return;
        int token = ++generation;
        String album = mode();
        boolean startup = first;
        String last = visible;
        loader.execute(() -> {
            String[] files = "Photos".equals(album)
                    ? new File(getContext().getFilesDir(),"photos").list((dir,name) -> name.endsWith(".jpg")) : null;
            if (files != null) Arrays.sort(files);
            List<String> paths = ArtCatalog.paths(album,LocalDateTime.now(),
                    files == null ? Collections.emptyList() : Arrays.asList(files));
            if (startup) {
                Map<String,Long> history = new HashMap<>();
                for (String path : paths) history.put(path,starts.getLong(path,0));
                ArtCatalog.rank(paths,history,System.currentTimeMillis());
            } else if (paths.contains(last)) {
                Collections.rotate(paths,-paths.indexOf(last)-1);
            }
            paths.add("gallery/01.jpg");
            for (String path : paths) {
                if (generation != token) return;
                if (path.equals(last)) break;
                boolean photo = path.startsWith("photos/");
                try (InputStream input = photo ? new FileInputStream(new File(getContext().getFilesDir(),path))
                        : getResources().getAssets().open(path)) {
                    BitmapFactory.Options options = new BitmapFactory.Options();
                    options.inPreferredConfig = Bitmap.Config.RGB_565;
                    Bitmap image = BitmapFactory.decodeStream(input,null,options);
                    if (image == null) continue;
                    post(() -> {
                        if (generation != token || !album.equals(mode())) {
                            image.recycle();
                            if (generation == token) reload();
                            return;
                        }
                        show(image,path,album);
                    });
                    return;
                } catch (IOException | RuntimeException ignored) {
                    // A photo can disappear while the decoder is opening it.
                }
            }
            post(() -> {
                if (token == generation) postDelayed(rotate,60000);
            });
        });
    }

    private void show(Bitmap image,String path,String album) {
        if (first) {
            first = false;
            long now = System.currentTimeMillis();
            SharedPreferences.Editor update = starts.edit();
            for (String key : starts.getAll().keySet()) {
                long stamp = starts.getLong(key,0);
                if (stamp <= now-ArtCatalog.WEEK || stamp > now) update.remove(key);
            }
            update.putLong(path,now).apply();
        }
        visible = path;
        shownMode = album;
        ImageView previous = current;
        current = new ImageView(getContext());
        current.setScaleType(path.startsWith("photos/") ? ImageView.ScaleType.FIT_CENTER : ImageView.ScaleType.CENTER_CROP);
        current.setImageBitmap(image);
        addView(current,-1,-1);
        if (previous != null) {
            current.setAlpha(0f);
            current.animate().alpha(1).setDuration(950).withEndAction(() -> removeView(previous)).start();
        }
        postDelayed(rotate,60000);
    }
}
