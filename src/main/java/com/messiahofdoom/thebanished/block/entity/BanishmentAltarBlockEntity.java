package com.messiahofdoom.thebanished.block.entity;

import com.messiahofdoom.thebanished.TheBanishedMod;
import com.messiahofdoom.thebanished.UI.UnbanishScreenHandler;
import com.messiahofdoom.thebanished.block.TheBanishedBlocks;

import com.messiahofdoom.thebanished.dimension.BanishedLandDimension;
import com.messiahofdoom.thebanished.mixininterfaces.IPlayerEntityMixin;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.CommandBossBar;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class BanishmentAltarBlockEntity extends BlockEntity implements NamedScreenHandlerFactory {

    private static final Identifier CANCEL_BAR_ID = new Identifier("thebanished", "cancel_timer");
    private static final Identifier PROGRESS_BAR_ID = new Identifier("thebanished", "ritual_timer");

    private UUID playerID = null;
    private int banishProgress = 0;
    private int maxBanishProgress = 0;
    private int cancelProgress = 0;
    private int maxCancelProgress = 0;
    private UUID cancelingPlayerID = null;
    private BlockPos cancelingPlayerPos = null;
    private CommandBossBar progressBar = null;
    private CommandBossBar cancelBar = null;

    public BanishmentAltarBlockEntity(BlockPos pos, BlockState state) {
        super(TheBanishedBlocks.BANISH_ALTAR_ENTITY, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, BanishmentAltarBlockEntity entity) {
        if(world.isClient) return;
        MinecraftServer server = world.getServer();
        if(entity.isCanceling()) {
            ServerPlayerEntity cancelPlayer = server.getPlayerManager().getPlayer(entity.cancelingPlayerID);
            if(cancelPlayer == null) {
                entity.stopCanceling();
                return;
            }
            if(!entity.cancelingPlayerPos.equals(cancelPlayer.getBlockPos())) {
                entity.stopCanceling();
                cancelPlayer.sendMessage(Text.literal("Cancelation interrupted - you moved!"));
                return;
            }
            entity.cancelProgress--;
            if(entity.cancelBar != null) {
                float cancelPercent = entity.cancelProgress / (float)entity.maxCancelProgress;
                entity.cancelBar.setPercent(cancelPercent);
                if(entity.cancelProgress % 20 == 0) {
                    int seconds = entity.cancelProgress / 20;
                    entity.cancelBar.setName(Text.literal(cancelPlayer.getEntityName() + " is canceling the ritual - " + seconds + "s remaining").styled(a->a.withColor(Formatting.RED)));
                }
            }
            if(entity.cancelProgress <= 0) {
                server.getPlayerManager().broadcast(Text.literal(cancelPlayer.getEntityName() + " has cancelled the banishment ritual!"), false);
                entity.cancelRitual(server);
            }
        }
        else if(entity.isRitualActive()){
             entity.banishProgress--;
             ServerPlayerEntity targetPlayer = server.getPlayerManager().getPlayer(entity.playerID);
             if(targetPlayer == null) {
                 server.getPlayerManager().broadcast(Text.literal("A player has disconnected during a ritual targeting them."), false);
                 TheBanishedMod.LOGGER.debug("Player "+ entity.playerID + "has disconnected during a ritual.");
                 entity.cancelRitual(server);
                 return;
             }
             if(entity.progressBar != null) {
                 float banishPercent = entity.banishProgress / (float)entity.maxBanishProgress;
                 entity.progressBar.setPercent(banishPercent);
                 if(entity.banishProgress % 20 == 0) {
                     int seconds = entity.banishProgress / 20;
                     entity.progressBar.setName(Text.literal("Banishing " + targetPlayer.getEntityName() + " - " + seconds + "s remaining"));
                     if(targetPlayer instanceof IPlayerEntityMixin im){
                         if(im.thebanished$isBanished())
                             entity.progressBar.setName(Text.literal("Unbanishing " + targetPlayer.getEntityName() + " - " + seconds + "s remaining"));
                     }
                 }
             }
             if(entity.banishProgress <= 0) {
                 if(targetPlayer instanceof IPlayerEntityMixin im && im.thebanished$isBanished()){
                     server.getPlayerManager().broadcast(Text.literal(targetPlayer.getEntityName() + " has been unbanished!"), false);
                     BanishedLandDimension.unbanishPlayer(targetPlayer, entity);
                 }else {
                     server.getPlayerManager().broadcast(Text.literal(targetPlayer.getEntityName() + " has been banished!"), false);
                     BanishedLandDimension.banishPlayer(targetPlayer);
                 }
                 entity.cancelRitual(server);
             }
        }
    }

    public boolean isRitualActive() {
        return playerID != null && banishProgress > 0;
    }

    public boolean isCanceling() {
        return cancelingPlayerID != null && cancelProgress > 0;
    }

    public void stopCanceling() {
        if(!isCanceling())return;
        if(hasWorld() && !world.isClient) {
            MinecraftServer server = world.getServer();
            resetBar(server, cancelBar);
            cancelBar = null;
            cancelProgress = 0;
            cancelingPlayerID = null;
            cancelingPlayerPos = null;
            markDirty();
        }
    }

    public void startCanceling(PlayerEntity player) {
        if(isCanceling()) return;
        if(player.getServer() != null) {
            MinecraftServer server = player.getServer();
            resetBar(server, cancelBar);
            cancelBar = server.getBossBarManager().add(CANCEL_BAR_ID, Text.literal(player.getEntityName() + "is canceling the ritual.").styled(a->a.withColor(Formatting.RED)));
            cancelBar.setColor(BossBar.Color.PINK);
            cancelBar.setStyle(BossBar.Style.NOTCHED_20);
            for(ServerPlayerEntity player1: server.getPlayerManager().getPlayerList())
                cancelBar.addPlayer(player1);
            cancelingPlayerID = player.getUuid();
            cancelingPlayerPos = player.getBlockPos();
            this.cancelProgress = TheBanishedMod.CONFIG.getCancelHoldDurationSeconds() * 20;
            this.maxCancelProgress = cancelProgress;
            markDirty();
        }
    }

    public boolean startRitual(UUID targetUuid) {
        if(isRitualActive())return false;
        if(!hasWorld() || world.isClient) return false;
        playerID = targetUuid;
        MinecraftServer server = world.getServer();
        ServerPlayerEntity target = server.getPlayerManager().getPlayer(targetUuid);
        boolean isUnbanish = target instanceof IPlayerEntityMixin im && im.thebanished$isBanished();
        this.banishProgress = isUnbanish ? TheBanishedMod.CONFIG.getUnbanishRitualDurationSeconds() * 20 : TheBanishedMod.CONFIG.getRitualDurationSeconds() * 20;
        this.maxBanishProgress = banishProgress;
        resetBar(server, progressBar);
        progressBar = server.getBossBarManager().add(PROGRESS_BAR_ID, Text.literal((isUnbanish ? "Unbanishing" : "Banishing ") + target.getEntityName()));
        progressBar.setColor(BossBar.Color.PURPLE);
        progressBar.setStyle(BossBar.Style.PROGRESS);
        for(ServerPlayerEntity player: server.getPlayerManager().getPlayerList()) {
            progressBar.addPlayer(player);
        }
        return true;
    }

    public void cancelRitual(MinecraftServer server) {
        playerID = null;
        banishProgress = 0;
        maxBanishProgress = 0;
        cancelProgress = 0;
        maxCancelProgress = 0;
        cancelingPlayerID = null;
        cancelingPlayerPos = null;
        resetBar(server, progressBar);
        progressBar = null;
        resetBar(server, cancelBar);
        cancelBar = null;
        markDirty();
    }


    private void resetBar(MinecraftServer server, CommandBossBar bar) {
        if(bar != null) {
            bar.clearPlayers();
            server.getBossBarManager().remove(bar);
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        if(playerID != null)nbt.putUuid("ritual_id", playerID);
        nbt.putInt("ritual_time", banishProgress);
        nbt.putInt("ritual_time_max", maxBanishProgress);
        if(cancelingPlayerID != null)nbt.putUuid("canceling_id", cancelingPlayerID);
        nbt.putInt("canceling_time", cancelProgress);
        nbt.putInt("canceling_time_max", maxCancelProgress);
        if(cancelingPlayerPos != null)nbt.putLong("canceling_pos", cancelingPlayerPos.asLong());
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if(nbt.containsUuid("ritual_id"))this.playerID = nbt.getUuid("ritual_id");
        else playerID = null;
        this.banishProgress = nbt.getInt("ritual_time");
        this.maxBanishProgress = nbt.getInt("ritual_time_max");
        if(nbt.containsUuid("canceling_id"))this.cancelingPlayerID = nbt.getUuid("canceling_id");
        else cancelingPlayerID = null;
        this.cancelProgress = nbt.getInt("canceling_time");
        this.maxCancelProgress = nbt.getInt("canceling_time_max");
        if(nbt.contains("canceling_pos"))cancelingPlayerPos = BlockPos.fromLong(nbt.getLong("canceling_pos"));
        else cancelingPlayerPos = null;
    }

    @Override
    public Text getDisplayName() {
        return Text.literal("Banishment Altar");
    }

    @Override
    public @Nullable ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
        return new UnbanishScreenHandler(syncId, playerInventory, this);
    }
}
