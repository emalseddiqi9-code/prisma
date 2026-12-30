package de.prisma;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** Hintergrund-Effekte der Themes. Alles zustandslos und von der Zeit abhängig. */
final class Effects {

    private static final char[] MATRIX_CHARS = "01<>/{}[]$#ABCDEF".toCharArray();

    private Effects() {
    }

    static void draw(GuiGraphics g, Font font, Theme.Effect e, int x, int y, int w, int h,
                     float t, int c1, int c2, float m) {
        switch (e) {
            case MOTES -> motes(g, x, y, w, h, t, c1, m);
            case MATRIX -> matrix(g, font, x, y, w, h, t, c1, Ui.text, m);
            case BUBBLES -> bubbles(g, x, y, w, h, t, c1, c2, m);
            case EMBERS -> embers(g, x, y, w, h, t, c1, c2, m);
            case STARS -> stars(g, x, y, w, h, t, c1, c2, m);
            case PETALS -> petals(g, x, y, w, h, t, c1, c2, m);
        }
    }

    private static void dot(GuiGraphics g, float px, float py, int s, int color) {
        int ix = (int) px;
        int iy = (int) py;
        g.fill(ix, iy, ix + s, iy + s, color);
    }

    private static void motes(GuiGraphics g, int x, int y, int w, int h, float t, int c1, float m) {
        g.fillGradient(x, y, x + w, y + h / 2, Draw.alpha(c1, 0.12f * m), Draw.withAlpha(c1, 0f));
        for (int i = 0; i < 34; i++) {
            float sx = Draw.rnd(i, 1) * w;
            float sp = 6f + Draw.rnd(i, 2) * 10f;
            float py = h - ((t * sp + Draw.rnd(i, 3) * h) % h);
            float pulse = 0.5f + 0.5f * (float) Math.sin(t * 2f + Draw.rnd(i, 4) * 6.28f);
            float sway = (float) Math.sin(t * 0.8f + i) * 4f;
            int size = Draw.rnd(i, 5) > 0.72f ? 2 : 1;
            dot(g, x + sx + sway, y + py, size, Draw.alpha(c1, (0.25f + 0.6f * pulse) * m));
        }
    }

    private static void matrix(GuiGraphics g, Font font, int x, int y, int w, int h,
                               float t, int c1, int head, float m) {
        int step = 12;
        int cols = w / step;
        for (int c = 0; c < cols; c++) {
            float speed = 30f + Draw.rnd(c, 1) * 50f;
            float headY = ((t * speed + Draw.rnd(c, 2) * h * 2f) % (h + 70f)) - 30f;
            for (int j = 0; j < 8; j++) {
                float yy = headY - j * 9f;
                if (yy < -9f || yy > h) {
                    continue;
                }
                int seed = c * 31 + j + (int) (t * (3f + Draw.rnd(c, 3) * 4f));
                char ch = MATRIX_CHARS[(int) (Draw.rnd(seed, 7) * MATRIX_CHARS.length) % MATRIX_CHARS.length];
                float fade = 1f - j / 8f;
                int color = j == 0 ? Draw.alpha(head, 0.95f * m) : Draw.alpha(c1, fade * 0.8f * m);
                g.drawString(font, String.valueOf(ch), x + c * step + 2, y + (int) yy, color, false);
            }
        }
        for (int yy = 0; yy < h; yy += 3) {
            g.fill(x, y + yy, x + w, y + yy + 1, Draw.withAlpha(0x000000, 0.07f * m));
        }
    }

