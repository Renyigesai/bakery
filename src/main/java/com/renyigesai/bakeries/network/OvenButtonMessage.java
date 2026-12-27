package com.renyigesai.bakeries.network;

import com.renyigesai.bakeries.block.oven.OvenBlockEntity;
import com.renyigesai.bakeries.inventory.oven.OvenMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;


public class OvenButtonMessage {

    private final int buttonID, x, y, z, zhen_y;
    private final HashMap<String, String> textstate;

    public static final int ADD = 1;
    public static final int SUBTRACT = 2;
    public static final int SET = 3;

    /** 允许的单次温度调节步进范围 */
    private static final int MIN_TEMPERATURE_STEP = 1;
    private static final int MAX_TEMPERATURE_STEP = 10;
    /** 允许解码的文本状态最大条目数与单条字符串最大长度，防止恶意大包耗尽内存 */
    private static final int MAX_TEXTSTATE_SIZE = 16;
    private static final int MAX_TEXTSTATE_STRING_LENGTH = 256;

    public OvenButtonMessage(FriendlyByteBuf buffer) {
        this.buttonID = buffer.readInt();
        this.x = buffer.readInt();
        this.y = buffer.readInt();
        this.z = buffer.readInt();
        this.zhen_y = buffer.readInt();
        this.textstate = readTextState(buffer);
    }

    public OvenButtonMessage(int buttonID, int x, int y, int z, int zhen_y, HashMap<String, String> textstate) {
        this.buttonID = buttonID;
        this.x = x;
        this.y = y;
        this.z = z;
        this.zhen_y = zhen_y;
        this.textstate = textstate == null ? new HashMap<>() : textstate;
    }

    public static void toBytes(OvenButtonMessage message, FriendlyByteBuf buffer) {
        buffer.writeInt(message.buttonID);
        buffer.writeInt(message.x);
        buffer.writeInt(message.y);
        buffer.writeInt(message.z);
        buffer.writeInt(message.zhen_y);
        writeTextState(message.textstate, buffer);
    }

    public static void handle(OvenButtonMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            // 校验发送者为有效的服务端玩家且处于服务端世界
            ServerPlayer sender = context.getSender();
            if (sender == null || !(sender.level() instanceof ServerLevel level)) {
                return;
            }
            handleButtonAction(sender, level, message.buttonID, message.x, message.y, message.z, message.zhen_y);
        });
        context.setPacketHandled(true);
    }

    public static void handleButtonAction(ServerPlayer sender, ServerLevel level, int flag, int x, int y, int z, int zhenY) {
        // 校验玩家当前打开的菜单确实为烤炉菜单且仍然有效
        if (!(sender.containerMenu instanceof OvenMenu ovenMenu) || !ovenMenu.stillValid(sender)) {
            return;
        }
        if (!(ovenMenu.boundBlockEntity instanceof OvenBlockEntity menuOven)) {
            return;
        }

        // 校验目标坐标与当前打开菜单绑定的烤炉坐标一致，且区块已加载，防止跨区块或越权操控他人烤炉
        BlockPos targetPos = new BlockPos(x, y, z);
        if (!menuOven.getBlockPos().equals(targetPos) || !level.isLoaded(targetPos)) {
            return;
        }

        BlockEntity blockEntity = level.getBlockEntity(targetPos);
        if (!(blockEntity instanceof OvenBlockEntity ovenBlockEntity)
                || ovenBlockEntity != menuOven
                || !ovenBlockEntity.stillValid(sender)) {
            return;
        }

        // 严格校验按钮动作类型白名单与温度参数范围，非法输入直接静默丢弃
        switch (flag) {
            case ADD -> {
                if (zhenY < MIN_TEMPERATURE_STEP || zhenY > MAX_TEMPERATURE_STEP) {
                    return;
                }
                ovenBlockEntity.addTemperature(ovenBlockEntity, zhenY);
            }
            case SUBTRACT -> {
                if (zhenY < MIN_TEMPERATURE_STEP || zhenY > MAX_TEMPERATURE_STEP) {
                    return;
                }
                ovenBlockEntity.subTemperature(ovenBlockEntity, zhenY);
            }
            case SET -> {
                if (zhenY < OvenBlockEntity.MIN_TEMPERATURE || zhenY > OvenBlockEntity.MAX_TEMPERATURE) {
                    return;
                }
                ovenBlockEntity.setTemperature(ovenBlockEntity, zhenY);
            }
            default -> {
                // 非法按钮 ID，静默丢弃
            }
        }
    }

    public static void writeTextState(HashMap<String, String> map, FriendlyByteBuf buffer) {
        if (map == null || map.isEmpty()) {
            buffer.writeInt(0);
            return;
        }
        int count = Math.min(map.size(), MAX_TEXTSTATE_SIZE);
        buffer.writeInt(count);
        int written = 0;
        for (Map.Entry<String, String> entry : map.entrySet()) {
            if (written >= count) {
                break;
            }
            buffer.writeUtf(entry.getKey(), MAX_TEXTSTATE_STRING_LENGTH);
            buffer.writeUtf(entry.getValue(), MAX_TEXTSTATE_STRING_LENGTH);
            written++;
        }
    }

    public static HashMap<String, String> readTextState(FriendlyByteBuf buffer) {
        int size = buffer.readInt();
        // 校验文本状态条目数量，防止恶意客户端构造超大数量导致内存耗尽
        if (size <= 0 || size > MAX_TEXTSTATE_SIZE) {
            return new HashMap<>();
        }
        HashMap<String, String> map = new HashMap<>(size);
        for (int i = 0; i < size; i++) {
            String key = buffer.readUtf(MAX_TEXTSTATE_STRING_LENGTH);
            String value = buffer.readUtf(MAX_TEXTSTATE_STRING_LENGTH);
            map.put(key, value);
        }
        return map;
    }

}