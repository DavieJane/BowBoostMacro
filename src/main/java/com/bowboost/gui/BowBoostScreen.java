package com.bowboost.gui;

import com.bowboost.config.ConfigManager;
import com.bowboost.input.KeybindManager;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class BowBoostScreen extends Screen {
    private static final int PANEL_WIDTH = 240;
    private static final int PANEL_HEIGHT = 100;
    private static final int STEP = SettingRow.HEIGHT + 2;

    private final Screen parent;
    private boolean listening;
    private int rowY;

    public BowBoostScreen(Screen parent) {
        super(Component.literal("BowBoost"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        ConfigManager.Config c = ConfigManager.get();
        int x = width / 2 - PANEL_WIDTH / 2 + 8;
        int w = PANEL_WIDTH - 16;
        rowY = height / 2 - PANEL_HEIGHT / 2 + 22;

        add(SettingRow.button(x, rowY, w, "Boost key",
                () -> listening ? "Press a key..." : KeybindManager.keyName().getString(),
                () -> listening = true));
        add(SettingRow.slider(x, rowY, w, "Aim pitch", -90, 90,
                () -> c.targetPitch, v -> c.targetPitch = v, v -> v + "\u00B0"));
        add(SettingRow.slider(x, rowY, w, "Fire after", 3, 20,
                () -> c.chargeTicks, v -> c.chargeTicks = v, v -> v + " ticks"));
        add(SettingRow.button(x, rowY, w, "Done", () -> "", this::onClose));
    }

    private void add(SettingRow row) {
        addRenderableWidget(row);
        rowY += STEP;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (listening) {
            listening = false;
            if (event.key() != GLFW.GLFW_KEY_ESCAPE) KeybindManager.rebind(InputConstants.getKey(event));
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, width, height, 0x99000000);
        int x = width / 2 - PANEL_WIDTH / 2;
        int y = height / 2 - PANEL_HEIGHT / 2;
        Theme.panel(graphics, x, y, PANEL_WIDTH, PANEL_HEIGHT);
        graphics.fill(x + 8, y + 17, x + 40, y + 18, Theme.ACCENT);
        graphics.drawString(font, title, x + 8, y + 7, Theme.TEXT, false);
    }

    @Override
    public void onClose() {
        ConfigManager.save();
        minecraft.setScreen(parent);
    }
}
