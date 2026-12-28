package com.renyigesai.bakeries.client.render.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.renyigesai.bakeries.block.magnetic_plate.MagneticPlateBlock;
import com.renyigesai.bakeries.block.magnetic_plate.MagneticPlateBlockEntity;
import com.renyigesai.bakeries.client.model.MagneticPlateModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.Map;

public class MagneticPlateRenderer implements IBBlockEntityRenderer<MagneticPlateBlockEntity> {

    public static final ResourceLocation DEFAULT_TEXTURE =
            new ResourceLocation("bakeries", "textures/block/magnetic_plate.png");
    private static final int MAX_MODEL_CACHE_SIZE = 512;

    // 按磁吸板自身状态与伪装方块状态缓存烘焙模型，并限制上限防止长期游玩内存泄漏
    private static final Map<ModelCacheKey, MagneticPlateModel> MODEL_CACHE = new LinkedHashMap<>(64, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<ModelCacheKey, MagneticPlateModel> eldest) {
            return size() > MAX_MODEL_CACHE_SIZE;
        }
    };

    private record ModelCacheKey(BlockState shapeState, BlockState textureState) {
    }

    /**
     * 在客户端资源包重载或模型重新烘焙完成后清空磁吸板模型缓存。
     */
    public static void clearModelCache() {
        synchronized (MODEL_CACHE) {
            MODEL_CACHE.clear();
        }
    }

    private static MagneticPlateModel getOrCreateModel(BlockState shapeState, BlockState textureState) {
        ModelCacheKey key = new ModelCacheKey(shapeState, textureState);
        synchronized (MODEL_CACHE) {
            MagneticPlateModel cached = MODEL_CACHE.get(key);
            if (cached != null) {
                return cached;
            }
        }
        BakedModel blockModel = Minecraft.getInstance().getBlockRenderer().getBlockModel(textureState);
        BakedModel mpModel = Minecraft.getInstance().getBlockRenderer().getBlockModel(shapeState);
        MagneticPlateModel created = new MagneticPlateModel(mpModel, blockModel, textureState);
        synchronized (MODEL_CACHE) {
            MagneticPlateModel existing = MODEL_CACHE.get(key);
            if (existing != null) {
                return existing;
            }
            MODEL_CACHE.put(key, created);
        }
        return created;
    }

    public MagneticPlateRenderer(BlockEntityRendererProvider.Context pContext) {

    }

    @Override
    public void startRender(@NotNull MagneticPlateBlockEntity tile, float v, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        renderBlock(tile, poseStack, buffer, packedLight, packedOverlay);

        for (int i = 0; i < tile.getItems().getSlots(); i++) {
            ItemStack stackInSlot = tile.getItems().getStackInSlot(i);
            if (!stackInSlot.isEmpty()) {
                renderTool(stackInSlot, tile, poseStack, v, buffer, packedLight, packedOverlay, i);
            }
        }
    }

    @Override
    public void actuaBasicsRotation(@NotNull MagneticPlateBlockEntity be, float pPartialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource multiBufferSource, int pPackedLight, int pPackedOverlay) {

    }

    private void renderTool(ItemStack stack, MagneticPlateBlockEntity tile, PoseStack poseStack, float pPartialTick, MultiBufferSource buffer, int packedLight, int packedOverlay, int slot) {
        // 渲染前校验 xyo 非空且长度至少为 4，不足时回退到 0f 避免越界崩溃
        float[] xyo = tile.getXyo();
        float u = 0f;
        float v = 0f;
        if (xyo != null && xyo.length >= 4) {
            if (slot == 0) {
                u = xyo[0];
                v = xyo[1];
            } else {
                u = xyo[2];
                v = xyo[3];
            }
        }

        int posLong = (int) tile.getBlockPos().asLong();

        poseStack.pushPose();
        basicsRotation(tile, pPartialTick, poseStack, buffer, packedLight, packedOverlay);
        poseStack.translate(0.5f - u, v, -0.40625f);
        /**特殊渲染农夫乐事的煎锅*/
        if (BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(MagneticPlateBlock.SKILLET)) {
            poseStack.scale(1f, 1f, 1f);
            poseStack.mulPose(Axis.ZP.rotationDegrees(-15));
        } else {
            poseStack.scale(0.5f, 0.5f, 0.5f);
        }
        oppositeY(tile, pPartialTick, poseStack, buffer, packedLight, packedOverlay);
        if (tile.getLevel() != null) {
            Minecraft.getInstance().getItemRenderer().renderStatic(
                    stack, ItemDisplayContext.FIXED,
                    LevelRenderer.getLightColor(tile.getLevel(), tile.getBlockPos()),
                    packedOverlay, poseStack, buffer, tile.getLevel(),
                    (int) (posLong + 1));
        }
        poseStack.popPose();

    }

    private void renderBlock(MagneticPlateBlockEntity tile, PoseStack poseStack,
                             MultiBufferSource buffer, int packedLight, int packedOverlay) {
        String blockId = tile.getBlockId();
        if (blockId == null) {
            return;
        }

        if (!tile.getBlockState().getValue(MagneticPlateBlock.CONTENT)) {
            return;
        }

        // 离世界渲染时跳过伪装方块模型渲染，避免 tesselateWithAO 抛出空指针异常
        Level level = tile.getLevel();
        if (level == null) {
            return;
        }

        BlockState shapeState = tile.getBlockState();
        BlockState textureState = tile.getBlock().defaultBlockState();
        MagneticPlateModel magneticPlateModel = getOrCreateModel(shapeState, textureState);

        poseStack.pushPose();
        renderModel(level, shapeState, tile.getBlockPos(), magneticPlateModel, poseStack, buffer, packedLight, packedOverlay);
        poseStack.popPose();
    }
}