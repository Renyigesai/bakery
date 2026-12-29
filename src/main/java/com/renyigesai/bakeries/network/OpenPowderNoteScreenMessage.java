package com.renyigesai.bakeries.network;

import com.renyigesai.bakeries.client.ClientPacketHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** 用木棍点击音符盒上的罐子后，通知客户端打开透明的琴键界面 */
public class OpenPowderNoteScreenMessage {

    public OpenPowderNoteScreenMessage() {
    }

    public OpenPowderNoteScreenMessage(FriendlyByteBuf buffer) {
    }

    public static void toBytes(OpenPowderNoteScreenMessage message, FriendlyByteBuf buffer) {
    }

    public static void handle(OpenPowderNoteScreenMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandlers.openPowderNoteScreen()));
        context.setPacketHandled(true);
    }
}
