package com.bowboost.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/** One flat settings row: a switch, a slider or a clickable value. */
public final class SettingRow extends AbstractWidget {
    public static final int HEIGHT = 16;
    private static final int TRACK = 70;

    private BooleanSupplier state;
    private Supplier<String> value;
    private Runnable action;
    private IntSupplier number;
    private IntConsumer setter;
    private int min;
    private int max;

    private float hover;
    private float knob = -1;
    private long last = Util.getMillis();

    private SettingRow(int x, int y, int width, String label) {
        super(x, y, width, HEIGHT, Component.literal(label));
    }

    public static SettingRow toggle(int x, int y, int width, String label, BooleanSupplier state, Runnable flip) {
        SettingRow row = new SettingRow(x, y, width, label);
        row.state = state;
        row.action = flip;
        return row;
    }

    public static SettingRow button(int x, int y, int width, String label, Supplier<String> value, Runnable action) {
        SettingRow row = new SettingRow(x, y, width, label);
        row.value = value;
        row.action = action;
        return row;
    }

    public static SettingRow slider(int x, int y, int width, String label, int min, int max,
                                    IntSupplier number, IntConsumer setter, IntFunction<String> format) {
        SettingRow row = new SettingRow(x, y, width, label);
        row.min = min;
        row.max = max;
        row.number = number;
        row.setter = setter;
        row.value = () -> format.apply(number.getAsInt());
        return row;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        long now = Util.getMillis();
        float step = Math.min(1f, (now - last) / 120f);
        last = now;
        hover += ((isHovered() && active ? 1f : 0f) - hover) * step;

        Font font = Minecraft.getInstance().font;
        int x = getX();
        int y = getY();
        int right = x + getWidth();
        graphics.fill(x, y, right, y + getHeight(), Theme.mix(Theme.ROW, Theme.ROW_HOVER, hover));
        Theme.outline(graphics, x, y, getWidth(), getHeight(), Theme.mix(Theme.BORDER, Theme.ACCENT, hover * 0.5f));
        graphics.drawString(font, getMessage(), x + 6, y + 4, active ? Theme.TEXT : Theme.MUTED, false);

        if (state != null) {
            float target = state.getAsBoolean() ? 1f : 0f;
            knob = knob < 0 ? target : knob + (target - knob) * step;
            int sx = right - 26;
            graphics.fill(sx, y + 4, sx + 20, y + 12, Theme.mix(Theme.BORDER, Theme.ACCENT, knob));
            int kx = sx + 1 + Math.round(12 * knob);
            graphics.fill(kx, y + 5, kx + 6, y + 11, Theme.TEXT);
            return;
        }

        String text = value.get();
        int textRight = right - 6;
        if (number != null) {
            int sx = right - TRACK - 6;
            int filled = Math.round(TRACK * (number.getAsInt() - min) / (float) (max - min));
            graphics.fill(sx, y + 7, sx + TRACK, y + 9, Theme.BORDER);
            graphics.fill(sx, y + 7, sx + filled, y + 9, Theme.ACCENT);
            graphics.fill(sx + filled - 1, y + 4, sx + filled + 1, y + 12, Theme.TEXT);
            textRight = sx - 6;
        }
        graphics.drawString(font, text, textRight - font.width(text), y + 4, Theme.MUTED, false);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        if (number != null) slide(event.x());
        else action.run();
    }

    @Override
    public void onDrag(MouseButtonEvent event, double dragX, double dragY) {
        if (number != null) slide(event.x());
    }

    private void slide(double mouseX) {
        double t = Math.clamp((mouseX - (getX() + getWidth() - TRACK - 6)) / TRACK, 0.0, 1.0);
        setter.accept(min + (int) Math.round(t * (max - min)));
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
