package com.messiahofdoom.thebanished.dimension;

import com.messiahofdoom.thebanished.block.entity.BanishmentAltarBlockEntity;
import com.messiahofdoom.thebanished.mixininterfaces.IPlayerEntityMixin;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;

import static com.messiahofdoom.thebanished.TheBanishedMod.LOGGER;

public class BanishedLandDimension {

    public static final RegistryKey<World> BANISHED_LAND_KEY = RegistryKey.of(RegistryKeys.WORLD, new Identifier("thebanished", "banished_land"));

    public static BlockPos findSafeSpawn(ServerWorld world) {
        BlockPos center = new BlockPos(0, 30, 0).up(2);
        int radius = 10;
        int glowstoneCounter = 0;


        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                double distance = Math.sqrt(x * x + z * z);
                if (distance <= radius + 0.5) {
                    BlockPos targetPos = center.add(x, -1, z);
                    boolean isGlowstone = (x == 0 || z == 0) && (x + z) % 4 == 0;
                    world.setBlockState(targetPos, isGlowstone ? Blocks.GLOWSTONE.getDefaultState() : Blocks.OBSIDIAN.getDefaultState());
                }
            }
        }
        BlockPos[] towers = {
                center.add(-radius, 0, 0),
                center.add(radius, 0, 0),
                center.add(0, 0, -radius),
                center.add(0, 0, radius)
        };

        for (BlockPos pos : towers) {
            for (int y = 0; y < 6; y++) {
                Block block = (y % 3 == 2) ? Blocks.CRYING_OBSIDIAN : Blocks.OBSIDIAN;
                world.setBlockState(pos.up(y), block.getDefaultState());
            }
        }

        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                double distance = Math.sqrt(x * x + z * z);
                if (distance <= radius + 0.5 && distance >= radius - 0.5) {
                    BlockPos targetPos = center.add(x, 6, z);
                    boolean isGlowstone = (x == 0 || z == 0) && (x + z) % 4 == 0;
                    world.setBlockState(targetPos, Blocks.CRYING_OBSIDIAN.getDefaultState());
                }
            }
        }

        for(int x = -radius; x <= radius; ++x) {
            for(int y = 0; y <= radius; ++y) {
                for(int z = -radius; z <= radius; z++) {
                    long abs = x*x+y*y+z*z;
                    if(abs < radius*radius+2.5 && abs > radius*radius -2.5) {
                        world.setBlockState(center.add(x, y+6, z), Blocks.OBSIDIAN.getDefaultState());
                    }
                }
            }
        }

        return center;
    }

    public static void banishPlayer(ServerPlayerEntity player) {
        if(player.getServer() == null || player.getServer().getWorld(BANISHED_LAND_KEY) == null) {
            LOGGER.debug("Failed to find Banished Land dimension");
            return;
        }
        ServerWorld banishedWorld = player.getServer().getWorld(BANISHED_LAND_KEY);

        BlockPos pos = findSafeSpawn(banishedWorld);
        banishedWorld.getChunkManager().addTicket(ChunkTicketType.POST_TELEPORT, new ChunkPos(pos), 1, player.getId());

        player.teleport(banishedWorld, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, player.getYaw(), player.getPitch());
        player.sendMessage(Text.literal("You have been banished to the void!").styled(a -> a.withColor(Formatting.DARK_PURPLE)));
        player.changeGameMode(GameMode.ADVENTURE);
    }

    public static void unbanishPlayer(ServerPlayerEntity player, BanishmentAltarBlockEntity entity) {
        if(player.getServer() == null || !entity.hasWorld()) {
            LOGGER.debug("Unable to unbanish Player");
            return;
        }
        if(entity.getWorld() instanceof ServerWorld sworld)
            player.teleport(sworld, entity.getPos().getX() + 0.5, entity.getPos().getY() + 1.5, entity.getPos().getZ(), player.getYaw(), player.getPitch());
        player.changeGameMode(GameMode.SURVIVAL);
    }

    public static void unbanishPlayer(ServerPlayerEntity player) {
        if(player.getServer() == null) {
            LOGGER.debug("Unable to unbanish Player");
            return;
        }
        ServerWorld sworld = player.getServer().getWorld(World.OVERWORLD);
        if(sworld != null) {
            BlockPos spawn = sworld.getSpawnPos();
            player.teleport(sworld, spawn.getX() + 0.5, spawn.getY() + 1.5, spawn.getZ(), player.getYaw(), player.getPitch());
        }
        player.changeGameMode(GameMode.SURVIVAL);
    }

    public static void OnServerWorldTick(ServerWorld world) {
        if(world.getServer().getPlayerManager() != null){
            for(ServerPlayerEntity player : world.getServer().getPlayerManager().getPlayerList()) {
                if(((PlayerEntity)player) instanceof IPlayerEntityMixin pm) {
                    if(pm.thebanished$isBanished() && player.getY() < 20) {
                        player.teleport(player.getServer().getWorld(BANISHED_LAND_KEY), 0.5, 32.5, 0.5, player.getYaw(), player.getPitch());
                    }
                }
            }
        }
    }
}
