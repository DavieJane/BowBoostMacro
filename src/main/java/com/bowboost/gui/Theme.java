package com.bowboost.gui;

import net.minecraft.client.gui.GuiGraphics;

public final class Theme {
    public static final int BACKGROUND = 0xF20B0C0F;
    public static final int ROW = 0xFF121318;
    public static final int ROW_HOVER = 0xFF1A1C23;
    public static final int BORDER = 0xFF2C2F38;
    public static final int ACCENT = 0xFF3B82F6;
    public static final int TEXT = 0xFFE6E8EE;
    public static final int MUTED = 0xFF858A96;

    private Theme() {}

    public static void panel(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + height, BACKGROUND);
        outline(graphics, x, y, width, height, BORDER);
    }

    public static void outline(GuiGraphics graphics, int x, int y, int width, int height, int color) {
        graphics.fill(x, y, x + width, y + 1, color);
        graphics.fill(x, y + height - 1, x + width, y + height, color);
        graphics.fill(x, y + 1, x + 1, y + height - 1, color);
        graphics.fill(x + width - 1, y + 1, x + width, y + height - 1, color);
    }

    /** Blends two ARGB colours, t from 0 to 1. */
    public static int mix(int from, int to, float t) {
        int result = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int a = from >>> shift & 0xFF;
            int b = to >>> shift & 0xFF;
            result |= Math.round(a + (b - a) * t) << shift;
        }
        return result;
    }
}
