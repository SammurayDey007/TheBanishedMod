package com.messiahofdoom.thebanished.client.block.renderer;

import com.messiahofdoom.thebanished.block.entity.ForgeOfDestinyBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BeaconBlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class ForgeOfDestinyBlockEntityRenderer implements BlockEntityRenderer<ForgeOfDestinyBlockEntity> {
    public static final Identifier BEAM_TEXTURE = new Identifier("textures/entity/beacon_beam.png");
    public ForgeOfDestinyBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {

    }

    @Override
    public void render(ForgeOfDestinyBlockEntity entity, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay) {
        if(!entity.hasWorld()) return;
        long worldtime = entity.getWorld().getTime();
        double time = (worldtime + tickDelta);
        double rad = Math.toRadians(360.0 / entity.stackCount());
        for(int i = 0; i < ForgeOfDestinyBlockEntity.MAX_STACK_COUNT; ++i) {
            matrices.push();
            double radius = 2.5;
            double offset = Math.sin(time / 8.0 + 3 * rad * i) / 2.5;
            double x = Math.sin(time/ 24.0 + rad * i) * radius;
            double z = Math.cos(time/ 24.0 + rad * i) * radius;
            matrices.translate(x + 0.5, 2 + offset, z + 0.5);
            matrices.scale(2,2,2);
            MinecraftClient.getInstance().getItemRenderer().renderItem(entity.stacks.get(i), ModelTransformationMode.GROUND, light, overlay, matrices, vertexConsumers, entity.getWorld(), 0);
            matrices.pop();
        }
        if(entity.isActive()) {
            BeaconBlockEntityRenderer.renderBeam(matrices, vertexConsumers, BEAM_TEXTURE, tickDelta, 1.0F, worldtime, 1, 1024, new float[]{0.26F, 0.004F, 0.212F}, 0.2F, 0.25F);
        }

    }
}
