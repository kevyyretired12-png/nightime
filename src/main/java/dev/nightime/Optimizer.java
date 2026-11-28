package dev.nightime;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.ParticleStatus;

import java.util.ArrayList;
import java.util.List;

/**
 * Applies the Optimizers preset through the game's own options, remembering every
 * original value so switching the module off puts everything back exactly as it was.
 */
public final class Optimizer {
    private Optimizer() {}

    private static final List<Runnable> RESTORE = new ArrayList<>();
    private static String applied = null;

    private static <T> void set(OptionInstance<T> opt, T value) {
        T old = opt.get();
        if (old.equals(value)) return;
        RESTORE.add(() -> opt.set(old));
        opt.set(value);
    }

    public static void tick(Minecraft mc) {
        Module m = Modules.OPTIMIZERS;
        String sig = m.signature();
        if (sig.equals(applied)) return;
        applied = sig;

        // Undo previous application first so values never stack.
        for (int i = RESTORE.size() - 1; i >= 0; i--) RESTORE.get(i).run();
        RESTORE.clear();
        if (!m.enabled) return;

        var o = mc.options;
        if (m.get("Min Particles").b()) set(o.particles(), ParticleStatus.MINIMAL);
        if (m.get("No Clouds").b()) set(o.cloudStatus(), CloudStatus.OFF);
        if (m.get("Fast Graphics").b()) set(o.graphicsMode(), GraphicsStatus.FAST);
        if (m.get("No Smooth Lighting").b()) set(o.ambientOcclusion(), false);
        if (m.get("No Entity Shadows").b()) set(o.entityShadows(), false);
        if (m.get("No Biome Blend").b()) set(o.biomeBlendRadius(), 0);
        if (m.get("No Mipmaps").b()) set(o.mipmapLevels(), 0);
        if (m.get("Unlimited FPS").b()) set(o.framerateLimit(), 260);
        if (m.get("VSync Off").b()) set(o.enableVsync(), false);
        if (m.get("No View Bobbing").b()) set(o.bobView(), false);

        set(o.entityDistanceScaling(), m.get("Entity Distance %").value / 100.0);
        set(o.renderDistance(), Math.min(o.renderDistance().get(), m.get("Render Distance").i()));
        set(o.simulationDistance(), Math.min(o.simulationDistance().get(), m.get("Sim Distance").i()));
    }

    /** Called on shutdown so the game's options.txt is not left with optimised values. */
    public static void shutdown() {
        for (int i = RESTORE.size() - 1; i >= 0; i--) RESTORE.get(i).run();
        RESTORE.clear();
        applied = null;
    }
}
