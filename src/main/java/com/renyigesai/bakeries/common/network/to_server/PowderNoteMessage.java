package com.renyigesai.bakeries.common.network.to_server;

import com.renyigesai.bakeries.BakeriesMod;
import com.renyigesai.bakeries.common.blocks.powder_tank.PowderTankBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public record PowderNoteMessage(BlockPos pos, int slot) implements CustomPacketPayload {

    private static final double MAX_DISTANCE_SQR = 24.0D * 24.0D;
    private static final int MAX_NOTES_PER_SECOND = 20;
    private static final long WINDOW_MS = 1000L;
    private static final Map<UUID, Deque<Long>> NOTE_TIMES = new ConcurrentHashMap<>();

    public static final Type<PowderNoteMessage> TYPE = new Type<>(BakeriesMod.rl("powder_note"));

    public static final StreamCodec<FriendlyByteBuf, PowderNoteMessage> STREAM_CODEC = StreamCodec.of((buf, msg) -> {
        buf.writeBlockPos(msg.pos);
        buf.writeInt(msg.slot);
    }, buf -> new PowderNoteMessage(buf.readBlockPos(), buf.readInt()));

    @Override
    public Type<PowderNoteMessage> type() {
        return TYPE;
    }

    public static void handle(PowderNoteMessage message, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player && player.level() instanceof ServerLevel level
                    && player.distanceToSqr(Vec3.atCenterOf(message.pos)) < MAX_DISTANCE_SQR
                    && allowNote(player)) {
                PowderTankBlock.playNote(level, message.pos, message.slot);
            }
        });
    }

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
