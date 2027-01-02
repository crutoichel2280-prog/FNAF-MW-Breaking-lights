package com.crutoichel2280.breakinglights.network;

import com.crutoichel2280.breakinglights.BreakingLights;
import com.crutoichel2280.breakinglights.data.BrokenLightsData;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.ovdr.fnafmw.registry.MWBlocks;

@EventBusSubscriber(modid = BreakingLights.MOD_ID, bus = Bus.MOD)
public final class BreakingLightsNetwork {
    private BreakingLightsNetwork() {
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1")
                .playToServer(SelectModePayload.TYPE, SelectModePayload.CODEC,
                        (payload, context) -> context.enqueueWork(() -> {
                            if (payload.mode() < 0 || payload.mode() > 3) {
                                return;
                            }

                            var player = context.player();
                            ServerLevel level = player.serverLevel();
                            var pos = payload.pos();

                            // Reject stale or forged targets that are not nearby Elevator Lights.
                            if (player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 64.0) {
                                return;
                            }
                            if (!level.getBlockState(pos).is(MWBlocks.ELEVATOR_LIGHT.get())) {
                                return;
                            }

                            BrokenLightsData.get(level).setMode(level, pos, payload.mode());
                        }));
    }
}
