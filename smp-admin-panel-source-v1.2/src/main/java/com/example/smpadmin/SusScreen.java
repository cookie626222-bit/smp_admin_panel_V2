package com.example.smpadmin;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

public class SusScreen extends PanelScreen {
    private static final int PER_PAGE = 6;
    private int page = 0;
    private List<String> shown = List.of();

    public SusScreen(Screen parent) {
        super("Sus Menu", parent);
    }

    @Override
    protected void layout() {
        shown = List.copyOf(SusTracker.FLAGS.keySet());
        int pages = Math.max(1, (shown.size() + PER_PAGE - 1) / PER_PAGE);
        page = Math.min(page, pages - 1);

        int y = 26;
        for (String name : shown.stream().skip((long) page * PER_PAGE).limit(PER_PAGE).toList()) {
            SusTracker.Flag flag = SusTracker.FLAGS.get(name);
            String label = name + " x" + flag.count() + " - " + flag.reason();
            button(label, 10, y, 240, RED,
                    () -> minecraft.setScreen(new PlayerScreen(this, name)));
            y += 22;
        }
        button("<", 10, 184, 30, BLUE, () -> { page = Math.max(0, page - 1); rebuildWidgets(); });
        button(">", 44, 184, 30, BLUE, () -> { page++; rebuildWidgets(); });
        button("Clear list", 92, 184, 76, GOLD, () -> { SusTracker.clear(); rebuildWidgets(); });
        button("Back", 174, 184, 76, GREY, this::onClose);
    }

    @Override
    public void tick() {
        // Only rebuild when a new name appears, so buttons stay clickable.
        if (shown.size() != SusTracker.FLAGS.size()) rebuildWidgets();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        status = shown.isEmpty() ? "No suspects yet" : "Page " + (page + 1) + " - check before punishing";
        super.render(g, mouseX, mouseY, delta);
    }
}
