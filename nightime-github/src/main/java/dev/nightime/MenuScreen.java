package dev.nightime;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Category tabs on top, module list on the left, selected module's settings on the right. */
public class MenuScreen extends Screen {
    private static String category = Modules.CATEGORIES[0];
    private static Module selected = null;

    private int px, py, pw = 440, ph = 300;

    public MenuScreen() { super(Component.literal("Nightime")); }

    @Override
    protected void init() {
        clearWidgets();
        px = (width - pw) / 2;
        py = (height - ph) / 2;

        // Category tabs
        int tx = px + 90;
        for (String cat : Modules.CATEGORIES) {
            boolean on = cat.equals(category);
            addRenderableWidget(Button.builder(Component.literal(on ? "> " + cat : cat), b -> {
                category = cat; selected = null; init();
            }).bounds(tx, py + 6, 64, 18).build());
            tx += 68;
        }

        List<Module> mods = Modules.inCategory(category);
        if (selected == null || !selected.category.equals(category)) selected = mods.isEmpty() ? null : mods.get(0);

        // Module list
        int my = py + 34;
        for (Module m : mods) {
            final Module mm = m;
            addRenderableWidget(Button.builder(Component.literal((m == selected ? "> " : "") + m.name), b -> { selected = mm; init(); })
                    .bounds(px + 8, my, 118, 18).build());
            addRenderableWidget(Button.builder(Component.literal(m.enabled ? "ON" : "OFF"), b -> {
                mm.enabled = !mm.enabled; Modules.save(); init();
            }).bounds(px + 128, my, 36, 18).build());
            my += 21;
        }

        // Settings panel
        if (selected != null) {
            final Module sel = selected;
            int sx = px + 180, sy = py + 62, col = 0;
            int rowsPerCol = 9;
            int i = 0;
            for (Setting s : sel.settings) {
                final Setting ss = s;
                int x = sx + (i / rowsPerCol) * 128, y = sy + (i % rowsPerCol) * 21;
                addRenderableWidget(Button.builder(Component.literal(s.display()), b -> {
                    ss.cycle(); Modules.save(); b.setMessage(Component.literal(ss.display()));
                }).bounds(x, y, 124, 18).build());
                i++;
            }
            addRenderableWidget(Button.builder(Component.literal("Reset"), b -> { sel.reset(); Modules.save(); init(); })
                    .bounds(px + pw - 68, py + 34, 60, 16).build());
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);   // draws background + widgets
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        super.renderBackground(g, mx, my, delta);
        g.fill(px, py, px + pw, py + ph, 0xEE0B0A14);
        g.fill(px, py, px + pw, py + 30, 0xFF14122A);
        g.fill(px + 174, py + 30, px + 175, py + ph, 0xFF2A2650);
        g.drawString(font, "Nightime", px + 12, py + 11, 0xFFB69CFF, true);
        if (selected != null) {
            g.drawString(font, selected.name, px + 180, py + 36, 0xFFFFFFFF, true);
            g.drawString(font, selected.description, px + 180, py + 49, 0xFF9A96B8, false);
        }
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
