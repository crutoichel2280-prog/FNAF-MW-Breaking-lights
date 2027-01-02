package com.crutoichel2280.breakinglights.client;

import net.minecraft.core.BlockPos;

/** Client-side target selected with a left-click. */
public final class BreakingLightsSelection {
    private static BlockPos selected;

    private BreakingLightsSelection() {
    }

    public static void set(BlockPos pos) {
        selected = pos.immutable();
    }

    public static BlockPos get() {
        return selected;
    }

    public static void clear() {
        selected = null;
    }
}
