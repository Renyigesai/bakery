package com.renyigesai.bakeries.network;

import com.renyigesai.bakeries.block.powder_tank.PowderTankBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** 客户端琴键界面点击某个罐位后发到服务端，由服务端广播音效并触发动画 */
public class PowderNoteMessage {

    private final BlockPos pos;
    private final int slot;

    public PowderNoteMessage(BlockPos pos, int slot) {
        this.pos = pos;
        this.slot = slot;
    }

    public PowderNoteMessage(FriendlyByteBuf buffer) {
        this.pos = buffer.readBlockPos();
        this.slot = buffer.readInt();
    }

    public static void toBytes(PowderNoteMessage message, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(message.pos);
        buffer.writeInt(message.slot);
    }

    public static void handle(PowderNoteMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null && player.level() instanceof ServerLevel level
                    && player.distanceToSqr(Vec3.atCenterOf(message.pos)) < 64.0D) {
                PowderTankBlock.playNote(level, message.pos, message.slot);
            }
        });
        context.setPacketHandled(true);
    }
}
