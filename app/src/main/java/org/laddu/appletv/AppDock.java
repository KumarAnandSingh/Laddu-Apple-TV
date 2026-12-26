package org.laddu.appletv;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import java.text.Collator;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

final class AppDock extends FrameLayout {
    private final ExecutorService loader = Executors.newSingleThreadExecutor();
    private final BannerArt banners;
    private DockLayout d;
    private TextView title;
    private final FrameLayout row;
    private Future<?> job;
    private String selected;
    private int generation;

    AppDock(Context context) {
        super(context);
        banners=new BannerArt(context,loader);
        setLayoutDirection(LAYOUT_DIRECTION_LTR);
        row = new FrameLayout(context);
        row.setClipChildren(false);
        addView(row, -1, -1);
    }

    void configure(DockLayout layout, TextView name) {
        d = layout;
        title = name;
        setBackground(surface(40, 0xaa131b29, false));
    }

    private GradientDrawable surface(int radius, int color, boolean outline) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(d.unit * radius);
        bg.setColor(color);
        if (outline) bg.setStroke(Math.max(1, Math.round(4*d.unit)), 0xffffffff);
        return bg;
    }

    void refresh() {
        int token = ++generation;
        if (job != null) job.cancel(true);
        job = loader.submit(() -> {
            PackageManager pm = getContext().getPackageManager();
            HashSet<String> seen = new HashSet<>();
            seen.add(getContext().getPackageName());
            ArrayList<ResolveInfo> apps = new ArrayList<>();
            for (String category : new String[]{Intent.CATEGORY_LEANBACK_LAUNCHER,Intent.CATEGORY_LAUNCHER}) {
                Intent request = new Intent(Intent.ACTION_MAIN).addCategory(category);
                for (ResolveInfo info : pm.queryIntentActivities(request, 0)) {
                    if (info.activityInfo.exported && seen.add(info.activityInfo.packageName)) {
                        info.nonLocalizedLabel = info.loadLabel(pm).toString();
                        apps.add(info);
                    }
                }
            }
            Collator order = Collator.getInstance();
            apps.sort((a,b) -> order.compare(a.nonLocalizedLabel.toString(), b.nonLocalizedLabel.toString()));
            post(() -> {
                if (token == generation) display(apps);
            });
            int size = Math.min(160, Math.max(48, Math.round(d.unit * 100)));
            for (int i=0; i<apps.size(); i++) {
                if (Thread.currentThread().isInterrupted()) return;
                int position = i;
                try {
                    Drawable icon = apps.get(i).loadIcon(pm);
                    Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
                    icon.setBounds(0,0,size,size);
                    icon.draw(new Canvas(bitmap));
                    post(() -> {
                        if (token == generation) {
                            FrameLayout item = (FrameLayout) row.getChildAt(position);
                            ((ImageView) item.getChildAt(2)).setImageBitmap(bitmap);
                        }
                    });
                } catch (RuntimeException ignored) {
                    // Some vendor drawables require hardware rendering. Keep the label.
                }
            }
        });
    }

    private void display(ArrayList<ResolveInfo> apps) {
        row.removeAllViews();
        row.getLayoutParams().width = Math.max(apps.size(),d.columns)*d.slot;
        int initial = 0;
        for (int i=0; i<apps.size(); i++) {
            ResolveInfo info = apps.get(i);
            String pkg = info.activityInfo.packageName;
            if (pkg.equals(selected)) initial = i;
            FrameLayout item = new FrameLayout(getContext());
            item.setBackground(surface(26, 0xcc303b4b, false));
            item.setClipToOutline(true);
            ImageView backdrop=new ImageView(getContext());
            backdrop.setScaleType(ImageView.ScaleType.CENTER_CROP);
            item.addView(backdrop,-1,-1);
            banners.apply(backdrop,pkg);
            View shade=new View(getContext());
            shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{0x080d1620,0x280d1620,0xe80b1019}));
            item.addView(shade,-1,-1);
            item.setOnLongClickListener(view->{
                banners.choose(backdrop,pkg,info.nonLocalizedLabel);
                return true;
            });
            item.setFocusable(true);
            item.setContentDescription(info.nonLocalizedLabel);
            FrameLayout.LayoutParams icon = new LayoutParams(Math.round(90*d.unit),Math.round(90*d.unit),Gravity.CENTER_HORIZONTAL);
            icon.topMargin = Math.round(17*d.unit);
            item.addView(new ImageView(getContext()),icon);
            TextView label = new TextView(getContext());
            label.setGravity(Gravity.CENTER);
            label.setText(info.nonLocalizedLabel);
            label.setTextSize(TypedValue.COMPLEX_UNIT_PX,26*d.unit);
            label.setShadowLayer(4,0,2,0xff101420);
            label.setTextColor(0xffffffff);
            label.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
            label.setSingleLine();
            label.setEllipsize(TextUtils.TruncateAt.END);
            label.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            item.addView(label,new LayoutParams(Math.round(d.tileWidth*.9f),Math.round(56*d.unit),Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL));
            item.setOnClickListener(v -> {
                try {
                    getContext().startActivity(Intent.makeMainActivity(new ComponentName(pkg,info.activityInfo.name)));
                } catch (RuntimeException e) {
                    Toast.makeText(getContext(),R.string.launch_failed,Toast.LENGTH_SHORT).show();
                    refresh();
                }
            });
            int position = i;
            item.setOnFocusChangeListener((v,focus) -> {
                if (focus) {
                    selected = pkg;
                    title.setText(info.nonLocalizedLabel);
                    row.animate().translationX(-d.offset(position, apps.size())).setDuration(180).start();
                }
                item.setForeground(focus ? surface(26,0x08ffffff,true) : null);
                float scale = focus ? 1.16f : 1f;
                v.animate().scaleX(scale).scaleY(scale).setDuration(235)
                        .setInterpolator(new OvershootInterpolator(1.3f)).start();
            });
            LayoutParams bounds = new LayoutParams(d.tileWidth,d.tileHeight,Gravity.CENTER_VERTICAL);
            bounds.leftMargin = i*d.slot + (d.slot-d.tileWidth)/2;
            row.addView(item,bounds);
        }
        if (apps.isEmpty()) title.setText(R.string.no_apps);
        else {
            row.animate().cancel();
            row.setTranslationX(-d.offset(initial,apps.size()));
            row.getChildAt(initial).requestFocus();
        }
    }

    boolean move(int delta) {
        int i = row.indexOfChild(row.getFocusedChild());
        View target = row.getChildAt(i<0 ? 0 : i+delta);
        if (target != null) target.requestFocus();
        return true;
    }

    void close() {
        generation++;
        loader.shutdownNow();
    }
}
