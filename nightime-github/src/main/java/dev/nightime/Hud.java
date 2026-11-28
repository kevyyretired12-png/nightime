package dev.nightime;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;

public final class Hud {
    private Hud() {}

    // CPS tracking (sampled every tick)
    private static final long[] LEFT = new long[64], RIGHT = new long[64];
    private static int li = 0, ri = 0;
    private static boolean lastL, lastR;

    public static void register() {
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, orig -> (g, dt) -> {
            if (Modules.CROSSHAIR.enabled) crosshair(g); else orig.render(g, dt);
        });
        HudElementRegistry.attachElementAfter(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("nightime", "overlay"), (HudElement) Hud::overlay);
    }

    public static void tickInput(Minecraft mc) {
        boolean l = mc.options.keyAttack.isDown(), r = mc.options.keyUse.isDown();
        long now = System.currentTimeMillis();
        if (l && !lastL) LEFT[li++ & 63] = now;
        if (r && !lastR) RIGHT[ri++ & 63] = now;
        lastL = l; lastR = r;
    }

    private static int cps(long[] arr) {
        long now = System.currentTimeMillis(); int n = 0;
        for (long t : arr) if (t != 0 && now - t < 1000) n++;
        return n;
    }

    private static int color(Module m, String key) { return Palette.get(m.get(key)); }

    // ---------------- Crosshair ----------------
    private static void crosshair(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.options.getCameraType() != net.minecraft.client.CameraType.FIRST_PERSON) return;
        Module m = Modules.CROSSHAIR, a = Modules.CROSSHAIR_ADDONS;
        int cx = g.guiWidth() / 2, cy = g.guiHeight() / 2;
        int size = m.get("Size").i(), gap = m.get("Gap").i(), th = m.get("Thickness").i();
        int col = m.get("Chroma").b() ? Palette.chroma(1f) : color(m, "Color");
        if (a.enabled && a.get("Target Flash").b() && mc.crosshairPickEntity != null) col = 0xFFFF3B3B;
        boolean outline = a.enabled && a.get("Outline").b();
        int h = th / 2;

        int[][] bars = {
                {cx - gap - size, cy - h, cx - gap, cy - h + th},   // left
                {cx + gap, cy - h, cx + gap + size, cy - h + th},   // right
                {cx - h, cy - gap - size, cx - h + th, cy - gap},   // top
                {cx - h, cy + gap, cx - h + th, cy + gap + size}    // bottom
        };
        for (int[] b : bars) {
            if (outline) g.fill(b[0] - 1, b[1] - 1, b[2] + 1, b[3] + 1, 0xFF000000);
        }
        for (int[] b : bars) g.fill(b[0], b[1], b[2], b[3], col);
        if (a.enabled && a.get("Dot").b()) {
            if (outline) g.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFF000000);
            g.fill(cx, cy, cx + 1, cy + 1, col);
        }
    }

    // ---------------- Everything else ----------------
    private static void overlay(GuiGraphics g, DeltaTracker dt) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.options.hideGui) return;
        Font f = mc.font;
        int w = g.guiWidth(), h = g.guiHeight();

        // Damage tint
        Module dtm = Modules.DAMAGE_TINT;
        if (dtm.enabled && p.hurtTime > 0 && p.hurtDuration > 0) {
            float k = (float) p.hurtTime / p.hurtDuration;
            int alpha = (int) (dtm.get("Strength").value / 100.0 * 255 * k);
            int rgb = (dtm.get("Chroma").b() ? Palette.chroma(1f) : color(dtm, "Color")) & 0xFFFFFF;
            g.fill(0, 0, w, h, (alpha << 24) | rgb);
        }

        // Crossbow tweaks
        if (Modules.CROSSBOW_TWEAKS.enabled) {
            ItemStack s = p.getMainHandItem().is(Items.CROSSBOW) ? p.getMainHandItem()
                    : p.getOffhandItem().is(Items.CROSSBOW) ? p.getOffhandItem() : ItemStack.EMPTY;
            if (!s.isEmpty()) {
                String t = null; int c = 0xFFFFFFFF;
                if (CrossbowItem.isCharged(s)) { t = "LOADED"; c = color(Modules.CROSSBOW_TWEAKS, "Charged Color"); }
                else if (p.isUsingItem()) {
                    int pct = Math.min(100, (int) (p.getTicksUsingItem() * 100f / Math.max(1, s.getUseDuration(p) - 3)));
                    t = pct + "%";
                }
                if (t != null) g.drawString(f, t, w / 2 - f.width(t) / 2, h / 2 + 14, c, true);
            }
        }

        // Shield tweaks
        if (Modules.SHIELD_TWEAKS.enabled && p.isBlocking()) {
            String t = "BLOCKING";
            g.drawString(f, t, w / 2 - f.width(t) / 2, h / 2 + 26, color(Modules.SHIELD_TWEAKS, "Color"), true);
        }

        // Top-left stack of text widgets
        int y = 4;
        if (Modules.WATERMARK.enabled) { g.drawString(f, "Nightime", 4, y, color(Modules.WATERMARK, "Color"), true); y += 11; }
        if (Modules.FPS.enabled) { g.drawString(f, mc.getFps() + " FPS", 4, y, color(Modules.FPS, "Color"), true); y += 11; }
        if (Modules.PING.enabled && mc.getConnection() != null) {
            var info = mc.getConnection().getPlayerInfo(p.getUUID());
            if (info != null) { g.drawString(f, info.getLatency() + " ms", 4, y, color(Modules.PING, "Color"), true); y += 11; }
        }
        if (Modules.COORDS.enabled) {
            String t = String.format("XYZ %.1f %.1f %.1f  %s", p.getX(), p.getY(), p.getZ(), p.getDirection().getName());
            g.drawString(f, t, 4, y, color(Modules.COORDS, "Color"), true); y += 11;
        }
        if (Modules.SATURATION.enabled) {
            String t = String.format("Saturation %.1f", p.getFoodData().getSaturationLevel());
            g.drawString(f, t, 4, y, color(Modules.SATURATION, "Color"), true); y += 11;
        }

        // Potion HUD (right side)
        if (Modules.POTION_HUD.enabled) {
            int py = 4;
            for (MobEffectInstance e : p.getActiveEffects()) {
                int secs = e.getDuration() / 20;
                String t = e.getEffect().value().getDisplayName().getString() + " " + (e.getAmplifier() + 1)
                        + "  " + (e.isInfiniteDuration() ? "inf" : String.format("%d:%02d", secs / 60, secs % 60));
                g.drawString(f, t, w - f.width(t) - 4, py, 0xFFFFFFFF, true);
                py += 11;
            }
        }

        // Armor HUD (left, vertically centred)
        if (Modules.ARMOR_HUD.enabled) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            int ay = h / 2 - 36;
            for (EquipmentSlot s : slots) {
                ItemStack st = p.getItemBySlot(s);
                if (!st.isEmpty()) {
                    g.renderItem(st, 4, ay);
                    if (st.isDamageableItem()) {
                        String d = String.valueOf(st.getMaxDamage() - st.getDamageValue());
                        g.drawString(f, d, 24, ay + 4, 0xFFFFFFFF, true);
                    }
                }
                ay += 18;
            }
        }

        // Keystrokes (bottom-left)
        if (Modules.KEYSTROKES.enabled) keystrokes(g, mc, f, h);
    }

    private static void keystrokes(GuiGraphics g, Minecraft mc, Font f, int h) {
        Module m = Modules.KEYSTROKES;
        int on = (color(m, "Pressed Color") & 0xFFFFFF) | 0xAA000000, off = 0x66000000;
        int x = 8, y = h - 84, s = 20;
        key(g, f, "W", x + s + 2, y, s, mc.options.keyUp.isDown() ? on : off);
        key(g, f, "A", x, y + s + 2, s, mc.options.keyLeft.isDown() ? on : off);
        key(g, f, "S", x + s + 2, y + s + 2, s, mc.options.keyDown.isDown() ? on : off);
        key(g, f, "D", x + 2 * (s + 2), y + s + 2, s, mc.options.keyRight.isDown() ? on : off);
        int by = y + 2 * (s + 2);
        boolean cps = m.get("Show CPS").b();
        key(g, f, cps ? "L " + cps(LEFT) : "L", x, by, s + 11, mc.options.keyAttack.isDown() ? on : off);
        key(g, f, cps ? "R " + cps(RIGHT) : "R", x + s + 13, by, s + 11, mc.options.keyUse.isDown() ? on : off);
        g.fill(x, by + s + 2, x + 3 * s + 4, by + s + 2 + 10, mc.options.keyJump.isDown() ? on : off);
    }

    private static void key(GuiGraphics g, Font f, String t, int x, int y, int w, int bg) {
        g.fill(x, y, x + w, y + 20, bg);
        g.drawString(f, t, x + w / 2 - f.width(t) / 2, y + 6, 0xFFFFFFFF, true);
    }
}
