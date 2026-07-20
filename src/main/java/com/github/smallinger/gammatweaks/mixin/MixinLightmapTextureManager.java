package com.github.smallinger.gammatweaks.mixin;

import com.github.smallinger.gammatweaks.Config;
import com.github.smallinger.gammatweaks.manager.GammaManager;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.effect.MobEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LightTexture.class)
abstract class MixinLightmapTextureManager {

    /**
     * Allow negative gamma to pass through the vanilla Math.max clamp.
     * NOTE: ordinal 0 was correct for 1.21; the first Math.max(FF) call in updateLightTexture
     * may differ in 1.20.1. If negative gamma does not darken the world, adjust the ordinal
     * (try 1, 2, 3...) until the correct call is intercepted.
     */
    @ModifyExpressionValue(method = "updateLightTexture", at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(FF)F", ordinal = 0))
    private float allowNegativeGamma(float original) {
        float gamma = (float) GammaManager.getGamma();
        if (gamma < 0) {
            return gamma;
        }
        return original;
    }

    /**
     * Fake the Night Vision status effect check so our synthetic night vision brightens the lightmap.
     * 1.20.1 signature uses bare MobEffect (Holder was introduced in 1.21).
     */
    @Redirect(method = "updateLightTexture", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;hasEffect(Lnet/minecraft/world/effect/MobEffect;)Z", ordinal = 0))
    private boolean hasNightVision(LocalPlayer player, MobEffect effect) {
        return Config.isNightVisionEnabled() || Config.DYNAMIC_NV_ENABLED.get() || player.hasEffect(effect);
    }
}
