package com.crutoichel2280.breakinglights.event;

import com.crutoichel2280.breakinglights.data.BrokenLightsData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.ovdr.fnafmw.registry.MWBlocks;
import net.ovdr.fnafmw.registry.MWItems;
import net.ovdr.fnafmw.level.item.FazwrenchItem;

public final class BreakingLightsEvents {
    private BreakingLightsEvents() {
    }

    public static void onLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            BrokenLightsData.get(serverLevel).tick(serverLevel);
        }
    }

    /** Left-clicking an Elevator Light selects it and must not break the block. */
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) return;
        if (!serverLevel.getBlockState(event.getPos()).is(MWBlocks.ELEVATOR_LIGHT.get())) return;
        event.setCanceled(true);
    }

    /** Sneak + right-click with Fazwrench repairs an already broken light. */
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) return;
        if (!event.getEntity().isCrouching()) return;

        ItemStack held = event.getEntity().getItemInHand(event.getHand());
        if (!held.is(MWItems.FAZWRENCH.get())) return;
        if (!serverLevel.getBlockState(event.getPos()).is(MWBlocks.ELEVATOR_LIGHT.get())) return;

        BrokenLightsData data = BrokenLightsData.get(serverLevel);
        if (data.repair(serverLevel, event.getPos())) {
            FazwrenchItem.consumeDurability(held, event.getEntity(), event.getHand());
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }
}
