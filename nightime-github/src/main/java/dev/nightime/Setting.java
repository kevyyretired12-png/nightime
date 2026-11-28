package dev.nightime;

public class Setting {
    public enum Type { BOOL, NUM, COLOR }

    public final String name;
    public final Type type;
    public final double def;
    public double value, min, max, step;

    private Setting(String name, Type type, double value, double min, double max, double step) {
        this.name = name; this.type = type; this.value = value; this.def = value;
        this.min = min; this.max = max; this.step = step;
    }

    public static Setting bool(String n, boolean v) { return new Setting(n, Type.BOOL, v ? 1 : 0, 0, 1, 1); }
    public static Setting num(String n, double v, double min, double max, double step) { return new Setting(n, Type.NUM, v, min, max, step); }
    public static Setting color(String n, int paletteIndex) { return new Setting(n, Type.COLOR, paletteIndex, 0, Palette.COLORS.length - 1, 1); }

    public boolean b() { return value >= 0.5; }
    public int i() { return (int) Math.round(value); }
    public void reset() { value = def; }

    /** Advance to the next value, wrapping at max. */
    public void cycle() {
        value += step;
        if (value > max + 1e-9) value = min;
        value = Math.round(value * 1000.0) / 1000.0;
    }

    public String display() {
        return switch (type) {
            case BOOL -> name + ": " + (b() ? "On" : "Off");
            case NUM -> name + ": " + (step >= 1 ? String.valueOf(i()) : String.valueOf(value));
            case COLOR -> name + ": " + Palette.NAMES[Math.min(i(), Palette.NAMES.length - 1)];
        };
    }
}
