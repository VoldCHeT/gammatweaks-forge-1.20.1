package com.github.smallinger.gammatweaks.keybindings;

import com.github.smallinger.gammatweaks.manager.GammaManager;
import com.github.smallinger.gammatweaks.manager.NightVisionManager;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.client.settings.KeyModifier;
import org.lwjgl.glfw.GLFW;

import static com.github.smallinger.gammatweaks.GammaTweaks.MODID;

public class KeyBindings {

    private static final String GAMMA_CATEGORY = "key.categories." + MODID + ".gamma";
    private static final String NIGHT_VISION_CATEGORY = "key.categories." + MODID + ".nightvision";

    public static KeyMapping GAMMA_TOGGLE;
    public static KeyMapping GAMMA_INCREASE;
    public static KeyMapping GAMMA_DECREASE;
    public static KeyMapping GAMMA_MAX;
    public static KeyMapping GAMMA_MIN;
    public static KeyMapping NIGHT_VISION_TOGGLE;
    public static KeyMapping NIGHT_VISION_INCREASE;
    public static KeyMapping NIGHT_VISION_DECREASE;

    public static void register(RegisterKeyMappingsEvent event) {
        GAMMA_TOGGLE = make("key.gammatweaks.gammaToggle", GLFW.GLFW_KEY_G, GAMMA_CATEGORY);
        event.register(GAMMA_TOGGLE);

        GAMMA_INCREASE = make("key.gammatweaks.increaseGamma", GLFW.GLFW_KEY_UP, GAMMA_CATEGORY);
        event.register(GAMMA_INCREASE);

        GAMMA_DECREASE = make("key.gammatweaks.decreaseGamma", GLFW.GLFW_KEY_DOWN, GAMMA_CATEGORY);
        event.register(GAMMA_DECREASE);

        GAMMA_MAX = make("key.gammatweaks.maxGamma", GLFW.GLFW_KEY_UNKNOWN, GAMMA_CATEGORY);
        event.register(GAMMA_MAX);

        GAMMA_MIN = make("key.gammatweaks.minGamma", GLFW.GLFW_KEY_UNKNOWN, GAMMA_CATEGORY);
        event.register(GAMMA_MIN);

        NIGHT_VISION_TOGGLE = make("key.gammatweaks.nightVisionToggle", GLFW.GLFW_KEY_H, NIGHT_VISION_CATEGORY);
        event.register(NIGHT_VISION_TOGGLE);

        NIGHT_VISION_INCREASE = make("key.gammatweaks.increaseNightVision", GLFW.GLFW_KEY_RIGHT, NIGHT_VISION_CATEGORY);
        event.register(NIGHT_VISION_INCREASE);

        NIGHT_VISION_DECREASE = make("key.gammatweaks.decreaseNightVision", GLFW.GLFW_KEY_LEFT, NIGHT_VISION_CATEGORY);
        event.register(NIGHT_VISION_DECREASE);
    }

    private static KeyMapping make(String description, int glfwKey, String category) {
        return new KeyMapping(
                description,
                KeyConflictContext.IN_GAME,
                KeyModifier.NONE,
                InputConstants.Type.KEYSYM.getOrCreate(glfwKey),
                category
        );
    }

    public static void handleKeyInputs() {
        if (GAMMA_TOGGLE == null) return;

        while (GAMMA_TOGGLE.consumeClick())       GammaManager.toggleGamma();
        while (GAMMA_INCREASE.consumeClick())     GammaManager.increaseGamma(0);
        while (GAMMA_DECREASE.consumeClick())     GammaManager.decreaseGamma(0);
        while (GAMMA_MAX.consumeClick())          GammaManager.maxGamma();
        while (GAMMA_MIN.consumeClick())          GammaManager.minGamma();
        while (NIGHT_VISION_TOGGLE.consumeClick())    NightVisionManager.toggleNightVision();
        while (NIGHT_VISION_INCREASE.consumeClick())  NightVisionManager.increaseNightVision(0);
        while (NIGHT_VISION_DECREASE.consumeClick())  NightVisionManager.decreaseNightVision(0);
    }
}