    private static void bubbles(GuiGraphics g, int x, int y, int w, int h, float t, int c1, int c2, float m) {
        for (int xx = 0; xx < w; xx += 2) {
            int yw = h - 18 + (int) (Math.sin(xx * 0.05f + t * 1.6f) * 3f);
            g.fill(x + xx, y + yw, x + xx + 2, y + h, Draw.alpha(c1, 0.10f * m));
            int yw2 = h - 12 + (int) (Math.sin(xx * 0.07f - t * 1.2f + 1.5f) * 3f);
            g.fill(x + xx, y + yw2, x + xx + 2, y + h, Draw.alpha(c2, 0.08f * m));
        }
        for (int i = 0; i < 18; i++) {
            float sx = Draw.rnd(i, 1) * w + (float) Math.sin(t + i) * 3f;
            float sp = 8f + Draw.rnd(i, 2) * 14f;
            float py = h - ((t * sp + Draw.rnd(i, 3) * h) % h);
            int s = 3 + (int) (Draw.rnd(i, 4) * 3f);
            int col = Draw.alpha(c2, 0.55f * m);
            int ix = (int) (x + sx);
            int iy = (int) (y + py);
            g.fill(ix + 1, iy, ix + s - 1, iy + 1, col);
            g.fill(ix + 1, iy + s - 1, ix + s - 1, iy + s, col);
            g.fill(ix, iy + 1, ix + 1, iy + s - 1, col);
            g.fill(ix + s - 1, iy + 1, ix + s, iy + s - 1, col);
        }
    }

    private static void embers(GuiGraphics g, int x, int y, int w, int h, float t, int c1, int c2, float m) {
        g.fillGradient(x, y + h - 70, x + w, y + h, Draw.withAlpha(c1, 0f), Draw.alpha(c1, 0.22f * m));
        for (int i = 0; i < 38; i++) {
            float sx = Draw.rnd(i, 1) * w + (float) Math.sin(t * 2f + i) * 5f;
            float sp = 18f + Draw.rnd(i, 2) * 30f;
            float travel = (t * sp + Draw.rnd(i, 3) * h) % h;
            float py = h - travel;
            float frac = travel / h;
            int col = Draw.lerp(c2, c1, frac);
            int size = Draw.rnd(i, 4) > 0.7f ? 2 : 1;
            dot(g, x + sx, y + py, size, Draw.alpha(col, (1f - frac) * 0.95f * m));
        }
    }

    private static void stars(GuiGraphics g, int x, int y, int w, int h, float t, int c1, int c2, float m) {
        g.fillGradient(x, y + h / 2, x + w, y + h, Draw.withAlpha(c1, 0f), Draw.alpha(c1, 0.14f * m));
        for (int i = 0; i < 46; i++) {
            float sx = Draw.rnd(i, 1) * w;
            float sy = Draw.rnd(i, 2) * h;
            float tw = 0.5f + 0.5f * (float) Math.sin(t * (1f + Draw.rnd(i, 3) * 2f) + i);
            int col = Draw.rnd(i, 4) > 0.8f ? c2 : 0xFFFFFFFF;
            dot(g, x + sx, y + sy, Draw.rnd(i, 5) > 0.85f ? 2 : 1, Draw.alpha(col, (0.25f + 0.7f * tw) * m));
        }
        float cycle = t % 5f;
        if (cycle < 0.8f) {
            float prog = cycle / 0.8f;
            float hx = w * 0.9f - prog * w * 0.7f;
            float hy = 10f + prog * h * 0.5f;
            for (int k = 0; k < 12; k++) {
                dot(g, x + hx + k * 3f, y + hy - k * 1.8f, 1, Draw.alpha(0xFFFFFFFF, (1f - k / 12f) * 0.9f * m));
            }
        }
    }

    private static void petals(GuiGraphics g, int x, int y, int w, int h, float t, int c1, int c2, float m) {
        for (int i = 0; i < 24; i++) {
            float sp = 12f + Draw.rnd(i, 2) * 12f;
            float py = ((t * sp + Draw.rnd(i, 3) * h) % (h + 10f)) - 5f;
            float px = Draw.rnd(i, 1) * w + (float) Math.sin(t * 0.9f + i) * 14f;
            int col = Draw.alpha(Draw.lerp(c1, c2, Draw.rnd(i, 4)), 0.75f * m);
            int ix = (int) (x + px);
            int iy = (int) (y + py);
            g.fill(ix, iy, ix + 3, iy + 2, col);
            g.fill(ix + 1, iy + 2, ix + 3, iy + 3, col);
        }
    }
}
