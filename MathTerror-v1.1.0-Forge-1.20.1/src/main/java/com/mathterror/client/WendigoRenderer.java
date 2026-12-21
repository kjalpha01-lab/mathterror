package com.mathterror.client;

import com.mathterror.MathTerror;
import com.mathterror.entity.WendigoEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class WendigoRenderer extends MobRenderer<WendigoEntity, WendigoModel> {
    private static final ResourceLocation TEXTURE = MathTerror.id("textures/entity/wendigo.png");
    private static final RenderType EYES = RenderType.eyes(MathTerror.id("textures/entity/wendigo_eyes.png"));

    public WendigoRenderer(EntityRendererProvider.Context context) {
        super(context, new WendigoModel(context.bakeLayer(WendigoModel.LAYER)), 0.6F);
        // Olhos que brilham no escuro
        this.addLayer(new EyesLayer<WendigoEntity, WendigoModel>(this) {
            @Override
            public RenderType renderType() {
                return EYES;
            }
        });
    }

    @Override
    protected void scale(WendigoEntity entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(0.8F, 0.8F, 0.8F);
    }

    @Override
    public ResourceLocation getTextureLocation(WendigoEntity entity) {
        return TEXTURE;
    }
}
