package com.renyigesai.bakeries.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.renyigesai.bakeries.block.powder_tank.PowderTankBlockEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.ChunkRenderTypeSet;
import net.minecraftforge.client.model.data.ModelData;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * 粉罐自定义烘焙模型：只对粉层（bakeries:block/powder）的顶点乘以颜色，
 * 罐体纹理保持原样。颜色来自 ModelData 的 POWDER_COLOR。
 */
public class PowderTankBakedModel implements BakedModel {

    private static final ResourceLocation POWDER_TEXTURE = new ResourceLocation("bakeries", "block/powder");

    private final BakedModel original;

    public PowderTankBakedModel(BakedModel original) {
        this.original = original;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand, ModelData data, @Nullable RenderType renderType) {
        List<BakedQuad> quads = original.getQuads(state, side, rand, data, renderType);
        Integer color = data.get(PowderTankBlockEntity.POWDER_COLOR);
        if (color == null || quads.isEmpty()) {
            return quads;
        }
        List<BakedQuad> result = new ArrayList<>(quads.size());
        for (BakedQuad quad : quads) {
            if (quad.getSprite().contents().name().equals(POWDER_TEXTURE)) {
                result.add(tint(quad, color));
            } else {
                result.add(quad);
            }
        }
        return result;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
        return getQuads(state, side, rand, ModelData.EMPTY, null);
    }

    /**
     * 把 quad 的顶点颜色乘以色码（color 为 0xRRGGBB）。
     * 顶点色 int 的打包格式是 ABGR：byte0=R、byte1=G、byte2=B、byte3=A，
     * 与 VertexConsumer.putBulkData 读取的字节顺序一致；按 ARGB 处理会红蓝对调发蓝。
     */
    private static BakedQuad tint(BakedQuad quad, int color) {
        int[] vertices = quad.getVertices().clone();
        int cr = (color >> 16) & 0xFF;
        int cg = (color >> 8) & 0xFF;
        int cb = color & 0xFF;
        for (int i = 0; i < 4; i++) {
            int index = i * 8 + 3;
            int vertexColor = vertices[index];
            if ((vertexColor >>> 24) == 0) {
                vertexColor = 0xFFFFFFFF;
            }
            int a = (vertexColor >>> 24) & 0xFF;
            int r = (vertexColor & 0xFF) * cr / 255;
            int g = ((vertexColor >> 8) & 0xFF) * cg / 255;
            int b = ((vertexColor >> 16) & 0xFF) * cb / 255;
            vertices[index] = (a << 24) | (b << 16) | (g << 8) | r;
        }
        return new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(), quad.getSprite(), quad.isShade());
    }

    @Override
    public boolean useAmbientOcclusion() {
        return original.useAmbientOcclusion();
    }

    @Override
    public boolean isGui3d() {
        return original.isGui3d();
    }

    @Override
    public boolean usesBlockLight() {
        return original.usesBlockLight();
    }

    @Override
    public boolean isCustomRenderer() {
        return original.isCustomRenderer();
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return original.getParticleIcon();
    }

    @Override
    public ItemOverrides getOverrides() {
        return original.getOverrides();
    }

    @Override
    public ItemTransforms getTransforms() {
        return original.getTransforms();
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        return original.getRenderTypes(state, rand, data);
    }

    @Override
    public List<RenderType> getRenderTypes(ItemStack stack, boolean fabulous) {
        return original.getRenderTypes(stack, fabulous);
    }

    @Override
    public BakedModel applyTransform(ItemDisplayContext ctx, PoseStack poseStack, boolean leftHand) {
        return original.applyTransform(ctx, poseStack, leftHand);
    }
}
