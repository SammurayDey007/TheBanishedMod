package com.messiahofdoom.thebanished.item;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public class PlayerEssenceShardItem extends Item {

    public PlayerEssenceShardItem(Settings settings) {
        super(settings);
    }

    public static ItemStack createEssenceShard(PlayerEntity player) {
        ItemStack essence = new ItemStack(TheBanishedItems.PLAYER_ESSENCE_SHARD);
        NbtCompound nbt = essence.getOrCreateNbt();
        nbt.putString("PlayerName", player.getEntityName());
        nbt.putUuid("UUID", player.getUuid());
        essence.setCustomName(Text.literal(player.getEntityName() + "'s Essenceshard"));
        return essence;
    }

    public static String getPlayerName(ItemStack stack) {
        NbtCompound nbt = stack.getOrCreateNbt();
        return (nbt != null) ? nbt.getString("PlayerName") : "";
    }

    public static UUID getPlayerUuid(ItemStack stack) {
        NbtCompound nbt = stack.getOrCreateNbt();
        return nbt.containsUuid("UUID") ? nbt.getUuid("UUID") : null;
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        super.appendTooltip(stack, world, tooltip, context);
        String playerName = getPlayerName(stack);
        if (!playerName.isEmpty()) {
            tooltip.add(Text.literal("A shard of the essence of " + playerName));
        }
    }

    @Override
    public boolean hasGlint(ItemStack stack) {
        return true;
    }
}
