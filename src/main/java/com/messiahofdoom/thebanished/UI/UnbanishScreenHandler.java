package com.messiahofdoom.thebanished.UI;


import com.messiahofdoom.thebanished.TheBanishedMod;
import com.messiahofdoom.thebanished.block.entity.BanishmentAltarBlockEntity;
import com.messiahofdoom.thebanished.item.TheBanishedItems;
import com.messiahofdoom.thebanished.mixininterfaces.IPlayerEntityMixin;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.CloseScreenS2CPacket;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public class UnbanishScreenHandler extends ScreenHandler {
    private Inventory inv = new SimpleInventory(72);

    public UnbanishScreenHandler(int syncId, PlayerInventory playerInventory) {
        this(syncId, playerInventory, null);
    }

    public UnbanishScreenHandler(int syncId, PlayerInventory playerInventory, BanishmentAltarBlockEntity entity) {
        super(TheBanishedMod.BANISH_UI, syncId);
        inv.onOpen(playerInventory.player);
        for (int i = 0; i < 9; ++i) {
            for (int j = 0; j < 8; ++j) {
                int idx = i * 8 + j;
                this.addSlot(new Slot(inv, idx, 8 + i * 18, 18 + j * 18) {
                    @Override
                    public void onTakeItem(PlayerEntity player, ItemStack stack) {
                        UnbanishScreenHandler.this.setCursorStack(ItemStack.EMPTY);

                        if (entity != null && entity.hasWorld() && !entity.getWorld().isClient && stack.getItem().equals(Items.PLAYER_HEAD)) {
                            boolean ritual = entity.startRitual(entity.getWorld().getServer().getPlayerManager().getPlayer(stack.getOrCreateNbt().getString("SkullOwner")).getUuid());
                            if (ritual) {
                                playerInventory.remove(itemStack -> itemStack.getItem().equals(TheBanishedItems.UNBANISHING_CRYSTAL), 1, playerInventory);
                                if (player instanceof ServerPlayerEntity splayer)
                                    splayer.networkHandler.sendPacket(new CloseScreenS2CPacket(syncId));
                                entity.getWorld().getServer().getPlayerManager().broadcast(Text.literal("Startet the unbanishing ritual for " + stack.getOrCreateNbt().getString("SkullOwner")), false);
                            }
                        } else if (entity == null && stack.getItem().equals(Items.PLAYER_HEAD)) {
                            playerInventory.remove(itemStack -> itemStack.getItem().equals(TheBanishedItems.UNBANISHING_CRYSTAL), 1, playerInventory);
                        }

                        super.onTakeItem(player, stack);
                    }
                });
            }
        }

        MinecraftServer s = null;
        if (!playerInventory.player.getWorld().isClient) {
            s = playerInventory.player.getWorld().getServer();
            int idx = 0;
            for (ServerPlayerEntity player : s.getPlayerManager().getPlayerList()) {
                if (player instanceof IPlayerEntityMixin im) {
                    if (im.thebanished$isBanished()) {
                        ItemStack stack = new ItemStack(Items.PLAYER_HEAD);
                        NbtCompound nbt = stack.getOrCreateNbt();
                        nbt.putString("SkullOwner", player.getGameProfile().getName());
                        stack.setCustomName(Text.literal(player.getGameProfile().getName()));
                        inv.setStack(idx++, stack);
                    }
                }
            }
        }
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return true;
    }

    private static class SimpleInventoryWrapper extends net.minecraft.inventory.SimpleInventory {
        public SimpleInventoryWrapper(ItemStack stack) {
            super(1);
            this.setStack(0, stack);
        }
    }
}