package de.prisma;

/** Farbthemen. Alle Farben sind ARGB. */
public enum Theme {
    ENGEL("Engel", 0xFFFFD76A, 0xFFFFF1C2, 0xFF2A2417, 0xFF14110A, 0xFFFFF6DD, Effect.MOTES),
    HACKER("Hacker", 0xFF00FF66, 0xFF008F3A, 0xFF03140A, 0xFF010805, 0xFFC8FFD9, Effect.MATRIX),
    WASSER("Wasser", 0xFF3AA8FF, 0xFF7FE0FF, 0xFF08223F, 0xFF041022, 0xFFDDF2FF, Effect.BUBBLES),
    FEUER("Feuer", 0xFFFF4A1C, 0xFFFFB02E, 0xFF2E0A05, 0xFF140302, 0xFFFFE3D6, Effect.EMBERS),
    GALAXIE("Galaxie", 0xFF9B6BFF, 0xFFFF7BD5, 0xFF120B2E, 0xFF070416, 0xFFEDE5FF, Effect.STARS),
    SAKURA("Sakura", 0xFFFF8FB8, 0xFFFFD0E2, 0xFF2E1020, 0xFF160710, 0xFFFFE6F0, Effect.PETALS);

    public enum Effect { MOTES, MATRIX, BUBBLES, EMBERS, STARS, PETALS }

    public final String label;
    public final int accent;
    public final int accent2;
    public final int bg1;
    public final int bg2;
    public final int text;
    public final Effect effect;

    Theme(String label, int accent, int accent2, int bg1, int bg2, int text, Effect effect) {
        this.label = label;
        this.accent = accent;
        this.accent2 = accent2;
        this.bg1 = bg1;
        this.bg2 = bg2;
        this.text = text;
        this.effect = effect;
    }
}
