package com.github.smallinger.gammatweaks.statuseffect;

import com.github.smallinger.gammatweaks.Config;
import com.github.smallinger.gammatweaks.manager.GammaManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class StatusEffectManager {
    private static final Minecraft client = Minecraft.getInstance();

    // Bare MobEffect (no Holder wrapper) in 1.20.1
    public static final GammaStatusEffect BRIGHT =
            new GammaStatusEffect("bright", MobEffectCategory.BENEFICIAL, 0xFFFFFF);
    public static final GammaStatusEffect DIM =
            new GammaStatusEffect("dim", MobEffectCategory.HARMFUL, 0x000000);
    public static final GammaStatusEffect NIGHT_VISION =
            new GammaStatusEffect("night_vision", MobEffectCategory.BENEFICIAL, 0x1F1FA1);

    // Track whether we're the ones who added the invisible vanilla NIGHT_VISION effect.
    // Prevents us from stomping on a real potion / /effect give that the player already has.
    private static boolean gtOwnedVanillaNightVision = false;

    private StatusEffectManager() {
    }

    public static void updateAllEffects() {
        updateGammaStatusEffect();
        updateNightVision();
    }

    public static void updateNightVision() {
        LocalPlayer player = client.player;
        if (player == null) return;

        boolean shouldEnable = Config.isNightVisionEnabled() || Config.DYNAMIC_NV_ENABLED.get();

        // Apply the REAL vanilla MobEffects.NIGHT_VISION invisibly, so that mods that optimize
        // the lightmap (Embeddium/Rubidium/Sodium) — which check the player's actual effects
        // rather than the vanilla invokevirtual we @Redirect — still light up the world.
        if (shouldEnable) {
            MobEffectInstance existing = player.getEffect(MobEffects.NIGHT_VISION);
            // Refresh if missing or nearly expired; also (re)take ownership when we did not previously have one.
            if (existing == null || existing.getDuration() < 400) {
                MobEffectInstance invisibleNV = new MobEffectInstance(
                        MobEffects.NIGHT_VISION,
                        Integer.MAX_VALUE, 0,
                        false,   // ambient
                        false,   // visible particles
                        false    // show icon in HUD
                );
                player.addEffect(invisibleNV);
                gtOwnedVanillaNightVision = true;
            }
        } else if (gtOwnedVanillaNightVision) {
            // Only remove if we're the ones who added it (leave real potion NV alone).
            player.removeEffect(MobEffects.NIGHT_VISION);
            gtOwnedVanillaNightVision = false;
        }

        // Separately, our synthetic status effect (the HUD-badge one) opt-in via SHOW_NV_STATUS_EFFECT.
        if (Config.isNightVisionEnabled() && Config.SHOW_NV_STATUS_EFFECT.get()) {
            addPermEffect(player, NIGHT_VISION);
        } else {
            player.removeEffect(NIGHT_VISION);
        }
    }

    public static void updateGammaStatusEffect() {
        LocalPlayer player = client.player;
        if (player == null) return;

        if (Config.SHOW_GAMMA_STATUS_EFFECT.get()) {
            int gamma = GammaManager.getGammaPercentage();
            if (gamma > 100) {
                if (!player.hasEffect(BRIGHT)) {
                    player.removeEffect(DIM);
                    addPermEffect(player, BRIGHT);
                }
                return;
            } else if (gamma < 0) {
                if (!player.hasEffect(DIM)) {
                    player.removeEffect(BRIGHT);
                    addPermEffect(player, DIM);
                }
                return;
            }
        }
        player.removeEffect(DIM);
        player.removeEffect(BRIGHT);
    }

    private static void addPermEffect(LocalPlayer player, MobEffect effect) {
        MobEffectInstance statusEffect = new MobEffectInstance(effect, -1, 0, false, false, true);
        player.addEffect(statusEffect);
    }
}
