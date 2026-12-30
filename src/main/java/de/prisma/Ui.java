package de.prisma;

/** Animierte Farbpalette: blendet weich zum gewählten Theme über. */
final class Ui {

    static int accent;
    static int accent2;
    static int bg1;
    static int bg2;
    static int text;

    private static boolean init;
    private static long last = System.nanoTime();

    private Ui() {
    }

    static void tick() {
        Theme t = PrismaConfig.theme();
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - last) / 1_000_000_000f);
        last = now;
        if (!init) {
            accent = t.accent;
            accent2 = t.accent2;
            bg1 = t.bg1;
            bg2 = t.bg2;
            text = t.text;
            init = true;
            return;
        }
        float k = 1f - (float) Math.exp(-dt * 7f);
        accent = Draw.lerp(accent, t.accent, k);
        accent2 = Draw.lerp(accent2, t.accent2, k);
        bg1 = Draw.lerp(bg1, t.bg1, k);
        bg2 = Draw.lerp(bg2, t.bg2, k);
        text = Draw.lerp(text, t.text, k);
    }
}
