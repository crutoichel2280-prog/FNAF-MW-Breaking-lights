package com.crutoichel2280.breakinglights.client;

import com.crutoichel2280.breakinglights.BreakingLights;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.ovdr.fnafmw.registry.MWBlocks;

@EventBusSubscriber(modid = BreakingLights.MOD_ID, value = Dist.CLIENT)
public final class BreakingLightsClientEvents {
    private BreakingLightsClientEvents() {
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || event.getEntity() != minecraft.player || minecraft.level == null) {
            return;
        }

        BlockPos pos = event.getPos().immutable();
        if (minecraft.level.getBlockState(pos).is(MWBlocks.ELEVATOR_LIGHT.get())) {
            BreakingLightsSelection.set(pos);
            // Left-click selects the light instead of starting to break it.
            event.setCanceled(true);
        } else {
            BreakingLightsSelection.clear();
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        while (BreakingLightsKeybinds.OPEN_MENU.consumeClick()) {
            Minecraft minecraft = Minecraft.getInstance();
            BlockPos selected = BreakingLightsSelection.get();
            if (minecraft.player != null && minecraft.level != null && selected != null
                    && minecraft.level.getBlockState(selected).is(MWBlocks.ELEVATOR_LIGHT.get())) {
                minecraft.setScreen(new BreakingLightsScreen(selected));
            } else {
                BreakingLightsSelection.clear();
            }
        }
    }
}
