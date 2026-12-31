package com.renyigesai.bakeries.common.client.decorate;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public interface IDecorate {

    ResourceLocation getTexture();

    ResourceLocation getName();

    EntityModel<?> getExtraLayerModel(BlockEntityRendererProvider.Context context);

    ResourceLocation type();
}
