package com.messiahofdoom.thebanished.item;

import net.minecraft.item.*;

public class SmithingHammerItem extends SwordItem {

    public SmithingHammerItem(ToolMaterial toolMaterial, int attackDamage, float attackSpeed, Item.Settings settings) {
        super(toolMaterial, attackDamage, attackSpeed, settings);
    }




    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    public ItemStack getDefaultStack() {
        ItemStack stack = super.getDefaultStack();
        stack.getOrCreateNbt().putInt("Extraction", 1);
        return stack;
    }

}