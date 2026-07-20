package com.github.smallinger.gammatweaks.mixin;

import com.github.smallinger.gammatweaks.manager.GammaManager;
import com.github.smallinger.gammatweaks.manager.NightVisionManager;
import com.github.smallinger.gammatweaks.statuseffect.GammaStatusEffect;
import com.github.smallinger.gammatweaks.statuseffect.StatusEffectManager;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobEffectUtil.class)
public class MixinMobEffectUtil {

    /**
     * Show the gamma / night vision percentage instead of the MobEffect duration.
     * 1.20.1: formatDuration takes (MobEffectInstance, float) — no ticksPerSecond arg.
     * MobEffectInstance#getEffect() returns MobEffect (bare, no Holder).
     */
    @Inject(method = "formatDuration", at = @At("HEAD"), cancellable = true)
    private static void getPercentageText(MobEffectInstance effect, float durationFactor, CallbackInfoReturnable<Component> info) {
        MobEffect type = effect.getEffect();
        if (type instanceof GammaStatusEffect) {
            int percentage = type == StatusEffectManager.NIGHT_VISION
                    ? NightVisionManager.getNightVisionPercentage()
                    : GammaManager.getGammaPercentage();
            info.setReturnValue(Component.literal(percentage + "%"));
        }
    }
}
