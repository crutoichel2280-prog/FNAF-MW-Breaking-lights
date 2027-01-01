package com.crutoichel2280.breakinglights.event;

import com.crutoichel2280.breakinglights.data.BrokenLightsData;
import com.mojang.brigadier.Command;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * Permission-protected command used to test the damaged-light lifecycle.
 */
public final class BreakingLightsCommands {
    private BreakingLightsCommands() {
    }

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("breakinglights")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("debug_break")
                                .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                        .executes(context -> {
                                            ServerLevel level = context.getSource().getLevel();
                                            BlockPos pos = BlockPosArgument.getBlockPos(context, "pos");

                                            if (!level.hasChunkAt(pos)) {
                                                context.getSource().sendFailure(
                                                        Component.literal("That position is not in a loaded chunk.")
                                                );
                                                return 0;
                                            }

                                            boolean marked = BrokenLightsData.get(level).markBroken(level, pos);
                                            if (!marked) {
                                                context.getSource().sendFailure(
                                                        Component.literal("The position is not an Elevator Light or is already damaged.")
                                                );
                                                return 0;
                                            }

                                            context.getSource().sendSuccess(
                                                    () -> Component.literal("Elevator Light marked as damaged for testing."),
                                                    true
                                            );
                                            return Command.SINGLE_SUCCESS;
                                        })))
        );
    }
}
