package com.messiahofdoom.thebanished.mixin;

import com.messiahofdoom.thebanished.TheBanishedMod;
import com.messiahofdoom.thebanished.dimension.BanishedLandDimension;
import com.messiahofdoom.thebanished.item.PlayerEssenceItem;
import com.messiahofdoom.thebanished.item.PlayerEssenceShardItem;
import com.messiahofdoom.thebanished.mixininterfaces.IPlayerEntityMixin;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin extends LivingEntity implements IPlayerEntityMixin {

    public PlayerEntityMixin(EntityType<? extends LivingEntity> entityType, World world) {
        super(entityType, world);
    }

    //Here is the setting to turn on that every player drops there Essence on Death
    @Inject(method = "dropInventory", at = @At("HEAD"))
    private void onDropInventory(CallbackInfo ci) {
        if(!TheBanishedMod.CONFIG.getToggleDropShard()) return;
        PlayerEntity player = (PlayerEntity)(Object)this;
        World world = player.getWorld();
        if (!world.isClient && player.isDead()) {
            ItemStack essence = PlayerEssenceShardItem.createEssenceShard(player);
            player.dropStack(essence);
        }
    }

    public boolean thebanished$isBanished() {
        return getWorld() != null && getWorld().getRegistryKey().equals(BanishedLandDimension.BANISHED_LAND_KEY);
    }

    @Inject(method = "canTakeDamage", at = @At("HEAD"), cancellable = true)
    private void onCanTakeDamage(CallbackInfoReturnable<Boolean> cir) {
        if(thebanished$isBanished())cir.setReturnValue(false);
    }

    @Inject(method = "damage", at = @At("HEAD"), cancellable = true)
    private void onTakeDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if(thebanished$isBanished())cir.setReturnValue(false);
    }

    @Inject(method = "canModifyBlocks", at = @At("HEAD"), cancellable = true)
    private void onCanModifyBlocks(CallbackInfoReturnable<Boolean> cir) {
        if(thebanished$isBanished())cir.setReturnValue(false);
    }

    @Inject(method = "isBlockBreakingRestricted", at = @At("HEAD"), cancellable = true)
    private void onIsBlockBreakingRestricted(World world, BlockPos pos, GameMode gameMode, CallbackInfoReturnable<Boolean> cir) {
        if(thebanished$isBanished())cir.setReturnValue(true);
    }

    @Inject(method = "canPlaceOn", at = @At("HEAD"), cancellable = true)
    private void onCanPlaceOn(BlockPos pos, Direction facing, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if(thebanished$isBanished())cir.setReturnValue(false);
    }
}