package com.renyigesai.bakeries.network;

import com.renyigesai.bakeries.block.fermentation_box.FermentationBoxBlockEntity;
import com.renyigesai.bakeries.inventory.fermentation_box.FermentationBoxMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class FermentationBoxMessage {
    public static final int ADD = 0;
    public static final int SUBTRACT = 1;

    /** 允许的单次发酵时长调节步进范围 */
    private static final int MIN_TIME_STEP = 1;
    private static final int MAX_TIME_STEP = 10;

    public final int x, y, z;
    public final int type;
    public final int amount;

    public FermentationBoxMessage(int x, int y, int z, int type, int amount) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.type = type;
        this.amount = amount;
    }

    public FermentationBoxMessage(FriendlyByteBuf buffer) {
        this.x = buffer.readInt();
        this.y = buffer.readInt();
        this.z = buffer.readInt();
        this.type = buffer.readInt();
        this.amount = buffer.readInt();
    }

    public static void toBytes(FermentationBoxMessage message, FriendlyByteBuf buffer) {
        buffer.writeInt(message.x);
        buffer.writeInt(message.y);
        buffer.writeInt(message.z);
        buffer.writeInt(message.type);
        buffer.writeInt(message.amount);
    }

    public static void handle(FermentationBoxMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            // 校验发送者为有效的服务端玩家且处于服务端世界
            ServerPlayer sender = context.getSender();
            if (sender == null || !(sender.level() instanceof ServerLevel level)) {
                return;
            }
            handleAction(sender, level, message.x, message.y, message.z, message.type, message.amount);
        });
        context.setPacketHandled(true);
    }

    public static void handleAction(ServerPlayer sender, ServerLevel level, int x, int y, int z, int type, int amount) {
        // 校验动作类型白名单与步进值范围，非法输入直接静默丢弃
        if (type != ADD && type != SUBTRACT) {
            return;
        }
        if (amount < MIN_TIME_STEP || amount > MAX_TIME_STEP) {
            return;
        }

        // 校验玩家当前打开的菜单确实为发酵箱菜单且仍然有效
        if (!(sender.containerMenu instanceof FermentationBoxMenu menu) || !menu.stillValid(sender)) {
            return;
        }
        FermentationBoxBlockEntity menuBox = menu.getBlockEntity();
        if (menuBox == null) {
            return;
        }

        // 校验目标坐标与当前菜单绑定的发酵箱坐标一致，且所在区块已加载
        BlockPos targetPos = new BlockPos(x, y, z);
        if (!menuBox.getBlockPos().equals(targetPos) || !level.isLoaded(targetPos)) {
            return;
        }

        BlockEntity blockEntity = level.getBlockEntity(targetPos);
        if (!(blockEntity instanceof FermentationBoxBlockEntity box)
                || box != menuBox
                || !box.stillValid(sender)) {
            return;
        }

        if (type == ADD) {
            box.addFermentationMaxTime(box, amount);
        } else {
            box.subFermentationMaxTime(box, amount);
        }
    }
}
