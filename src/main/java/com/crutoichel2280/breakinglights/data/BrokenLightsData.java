package com.crutoichel2280.breakinglights.data;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.ovdr.fnafmw.level.block.BaseLightBlock;
import net.ovdr.fnafmw.registry.MWBlocks;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Persistent malfunction state for Elevator Lights.
 * Modes: 0 random flicker, 1 slow cycling, 2 rapid cycling, 3 permanently off.
 */
public final class BrokenLightsData extends SavedData {
    private static final String DATA_NAME = "breaking_lights";
    private static final String TAG_LIGHTS = "Lights";

    public static final SavedData.Factory<BrokenLightsData> FACTORY =
            new SavedData.Factory<>(BrokenLightsData::new, BrokenLightsData::load);

    private final Map<Long, BrokenLight> brokenLights = new HashMap<>();

    public static BrokenLightsData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, DATA_NAME);
    }

    public static BrokenLightsData load(CompoundTag tag, HolderLookup.Provider registries) {
        BrokenLightsData data = new BrokenLightsData();
        ListTag lights = tag.getList(TAG_LIGHTS, Tag.TAG_COMPOUND);
        for (int i = 0; i < lights.size(); i++) {
            CompoundTag light = lights.getCompound(i);
            data.brokenLights.put(light.getLong("Pos"), new BrokenLight(
                    light.getBoolean("OriginalLit"),
                    light.getBoolean("OriginalPowered"),
                    light.getInt("Mode"),
                    light.getLong("NextFlip")
            ));
        }
        return data;
    }

    public boolean markBroken(ServerLevel level, BlockPos pos) {
        return markBroken(level, pos, 0);
    }

    public boolean markBroken(ServerLevel level, BlockPos pos, int mode) {
        if (mode < 0 || mode > 3) return false;
        BlockState state = level.getBlockState(pos);
        if (!state.is(MWBlocks.ELEVATOR_LIGHT.get()) || brokenLights.containsKey(pos.asLong())) return false;

        boolean wasLit = state.hasProperty(BaseLightBlock.LIT) && state.getValue(BaseLightBlock.LIT);
        boolean wasPowered = state.hasProperty(BaseLightBlock.POWERED) && state.getValue(BaseLightBlock.POWERED);
        long nextFlip = wasLit && mode != 3 ? level.getGameTime() + nextInterval(level, mode) : Long.MAX_VALUE;

        brokenLights.put(pos.asLong(), new BrokenLight(wasLit, wasPowered, mode, nextFlip));
        if (state.hasProperty(BaseLightBlock.LIT)) {
            level.setBlock(pos, state.setValue(BaseLightBlock.LIT, false), 3);
        }
        setDirty();
        return true;
    }

    /**
     * Assigns a mode to one selected light. If it is already broken, only that
     * light's malfunction mode and next flicker time are changed.
     */
    public boolean setMode(ServerLevel level, BlockPos pos, int mode) {
        if (mode < 0 || mode > 3) return false;
        BlockState state = level.getBlockState(pos);
        if (!state.is(MWBlocks.ELEVATOR_LIGHT.get())) return false;

        BrokenLight existing = brokenLights.get(pos.asLong());
        if (existing == null) {
            return markBroken(level, pos, mode);
        }

        existing.mode = mode;
        if (mode == 3) {
            if (state.hasProperty(BaseLightBlock.LIT) && state.getValue(BaseLightBlock.LIT)) {
                level.setBlock(pos, state.setValue(BaseLightBlock.LIT, false), 3);
            }
            existing.nextFlipAt = Long.MAX_VALUE;
        } else if (existing.originalLit) {
            existing.nextFlipAt = level.getGameTime() + nextInterval(level, mode);
        } else {
            existing.nextFlipAt = Long.MAX_VALUE;
        }

        setDirty();
        return true;
    }

    public boolean isBroken(BlockPos pos) {
        return brokenLights.containsKey(pos.asLong());
    }

    public boolean repair(ServerLevel level, BlockPos pos) {
        BrokenLight broken = brokenLights.remove(pos.asLong());
        if (broken == null) return false;

        BlockState state = level.getBlockState(pos);
        if (state.is(MWBlocks.ELEVATOR_LIGHT.get())) {
            if (state.hasProperty(BaseLightBlock.POWERED)) state = state.setValue(BaseLightBlock.POWERED, broken.originalPowered);
            if (state.hasProperty(BaseLightBlock.LIT)) state = state.setValue(BaseLightBlock.LIT, broken.originalLit);
            level.setBlock(pos, state, 3);
        }
        setDirty();
        return true;
    }

    public void tick(ServerLevel level) {
        if (brokenLights.isEmpty()) return;
        boolean changed = false;
        Iterator<Map.Entry<Long, BrokenLight>> iterator = brokenLights.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<Long, BrokenLight> entry = iterator.next();
            BlockPos pos = BlockPos.of(entry.getKey());
            if (!level.hasChunkAt(pos)) continue;

            BlockState state = level.getBlockState(pos);
            if (!state.is(MWBlocks.ELEVATOR_LIGHT.get())) {
                iterator.remove();
                changed = true;
                continue;
            }

            BrokenLight broken = entry.getValue();
            if (!broken.originalLit || broken.mode == 3 || level.getGameTime() < broken.nextFlipAt) continue;

            boolean nextLit = !state.getValue(BaseLightBlock.LIT);
            level.setBlock(pos, state.setValue(BaseLightBlock.LIT, nextLit), 3);
            broken.nextFlipAt = level.getGameTime() + nextInterval(level, broken.mode);
            changed = true;
        }
        if (changed) setDirty();
    }

    private static int nextInterval(ServerLevel level, int mode) {
        return switch (mode) {
            case 1 -> 12 + level.random.nextInt(17);
            case 2 -> 3 + level.random.nextInt(4);
            default -> 2 + level.random.nextInt(9);
        };
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag lights = new ListTag();
        for (Map.Entry<Long, BrokenLight> entry : brokenLights.entrySet()) {
            CompoundTag light = new CompoundTag();
            light.putLong("Pos", entry.getKey());
            light.putBoolean("OriginalLit", entry.getValue().originalLit);
            light.putBoolean("OriginalPowered", entry.getValue().originalPowered);
            light.putInt("Mode", entry.getValue().mode);
            light.putLong("NextFlip", entry.getValue().nextFlipAt);
            lights.add(light);
        }
        tag.put(TAG_LIGHTS, lights);
        return tag;
    }

    private static final class BrokenLight {
        private final boolean originalLit;
        private final boolean originalPowered;
        private int mode;
        private long nextFlipAt;

        private BrokenLight(boolean originalLit, boolean originalPowered, int mode, long nextFlipAt) {
            this.originalLit = originalLit;
            this.originalPowered = originalPowered;
            this.mode = mode;
            this.nextFlipAt = nextFlipAt;
        }
    }
}
