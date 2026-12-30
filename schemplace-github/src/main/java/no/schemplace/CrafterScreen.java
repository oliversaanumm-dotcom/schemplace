package no.schemplace;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class CrafterScreen extends Screen {
    public CrafterScreen() {
        super(Component.literal("Crafter AutoFill"));
    }

    @Override
    protected void init() {
        int left = width / 2 - 46, top = height / 2 - 55;
        for (int i = 0; i < 9; i++) {
            final int slot = i;
            addRenderableWidget(Button.builder(label(slot), b -> {
                CrafterPattern.enabled[slot] = !CrafterPattern.enabled[slot];
                b.setMessage(label(slot));
                CrafterPattern.save();
            }).bounds(left + (i % 3) * 32, top + (i / 3) * 32, 28, 28).build());
        }
        addRenderableWidget(Button.builder(autoLabel(), b -> {
            CrafterPattern.auto = !CrafterPattern.auto;
            b.setMessage(autoLabel());
            CrafterPattern.save();
        }).bounds(width / 2 - 60, top + 104, 120, 20).build());
    }

    private static Component label(int slot) {
        return Component.literal(CrafterPattern.enabled[slot] ? "■" : "✕");
    }

    private static Component autoLabel() {
        return Component.literal("AutoFill: " + (CrafterPattern.auto ? "PÅ" : "AV"));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, height / 2 - 72, 0xFFFFFFFF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
