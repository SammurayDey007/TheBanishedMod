package com.messiahofdoom.thebanished.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.messiahofdoom.thebanished.block.entity.ForgeOfDestinyBlockEntity;
import com.messiahofdoom.thebanished.data.PersistentUniqueness;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.recipe.*;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.World;

public class ForgeRecipe implements Recipe<SimpleInventory> {

    private final Identifier id;
    private final ItemStack output;
    private final DefaultedList<Ingredient> recipeItems;
    public final int craftTime;
    private int emptyStacks = 0;
    private final int maxCrafts;

    public ForgeRecipe(Identifier id, ItemStack output, DefaultedList<Ingredient> recipeItems, int craftTime, int maxCrafts) {
        this.id = id;
        this.output = output;
        this.recipeItems = recipeItems;
        for(int i = 0; i < recipeItems.size(); ++i) {
            if(recipeItems.get(i).isEmpty())++emptyStacks;
        }
        this.craftTime = craftTime;
        this.maxCrafts = maxCrafts;
    }

    @Override
    public boolean matches(SimpleInventory inventory, World world) {
        RecipeMatcher recipeMatcher = new RecipeMatcher();
        int i = emptyStacks;

        for(int j = 0; j < inventory.size(); ++j) {
            ItemStack itemStack = inventory.getStack(j);
            if (!itemStack.isEmpty()) {
                ++i;
                recipeMatcher.addInput(itemStack, 1);
            }
        }

        if(maxCrafts >= 0 && !world.isClient()) {
            MinecraftServer server = world.getServer();
            if(server != null) {
                if (!PersistentUniqueness.getServerUniqueness(server).canCraft(id, maxCrafts)) return false;
            }
        }

        return i == this.recipeItems.size() && recipeMatcher.match(this, null);
    }

    @Override
    public ItemStack craft(SimpleInventory inventory, DynamicRegistryManager registryManager) {
        return output.copy();
    }

    public void increaseNumCrafted(World world) {
        if(!world.isClient()) {
            MinecraftServer server = world.getServer();
            if(server != null) {
                PersistentUniqueness.getServerUniqueness(server).increaseNumCrafted(id);
            }
        }
    }

    @Override
    public boolean fits(int width, int height) {
        return (width * height) > recipeItems.size() ;
    }

    @Override
    public ItemStack getOutput(DynamicRegistryManager registryManager) {
        return output;
    }

    @Override
    public Identifier getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ForgeRecipeSerializer.INSTANCE;
    }

    @Override
    public RecipeType<?> getType() {
        return ForgeRecipeType.INSTANCE;
    }

    @Override
    public DefaultedList<Ingredient> getIngredients() {
        return recipeItems;
    }

    public static class ForgeRecipeType implements RecipeType<ForgeRecipe> {
        private ForgeRecipeType() {}
        public static final ForgeRecipeType INSTANCE = new ForgeRecipeType();
        public static final String ID = "forge_of_destiny_recipe";
    }

    public static class ForgeRecipeSerializer implements RecipeSerializer<ForgeRecipe> {
        public static final ForgeRecipeSerializer INSTANCE = new ForgeRecipeSerializer();
        public static final String ID = ForgeRecipeType.ID;

        @Override
        public ForgeRecipe read(Identifier id, JsonObject json) {
            ItemStack output = ShapedRecipe.outputFromJson(JsonHelper.getObject(json, "output"));

            JsonArray ingredients = JsonHelper.getArray(json, "ingredients");
            DefaultedList<Ingredient> inputs = DefaultedList.ofSize(ForgeOfDestinyBlockEntity.MAX_STACK_COUNT, Ingredient.EMPTY);

            for(int i = 0; i < inputs.size(); ++i) {
                if(i < ingredients.size())
                    inputs.set(i, Ingredient.fromJson(ingredients.get(i)));
            }

            int craftTime = JsonHelper.getInt(json, "crafttime");
            int maxCrafts = -1;
            if(JsonHelper.hasNumber(json, "maxcrafts")) {
                maxCrafts = JsonHelper.getInt(json, "maxcrafts");
            }
            return new ForgeRecipe(id, output, inputs, craftTime, maxCrafts);
        }

        @Override
        public ForgeRecipe read(Identifier id, PacketByteBuf buf) {
            DefaultedList<Ingredient> inputs = DefaultedList.ofSize(buf.readInt(), Ingredient.EMPTY);
            for(int i = 0; i < inputs.size(); ++i) {
                inputs.set(i, Ingredient.fromPacket(buf));
            }

            ItemStack out = buf.readItemStack();

            return new ForgeRecipe(id, out, inputs, buf.readInt(), buf.readInt());
        }

        @Override
        public void write(PacketByteBuf buf, ForgeRecipe recipe) {
            buf.writeInt(recipe.getIngredients().size());
            for(Ingredient i: recipe.getIngredients()) {
                i.write(buf);
            }
            buf.writeItemStack(recipe.getOutput(null));
            buf.writeInt(recipe.craftTime);
            buf.writeInt(recipe.maxCrafts);
        }
    }
}
