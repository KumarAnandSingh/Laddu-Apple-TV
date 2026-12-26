package org.laddu.appletv;

import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageDecoder;
import android.os.Build;
import android.net.Uri;
import java.io.*;
import java.util.UUID;

final class PhotoStore {
    private final File folder;
    private final ContentResolver resolver;
    PhotoStore(Context context) {
        folder = new File(context.getFilesDir(), "photos");
        resolver = context.getContentResolver();
    }

    private File[] photos() {
        File[] found = folder.listFiles((dir,name) -> name.endsWith(".jpg"));
        return found == null ? new File[0] : found;
    }

    int count() { return photos().length; }

    boolean clear() {
        boolean ok = true;
        for (File photo : photos()) ok &= photo.delete();
        return ok;
    }

    boolean add(Uri uri) {
        if (!"content".equals(uri.getScheme()) || count() >= 24) return false;
        if (!folder.isDirectory() && !folder.mkdirs()) return false;
        File temp = new File(folder, UUID.randomUUID()+".tmp");
        Bitmap bitmap = null;
        try {
            if (Build.VERSION.SDK_INT >= 28) {
                bitmap=ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver,uri),(decoder,info,source)->{
                    int sample=PhotoSize.sample(info.getSize().getWidth(),info.getSize().getHeight());
                    if(sample==0) throw new IllegalArgumentException("Unsupported dimensions");
                    decoder.setTargetSampleSize(sample);
                    decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                });
            } else {
                BitmapFactory.Options options = new BitmapFactory.Options();
                try (InputStream in=resolver.openInputStream(uri)) {
                    if(in==null) return false;
                    ByteArrayOutputStream buffer=new ByteArrayOutputStream();
                    byte[] chunk=new byte[16384];
                    int read;
                    while((read=in.read(chunk))!=-1) {
                        if(buffer.size()+read>8*1024*1024) return false;
                        buffer.write(chunk,0,read);
                    }
                    byte[] data=buffer.toByteArray();
                    options.inJustDecodeBounds=true;
                    BitmapFactory.decodeByteArray(data,0,data.length,options);
                    options.inSampleSize=PhotoSize.sample(options.outWidth,options.outHeight);
                    if(options.inSampleSize==0) return false;
                    options.inJustDecodeBounds=false;
                    bitmap=BitmapFactory.decodeByteArray(data,0,data.length,options);
                    if(bitmap==null) return false;
                }
            }
            try (FileOutputStream out = new FileOutputStream(temp)) {
                if (!bitmap.compress(Bitmap.CompressFormat.JPEG,90,out)) return false;
            }
            return temp.renameTo(new File(folder,UUID.randomUUID()+".jpg"));
        } catch (IOException | RuntimeException error) {
            return false;
        } finally {
            if (bitmap != null) bitmap.recycle();
            if (temp.exists() && !temp.delete()) temp.deleteOnExit();
        }
    }
}
