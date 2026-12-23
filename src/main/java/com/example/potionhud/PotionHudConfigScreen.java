package com.example.potionhud;

import java.util.List;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class PotionHudConfigScreen extends Screen {
    private final Screen parent;
    private final PotionHudConfig cfg = PotionHudConfig.get();
    private boolean dragging;
    private int offX, offY;
    private int boxW = 100, boxH = 100;
    private ButtonWidget nameBtn, timeBtn, fontBtn;

    public PotionHudConfigScreen(Screen parent) {
        super(Text.literal("Potion HUD"));
        this.parent = parent;
    }

    private Text onOff(String label, boolean value) {
        return Text.literal(label + ": " + (value ? "Вкл" : "Выкл"));
    }

    @Override
    protected void init() {
        int w = 110, gap = 4;
        int left = (width - (w * 4 + gap * 3)) / 2;
        int row2 = height - 52;
        int row3 = height - 28;
        int row1 = row2 - 24;

        addDrawableChild(ButtonWidget.builder(onOff("HUD", cfg.enabled), b -> {
            cfg.enabled = !cfg.enabled;
            b.setMessage(onOff("HUD", cfg.enabled));
        }).dimensions(left, row2, w, 20).build());

        addDrawableChild(ButtonWidget.builder(onOff("Иконки", cfg.showIcons), b -> {
            cfg.showIcons = !cfg.showIcons;
            b.setMessage(onOff("Иконки", cfg.showIcons));
        }).dimensions(left + w + gap, row2, w, 20).build());

        addDrawableChild(ButtonWidget.builder(onOff("Тень", cfg.shadow), b -> {
            cfg.shadow = !cfg.shadow;
            b.setMessage(onOff("Тень", cfg.shadow));
        }).dimensions(left + (w + gap) * 2, row2, w, 20).build());

        addDrawableChild(ButtonWidget.builder(onOff("Скрыть ваниль", cfg.hideVanilla), b -> {
            cfg.hideVanilla = !cfg.hideVanilla;
            b.setMessage(onOff("Скрыть ваниль", cfg.hideVanilla));
        }).dimensions(left + (w + gap) * 3, row2, w, 20).build());

        List<Identifier> fonts = PotionHudRenderer.listFonts();
        fontBtn = addDrawableChild(ButtonWidget.builder(fontLabel(), b -> {
            int next = (fonts.indexOf(Identifier.tryParse(cfg.font)) + 1) % fonts.size();
            cfg.font = fonts.get(next).toString();
            b.setMessage(fontLabel());
        }).dimensions(left, row1, w * 2 + gap, 20).build());

        addDrawableChild(new GapSlider(left + (w + gap) * 2, row1, w, 20));
        addDrawableChild(new IconGapSlider(left + (w + gap) * 3, row1, w, 20));
        addDrawableChild(new ScaleSlider(left, row3, w, 20));

        nameBtn = addDrawableChild(ButtonWidget.builder(Text.literal("Цвет текста"), b ->
                client.setScreen(new ColorPickerScreen(this, cfg.nameColor, c -> cfg.nameColor = c))
        ).dimensions(left + w + gap, row3, w, 20).build());

        timeBtn = addDrawableChild(ButtonWidget.builder(Text.literal("Цвет таймера"), b ->
                client.setScreen(new ColorPickerScreen(this, cfg.timerColor, c -> cfg.timerColor = c))
        ).dimensions(left + (w + gap) * 2, row3, w, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), b -> close())
                .dimensions(left + (w + gap) * 3, row3, w, 20).build());
    }

    private Text fontLabel() {
        Identifier id = Identifier.tryParse(cfg.font);
        String name = id == null ? cfg.font
                : "minecraft".equals(id.getNamespace()) ? id.getPath() : id.toString();
        return Text.literal("Шрифт: " + name);
    }

    private void swatch(DrawContext context, ButtonWidget button, int color) {
        int right = button.getX() + button.getWidth() - 4;
        int left = right - 12;
        int top = button.getY() + 4;
        context.fill(left, top, right, top + 12, 0xFF000000 | color);
        context.drawStrokedRectangle(left, top, 12, 12, 0xFFFFFFFF);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        swatch(context, nameBtn, cfg.nameColor);
        swatch(context, timeBtn, cfg.timerColor);

        List<PotionHudRenderer.Entry> entries = PotionHudRenderer.collect(client);
        if (entries.isEmpty()) entries = PotionHudRenderer.sample();
        int[] size = PotionHudRenderer.render(context, entries, cfg);
        boxW = size[0];
        boxH = size[1];
        context.drawStrokedRectangle(cfg.x - 2, cfg.y - 2, boxW + 4, boxH + 4, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Перетащи HUD мышкой, чтобы переместить"), width / 2, 8, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        double mx = click.x(), my = click.y();
        if (click.button() == 0 && mx >= cfg.x - 2 && mx <= cfg.x + boxW + 2
                && my >= cfg.y - 2 && my <= cfg.y + boxH + 2) {
            dragging = true;
            offX = (int) mx - cfg.x;
            offY = (int) my - cfg.y;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragging) {
            cfg.x = Math.max(0, Math.min(width - Math.max(boxW, 10), (int) click.x() - offX));
            cfg.y = Math.max(0, Math.min(height - Math.max(boxH, 10), (int) click.y() - offY));
            return true;
        }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragging = false;
        return super.mouseReleased(click);
    }

    @Override
    public void close() {
        PotionHudConfig.save();
        client.setScreen(parent);
    }

    private class ScaleSlider extends SliderWidget {
        ScaleSlider(int x, int y, int w, int h) {
            super(x, y, w, h, Text.empty(), (cfg.scale - 0.5) / 2.5);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal("Размер: " + String.format("%.2f", cfg.scale)));
        }

        @Override
        protected void applyValue() {
            cfg.scale = (float) (0.5 + value * 2.5);
        }
    }

    private class GapSlider extends SliderWidget {
        GapSlider(int x, int y, int w, int h) {
            super(x, y, w, h, Text.empty(), (cfg.lineGap + 20) / 40.0);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal("Расстояние: " + cfg.lineGap));
        }

        @Override
        protected void applyValue() {
            cfg.lineGap = (int) Math.round(value * 40.0) - 20;
        }
    }

    private class IconGapSlider extends SliderWidget {
        IconGapSlider(int x, int y, int w, int h) {
            super(x, y, w, h, Text.empty(), (cfg.iconGap + 10) / 30.0);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal("Иконка-текст: " + cfg.iconGap));
        }

        @Override
        protected void applyValue() {
            cfg.iconGap = (int) Math.round(value * 30.0) - 10;
        }
    }
}
