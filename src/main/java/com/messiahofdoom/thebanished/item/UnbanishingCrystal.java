package com.messiahofdoom.thebanished.item;


import net.minecraft.item.Item;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;


public class UnbanishingCrystal extends Item {

    public UnbanishingCrystal(Item.Settings settings) {
        super(settings);
    }

    @Override
    public Text getName() {
        return Text.literal("").append(super.getName()).formatted(Formatting.DARK_PURPLE);
    }
}
