package org.laddu.appletv;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.ImageView;
import java.io.InputStream;
import java.io.IOException;
import java.util.concurrent.ExecutorService;

final class BannerArt {
    private final SharedPreferences choices;
    private final Bitmap[] paintings=new Bitmap[9];
    private final ExecutorService worker;

    BannerArt(Context context,ExecutorService worker) {
        choices=context.getSharedPreferences("banners",Context.MODE_PRIVATE);
        this.worker=worker;
    }

    void apply(ImageView backdrop,String pkg) {
        int style=BannerStyle.resolve(pkg,choices.getInt(pkg,0));
        backdrop.setTag(style);
        if(style==0) { backdrop.setImageDrawable(null); return; }
        worker.execute(()->{
            if(paintings[style]==null) {
                try(InputStream input=backdrop.getContext().getAssets().open("gallery/0"+style+".jpg")) {
                    BitmapFactory.Options options=new BitmapFactory.Options();
                    options.inSampleSize=4;
                    options.inPreferredConfig=Bitmap.Config.RGB_565;
                    paintings[style]=BitmapFactory.decodeStream(input,null,options);
                } catch(IOException unavailable) { return; }
            }
            Bitmap art=paintings[style];
            backdrop.post(()->{
                if(Integer.valueOf(style).equals(backdrop.getTag())) backdrop.setImageBitmap(art);
            });
        });
    }

    void choose(ImageView backdrop,String pkg,CharSequence title) {
        int choice=choices.getInt(pkg,0);
        new AlertDialog.Builder(backdrop.getContext()).setTitle(title)
                .setSingleChoiceItems(R.array.banner_choices,choice+1,(dialog,which)->{
                    if(which==1) choices.edit().remove(pkg).apply();
                    else choices.edit().putInt(pkg,which-1).apply();
                    apply(backdrop,pkg);
                    dialog.dismiss();
                }).show();
    }
}
