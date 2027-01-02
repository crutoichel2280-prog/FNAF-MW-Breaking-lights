package com.crutoichel2280.breakinglights.network;

import com.crutoichel2280.breakinglights.BreakingLights;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SelectModePayload(BlockPos pos, int mode) implements CustomPacketPayload {
    public static final Type<SelectModePayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(BreakingLights.MOD_ID, "select_mode")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, SelectModePayload> CODEC =
            StreamCodec.of(
                    (buffer, payload) -> {
                        buffer.writeBlockPos(payload.pos());
                        buffer.writeVarInt(payload.mode());
                    },
                    buffer -> new SelectModePayload(buffer.readBlockPos(), buffer.readVarInt())
            );

    public SelectModePayload {
        pos = pos.immutable();
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
