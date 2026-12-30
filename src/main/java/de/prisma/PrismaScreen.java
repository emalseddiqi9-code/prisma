package de.prisma;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.HashMap;
import java.util.Map;

/** Das Prisma-Menü: Themes wählen, Module ein/aus. */
public final class PrismaScreen extends Screen {

    private static final int W = 400;
    private static final int H = 250;
    private static final int R = 12;
    private static final String[] TOGGLES = {"Totem-Zähler", "Potion-Timer", "Koordinaten", "Hintergrund-Effekte"};

    private final long openedAt = System.currentTimeMillis();
    private final Map<String, Float> anim = new HashMap<>();
    private long lastFrame = System.nanoTime();
    private int px;
    private int py;

    public PrismaScreen() {
        super(Component.literal("Prisma"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static boolean value(int i) {
        PrismaConfig c = PrismaConfig.get();
        return switch (i) {
            case 0 -> c.totem;
            case 1 -> c.potion;
            case 2 -> c.coords;
            default -> c.effects;
        };
    }

    private static void flip(int i) {
        PrismaConfig c = PrismaConfig.get();
        switch (i) {
            case 0 -> c.totem = !c.totem;
            case 1 -> c.potion = !c.potion;
            case 2 -> c.coords = !c.coords;
            default -> c.effects = !c.effects;
        }
        PrismaConfig.save();
    }

    private int chipX(int idx) {
        return px + 16 + (idx % 3) * 126;
    }

    private int chipY(int idx) {
        return py + 68 + (idx / 3) * 42;
    }

    private int toggleX(int i) {
        return px + 16 + (i % 2) * 189;
    }

    private int toggleY(int i) {
        return py + 172 + (i / 2) * 32;
    }

    private float step(String key, boolean target, float dt) {
        float goal = target ? 1f : 0f;
        float v = anim.getOrDefault(key, goal);
        v += (goal - v) * Math.min(1f, dt * 12f);
        anim.put(key, v);
        return v;
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        Ui.tick();
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - lastFrame) / 1_000_000_000f);
        lastFrame = now;

        float open = Draw.clamp01((System.currentTimeMillis() - openedAt) / 280f);
        float e = 1f - (1f - open) * (1f - open) * (1f - open);
        float time = (System.currentTimeMillis() - openedAt) / 1000f;
        PrismaConfig cfg = PrismaConfig.get();

        g.fill(0, 0, this.width, this.height, ((int) (0x99 * e) << 24));

        px = (this.width - W) / 2;
        py = (this.height - H) / 2 + (int) ((1f - e) * 18f);

        // Glow, Rand, Hintergrund
        for (int k = 4; k >= 1; k--) {
            Draw.round(g, px - k, py - k, W + 2 * k, H + 2 * k, R + k, Draw.alpha(Ui.accent, 0.035f * e));
        }
        Draw.round(g, px - 1, py - 1, W + 2, H + 2, R + 1, Draw.alpha(Ui.accent, 0.9f * e));
        Draw.roundGradient(g, px, py, W, H, R, Draw.alpha(Ui.bg1, e), Draw.alpha(Ui.bg2, e));

        if (cfg.effects) {
            g.enableScissor(px + 2, py + 2, px + W - 2, py + H - 2);
            Effects.draw(g, this.font, PrismaConfig.theme().effect, px, py, W, H, time, Ui.accent, Ui.accent2, e);
            g.disableScissor();
        }

        // Kopfzeile
        Component title = Component.literal("P R I S M A").withStyle(ChatFormatting.BOLD);
        g.drawString(this.font, title, px + 16, py + 16, Draw.alpha(Ui.accent, e), true);
        g.drawString(this.font, "Themes · HUD · Effekte", px + 16, py + 30, Draw.alpha(Ui.text, 0.55f * e), false);
        String themeName = PrismaConfig.theme().label;
        g.drawString(this.font, themeName, px + W - 16 - this.font.width(themeName), py + 16,
                Draw.alpha(Ui.accent2, e), true);
        g.fill(px + 16, py + 44, px + W - 16, py + 45, Draw.alpha(Ui.accent, 0.30f * e));

        // Theme-Auswahl
        g.drawString(this.font, "THEME", px + 16, py + 54, Draw.alpha(Ui.accent2, 0.9f * e), false);
        Theme[] themes = Theme.values();
        for (int i = 0; i < themes.length; i++) {
            Theme th = themes[i];
            int cx = chipX(i);
            int cy = chipY(i);
            boolean hover = inside(mx, my, cx, cy, 116, 34);
            boolean sel = cfg.theme == i;
            float h = step("c" + i, hover, dt);
            if (sel) {
                Draw.round(g, cx - 1, cy - 1, 118, 36, 9, Draw.alpha(Ui.accent, e));
            } else if (h > 0.01f) {
                Draw.round(g, cx - 1, cy - 1, 118, 36, 9, Draw.alpha(Ui.accent, 0.5f * h * e));
            }
            int fill = sel ? Draw.withAlpha(Ui.accent & 0xFFFFFF, (0.18f + 0.06f * h) * e)
                    : Draw.withAlpha(0xFFFFFF, (0.05f + 0.09f * h) * e);
            Draw.round(g, cx, cy, 116, 34, 8, fill);
            Draw.roundGradient(g, cx + 10, cy + 11, 12, 12, 6, Draw.alpha(th.accent, e), Draw.alpha(th.accent2, e));
            g.drawString(this.font, th.label, cx + 30, cy + 13,
                    Draw.alpha(sel ? Ui.text : Draw.alpha(Ui.text, 0.75f), e), true);
            if (sel) {
                Draw.round(g, cx + 116 - 16, cy + 13, 8, 8, 4, Draw.alpha(Ui.accent, e));
            }
        }

        // Module
        g.drawString(this.font, "MODULE", px + 16, py + 158, Draw.alpha(Ui.accent2, 0.9f * e), false);
        for (int i = 0; i < TOGGLES.length; i++) {
            int cx = toggleX(i);
            int cy = toggleY(i);
            boolean hover = inside(mx, my, cx, cy, 179, 26);
            boolean on = value(i);
            float h = step("h" + i, hover, dt);
            float an = step("t" + i, on, dt);
            if (h > 0.01f) {
                Draw.round(g, cx - 1, cy - 1, 181, 28, 8, Draw.alpha(Ui.accent, 0.4f * h * e));
            }
            Draw.round(g, cx, cy, 179, 26, 7, Draw.withAlpha(0xFFFFFF, (0.05f + 0.07f * h) * e));
            g.drawString(this.font, TOGGLES[i], cx + 10, cy + 9, Draw.alpha(Ui.text, e), true);
            int tx = cx + 179 - 38;
            int ty = cy + 7;
            Draw.round(g, tx, ty, 26, 12, 6, Draw.alpha(Draw.lerp(0xFF3A3A44, Ui.accent, an), e));
            Draw.round(g, tx + 1 + (int) (an * 14f), ty + 1, 10, 10, 5, Draw.alpha(0xFFFFFFFF, e));
        }

        String hint = "ESC schließen";
        g.drawString(this.font, hint, px + (W - this.font.width(hint)) / 2, py + H - 14,
                Draw.alpha(Ui.text, 0.40f * e), false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            double mx = event.x();
            double my = event.y();
            Theme[] themes = Theme.values();
            for (int i = 0; i < themes.length; i++) {
                if (inside(mx, my, chipX(i), chipY(i), 116, 34)) {
                    PrismaConfig.get().theme = i;
                    PrismaConfig.save();
                    return true;
                }
            }
            for (int i = 0; i < TOGGLES.length; i++) {
                if (inside(mx, my, toggleX(i), toggleY(i), 179, 26)) {
                    flip(i);
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }
}
