package dev.nightime;

public final class Palette {
    private Palette() {}
    public static final String[] NAMES = {"Red", "Violet", "Cyan", "Green", "White", "Gold", "Pink", "Blue"};
    public static final int[] COLORS = {0xFFFF2D2D, 0xFF8B5CF6, 0xFF22D3EE, 0xFF4ADE80, 0xFFFFFFFF, 0xFFFBBF24, 0xFFF472B6, 0xFF3B82F6};

    public static int get(Setting s) { return COLORS[Math.min(s.i(), COLORS.length - 1)]; }

    /** Rainbow colour for chroma effects. */
    public static int chroma(float speed) {
        float h = (System.currentTimeMillis() % 4000L) / 4000f * speed;
        return 0xFF000000 | (java.awt.Color.HSBtoRGB(h % 1f, 0.7f, 1f) & 0xFFFFFF);
    }
}
