package com.renyigesai.bakeries.client.decorate;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Function;

public interface IDecorate {

    ResourceLocation getTexture();

    ResourceLocation getName();

    EntityModel<?> getExtraLayerModel(BlockEntityRendererProvider.Context context);

    ResourceLocation type();
}
