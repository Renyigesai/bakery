package com.renyigesai.bakeries.common.client;

import com.renyigesai.bakeries.common.client.screen.PowderNoteScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

public final class ClientPacketHandlers {

    private ClientPacketHandlers() {
    }

    public static void openPowderNoteScreen(BlockPos pos) {
        Minecraft.getInstance().setScreen(new PowderNoteScreen(pos));
    }
}
