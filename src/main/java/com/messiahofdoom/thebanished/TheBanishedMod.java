package com.messiahofdoom.thebanished;

import com.messiahofdoom.thebanished.UI.UnbanishScreenHandler;
import com.messiahofdoom.thebanished.block.TheBanishedBlocks;
import com.messiahofdoom.thebanished.command.BanishCommand;
import com.messiahofdoom.thebanished.config.ModConfig;
import com.messiahofdoom.thebanished.dimension.BanishedLandDimension;
import com.messiahofdoom.thebanished.item.TheBanishedItems;
import com.messiahofdoom.thebanished.mixininterfaces.IPlayerEntityMixin;
import com.messiahofdoom.thebanished.recipe.EssenceRecipeHandler;
import com.messiahofdoom.thebanished.recipe.ForgeRecipe;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureSet;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TheBanishedMod implements ModInitializer {

    public static final Logger LOGGER = LoggerFactory.getLogger("thebanished");

    public static ModConfig CONFIG;
    public static ScreenHandlerType<UnbanishScreenHandler> BANISH_UI;

    @Override
    public void onInitialize() {
        CONFIG = ModConfig.load();
        CommandRegistrationCallback.EVENT.register((commandDispatcher, commandRegistryAccess, registrationEnvironment) -> BanishCommand.register(commandDispatcher));
        TheBanishedBlocks.register();
        TheBanishedItems.register();
        BANISH_UI = Registry.register(Registries.SCREEN_HANDLER, Identifier.of("thebanished", "unbanish_ui"), new ScreenHandlerType<>(UnbanishScreenHandler::new, FeatureSet.empty()));
        ServerTickEvents.END_WORLD_TICK.register(BanishedLandDimension::OnServerWorldTick);
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            if(!alive && oldPlayer instanceof IPlayerEntityMixin im) {
                if(im.thebanished$isBanished()) BanishedLandDimension.banishPlayer(newPlayer);
            }
        });
        EssenceRecipeHandler.register();
        Registry.register(Registries.RECIPE_SERIALIZER, new Identifier("thebanished", ForgeRecipe.ForgeRecipeSerializer.ID), ForgeRecipe.ForgeRecipeSerializer.INSTANCE);
        Registry.register(Registries.RECIPE_TYPE, new Identifier("thebanished", ForgeRecipe.ForgeRecipeType.ID), ForgeRecipe.ForgeRecipeType.INSTANCE);
    }

}
