package com.github.smallinger.gammatweaks.mixin;

import com.github.smallinger.gammatweaks.statuseffect.GammaStatusEffect;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.MobEffectTextureManager;
import net.minecraft.world.effect.MobEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobEffectTextureManager.class)
public abstract class MixinMobEffectTextureManager {

    /**
     * Provide a sprite for our synthetic gamma effects that bypass the mob effect registry.
     * In 1.20.1 MobEffectTextureManager#get takes a bare MobEffect (not Holder<MobEffect>).
     */
    @Inject(method = "get", at = @At("HEAD"), cancellable = true)
    private void gammatweaks$provideGammaSprite(MobEffect effect, CallbackInfoReturnable<TextureAtlasSprite> cir) {
        if (effect instanceof GammaStatusEffect gammaEffect) {
            TextureAtlasSprite sprite = ((TextureAtlasHolderAccessor) this).gammatweaks$invokeGetSprite(gammaEffect.getIdentifier());
            cir.setReturnValue(sprite);
        }
    }
}
