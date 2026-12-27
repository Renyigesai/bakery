package com.renyigesai.bakeries.client.render.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.renyigesai.bakeries.BakeriesMod;
import com.renyigesai.bakeries.block.custom_cake.CustomCakeBlock;
import com.renyigesai.bakeries.block.custom_cake.CustomCakeBlockEntity;
import com.renyigesai.bakeries.init.BakeriesBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class CustomCakeRenderer implements BlockEntityRenderer<CustomCakeBlockEntity> {
    /** 记录已告警过的非法部件 ID，避免每帧刷屏日志 */
    private static final int MAX_LOGGED_INVALID_IDS = 64;
    private static final Set<String> LOGGED_INVALID_PART_IDS = Collections.synchronizedSet(new HashSet<>());

    private static final int MAX_PART_MODEL_CACHE_SIZE = 512;
    // 缓存蛋糕部件 ID 到模型资源路径的映射，避免每帧重复构造 ResourceLocation
    private static final Map<String, ResourceLocation> PART_MODEL_ID_CACHE = new ConcurrentHashMap<>();
    // 复用线程局部 RandomSource，避免每帧为每个蛋糕部件新建随机源实例
    private static final ThreadLocal<RandomSource> RENDER_RANDOM = ThreadLocal.withInitial(RandomSource::create);

    public CustomCakeRenderer(BlockEntityRendererProvider.Context context) {

    }

    /**
     * 在客户端资源包重载或模型重新烘焙完成后清空部件模型路径缓存。
     */
    public static void clearCache() {
        PART_MODEL_ID_CACHE.clear();
    }

    @Nullable
    private static ResourceLocation getPartModelId(String partId) {
        ResourceLocation cached = PART_MODEL_ID_CACHE.get(partId);
        if (cached != null) {
            return cached;
        }
        // 使用 ResourceLocation.tryParse 校验部件 ID，遇到异常 NBT 时安全跳过
        ResourceLocation resourceLocation = ResourceLocation.tryParse(partId);
        if (resourceLocation == null) {
            logInvalidPartIdOnce(partId);
            return null;
        }
        ResourceLocation modelId = ResourceLocation.tryBuild(resourceLocation.getNamespace(), "cake_part/" + resourceLocation.getPath());
        if (modelId == null) {
            logInvalidPartIdOnce(partId);
            return null;
        }
        if (PART_MODEL_ID_CACHE.size() < MAX_PART_MODEL_CACHE_SIZE) {
            PART_MODEL_ID_CACHE.putIfAbsent(partId, modelId);
        }
        return modelId;
    }

    @Override
    public void render(CustomCakeBlockEntity cc, float v, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, int i1) {
        List<String> partIds = cc.getPartIds();
        String candleId = cc.getCandleId();
        Direction direction = cc.getBlockState().getValue(CustomCakeBlock.FACING);

        if (cc.getLevel() == null){
            return;
        }
        renderCake(partIds,cc.getLevel(),cc.getBlockState(),cc.getBlockPos(),direction,v,poseStack,multiBufferSource,i,i1,true,candleId);

    }

    /**1.3.1新增，可直接在调用自定义蛋糕渲染*/
    public static void renderCake(List<String> partIds,Level level,BlockState state,BlockPos pos,Direction direction,float v, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, int i1,boolean renderParer,@Nullable String candleId){
        // 离世界渲染时跳过，避免下方 tesselateWithAO 抛出空指针异常
        if (level == null) {
            return;
        }

        if (renderParer){
            poseStack.pushPose();
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(BakeriesBlocks.SILICONE_PAPER.get().defaultBlockState(),poseStack,multiBufferSource,i,i1);
            poseStack.popPose();
        }

        if (partIds != null) {
            var modelManager = Minecraft.getInstance().getModelManager();
            BakedModel missingModel = modelManager.getMissingModel();
            for (String id : partIds) {
                if (id == null || id.isEmpty()) {
                    continue;
                }
                ResourceLocation modelId = getPartModelId(id);
                if (modelId == null) {
                    continue;
                }
                BakedModel model = modelManager.getModel(modelId);
                if (model == null || model == missingModel) {
                    continue;
                }
                poseStack.pushPose();
                poseStack.translate(0.5, 0.0, 0.5);
                poseStack.mulPose(Axis.YP.rotationDegrees(direction.toYRot()));
                if (direction == Direction.WEST || direction == Direction.EAST){
                    poseStack.mulPose(Axis.YP.rotationDegrees(180));
                }
                poseStack.translate(-0.5, 0.0, -0.5);
                poseStack.scale(1, 1, 1);
                renderModel(level,state,pos,model,poseStack,multiBufferSource,i,i1);
                poseStack.popPose();
            }
        }

        if (candleId != null && !candleId.isEmpty()) {
            ResourceLocation candleLocation = ResourceLocation.tryParse(candleId);
            if (candleLocation != null) {
                Block block = BuiltInRegistries.BLOCK.get(candleLocation);
                if (block != Blocks.AIR) {
                    poseStack.pushPose();
                    poseStack.translate(0.5, 0.5, 0.5);
                    poseStack.mulPose(Axis.YP.rotationDegrees(direction.toYRot()));
                    if (direction == Direction.WEST || direction == Direction.EAST) {
                        poseStack.mulPose(Axis.YP.rotationDegrees(180));
                    }
                    poseStack.scale(0.495f, 0.495f, 0.495f);
                    poseStack.translate(-0.5, 0, -0.5);
                    Minecraft.getInstance().getBlockRenderer().renderSingleBlock(block.defaultBlockState(), poseStack, multiBufferSource, i, i1);
                    poseStack.popPose();
                }
            }
        }
    }

    private static void logInvalidPartIdOnce(String invalidId) {
        if (LOGGED_INVALID_PART_IDS.size() < MAX_LOGGED_INVALID_IDS && LOGGED_INVALID_PART_IDS.add(invalidId)) {
            BakeriesMod.LOGGER.warn("跳过非法自定义蛋糕方块部件 ID: {}", invalidId);
        }
    }

    private static void renderModel(Level level, BlockState state, BlockPos pos, BakedModel model, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        RandomSource rand = RENDER_RANDOM.get();
        rand.setSeed(42L);
        ModelData data = ModelData.EMPTY;

        ModelBlockRenderer renderer = Minecraft.getInstance().getBlockRenderer().getModelRenderer();

        for (RenderType renderType : model.getRenderTypes(state, rand, data)) {
            VertexConsumer consumer = buffer.getBuffer(renderType);

            rand.setSeed(42L);
            renderer.tesselateWithAO(level, model, state, pos, poseStack, consumer, true, rand, 42L, packedOverlay, data, renderType);
        }
    }
}
