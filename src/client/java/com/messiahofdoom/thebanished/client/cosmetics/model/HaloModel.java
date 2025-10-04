package com.messiahofdoom.thebanished.client.cosmetics.model;

import net.minecraft.client.model.*;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

// Made with Blockbench 4.12.5
// Exported for Minecraft version 1.17+ for Yarn
// Paste this class into your mod and generate all required imports
public class HaloModel extends EntityModel<AbstractClientPlayerEntity> {
    private final ModelPart bone;
    private final ModelPart bone2;
    private final ModelPart root;

     private static final Identifier TEXTURE = Identifier.of("thebanished", "textures/cosmetics/leer.png");

    public HaloModel() {
        root = getTexturedModelData().createModel();
        this.bone = root.getChild("bone");
        this.bone2 = root.getChild("bone2");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData modelPartData = modelData.getRoot();
        ModelPartData bone = modelPartData.addChild("bone", ModelPartBuilder.create().uv(52, 22).cuboid(-4.0F, -11.0F, -4.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(43, 2).cuboid(-5.0F, -11.0F, -4.0F, 1.0F, 1.0F, 8.0F, new Dilation(0.0F))
                .uv(1, 10).cuboid(-4.0F, -11.0F, -5.0F, 8.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(1, 1).cuboid(4.0F, -11.0F, -4.0F, 1.0F, 1.0F, 8.0F, new Dilation(0.0F))
                .uv(45, 58).cuboid(-4.0F, -11.0F, 4.0F, 8.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(52, 24).cuboid(3.0F, -11.0F, -4.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(52, 26).cuboid(-4.0F, -11.0F, 3.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(50, 32).cuboid(3.0F, -11.0F, 3.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, 24.0F, 0.0F));

        ModelPartData bone2 = modelPartData.addChild("bone2", ModelPartBuilder.create().uv(43, 18).cuboid(-5.0F, -12.0F, 1.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(6, 28).cuboid(-5.0F, -12.0F, -5.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(43, 20).cuboid(-4.0F, -11.0F, 0.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(10, 28).cuboid(-1.0F, -11.0F, -4.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(14, 28).cuboid(-2.0F, -12.0F, -5.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(44, 39).cuboid(0.0F, -10.0F, -5.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(16, 57).cuboid(1.0F, -11.0F, -6.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(2, 30).cuboid(2.0F, -12.0F, -6.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(18, 30).cuboid(3.0F, -11.0F, 0.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(20, 30).cuboid(3.0F, -12.0F, -5.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(11, 26).cuboid(-4.0F, -11.0F, -6.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(59, 18).cuboid(-3.0F, -12.0F, -6.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(38, 27).cuboid(-5.0F, -10.0F, -2.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(18, 30).cuboid(-4.0F, -10.0F, -1.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(36, 32).cuboid(-6.0F, -11.0F, 3.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(28, 36).cuboid(-6.0F, -11.0F, -3.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(59, 41).cuboid(-6.0F, -12.0F, 2.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(11, 33).cuboid(-6.0F, -12.0F, -4.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(33, 22).cuboid(4.0F, -12.0F, -4.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(51, 45).cuboid(5.0F, -11.0F, -3.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(20, 33).cuboid(3.0F, -10.0F, -1.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(14, 30).cuboid(5.0F, -11.0F, 3.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(37, 25).cuboid(4.0F, -10.0F, -2.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(33, 43).cuboid(-1.0F, -10.0F, 4.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(52, 41).cuboid(1.0F, -12.0F, 4.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(6, 32).cuboid(0.0F, -11.0F, 3.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(11, 33).cuboid(-2.0F, -11.0F, 5.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(12, 33).cuboid(-3.0F, -12.0F, 5.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(52, 39).cuboid(-4.0F, -11.0F, 5.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(26, 30).cuboid(-5.0F, -10.0F, 4.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(17, 61).cuboid(3.0F, -11.0F, 5.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(21, 35).cuboid(2.0F, -12.0F, 5.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(16, 57).cuboid(3.0F, -12.0F, 1.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F))
                .uv(2, 32).cuboid(4.0F, -12.0F, 2.0F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        return TexturedModelData.of(modelData, 64, 64);
    }
    @Override
    public void setAngles(AbstractClientPlayerEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {

    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertexConsumer, int light, int overlay, float red, float green, float blue, float alpha) {
        //root.render(matrices, vertexConsumer, light, overlay, red, green, blue, alpha);
        bone.render(matrices, vertexConsumer, light, overlay, red, green, blue, alpha);
        bone2.render(matrices, vertexConsumer, light, overlay, red, green, blue, alpha);
    }

    public void copyHeadTransform(ModelPart head) {
        //root.copyTransform(head);
        bone.copyTransform(head);
        bone2.copyTransform(head);
    }

    public Identifier getTexture() {
        return TEXTURE;
    }
}
