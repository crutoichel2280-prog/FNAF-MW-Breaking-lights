package com.crutoichel2280.breakinglights.client;

import com.crutoichel2280.breakinglights.BreakingLights;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.util.InputConstants;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = BreakingLights.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = net.neoforged.api.distmarker.Dist.CLIENT)
public final class BreakingLightsKeybinds {
    public static final KeyMapping OPEN_MENU = new KeyMapping(
            "key.breaking_lights.open_menu",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_B,
            "key.categories.breaking_lights"
    );

    private BreakingLightsKeybinds() {
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(OPEN_MENU);
    }
}
