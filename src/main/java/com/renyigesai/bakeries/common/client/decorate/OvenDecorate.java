package com.renyigesai.bakeries.common.client.decorate;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Function;

public class OvenDecorate implements IDecorate {

    private final ResourceLocation type;
    private final ResourceLocation name;
    private final ResourceLocation texture;
    private Function<BlockEntityRendererProvider.Context, EntityModel<?>> extraLayerModel;
    private EntityModel<?> cachedExtraModel;

    public OvenDecorate(ResourceLocation type, ResourceLocation name, ResourceLocation texture) {
        this.type = type;
        this.name = name;
        this.texture = texture;
    }

    public OvenDecorate(ResourceLocation type, ResourceLocation name, ResourceLocation texture, Function<BlockEntityRendererProvider.Context, EntityModel<?>> extraLayerModel) {
        this.type = type;
        this.name = name;
        this.texture = texture;
        this.extraLayerModel = extraLayerModel;
    }

    @Override
    public ResourceLocation getTexture() {
        return texture;
    }

    public ResourceLocation getLitTexture() {
        String namespace = texture.getNamespace();
        String path = texture.getPath().replace(".png", "_lit.png");
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }

    @Override
    public ResourceLocation getName() {
        return name;
    }

    @Override
    public EntityModel<?> getExtraLayerModel(BlockEntityRendererProvider.Context context) {
        if (extraLayerModel == null) {
            return null;
        }
        if (cachedExtraModel == null) {
            cachedExtraModel = extraLayerModel.apply(context);
        }
        return cachedExtraModel;
    }

    @Override
    public ResourceLocation type() {
        return type;
    }
}
