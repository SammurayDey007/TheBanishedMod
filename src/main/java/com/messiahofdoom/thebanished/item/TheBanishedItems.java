package com.messiahofdoom.thebanished.item;

import com.messiahofdoom.thebanished.block.TheBanishedBlocks;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolMaterials;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;


public class TheBanishedItems {

    public static final Item PLAYER_ESSENCE = new PlayerEssenceItem(new FabricItemSettings().maxCount(1));

    public static final Item ESSENCE_SWORD = new EssenceSwordItem(ToolMaterials.NETHERITE, 8, -2.4F, new FabricItemSettings().maxCount(1));

    public static final Item OBSIDIANEXTRACTOR = new TheExtraktor();
    public static final Item UNBANISHING_CRYSTAL = new UnbanishingCrystal(new FabricItemSettings().maxCount(1));
    public static final Item PLAYER_ESSENCE_SHARD = new PlayerEssenceShardItem(new FabricItemSettings().maxCount(16));
    public static final Item SMITHING_HAMMER_ITEM = new SmithingHammerItem(ToolMaterials.NETHERITE, 4, -3.5F, new FabricItemSettings().maxCount(1));

    public static ItemGroup BANISHED_GROUP;

    public static void register() {
        Registry.register(Registries.ITEM, Identifier.of("thebanished", "player_essence"), PLAYER_ESSENCE);
        Registry.register(Registries.ITEM, Identifier.of("thebanished", "essence_sword"), ESSENCE_SWORD);
        Registry.register(Registries.ITEM, Identifier.of("thebanished", "obsidianextractor"), OBSIDIANEXTRACTOR);
        Registry.register(Registries.ITEM, Identifier.of("thebanished", "unbanishing_crystal"), UNBANISHING_CRYSTAL);
        Registry.register(Registries.ITEM, Identifier.of("thebanished", "player_essence_shard"), PLAYER_ESSENCE_SHARD);
        Registry.register(Registries.ITEM, Identifier.of("thebanished", "smithing_hammer"), SMITHING_HAMMER_ITEM);



        BANISHED_GROUP = Registry.register(Registries.ITEM_GROUP, Identifier.of("thebanished", "banished"),
                FabricItemGroup.builder()
                        .displayName(Text.translatable("itemGroup.thebanished.banished"))
                        .icon(() -> new ItemStack(OBSIDIANEXTRACTOR))
                        .entries((displayContext, entries) -> {
                            entries.add(OBSIDIANEXTRACTOR);
                            entries.add(ESSENCE_SWORD);
                            entries.add(UNBANISHING_CRYSTAL);
                            entries.add(TheBanishedBlocks.BANISH_ALTAR);
                            entries.add(TheBanishedBlocks.FORGE_OF_DESTINY);
                            entries.add(SMITHING_HAMMER_ITEM);
                        })
                        .build());
    }


}

