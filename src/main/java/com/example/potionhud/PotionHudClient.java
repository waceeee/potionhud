package com.example.potionhud;

import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;

public class PotionHudClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        PotionHudConfig.load();
        HudElementRegistry.addLast(Identifier.of("potionhud", "effects"), (context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            PotionHudConfig cfg = PotionHudConfig.get();
            if (!cfg.enabled || client.player == null || client.options.hudHidden) return;
            if (client.currentScreen instanceof PotionHudConfigScreen
                    || client.currentScreen instanceof ColorPickerScreen) return;
            List<PotionHudRenderer.Entry> entries = PotionHudRenderer.collect(client);
            if (!entries.isEmpty()) PotionHudRenderer.render(context, entries, cfg);
        });
    }
}
