package com.example.potionhud;

import java.awt.Color;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class ColorPickerScreen extends Screen {
    private static final int SV = 100;
    private static final int[] PRESETS = {
            0xFFFFFF, 0xAAAAAA, 0x555555, 0x000000, 0xFF5555, 0xFF0000, 0xFFAA00, 0xFFFF55,
            0x55FF55, 0x00AA00, 0x55FFFF, 0x00AAAA, 0x5555FF, 0x0000AA, 0xFF55FF, 0xAA00AA};

    private final Screen parent;
    private final IntConsumer onChange;
    private float h, s, v;
    private int mode;
    private int px, py;

    public ColorPickerScreen(Screen parent, int color, IntConsumer onChange) {
        super(Text.literal("Палитра"));
        this.parent = parent;
        this.onChange = onChange;
        setRgb(color);
    }

    private void setRgb(int color) {
        float[] hsb = Color.RGBtoHSB(color >> 16 & 255, color >> 8 & 255, color & 255, null);
        h = hsb[0];
        s = hsb[1];
        v = hsb[2];
    }

    private int rgb() {
        return Color.HSBtoRGB(h, s, v) & 0xFFFFFF;
    }

    private void apply() {
        onChange.accept(rgb());
    }

    @Override
    protected void init() {
        px = width / 2 - 70;
        py = height / 2 - 70;
        addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), b -> close())
                .dimensions(width / 2 - 50, py + 150, 100, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        for (int i = 0; i < SV; i += 2) {
            int top = 0xFF000000 | Color.HSBtoRGB(h, i / 99f, 1f);
            context.fillGradient(px + i, py, px + i + 2, py + SV, top, 0xFF000000);
        }
        int hx = px + 110;
        for (int i = 0; i < SV; i += 2) {
            context.fill(hx, py + i, hx + 14, py + i + 2, 0xFF000000 | Color.HSBtoRGB(i / 99f, 1f, 1f));
        }
        context.drawStrokedRectangle(px - 1, py - 1, 102, 102, 0xFFFFFFFF);
        context.drawStrokedRectangle(hx - 1, py - 1, 16, 102, 0xFFFFFFFF);

        int cx = px + (int) (s * 99f);
        int cy = py + (int) ((1f - v) * 99f);
        context.drawStrokedRectangle(cx - 3, cy - 3, 7, 7, 0xFFFFFFFF);
        int hy = py + (int) (h * 99f);
        context.fill(hx - 2, hy - 1, hx + 16, hy + 1, 0xFFFFFFFF);

        context.fill(px + 132, py, px + 152, py + 20, 0xFF000000 | rgb());
        context.drawStrokedRectangle(px + 131, py - 1, 22, 22, 0xFFFFFFFF);

        for (int i = 0; i < PRESETS.length; i++) {
            int x = px + i % 8 * 18;
            int y = py + 108 + i / 8 * 18;
            context.fill(x, y, x + 16, y + 16, 0xFF000000 | PRESETS[i]);
            context.drawStrokedRectangle(x, y, 16, 16, 0xFF777777);
        }
        PotionHudRenderer.render(context, PotionHudRenderer.sample(), PotionHudConfig.get());
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static float clamp(float f) {
        return Math.max(0f, Math.min(1f, f));
    }

    private void update(double mx, double my) {
        if (mode == 1) {
            s = clamp((float) ((mx - px) / 99.0));
            v = 1f - clamp((float) ((my - py) / 99.0));
        } else if (mode == 2) {
            h = clamp((float) ((my - py) / 99.0));
        }
        apply();
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        if (click.button() != 0) return false;
        double mx = click.x(), my = click.y();
        if (inside(mx, my, px, py, SV, SV)) mode = 1;
        else if (inside(mx, my, px + 110, py, 14, SV)) mode = 2;
        if (mode != 0) {
            update(mx, my);
            return true;
        }
        for (int i = 0; i < PRESETS.length; i++) {
            if (inside(mx, my, px + i % 8 * 18, py + 108 + i / 8 * 18, 16, 16)) {
                setRgb(PRESETS[i]);
                apply();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (mode != 0) {
            update(click.x(), click.y());
            return true;
        }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        mode = 0;
        return super.mouseReleased(click);
    }

    @Override
    public void close() {
        PotionHudConfig.save();
        client.setScreen(parent);
    }
}
