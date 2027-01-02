package com.crutoichel2280.breakinglights.client;

import com.crutoichel2280.breakinglights.network.SelectModePayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

public final class BreakingLightsScreen extends Screen {
    private static final String[] MODES = {
            "Нестабильное освещение",
            "Медленное мигание",
            "Быстрое мигание",
            "Полное отключение"
    };

    private static int selectedMode = 0;

    public BreakingLightsScreen() {
        super(Component.translatable("screen.breaking_lights.title"));
    }

    public static int getSelectedMode() {
        return selectedMode;
    }

    @Override
    protected void init() {
        int buttonWidth = 260;
        int left = (this.width - buttonWidth) / 2;
        int top = this.height / 2 - 54;

        for (int i = 0; i < MODES.length; i++) {
            final int mode = i;
            this.addRenderableWidget(Button.builder(
                    Component.literal((selectedMode == i ? "» " : "") + (i + 1) + ". " + MODES[i]),
                    button -> {
                        selectedMode = mode;
                        PacketDistributor.sendToServer(new SelectModePayload(mode));
                        this.rebuildWidgets();
                    }
            ).bounds(left, top + i * 27, buttonWidth, 22).build());
        }

        this.addRenderableWidget(Button.builder(
                Component.translatable("gui.done"),
                button -> this.onClose()
        ).bounds(left, top + MODES.length * 27 + 8, buttonWidth, 22).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 91, 0xF0C879);
        graphics.drawCenteredString(this.font,
                Component.translatable("screen.breaking_lights.hint"),
                this.width / 2, this.height / 2 - 72, 0xB8C5D1);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
