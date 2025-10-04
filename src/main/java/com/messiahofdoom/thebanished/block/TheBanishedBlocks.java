package com.messiahofdoom.thebanished.block;

import com.messiahofdoom.thebanished.block.block.BanishmentAltarBlock;
import com.messiahofdoom.thebanished.block.block.ForgeOfDestinyBlock;
import com.messiahofdoom.thebanished.block.entity.BanishmentAltarBlockEntity;
import com.messiahofdoom.thebanished.block.entity.ForgeOfDestinyBlockEntity;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class TheBanishedBlocks {

    public static final Block BANISH_ALTAR = new BanishmentAltarBlock(FabricBlockSettings.copyOf(Blocks.STONE).strength(-1, 3600000.0F).requiresTool().nonOpaque());
    public static BlockEntityType<BanishmentAltarBlockEntity> BANISH_ALTAR_ENTITY;

    public static final Block FORGE_OF_DESTINY = new ForgeOfDestinyBlock(FabricBlockSettings.copyOf(Blocks.STONE).strength(-1, 3600000.0F).requiresTool().nonOpaque());
    public static BlockEntityType<ForgeOfDestinyBlockEntity> FORGE_ENTITY;

    public static final Block FORGE_OF_DESTINY_DUMMY = new ForgeOfDestinyBlock.ForgeOfDestinyDummyBlock(FabricBlockSettings.copyOf(FORGE_OF_DESTINY));

    public static void register() {
        Registry.register(Registries.BLOCK, Identifier.of("thebanished", "banishment_altar"), BANISH_ALTAR);
        Registry.register(Registries.ITEM, Identifier.of("thebanished", "banishment_altar"), new BlockItem(BANISH_ALTAR, new FabricItemSettings()));
        BANISH_ALTAR_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, Identifier.of("thebanished", "banishment_altar"), FabricBlockEntityTypeBuilder.create(BanishmentAltarBlockEntity::new, new Block[]{BANISH_ALTAR}).build());

        Registry.register(Registries.BLOCK, Identifier.of("thebanished", "forge_of_destiny"), FORGE_OF_DESTINY);
        Registry.register(Registries.ITEM, Identifier.of("thebanished", "forge_of_destiny"), new BlockItem(FORGE_OF_DESTINY, new FabricItemSettings()));
        Registry.register(Registries.BLOCK, Identifier.of("thebanished", "forge_dummy"), FORGE_OF_DESTINY_DUMMY);
        FORGE_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, Identifier.of("thebanished", "forge_of_destiny"), FabricBlockEntityTypeBuilder.create(ForgeOfDestinyBlockEntity::new, new Block[]{FORGE_OF_DESTINY}).build());
    }
}
