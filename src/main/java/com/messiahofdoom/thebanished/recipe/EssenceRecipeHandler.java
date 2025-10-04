package com.messiahofdoom.thebanished.recipe;

import com.messiahofdoom.thebanished.item.PlayerEssenceShardItem;
import com.messiahofdoom.thebanished.item.TheBanishedItems;
import net.minecraft.inventory.RecipeInputInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialCraftingRecipe;
import net.minecraft.recipe.SpecialRecipeSerializer;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

import java.util.UUID;

public class EssenceRecipeHandler extends SpecialCraftingRecipe {

    public static SpecialRecipeSerializer<EssenceRecipeHandler> SERIALIZER;

    public static void register() {
        SERIALIZER = Registry.register(Registries.RECIPE_SERIALIZER, Identifier.of("thebanished", "essence_recipe"), new SpecialRecipeSerializer<EssenceRecipeHandler>(EssenceRecipeHandler::new));
    }

    public EssenceRecipeHandler(Identifier id, CraftingRecipeCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(RecipeInputInventory inventory, World world) {
        UUID uuid = null;
        int count = 0;
        for(int i = 0; i < inventory.size(); ++i) {
            ItemStack stack = inventory.getStack(i);
            if(stack.isEmpty()) continue;
            if(!stack.getItem().equals(TheBanishedItems.PLAYER_ESSENCE_SHARD)) continue;
            if(uuid == null) {
                uuid = PlayerEssenceShardItem.getPlayerUuid(stack);
            }
            else if(!uuid.equals(PlayerEssenceShardItem.getPlayerUuid(stack))) return false;
            count++;
        }

        return count == 4;
    }

    @Override
    public ItemStack craft(RecipeInputInventory inventory, DynamicRegistryManager registryManager) {
        UUID uuid = null;
        String playerName = "";
        int count = 0;
        for(int i = 0; i < inventory.size(); ++i) {
            ItemStack stack = inventory.getStack(i);
            if(stack.isEmpty()) continue;
            if(!stack.getItem().equals(TheBanishedItems.PLAYER_ESSENCE_SHARD)) continue;
            if(uuid == null) {
                uuid = PlayerEssenceShardItem.getPlayerUuid(stack);
                playerName = PlayerEssenceShardItem.getPlayerName(stack);
            }
            else if(!uuid.equals(PlayerEssenceShardItem.getPlayerUuid(stack))) return ItemStack.EMPTY;
            count++;
        }
        ItemStack out = new ItemStack(TheBanishedItems.PLAYER_ESSENCE);
        NbtCompound nbt = out.getOrCreateNbt();
        nbt.putString("PlayerName", playerName);
        nbt.putUuid("UUID", uuid);
        out.setCustomName(Text.literal(playerName + "'s Essence"));
        return out;
    }

    @Override
    public boolean fits(int width, int height) {
        return width*height >= 4;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER;
    }
}
