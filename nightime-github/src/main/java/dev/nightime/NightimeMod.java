package dev.nightime;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NightimeMod implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("Nightime");

    private static KeyMapping menuKey, zoomKey;

    // Zoom / deafen state
    private static Integer savedFov = null;
    private static Double savedMaster = null;

    @Override
    public void onInitializeClient() {
        Modules.load();

        KeyMapping.Category cat = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("nightime", "main"));
        menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.nightime.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, cat));
        zoomKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.nightime.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, cat));

        Hud.register();
        ClientTickEvents.END_CLIENT_TICK.register(NightimeMod::tick);
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> {
            restoreFov(mc);
            restoreMaster(mc);
            Optimizer.shutdown();   // keep options.txt clean
            Modules.save();
        });
        LOGGER.info("Nightime loaded. Press Right Shift in-game for the menu.");
    }

    private static void tick(Minecraft mc) {
        if (mc.options == null) return;
        Optimizer.tick(mc);
        Hud.tickInput(mc);

        while (menuKey.consumeClick()) {
            if (mc.screen == null) mc.setScreen(new MenuScreen());
        }

        // ---- Zoom ----
        boolean zooming = Modules.ZOOM.enabled && zoomKey.isDown() && mc.screen == null;
        if (zooming) {
            if (savedFov == null) savedFov = mc.options.fov().get();
            mc.options.fov().set((int) Modules.ZOOM.get("Zoom FOV").value);
        } else restoreFov(mc);

        // ---- Auto Deafen ----
        var master = mc.options.getSoundSourceOptionInstance(SoundSource.MASTER);
        if (Modules.AUTO_DEAFEN.enabled && !mc.isWindowActive()) {
            if (savedMaster == null) { savedMaster = master.get(); master.set(0.0); }
        } else restoreMaster(mc);

        // ---- Sound Controller (every second) ----
        if (Modules.SOUND.enabled && mc.player != null && mc.player.tickCount % 20 == 0) {
            vol(mc, SoundSource.MUSIC, "Music");
            vol(mc, SoundSource.BLOCKS, "Blocks");
            vol(mc, SoundSource.PLAYERS, "Players");
            vol(mc, SoundSource.AMBIENT, "Ambient");
            vol(mc, SoundSource.WEATHER, "Weather");
        }

        // ---- Weather Changer ----
        if (Modules.WEATHER.enabled && mc.level != null) {
            if (Modules.WEATHER.get("No Rain").b()) mc.level.setRainLevel(0f);
            if (Modules.WEATHER.get("No Thunder").b()) mc.level.setThunderLevel(0f);
        }
    }

    private static void vol(Minecraft mc, SoundSource src, String key) {
        double v = Modules.SOUND.get(key).value / 100.0;
        var opt = mc.options.getSoundSourceOptionInstance(src);
        if (Math.abs(opt.get() - v) > 0.001) opt.set(v);
    }

    private static void restoreFov(Minecraft mc) {
        if (savedFov != null) { mc.options.fov().set(savedFov); savedFov = null; }
    }

    private static void restoreMaster(Minecraft mc) {
        if (savedMaster != null) { mc.options.getSoundSourceOptionInstance(SoundSource.MASTER).set(savedMaster); savedMaster = null; }
    }
}
