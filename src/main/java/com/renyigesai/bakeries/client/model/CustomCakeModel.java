package com.renyigesai.bakeries.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.renyigesai.bakeries.BakeriesMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.*;

public class CustomCakeModel implements BakedModel {
    /** 自定义蛋糕组合模型的最大缓存数量，避免恶意 NBT 组合导致内存无限增长 */
    private static final int MAX_MODEL_CACHE_SIZE = 256;

    private final Map<Direction, List<BakedQuad>> faceQuads = new EnumMap<>(Direction.class);
    private final List<BakedQuad> genQuads = new ArrayList<>();
    private final BakedModel originalModel;
    /** 绑定在当前模型实例上的有界 LRU 缓存，资源包重载时会随旧实例自然释放 */
    private final Map<List<String>, BakedModel> compositeModelCache = new LinkedHashMap<>(64, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<List<String>, BakedModel> eldest) {
            return size() > MAX_MODEL_CACHE_SIZE;
        }
    };
    private final ItemOverrides itemOverrides = new ItemOverrides() {
        @Nonnull
        @Override
        public BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
            // 使用只读 getTag() 判空，避免渲染期向无标签物品写入空 NBT
            CompoundTag nbt = stack.getTag();
            if (nbt == null || !nbt.contains("PartId")) {
                return originalModel;
            }
            List<String> contents = Arrays.stream(nbt.getString("PartId").split("&"))
                    .filter(s -> !s.isEmpty())
                    .toList();
            if (contents.isEmpty()) {
                return originalModel;
            }
            return getOrCreateCompositeModel(contents);
        }
    };

    public CustomCakeModel(BakedModel originalModel) {
        this.originalModel = originalModel;
    }

    private BakedModel getOrCreateCompositeModel(List<String> partIds) {
        synchronized (compositeModelCache) {
            BakedModel cached = compositeModelCache.get(partIds);
            if (cached != null) {
                return cached;
            }
            BakedModel built = new CompositeCakeModel(originalModel, partIds);
            compositeModelCache.put(partIds, built);
            return built;
        }
    }

    public static class CompositeCakeModel implements BakedModel{

        private final BakedModel model;
        private final List<BakedQuad> genQuads;
        private final Map<Direction, List<BakedQuad>> faceQuads;
        public CompositeCakeModel(BakedModel model, List<String> partIds) {
            this.model = model;
            this.genQuads = new ArrayList<>();
            this.faceQuads = new EnumMap<>(Direction.class);

            for (Direction dir : Direction.values()) faceQuads.put(dir, new ArrayList<>());
            if (partIds == null) {
                return;
            }
            var modelManager = Minecraft.getInstance().getModelManager();
            BakedModel missingModel = modelManager.getMissingModel();
            for (String partId : partIds) {
                if (partId == null || partId.isEmpty()) {
                    continue;
                }
                // 使用 ResourceLocation.tryParse 校验部件 ID，防止非法 NBT 字符引发客户端崩溃
                ResourceLocation resourceLocation = ResourceLocation.tryParse(partId);
                if (resourceLocation == null) {
                    BakeriesMod.LOGGER.warn("忽略非法自定义蛋糕部件 ID: {}", partId);
                    continue;
                }
                ResourceLocation modelId = ResourceLocation.tryBuild(resourceLocation.getNamespace(), "cake_part/" + resourceLocation.getPath());
                if (modelId == null) {
                    BakeriesMod.LOGGER.warn("忽略无法构建模型路径的自定义蛋糕部件 ID: {}", partId);
                    continue;
                }
                BakedModel partModel = modelManager.getModel(modelId);
                if (partModel == null || partModel == missingModel) continue;
                PoseStack pose = new PoseStack();
                List<BakedQuad> quads = new ArrayList<>();
                quads.addAll(partModel.getQuads(null, null, RandomSource.create(), ModelData.EMPTY, null));
                for (Direction dir : Direction.values())
                    quads.addAll(partModel.getQuads(null, dir, RandomSource.create(), ModelData.EMPTY, null));

                for (BakedQuad quad : quads) {
                    BakedQuad transformed = transformQuad(quad, pose, true);
                    if (quad.getDirection() == null)
                        genQuads.add(transformed);
                    else
                        faceQuads.get(quad.getDirection()).add(transformed);
                }
            }
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
            return getQuads(state, side, rand, ModelData.EMPTY, null);
        }

        @Nonnull
        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @Nonnull RandomSource rand, ModelData data, @Nullable RenderType renderType) {
            return side == null ? genQuads : faceQuads.getOrDefault(side, Collections.emptyList());
        }

        @Override
        public boolean useAmbientOcclusion() {
            return model.useAmbientOcclusion();
        }

        @Override
        public boolean isGui3d() {
            return model.isGui3d();
        }

        @Override
        public boolean usesBlockLight() {
            return model.usesBlockLight();
        }

        @Override
        public boolean isCustomRenderer() {
            return model.isCustomRenderer();
        }

        @Override
        public TextureAtlasSprite getParticleIcon() {
            return model.getParticleIcon();
        }

        @Override
        public ItemOverrides getOverrides() {
            return ItemOverrides.EMPTY;
        }

        @Override
        public ItemTransforms getTransforms() {
            return model.getTransforms();
        }
    }



    private static BakedQuad transformQuad(BakedQuad quad, PoseStack pose, boolean keepLighting) {
        int[] vertexData = quad.getVertices().clone();
        var matrix = pose.last().pose();
        for (int i = 0; i < 4; i++) {
            int offset = i * 8;
            float x = Float.intBitsToFloat(vertexData[offset]);
            float y = Float.intBitsToFloat(vertexData[offset + 1]);
            float z = Float.intBitsToFloat(vertexData[offset + 2]);
            var vec = new org.joml.Vector4f(x, y, z, 1);
            vec.mul(matrix);
            vertexData[offset] = Float.floatToRawIntBits(vec.x());
            vertexData[offset + 1] = Float.floatToRawIntBits(vec.y());
            vertexData[offset + 2] = Float.floatToRawIntBits(vec.z());
        }
        return new BakedQuad(vertexData, quad.getTintIndex(), quad.getDirection(), quad.getSprite(), quad.isShade());
    }

    @Override
    public boolean useAmbientOcclusion() {
        return originalModel.useAmbientOcclusion();
    }

    @Override
    public boolean isGui3d() {
        return originalModel.isGui3d();
    }

    @Override
    public boolean usesBlockLight() {
        return originalModel.usesBlockLight();
    }

    @Override
    public boolean isCustomRenderer() {
        return originalModel.isCustomRenderer();
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return originalModel.getParticleIcon();
    }

    @Override
    public ItemOverrides getOverrides() {
        return itemOverrides;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
        return getQuads(state, side, rand, ModelData.EMPTY, null);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand, ModelData data, @Nullable RenderType renderType) {
        return side == null ? genQuads : faceQuads.getOrDefault(side, Collections.emptyList());
    }

}