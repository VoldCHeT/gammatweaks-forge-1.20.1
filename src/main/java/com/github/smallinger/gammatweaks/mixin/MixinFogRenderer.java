package com.github.smallinger.gammatweaks.mixin;

import com.github.smallinger.gammatweaks.Config;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(FogRenderer.class)
abstract class MixinFogRenderer {

    /**
     * Allow the Night Vision fog color boost even when we fake the effect.
     * 1.20.1 signature uses bare MobEffect (Holder was introduced in 1.21).
     */
    @Redirect(method = "setupColor", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;hasEffect(Lnet/minecraft/world/effect/MobEffect;)Z", ordinal = 0))
    private static boolean hasNightVision(LivingEntity entity, MobEffect effect) {
        return (Config.BRIGHTEN_FOG_COLOR.get() && Config.isNightVisionEnabled()) || entity.hasEffect(effect);
    }
}
