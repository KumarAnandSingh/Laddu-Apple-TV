package org.laddu.appletv;

final class DockLayout {
    final int columns, left, top, height, slot, tileWidth, tileHeight;
    final float unit;

    DockLayout(int w, int h) {
        unit = Math.min(h / 1080f, w / 960f);
        left = Math.round(w * .055f);
        top = Math.round(h * .72f);
        height = Math.round(216 * unit);
        columns = Math.max(2, Math.min(9, Math.round((w - 2 * left) / (285 * unit))));
        slot = (w - 2 * left) / columns;
        tileWidth = Math.round(slot * .83f);
        tileHeight = Math.round(166 * unit);
    }

    int offset(int selected, int count) {
        return Math.max(0, Math.min(selected - columns/2, count - columns)) * slot;
    }
}
