package com.renyigesai.bakeries.network;

import com.renyigesai.bakeries.client.ClientPacketHandlers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** 用烈焰棒点击音符盒上的罐子后，通知客户端打开透明的琴键界面（携带所点罐子坐标，用于距离检测） */
public class OpenPowderNoteScreenMessage {

    private final BlockPos pos;

    public OpenPowderNoteScreenMessage(BlockPos pos) {
        this.pos = pos;
    }

    public OpenPowderNoteScreenMessage(FriendlyByteBuf buffer) {
        this.pos = buffer.readBlockPos();
    }

    public static void toBytes(OpenPowderNoteScreenMessage message, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(message.pos);
    }

    public static void handle(OpenPowderNoteScreenMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandlers.openPowderNoteScreen(message.pos)));
        context.setPacketHandled(true);
    }
}
