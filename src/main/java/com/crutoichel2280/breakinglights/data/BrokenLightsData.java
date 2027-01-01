package com.crutoichel2280.breakinglights.data;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.server.level.ServerLevel;
import net.ovdr.fnafmw.level.block.BaseLightBlock;
import net.ovdr.fnafmw.registry.MWBlocks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Stores damaged Elevator Lights per dimension.
 *
 * The data is saved with the world, so damaged lights remain damaged after
 * the server or world is restarted.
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
            CompoundTag lightTag = lights.getCompound(i);
            long pos = lightTag.getLong("Pos");
            data.brokenLights.put(pos, new BrokenLight(
                    lightTag.getBoolean("OriginalLit"),
                    lightTag.getBoolean("OriginalPowered"),
                    lightTag.getLong("NextFlip")
            ));
        }

        return data;
    }

    /**
     * Marks an Elevator Light as damaged. This is the shared entry point for
     * future damage sources; it deliberately contains no projectile handling.
     */
    public boolean markBroken(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!state.is(MWBlocks.ELEVATOR_LIGHT.get()) || brokenLights.containsKey(pos.asLong())) {
            return false;
        }

        boolean wasLit = state.hasProperty(BaseLightBlock.LIT)
                && state.getValue(BaseLightBlock.LIT);
        boolean wasPowered = state.hasProperty(BaseLightBlock.POWERED)
                && state.getValue(BaseLightBlock.POWERED);

        long nextFlip = wasLit
                ? level.getGameTime() + 2L + level.random.nextInt(9)
                : Long.MAX_VALUE;

        brokenLights.put(pos.asLong(), new BrokenLight(wasLit, wasPowered, nextFlip));
        if (state.hasProperty(BaseLightBlock.LIT)) {
            level.setBlock(pos, state.setValue(BaseLightBlock.LIT, false), 3);
        }

        setDirty();
        return true;
    }

    public boolean isBroken(BlockPos pos) {
        return brokenLights.containsKey(pos.asLong());
    }

    /**
     * Repairs a damaged light and restores the LIT/POWERED values captured
     * when it was damaged.
     */
    public boolean repair(ServerLevel level, BlockPos pos) {
        BrokenLight broken = brokenLights.remove(pos.asLong());
        if (broken == null) {
            return false;
        }

        BlockState state = level.getBlockState(pos);
        if (state.is(MWBlocks.ELEVATOR_LIGHT.get())) {
            if (state.hasProperty(BaseLightBlock.POWERED)) {
                state = state.setValue(BaseLightBlock.POWERED, broken.originalPowered);
            }
            if (state.hasProperty(BaseLightBlock.LIT)) {
                state = state.setValue(BaseLightBlock.LIT, broken.originalLit);
            }
            level.setBlock(pos, state, 3);
        }

        setDirty();
        return true;
    }

    /**
     * Called once per server level tick. Only already-loaded chunks are
     * inspected; this code never force-loads chunks.
     */
    public void tick(ServerLevel level) {
        if (brokenLights.isEmpty()) {
            return;
        }

        boolean changed = false;
        Iterator<Map.Entry<Long, BrokenLight>> iterator = brokenLights.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<Long, BrokenLight> entry = iterator.next();
            BlockPos pos = BlockPos.of(entry.getKey());

            if (!level.hasChunkAt(pos)) {
                continue;
            }

            BlockState state = level.getBlockState(pos);
            if (!state.is(MWBlocks.ELEVATOR_LIGHT.get())) {
                iterator.remove();
                changed = true;
                continue;
            }

            BrokenLight broken = entry.getValue();
            if (!broken.originalLit || level.getGameTime() < broken.nextFlipAt) {
                continue;
            }

            boolean nextLit = !state.getValue(BaseLightBlock.LIT);
            level.setBlock(pos, state.setValue(BaseLightBlock.LIT, nextLit), 3);
            broken.nextFlipAt = level.getGameTime() + 2L + level.random.nextInt(9);
            changed = true;
        }

        if (changed) {
            setDirty();
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag lights = new ListTag();

        for (Map.Entry<Long, BrokenLight> entry : brokenLights.entrySet()) {
            CompoundTag lightTag = new CompoundTag();
            lightTag.putLong("Pos", entry.getKey());
            lightTag.putBoolean("OriginalLit", entry.getValue().originalLit);
            lightTag.putBoolean("OriginalPowered", entry.getValue().originalPowered);
            lightTag.putLong("NextFlip", entry.getValue().nextFlipAt);
            lights.add(lightTag);
        }

        tag.put(TAG_LIGHTS, lights);
        return tag;
    }

    private static final class BrokenLight {
        private final boolean originalLit;
        private final boolean originalPowered;
        private long nextFlipAt;

        private BrokenLight(boolean originalLit, boolean originalPowered, long nextFlipAt) {
            this.originalLit = originalLit;
            this.originalPowered = originalPowered;
            this.nextFlipAt = nextFlipAt;
        }
    }
}
