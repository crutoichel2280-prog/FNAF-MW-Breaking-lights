package com.crutoichel2280.breakinglights;

import com.crutoichel2280.breakinglights.event.BreakingLightsCommands;
import com.crutoichel2280.breakinglights.event.BreakingLightsEvents;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(BreakingLights.MOD_ID)
public final class BreakingLights {
    public static final String MOD_ID = "breaking_lights";

    public BreakingLights() {
        NeoForge.EVENT_BUS.addListener(BreakingLightsEvents::onLevelTick);
        NeoForge.EVENT_BUS.addListener(BreakingLightsEvents::onLeftClickBlock);
        NeoForge.EVENT_BUS.addListener(BreakingLightsEvents::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(BreakingLightsCommands::register);
    }
}
