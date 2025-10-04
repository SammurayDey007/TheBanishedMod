package com.messiahofdoom.thebanished.mixin;

import com.messiahofdoom.thebanished.mixininterfaces.IPlayerEntityMixin;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public class WorldMixin {

    @Inject(method = "canPlayerModifyAt", at = @At("HEAD"), cancellable = true)
    private void onCanPlayerModifyAt(PlayerEntity player, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if(player instanceof IPlayerEntityMixin im && im.thebanished$isBanished())cir.setReturnValue(false);
    }
}
