package com.crutoichel2280.breakinglights.network;

import com.crutoichel2280.breakinglights.BreakingLights;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(modid = BreakingLights.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class BreakingLightsNetwork {
    private BreakingLightsNetwork() {
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1")
                .playToServer(SelectModePayload.TYPE, SelectModePayload.CODEC,
                        (payload, context) -> {
                            if (payload.mode() >= 0 && payload.mode() <= 3) {
                                context.player().getPersistentData().putInt("breaking_lights_selected_mode", payload.mode());
                            }
                        });
    }
}
