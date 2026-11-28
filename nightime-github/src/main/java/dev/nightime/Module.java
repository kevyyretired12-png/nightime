package dev.nightime;

import java.util.ArrayList;
import java.util.List;

public class Module {
    public final String id, name, description, category;
    public final boolean defaultEnabled;
    public boolean enabled;
    public final List<Setting> settings = new ArrayList<>();

    public Module(String id, String name, String category, String description, boolean enabled) {
        this.id = id; this.name = name; this.category = category;
        this.description = description; this.enabled = enabled; this.defaultEnabled = enabled;
    }

    public Module add(Setting s) { settings.add(s); return this; }

    public Setting get(String name) {
        for (Setting s : settings) if (s.name.equals(name)) return s;
        throw new IllegalArgumentException(name);
    }

    public void reset() { enabled = defaultEnabled; settings.forEach(Setting::reset); }

    /** Cheap fingerprint so modules can detect setting changes. */
    public String signature() {
        StringBuilder sb = new StringBuilder().append(enabled);
        for (Setting s : settings) sb.append('|').append(s.value);
        return sb.toString();
    }
}
