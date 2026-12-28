package com.renyigesai.bakeries.client.render.entity;

import com.renyigesai.bakeries.block.sofa.SofaEntity;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/**
 * 沙发实体的客户端空渲染器，独立于公共实体类以实现双端隔离。
 */
public class SofaEntityRender extends EntityRenderer<SofaEntity> {

    public SofaEntityRender(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(SofaEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return false;
    }

    @Override
    public ResourceLocation getTextureLocation(SofaEntity entity) {
        return null;
    }
}
