package com.messiahofdoom.thebanished.command;

import com.messiahofdoom.thebanished.TheBanishedMod;
import com.messiahofdoom.thebanished.dimension.BanishedLandDimension;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import static net.minecraft.server.command.CommandManager.*;

public class BanishCommand {

    /*
        banishconfig
            ->time
            ->canceltime
            -> unbanishtime
        banish player
        unbanish player
     */

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(literal("banish")
                .requires(src -> src.hasPermissionLevel(2))
                .then(
                        literal("banishtime").then(
                            argument("seconds", IntegerArgumentType.integer(1))
                            .executes(ctx -> {
                                int seconds = IntegerArgumentType.getInteger(ctx, "seconds");
                                TheBanishedMod.CONFIG.setRitualDurationSeconds(seconds);
                                TheBanishedMod.CONFIG.save();
                                ctx.getSource().sendMessage(Text.literal("Banish time set to " + seconds + " seconds."));
                                return 1;
                            })
                        )
                )

                .then(
                        literal("unbanishtime").then(
                                argument("seconds", IntegerArgumentType.integer(1))
                                        .executes(ctx -> {
                                            int seconds = IntegerArgumentType.getInteger(ctx, "seconds");
                                            TheBanishedMod.CONFIG.setUnbanishRitualDurationSeconds(seconds);
                                            TheBanishedMod.CONFIG.save();
                                            ctx.getSource().sendMessage(Text.literal("Unbanish time set to " + seconds + " seconds."));
                                            return 1;
                                        })
                        )
                )

                .then(
                        literal("dropessence").then(
                                argument("enabled", BoolArgumentType.bool())
                                        .executes(ctx -> {
                                            boolean enabled = BoolArgumentType.getBool(ctx, "enabled");
                                            TheBanishedMod.CONFIG.setToggleDropShard(enabled);
                                            TheBanishedMod.CONFIG.save();
                                            return 1;
                                        })
                        )
                )

                .then(
                        literal("cancelingtime").then(
                                argument("seconds", IntegerArgumentType.integer(1))
                                        .executes(ctx -> {
                                            int seconds = IntegerArgumentType.getInteger(ctx, "seconds");
                                            TheBanishedMod.CONFIG.setCancelHoldDurationSeconds(seconds);
                                            TheBanishedMod.CONFIG.save();
                                            ctx.getSource().sendMessage(Text.literal("Canceling time set to " + seconds + " seconds."));
                                            return 1;
                                        })
                        )
                )

                .then(
                        literal("player").then(
                            argument("player", EntityArgumentType.player())
                            .executes(ctx -> {
                                ServerPlayerEntity player = EntityArgumentType.getPlayer(ctx, "player");
                                if(player == null) {
                                    ctx.getSource().sendMessage(Text.literal("Player not found."));
                                    return 0;
                                }
                                BanishedLandDimension.banishPlayer(player);
                                ctx.getSource().sendMessage(Text.literal("Banished " + player.getEntityName()));
                                return 1;
                            })
                        )
                )
                .then(
                        literal("unbanish").then(
                                argument("player", EntityArgumentType.player())
                                .executes(ctx -> {
                                    ServerPlayerEntity player = EntityArgumentType.getPlayer(ctx, "player");
                                    if(player == null) {
                                        ctx.getSource().sendMessage(Text.literal("Player not found."));
                                        return 0;
                                    }
                                    BanishedLandDimension.unbanishPlayer(player);
                                    ctx.getSource().sendMessage(Text.literal("Unbanished " + player.getEntityName()));
                                    return 1;
                                })
                        )
                )
        );
    }
}
