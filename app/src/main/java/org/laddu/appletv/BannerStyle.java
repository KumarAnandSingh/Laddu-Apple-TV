package org.laddu.appletv;

import java.util.Locale;

final class BannerStyle {
    static int resolve(String packageName,int choice) {
        if(choice==-1) return 0;
        if(choice>=1 && choice<=8) return choice;
        String name=packageName.toLowerCase(Locale.ROOT);
        if(name.contains("stremio")) return 8;
        if(name.contains("nuvio")) return 7;
        if(name.contains("youtube") || name.contains("tizentube")) return 2;
        if(name.contains("music")) return 1;
        return Math.floorMod(name.hashCode(),8)+1;
    }
}
