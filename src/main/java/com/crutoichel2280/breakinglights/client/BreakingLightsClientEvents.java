package com.crutoichel2280.breakinglights.client;

import com.crutoichel2280.breakinglights.BreakingLights;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = BreakingLights.MOD_ID, value = Dist.CLIENT)
public final class BreakingLightsClientEvents {
    private BreakingLightsClientEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        while (BreakingLightsKeybinds.OPEN_MENU.consumeClick()) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player != null && minecraft.level != null) {
                minecraft.setScreen(new BreakingLightsScreen());
            }
        }
    }
}
