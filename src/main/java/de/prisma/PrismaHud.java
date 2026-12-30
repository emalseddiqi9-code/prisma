package de.prisma;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** HUD-Module im Stil des gewählten Themes. */
final class PrismaHud {

    private static final String[] ROMAN = {"", "", " II", " III", " IV", " V", " VI", " VII", " VIII", " IX", " X"};

    private record Line(String left, String right, int rightColor) {
    }

    private PrismaHud() {
    }

    static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.options.hideGui) {
            return;
        }
        Ui.tick();
        PrismaConfig cfg = PrismaConfig.get();
        Font font = mc.font;
        int x = 6;
        int y = 6;

        if (cfg.totem) {
            int count = 0;
            int size = player.getInventory().getContainerSize();
            for (int i = 0; i < size; i++) {
                ItemStack s = player.getInventory().getItem(i);
                if (s.is(Items.TOTEM_OF_UNDYING)) {
                    count += s.getCount();
                }
            }
            int color = count == 0 ? 0xFFFF5555 : Ui.accent;
            y = card(g, font, x, y, List.of(new Line("Totems", String.valueOf(count), color)));
        }

        if (cfg.coords) {
            String xyz = String.format(Locale.ROOT, "%.0f  %.0f  %.0f", player.getX(), player.getY(), player.getZ());
            y = card(g, font, x, y, List.of(new Line("XYZ", xyz, Ui.accent2)));
        }

        if (cfg.potion) {
            List<Line> lines = new ArrayList<>();
            for (MobEffectInstance inst : player.getActiveEffects()) {
                if (lines.size() >= 8) {
                    break;
                }
                int amp = Math.max(0, Math.min(inst.getAmplifier(), ROMAN.length - 1));
                String name = inst.getEffect().value().getDisplayName().getString() + ROMAN[amp];
                int dur = inst.getDuration();
                String time;
                if (dur < 0) {
                    time = "∞";
                } else {
                    int sec = dur / 20;
                    time = String.format(Locale.ROOT, "%d:%02d", sec / 60, sec % 60);
                }
                int color = inst.getEffect().value().isBeneficial() ? 0xFF7DFF9A : 0xFFFF6B6B;
                lines.add(new Line(name, time, color));
            }
            if (!lines.isEmpty()) {
                card(g, font, x, y, lines);
            }
        }
    }

    private static int card(GuiGraphics g, Font font, int x, int y, List<Line> lines) {
        int w = 60;
        for (Line l : lines) {
            w = Math.max(w, 18 + font.width(l.left()) + 12 + font.width(l.right()));
        }
        int h = 8 + lines.size() * 11;
        Draw.round(g, x - 1, y - 1, w + 2, h + 2, 6, Draw.alpha(Ui.accent, 0.35f));
        Draw.roundGradient(g, x, y, w, h, 5, Draw.withAlpha(Ui.bg1 & 0xFFFFFF, 0.88f), Draw.withAlpha(Ui.bg2 & 0xFFFFFF, 0.88f));
        Draw.round(g, x + 2, y + 3, 2, h - 6, 1, Ui.accent);
        int ty = y + 5;
        for (Line l : lines) {
            g.drawString(font, l.left(), x + 9, ty, Ui.text, true);
            g.drawString(font, l.right(), x + w - 6 - font.width(l.right()), ty, l.rightColor(), true);
            ty += 11;
        }
        return y + h + 4;
    }
}
