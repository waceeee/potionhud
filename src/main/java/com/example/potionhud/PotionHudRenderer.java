package com.example.potionhud;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.registry.RegistryKey;
import net.minecraft.text.MutableText;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2fStack;

public class PotionHudRenderer {
    public record Entry(Identifier icon, Text name, Text time) {}

    public static List<Entry> collect(MinecraftClient client) {
        List<Entry> list = new ArrayList<>();
        if (client.player == null || client.world == null) return list;
        float tickRate = client.world.getTickManager().getTickRate();

        for (StatusEffectInstance effect : client.player.getStatusEffects()) {
            Identifier id = effect.getEffectType().getKey()
                    .map(RegistryKey::getValue)
                    .orElse(Identifier.ofVanilla("speed"));
            MutableText name = effect.getEffectType().value().getName().copy();
            int amplifier = effect.getAmplifier();
            if (amplifier > 0) {
                name.append(" ").append(Text.translatable("enchantment.level." + (amplifier + 1)));
            }
            Text time = StatusEffectUtil.getDurationText(effect, 1.0f, tickRate);
            Identifier icon = Identifier.of(id.getNamespace(), "textures/mob_effect/" + id.getPath() + ".png");
            list.add(new Entry(icon, name, time));
        }
        return list;
    }

    public static List<Entry> sample() {
        return List.of(
                sample("haste", "Спешка", "00:33"),
                sample("fire_resistance", "Огнестой", "03:31"),
                sample("strength", "Сила IV", "00:33"),
                sample("invisibility", "Инвиз", "03:50"),
                sample("speed", "Скорость III", "04:11"));
    }

    private static Entry sample(String effect, String name, String time) {
        return new Entry(Identifier.ofVanilla("textures/mob_effect/" + effect + ".png"),
                Text.literal(name), Text.literal(time));
    }

    public static List<Identifier> listFonts() {
        List<Identifier> fonts = new ArrayList<>();
        var found = MinecraftClient.getInstance().getResourceManager()
                .findResources("font", id -> id.getPath().endsWith(".json"));
        for (Identifier id : found.keySet()) {
            String path = id.getPath();
            String name = path.substring("font/".length(), path.length() - ".json".length());
            if (!name.contains("/")) fonts.add(Identifier.of(id.getNamespace(), name));
        }
        Identifier def = Identifier.ofVanilla("default");
        fonts.remove(def);
        fonts.sort(Comparator.comparing(Identifier::toString));
        fonts.add(0, def);
        return fonts;
    }

    /** Рисует HUD и возвращает его размер {ширина, высота} с учётом масштаба. */
    public static int[] render(DrawContext context, List<Entry> entries, PotionHudConfig cfg) {
        TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;
        Matrix3x2fStack matrices = context.getMatrices();
        matrices.pushMatrix();
        matrices.translate(cfg.x, cfg.y);
        matrices.scale(cfg.scale, cfg.scale);

        int y = 0;
        int width = 0;
        int textX = cfg.showIcons ? 18 + cfg.iconGap : 0;
        Identifier parsed = Identifier.tryParse(cfg.font);
        StyleSpriteSource font = new StyleSpriteSource.Font(
                parsed != null ? parsed : Identifier.ofVanilla("default"));
        int nameColor = 0xFF000000 | cfg.nameColor;
        int timerColor = 0xFF000000 | cfg.timerColor;

        for (Entry entry : entries) {
            Text name = entry.name().copy().styled(style -> style.withFont(font));
            Text time = entry.time().copy().styled(style -> style.withFont(font));
            if (cfg.showIcons) {
                context.drawTexture(RenderPipelines.GUI_TEXTURED, entry.icon(), 0, y, 0f, 0f, 18, 18, 18, 18);
            }
            context.drawText(textRenderer, name, textX, y, nameColor, cfg.shadow);
            context.drawText(textRenderer, time, textX, y + 9, timerColor, cfg.shadow);
            width = Math.max(width, textX + Math.max(textRenderer.getWidth(name), textRenderer.getWidth(time)));
            y += 18 + cfg.lineGap;
        }

        matrices.popMatrix();
        int height = Math.max(0, y - cfg.lineGap);
        return new int[] {(int) (width * cfg.scale), (int) (height * cfg.scale)};
    }
}
