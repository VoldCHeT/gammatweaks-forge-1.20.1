package com.github.smallinger.gammatweaks.mixin;

import com.github.smallinger.gammatweaks.Config;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
abstract class MixinGameRenderer {

    /**
     * Override night-vision strength when our synthetic effect is active; otherwise fall through
     * to vanilla by not cancelling.
     * (MixinExtras 0.3.x pinned for Forge 1.20.1 doesn't have @WrapMethod, so we use @Inject.)
     */
    @Inject(method = "getNightVisionScale", at = @At("HEAD"), cancellable = true)
    private static void adjustNightVisionStrength(LivingEntity entity, float tickProgress, CallbackInfoReturnable<Float> cir) {
        if (Config.isNightVisionEnabled() || Config.DYNAMIC_NV_ENABLED.get()) {
            cir.setReturnValue((float) (Config.getNightVisionValue() / 100.0));
        }
    }
}
