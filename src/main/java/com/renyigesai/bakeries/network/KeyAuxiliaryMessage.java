package com.renyigesai.bakeries.network;

import com.renyigesai.bakeries.init.BakeriesCapabilities;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class KeyAuxiliaryMessage {
    public static final int KEY_DOWN = 0;
    public static final int KEY_UP = 1;

    private final int type;

    public KeyAuxiliaryMessage(int buttonID) {
        this.type = buttonID;
    }

    public KeyAuxiliaryMessage(FriendlyByteBuf buffer) {
        this.type = buffer.readInt();
    }

    public static void toBytes(KeyAuxiliaryMessage message, FriendlyByteBuf buffer) {
        buffer.writeInt(message.type);
    }

    public static void handle(KeyAuxiliaryMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            // 校验发送者为有效的服务端玩家且处于服务端世界
            ServerPlayer sender = context.getSender();
            if (sender == null || !(sender.level() instanceof ServerLevel)) {
                return;
            }
            handle(sender, message.type);
        });
        context.setPacketHandled(true);
    }

    public static void handle(ServerPlayer sender, int type) {
        // 严格校验按键状态白名单，仅允许 0（按下）与 1（松开）
        if (type != KEY_DOWN && type != KEY_UP) {
            return;
        }
        sender.getCapability(BakeriesCapabilities.PLAYER_KEY_AUXILIARY).ifPresent(cap -> cap.setKey(type == KEY_DOWN));
    }
}
