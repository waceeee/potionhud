package com.example.potionhud.mixin;

import com.example.potionhud.PotionHudConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "renderStatusEffectOverlay", at = @At("HEAD"), cancellable = true)
    private void potionhud$hideVanilla(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        PotionHudConfig cfg = PotionHudConfig.get();
        if (cfg.enabled && cfg.hideVanilla) ci.cancel();
    }
}
