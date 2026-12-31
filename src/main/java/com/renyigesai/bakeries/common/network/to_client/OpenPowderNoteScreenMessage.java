package com.renyigesai.bakeries.common.network.to_client;

import com.renyigesai.bakeries.BakeriesMod;
import com.renyigesai.bakeries.common.client.ClientPacketHandlers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record OpenPowderNoteScreenMessage(BlockPos pos) implements CustomPacketPayload {

    public static final Type<OpenPowderNoteScreenMessage> TYPE = new Type<>(BakeriesMod.rl("open_powder_note_screen"));

    public static final StreamCodec<FriendlyByteBuf, OpenPowderNoteScreenMessage> STREAM_CODEC = StreamCodec.of((buf, msg) -> {
        buf.writeBlockPos(msg.pos);
    }, buf -> new OpenPowderNoteScreenMessage(buf.readBlockPos()));

    @Override
    public Type<OpenPowderNoteScreenMessage> type() {
        return TYPE;
    }

    public static void handle(OpenPowderNoteScreenMessage message, IPayloadContext context) {
        if (FMLEnvironment.dist.isClient()) {
            context.enqueueWork(() -> ClientPacketHandlers.openPowderNoteScreen(message.pos));
        }
    }
}
