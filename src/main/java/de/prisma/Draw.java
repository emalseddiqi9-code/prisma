package de.prisma;

import net.minecraft.client.gui.GuiGraphics;

/** Kleine Zeichen-Helfer: Farben, abgerundete Rechtecke. */
final class Draw {

    private Draw() {
    }

    static float clamp01(float v) {
        return v < 0f ? 0f : Math.min(v, 1f);
    }

    /** Multipliziert die vorhandene Alpha-Stufe einer ARGB-Farbe. */
    static int alpha(int argb, float mul) {
        int a = (int) (((argb >>> 24) & 0xFF) * clamp01(mul));
        return (a << 24) | (argb & 0xFFFFFF);
    }

    /** Setzt eine feste Alpha-Stufe (0..1) auf eine RGB-Farbe. */
    static int withAlpha(int rgb, float a) {
        return ((int) (clamp01(a) * 255f) << 24) | (rgb & 0xFFFFFF);
    }

    static int lerp(int a, int b, float t) {
        t = clamp01(t);
        int aa = (int) Math.round(((a >>> 24) & 0xFF) + (((b >>> 24) & 0xFF) - ((a >>> 24) & 0xFF)) * t);
        int ar = (int) Math.round(((a >> 16) & 0xFF) + (((b >> 16) & 0xFF) - ((a >> 16) & 0xFF)) * t);
        int ag = (int) Math.round(((a >> 8) & 0xFF) + (((b >> 8) & 0xFF) - ((a >> 8) & 0xFF)) * t);
        int ab = (int) Math.round((a & 0xFF) + ((b & 0xFF) - (a & 0xFF)) * t);
        return (aa << 24) | (ar << 16) | (ag << 8) | ab;
    }

    private static int inset(int i, int r) {
        double dy = r - i - 0.5;
        return r - (int) Math.round(Math.sqrt(Math.max(0.0, r * r - dy * dy)));
    }

    static void round(GuiGraphics g, int x, int y, int w, int h, int r, int c) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        if (r == 0) {
            g.fill(x, y, x + w, y + h, c);
            return;
        }
        for (int i = 0; i < r; i++) {
            int in = inset(i, r);
            g.fill(x + in, y + i, x + w - in, y + i + 1, c);
            g.fill(x + in, y + h - 1 - i, x + w - in, y + h - i, c);
        }
        g.fill(x, y + r, x + w, y + h - r, c);
    }

    static void roundGradient(GuiGraphics g, int x, int y, int w, int h, int r, int top, int bottom) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        for (int row = 0; row < h; row++) {
            int in = 0;
            if (row < r) {
                in = inset(row, r);
            } else if (row >= h - r) {
                in = inset(h - 1 - row, r);
            }
            int c = lerp(top, bottom, h <= 1 ? 0f : row / (float) (h - 1));
            g.fill(x + in, y + row, x + w - in, y + row + 1, c);
        }
    }

    /** Pseudo-Zufall 0..1, abhängig von i und salt (zustandslos). */
    static float rnd(int i, int salt) {
        int h = i * 374761393 + salt * 668265263;
        h = (h ^ (h >>> 13)) * 1274126177;
        h ^= h >>> 16;
        return (h & 0x7FFFFFFF) / (float) 0x7FFFFFFF;
    }
}
