package com.messiahofdoom.thebanished.client;

import com.messiahofdoom.thebanished.TheBanishedMod;
import com.messiahofdoom.thebanished.block.TheBanishedBlocks;
import com.messiahofdoom.thebanished.client.block.renderer.ForgeOfDestinyBlockEntityRenderer;
import com.messiahofdoom.thebanished.client.cosmetics.renderer.CosmeticRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.screenhandler.v1.ScreenRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.render.entity.PlayerEntityRenderer;

public class TheBanishedModClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {

        ScreenRegistry.register(TheBanishedMod.BANISH_UI, UnBanishedUIScreen:: new);
        BlockEntityRendererFactories.register(TheBanishedBlocks.FORGE_ENTITY, ForgeOfDestinyBlockEntityRenderer::new);

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, livingEntityRenderer, registrationHelper, context) -> {
            if(livingEntityRenderer instanceof PlayerEntityRenderer renderer) registrationHelper.register(new CosmeticRenderer(renderer));
        });

    }

}
