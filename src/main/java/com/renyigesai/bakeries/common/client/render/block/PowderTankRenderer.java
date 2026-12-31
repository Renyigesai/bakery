package com.renyigesai.bakeries.common.client.render.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.renyigesai.bakeries.common.blocks.powder_tank.PowderTankBlock;
import com.renyigesai.bakeries.common.blocks.powder_tank.PowderTankBlockEntity;
import com.renyigesai.bakeries.common.utils.PowderRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.NotNull;

/**
 * 粉罐渲染：借助 IBBlockEntityRenderer 完成按朝向的整体旋转。
 * 单罐居中绘制一个，堆叠绘制四个角落；放粉时会播放“下压回弹”动画。
 */
public class PowderTankRenderer implements IBBlockEntityRenderer<PowderTankBlockEntity> {

    /** 放粉动画总时长（毫秒） */
    private static final float PRESS_DURATION_MS = 320.0F;
    /** 下压阶段占总时长的比例 */
    private static final float PRESS_PHASE = 0.22F;
    /** 压到最低时纵向压缩的比例 */
    private static final float PRESS_DEPTH = 0.25F;
    /** 压缩时横向鼓出的比例 */
    private static final float PRESS_WIDTH = 0.12F;

    /** 罐顶简谱的浮空高度（方块内） */
    private static final double LABEL_HEIGHT = 0.86D;
    /** 简谱文字缩放 */
    private static final float LABEL_SCALE = 0.022F;
    /** 1=C 简谱半音写法，下标为相对 C 的半音数 */
    private static final String[] JIANPU = {"1", "#1", "2", "#2", "3", "4", "#4", "5", "#5", "6", "#6", "7"};

    public PowderTankRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void startRender(@NotNull PowderTankBlockEntity be, float partialTick, @NotNull PoseStack poseStack,
                            @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = be.getLevel();
        if (level == null) {
            return;
        }
        BlockState state = be.getBlockState();
        if (state.getValue(PowderTankBlock.STACKED)) {
            for (int slot = 0; slot < be.tanks.length; slot++) {
                if (!be.tanks[slot].present) {
                    continue;
                }
                // IBBlockEntityRenderer 已将原点移到方块中心，这里平移到对应角落
                renderTank(be, slot, state, level, poseStack, buffer, packedLight, packedOverlay,
                        -0.75 + (slot & 1) * 0.5, -0.75 + (slot >> 1) * 0.5);
            }
        } else if (be.tanks[0].present) {
            renderTank(be, 0, state, level, poseStack, buffer, packedLight, packedOverlay, -0.5, -0.5);
        }
        renderLabels(be, state, poseStack, buffer, packedLight);
    }

