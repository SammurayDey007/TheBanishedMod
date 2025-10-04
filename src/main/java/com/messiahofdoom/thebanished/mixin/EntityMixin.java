package com.messiahofdoom.thebanished.mixin;

import com.messiahofdoom.thebanished.mixininterfaces.IPlayerEntityMixin;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {

    @Inject(method = "canModifyAt", at = @At("HEAD"), cancellable = true)
    private void onCanModifyAt(World world, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if(this instanceof IPlayerEntityMixin im && im.thebanished$isBanished())cir.setReturnValue(false);
    }


}
