package dev.nightime;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class Modules {
    private Modules() {}

    public static final String[] CATEGORIES = {"PvP", "Visuals", "HUD", "Player", "Misc"};
    public static final List<Module> ALL = new ArrayList<>();

    // ---------------- PvP ----------------
    public static final Module DAMAGE_TINT = reg(new Module("damage_tint", "Damage Tint", "PvP", "Custom colour flash when you take damage.", false)
            .add(Setting.color("Color", 0)).add(Setting.bool("Chroma", false)).add(Setting.num("Strength", 40, 10, 80, 10)));
    public static final Module CROSSHAIR = reg(new Module("crosshair", "Crosshair", "PvP", "Replaces the vanilla crosshair.", true)
            .add(Setting.color("Color", 4)).add(Setting.bool("Chroma", false)).add(Setting.num("Size", 5, 1, 15, 1))
            .add(Setting.num("Gap", 2, 0, 10, 1)).add(Setting.num("Thickness", 1, 1, 4, 1)));
    public static final Module CROSSHAIR_ADDONS = reg(new Module("crosshair_addons", "Crosshair Addons", "PvP", "Centre dot, outline and a flash when aiming at an entity.", false)
            .add(Setting.bool("Dot", true)).add(Setting.bool("Outline", true)).add(Setting.bool("Target Flash", true)));
    public static final Module CROSSBOW_TWEAKS = reg(new Module("crossbow_tweaks", "Crossbow Tweaks", "PvP", "Shows crossbow charge progress and loaded state under the crosshair.", false)
            .add(Setting.color("Charged Color", 3)));
    public static final Module OPTIMIZERS = reg(new Module("optimizers", "Optimizers", "PvP", "Aggressive FPS preset. Every change is undone when you switch it off.", true)
            .add(Setting.bool("Min Particles", true))
            .add(Setting.bool("No Clouds", true))
            .add(Setting.bool("Fast Graphics", true))
            .add(Setting.bool("No Smooth Lighting", true))
            .add(Setting.bool("No Entity Shadows", true))
            .add(Setting.bool("No Biome Blend", true))
            .add(Setting.bool("No Mipmaps", true))
            .add(Setting.bool("Unlimited FPS", true))
            .add(Setting.bool("VSync Off", true))
            .add(Setting.bool("No View Bobbing", false))
            .add(Setting.num("Entity Distance %", 50, 50, 100, 25))
            .add(Setting.num("Render Distance", 8, 4, 32, 2))
            .add(Setting.num("Sim Distance", 5, 5, 32, 1)));
    public static final Module AUTO_DEAFEN = reg(new Module("auto_deafen", "Auto Deafen", "PvP", "Mutes the game while the window is unfocused.", false));
    public static final Module SHIELD_TWEAKS = reg(new Module("shield_tweaks", "Shield Tweaks", "PvP", "Shows a blocking indicator while your shield is raised.", true)
            .add(Setting.color("Color", 2)));

    // ---------------- Visuals ----------------
    public static final Module WEATHER = reg(new Module("weather", "Weather Changer", "Visuals", "Removes rain and thunder on your screen (also saves FPS).", false)
            .add(Setting.bool("No Rain", true)).add(Setting.bool("No Thunder", true)));

    // ---------------- HUD ----------------
    public static final Module KEYSTROKES = reg(new Module("keystrokes", "Keystrokes", "HUD", "WASD, jump and mouse buttons with a CPS counter.", false)
            .add(Setting.color("Pressed Color", 1)).add(Setting.bool("Show CPS", true)));
    public static final Module PING = reg(new Module("ping", "Ping", "HUD", "Shows your latency to the server.", false)
            .add(Setting.color("Color", 4)));
    public static final Module POTION_HUD = reg(new Module("potion_hud", "Potion HUD", "HUD", "Lists active effects with time remaining.", false));
    public static final Module ARMOR_HUD = reg(new Module("armor_hud", "Armor HUD", "HUD", "Shows worn armor and durability.", true));
    public static final Module WATERMARK = reg(new Module("watermark", "Watermark", "HUD", "Small Nightime tag in the corner.", false)
            .add(Setting.color("Color", 1)));
    public static final Module SATURATION = reg(new Module("saturation", "Saturation Overlay", "HUD", "Shows your hidden saturation value.", false)
            .add(Setting.color("Color", 5)));
    public static final Module FPS = reg(new Module("fps", "FPS Counter", "HUD", "Shows frames per second.", true)
            .add(Setting.color("Color", 4)));
    public static final Module COORDS = reg(new Module("coords", "Coordinates", "HUD", "Shows XYZ and facing direction.", false)
            .add(Setting.color("Color", 4)));

    // ---------------- Player ----------------
    public static final Module ZOOM = reg(new Module("zoom", "Zoom", "Player", "Hold the zoom key (C) to narrow your field of view.", true)
            .add(Setting.num("Zoom FOV", 30, 10, 60, 5)));

    // ---------------- Misc ----------------
    public static final Module SOUND = reg(new Module("sound_controller", "Sound Controller", "Misc", "Per-category volume (percent). Master is left alone.", false)
            .add(Setting.num("Music", 50, 0, 100, 10)).add(Setting.num("Blocks", 100, 0, 100, 10))
            .add(Setting.num("Players", 100, 0, 100, 10)).add(Setting.num("Ambient", 50, 0, 100, 10))
            .add(Setting.num("Weather", 50, 0, 100, 10)));

    private static Module reg(Module m) { ALL.add(m); return m; }

    public static List<Module> inCategory(String cat) {
        List<Module> out = new ArrayList<>();
        for (Module m : ALL) if (m.category.equals(cat)) out.add(m);
        return out;
    }

    // ---------------- Persistence ----------------
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("nightime.json"); }

    public static void load() {
        try {
            if (!Files.exists(file())) return;
            JsonObject root = JsonParser.parseString(Files.readString(file())).getAsJsonObject();
            for (Module m : ALL) {
                if (!root.has(m.id)) continue;
                JsonObject o = root.getAsJsonObject(m.id);
                if (o.has("enabled")) m.enabled = o.get("enabled").getAsBoolean();
                for (Setting s : m.settings) if (o.has(s.name)) s.value = o.get(s.name).getAsDouble();
            }
        } catch (Exception e) {
            NightimeMod.LOGGER.warn("Could not read nightime.json", e);
        }
    }

    public static void save() {
        try {
            JsonObject root = new JsonObject();
            for (Module m : ALL) {
                JsonObject o = new JsonObject();
                o.addProperty("enabled", m.enabled);
                for (Setting s : m.settings) o.addProperty(s.name, s.value);
                root.add(m.id, o);
            }
            Files.writeString(file(), GSON.toJson(root));
        } catch (Exception e) {
            NightimeMod.LOGGER.warn("Could not write nightime.json", e);
        }
    }
}