    /**
     * 下方是音符盒时，在每个有罐子的壶位上方渲染简谱（1=C，高音/低音用点标注）。
     * 位置与音高都直接复用方块逻辑，所见即所奏。
     */
    private static void renderLabels(PowderTankBlockEntity be, BlockState state, PoseStack poseStack,
                                     MultiBufferSource buffer, int packedLight) {
        Level level = be.getLevel();
        if (level == null) {
            return;
        }
        BlockPos belowPos = be.getBlockPos().below();
        BlockState below = level.getBlockState(belowPos);
        if (!(below.getBlock() instanceof NoteBlock)) {
            return;
        }
        boolean stacked = state.getValue(PowderTankBlock.STACKED);
        Direction facing = state.getValue(PowderTankBlock.FACING);
        float facingDeg = switch (facing) {
            case SOUTH -> 180.0F;
            case WEST -> 90.0F;
            case EAST -> 270.0F;
            default -> 0.0F;
        };
        // 抵消 basicsRotation 的朝向旋转，回到以方块最小角为原点的世界坐标
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-facingDeg));
        poseStack.translate(-0.5D, 0.0D, -0.5D);
        for (int slot = 0; slot < be.tanks.length; slot++) {
            if (!be.tanks[slot].present) {
                continue;
            }
            double lx = stacked ? -0.25D + (slot & 1) * 0.5D : 0.0D;
            double lz = stacked ? -0.25D + (slot >> 1) * 0.5D : 0.0D;
            double rx;
            double rz;
            switch (facing) {
                case SOUTH -> { rx = -lx; rz = -lz; }
                case WEST -> { rx = lz; rz = -lx; }
                case EAST -> { rx = -lz; rz = lx; }
                default -> { rx = lx; rz = lz; }
            }
            renderLabel(PowderTankBlock.stackedNote(below, slot), poseStack, buffer, packedLight,
                    0.5D + rx, LABEL_HEIGHT, 0.5D + rz);
        }
        poseStack.popPose();
    }

    private static void renderLabel(int note, PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                    double x, double y, double z) {
        Font font = Minecraft.getInstance().font;
        int delta = note - 6; // 音高 6（C4）记为简谱 1
        int octave = Math.floorDiv(delta, 12);
        String number = JIANPU[Math.floorMod(delta, 12)];
        int width = font.width(number);

        poseStack.pushPose();
        poseStack.translate(x, y, z);
        poseStack.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
        poseStack.scale(-LABEL_SCALE, -LABEL_SCALE, LABEL_SCALE);
        font.drawInBatch(number, -width / 2.0F, 0.0F, 0xFFFFFFFF, false, poseStack.last().pose(), buffer,
                Font.DisplayMode.NORMAL, 0x60000000, packedLight);
        if (octave != 0) {
            // 高音点在数字上方，低音点在数字下方，水平居中于数字
            String dot = "•";
            int dotWidth = font.width(dot);
            int numWidth = font.width(number.substring(number.length() - 1));
            float dotX = -width / 2.0F + width - numWidth / 2.0F - dotWidth / 2.0F;
            float dotY = octave > 0 ? -5.0F : 6.0F;
            font.drawInBatch(dot, dotX, dotY, 0xFFFFFFFF, false, poseStack.last().pose(), buffer,
                    Font.DisplayMode.NORMAL, 0, packedLight);
        }
        poseStack.popPose();
    }

    private static void renderTank(PowderTankBlockEntity be, int slot, BlockState state, Level level,
                                   PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay,
                                   double offsetX, double offsetZ) {
        PowderTankBlockEntity.Tank tank = be.tanks[slot];
        int stage = PowderTankBlockEntity.stageOf(tank.powder.getCount());
        BlockState modelState = state.setValue(PowderTankBlock.STACKED, false).setValue(PowderTankBlock.LEVEL, stage);
        BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(modelState);
        int color = tank.powder.isEmpty() ? 0xFFFFFF : PowderRegistry.getColor(tank.powder);
        ModelData data = ModelData.builder().with(PowderTankBlockEntity.POWDER_COLOR, color).build();

        poseStack.pushPose();
        poseStack.translate(offsetX, 0.0, offsetZ);
        float press = pressAmount(be, slot);
        if (press != 0.0F) {
            // 以罐子中心为水平轴、底部为竖直轴做挤压：press>0 压扁下压，press<0 拉长弹起
            poseStack.translate(0.5, 0.0, 0.5);
            poseStack.scale(1.0F + press * PRESS_WIDTH, 1.0F - press * PRESS_DEPTH, 1.0F + press * PRESS_WIDTH);
            poseStack.translate(-0.5, 0.0, -0.5);
        }
        renderModel(level, modelState, be.getBlockPos(), model, data, poseStack, buffer, packedLight, packedOverlay);
        poseStack.popPose();
    }

    /**
     * 当前挤压量：>0 表示向下压扁，<0 表示向上弹起拉伸，0 为静止。
     * 先二次缓出快速压下，再用阻尼余弦回弹（带一次向上过冲）。
     */
    private static float pressAmount(PowderTankBlockEntity be, int slot) {
        long start = be.pressAnimStart[slot];
        if (start <= 0L) {
            return 0.0F;
        }
        float t = (System.currentTimeMillis() - start) / PRESS_DURATION_MS;
        if (t <= 0.0F || t >= 1.0F) {
            return 0.0F;
        }
        if (t < PRESS_PHASE) {
            float u = t / PRESS_PHASE;
            return 1.0F - (1.0F - u) * (1.0F - u);
        }
        float u = (t - PRESS_PHASE) / (1.0F - PRESS_PHASE);
        return (float) (Math.exp(-4.0F * u) * Math.cos(8.0F * u));
    }

    private static void renderModel(Level level, BlockState state, BlockPos pos, BakedModel model, ModelData data,
                                    PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        ModelBlockRenderer renderer = Minecraft.getInstance().getBlockRenderer().getModelRenderer();
        for (RenderType renderType : model.getRenderTypes(state, RandomSource.create(42L), data)) {
            VertexConsumer consumer = buffer.getBuffer(renderType);
            renderer.tesselateWithAO(level, model, state, pos, poseStack, consumer, true,
                    RandomSource.create(42L), 42L, packedOverlay, data, renderType);
        }
    }
}
