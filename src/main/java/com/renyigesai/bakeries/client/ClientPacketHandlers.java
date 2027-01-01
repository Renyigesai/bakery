package com.renyigesai.bakeries.client;

import com.renyigesai.bakeries.block.baysalt_frame.BaysaltFrameBlockEntity;
import com.renyigesai.bakeries.client.screen.PowderNoteScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraftforge.fluids.FluidStack;

/**
 * 客户端专属网络包处理器，用于隔离 S2C 数据包中对客户端类的直接引用。
 */
public final class ClientPacketHandlers {

    private ClientPacketHandlers() {
    }

    /**
     * 在客户端世界更新盐田框架方块的流体数据。
     */
    public static void handleFluidSync(BlockPos pos, FluidStack fluidStack) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getBlockEntity(pos) instanceof BaysaltFrameBlockEntity blockEntity) {
            blockEntity.setFluid(fluidStack);
        }
    }

    /** 打开粉罐琴键界面 */
    public static void openPowderNoteScreen(BlockPos pos) {
        Minecraft.getInstance().setScreen(new PowderNoteScreen(pos));
    }
}
