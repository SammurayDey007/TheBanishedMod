package com.messiahofdoom.thebanished.item;

import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

import java.util.List;

public class TheExtraktor extends SwordItem {

    public TheExtraktor() {
        super(ToolMaterials.NETHERITE, 3, -2.4f, new FabricItemSettings().maxDamage(1));
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {

        if (target instanceof PlayerEntity player) {
            stack.damage(1, attacker, e -> e.sendToolBreakStatus(attacker.getActiveHand()));
            target.dropStack(PlayerEssenceItem.createEssence(player));
            return true;
        }
        return false;
    }

    @Override
    public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, net.minecraft.client.item.TooltipContext context) {
        tooltip.add(Text.literal("The obsidian is so brittle it's as if this thing can only tank one hit before breaking...")
                .formatted(Formatting.DARK_PURPLE, Formatting.ITALIC));
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }
}