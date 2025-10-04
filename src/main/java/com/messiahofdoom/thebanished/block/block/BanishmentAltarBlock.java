package com.messiahofdoom.thebanished.block.block;

import com.messiahofdoom.thebanished.block.TheBanishedBlocks;
import com.messiahofdoom.thebanished.block.entity.BanishmentAltarBlockEntity;
import com.messiahofdoom.thebanished.item.PlayerEssenceItem;
import com.messiahofdoom.thebanished.item.TheBanishedItems;
import com.messiahofdoom.thebanished.mixininterfaces.IPlayerEntityMixin;
import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class BanishmentAltarBlock extends BlockWithEntity {
    private static final VoxelShape SHAPE = VoxelShapes.union(
            Block.createCuboidShape(0, 0, 0, 16, 2, 16),
            Block.createCuboidShape(2, 2, 2, 14, 14, 14)
    );

    public BanishmentAltarBlock(Settings settings) {
        super(settings);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new BanishmentAltarBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return checkType(type, TheBanishedBlocks.BANISH_ALTAR_ENTITY, BanishmentAltarBlockEntity::tick);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (world.isClient) return ActionResult.SUCCESS;

        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (!(blockEntity instanceof BanishmentAltarBlockEntity altar)) return ActionResult.PASS;

        ItemStack heldItem = player.getStackInHand(hand);

        if (heldItem.getItem() instanceof PlayerEssenceItem) {
            UUID targetUuid = null;
            if (altar.isRitualActive()) {
                player.sendMessage(Text.literal("Ritual is already in progress."), false);
                return ActionResult.CONSUME;
            }
            targetUuid = PlayerEssenceItem.getPlayerUuid(heldItem);
            if (targetUuid == null) {
                player.sendMessage(Text.literal("Essence is corrupted."), false);
                return ActionResult.CONSUME;
            }
            world.playSound(null, pos, SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, SoundCategory.BLOCKS, 1.0F, 1.0F);
            PlayerEntity player2 = world.getServer().getPlayerManager().getPlayer(targetUuid);

            if(player2 instanceof IPlayerEntityMixin im && im.thebanished$isBanished()){
                player.sendMessage(Text.literal("That player is already banished"), false);
                return ActionResult.CONSUME;
            }

            String playerName = "";
            if(world.getServer() != null && world.getServer().getPlayerManager() != null)
                playerName = world.getServer().getPlayerManager().getPlayer(targetUuid).getEntityName();
            else
                playerName = PlayerEssenceItem.getPlayerName(heldItem);


            player.getServer().getPlayerManager().broadcast(Text.literal("Banishment ritual for " + playerName + " has begun ..."), false);
            if (!player.getAbilities().creativeMode) heldItem.decrement(1);
            altar.startRitual(targetUuid);
            return ActionResult.SUCCESS;
        }

        if (heldItem.isEmpty() && player.isSneaking()) {
            if (!altar.isRitualActive()) {
                player.sendMessage(Text.literal("There is no active ritual that you can cancel."), false);
                return ActionResult.CONSUME;
            }

            if (!altar.isCanceling()) {
                altar.startCanceling(player);
                player.sendMessage(Text.literal("shift and right-click for 40 seconds to cancel the ritual. Don't move!"), false);
                world.playSound(null, pos, SoundEvents.BLOCK_AMETHYST_BLOCK_HIT, SoundCategory.BLOCKS, 1.0F, 1.0F);
            }
            return ActionResult.SUCCESS;
        }

        if (altar.isCanceling()) {
            altar.stopCanceling();
            player.sendMessage(Text.literal("Cancellation interrupted."), false);
            return ActionResult.SUCCESS;
        }

        if (heldItem.getItem().equals(TheBanishedItems.UNBANISHING_CRYSTAL) && !altar.isRitualActive()){
            NamedScreenHandlerFactory factory = state.createScreenHandlerFactory(world, pos);

            if(factory != null)
                player.openHandledScreen(factory);

            return ActionResult.SUCCESS;
        }

        return ActionResult.PASS;
    }
}
