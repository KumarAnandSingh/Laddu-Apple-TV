package org.laddu.appletv;

final class PhotoSize {
    static int sample(int width, int height) {
        int edge = Math.max(width, height);
        if (Math.min(width,height) <= 0 || edge > 16384 || (long) width * height > 64000000) return 0;
        int scale = 1;
        while (edge > 1920 * scale) scale *= 2;
        return scale;
    }
}
