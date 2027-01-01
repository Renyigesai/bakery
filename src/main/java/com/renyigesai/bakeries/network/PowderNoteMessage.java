package com.renyigesai.bakeries.network;

import com.renyigesai.bakeries.block.powder_tank.PowderTankBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/** 客户端琴键界面点击某个罐位后发到服务端，由服务端广播音效并触发动画 */
public class PowderNoteMessage {

    /** 与客户端屏幕扫描范围匹配（水平 ±12、垂直 ±8 格，最远约 20 格） */
    private static final double MAX_DISTANCE_SQR = 24.0D * 24.0D;
    /** 每个玩家一秒最多触发次数（滑窗 1000ms） */
    private static final int MAX_NOTES_PER_SECOND = 20;
    private static final long WINDOW_MS = 1000L;
    private static final Map<UUID, Deque<Long>> NOTE_TIMES = new ConcurrentHashMap<>();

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
                    && player.distanceToSqr(Vec3.atCenterOf(message.pos)) < MAX_DISTANCE_SQR
                    && allowNote(player)) {
                PowderTankBlock.playNote(level, message.pos, message.slot);
            }
        });
        context.setPacketHandled(true);
    }

    /** 简单限流：该玩家最近 1 秒内已触发次数达到上限就忽略本次按键 */
    private static boolean allowNote(ServerPlayer player) {
        long now = System.currentTimeMillis();
        Deque<Long> times = NOTE_TIMES.computeIfAbsent(player.getUUID(), k -> new ArrayDeque<>());
        synchronized (times) {
            while (!times.isEmpty() && now - times.peekFirst() >= WINDOW_MS) {
                times.pollFirst();
            }
            if (times.size() >= MAX_NOTES_PER_SECOND) {
                return false;
            }
            times.addLast(now);
            return true;
        }
    }
}
