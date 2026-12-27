package com.renyigesai.bakeries.network;

import com.renyigesai.bakeries.api.block.BakeriesWorkBlock;
import com.renyigesai.bakeries.block.blender.BlenderBlockEntity;
import com.renyigesai.bakeries.block.oven.OvenBlockEntity;
import com.renyigesai.bakeries.init.BakeriesBlocks;
import com.renyigesai.bakeries.inventory.blender.BlenderMenu;
import com.renyigesai.bakeries.inventory.dough_crafting_table.DoughCraftingTableMenu;
import com.renyigesai.bakeries.inventory.oven.OvenMenu;
import com.renyigesai.bakeries.util.WorldUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SwitchButtonMessage {
    public static final int BUTTON_BLENDER = 0;
    public static final int BUTTON_DOUGH_CRAFTING_TABLE = 1;
    public static final int BUTTON_OVEN = 2;

    /** 与原版容器一致的最大合法交互距离平方（8 格） */
    private static final double MAX_INTERACT_DISTANCE_SQR = 64.0D;

    private final int buttonID, x, y, z;

    public SwitchButtonMessage(int buttonID, int x, int y, int z) {
        this.buttonID = buttonID;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public SwitchButtonMessage(FriendlyByteBuf buffer) {
        this.buttonID = buffer.readInt();
        this.x = buffer.readInt();
        this.y = buffer.readInt();
        this.z = buffer.readInt();
    }

    public static void toBytes(SwitchButtonMessage message, FriendlyByteBuf buffer) {
        buffer.writeInt(message.buttonID);
        buffer.writeInt(message.x);
        buffer.writeInt(message.y);
        buffer.writeInt(message.z);
    }

    public static void handle(SwitchButtonMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            // 校验发送者为有效的服务端玩家且处于服务端世界
            ServerPlayer sender = context.getSender();
            if (sender == null || !(sender.level() instanceof ServerLevel level)) {
                return;
            }
            handleButtonAction(sender, level, message.buttonID, message.x, message.y, message.z);
        });
        context.setPacketHandled(true);
    }

    public static void handleButtonAction(ServerPlayer sender, ServerLevel level, int flag, int x, int y, int z) {
        // 严格白名单校验切换目标按钮 ID
        Block targetBlock = switch (flag) {
            case BUTTON_BLENDER -> BakeriesBlocks.BLENDER.get();
            case BUTTON_DOUGH_CRAFTING_TABLE -> BakeriesBlocks.DOUGH_CRAFTING_TABLE.get();
            case BUTTON_OVEN -> BakeriesBlocks.OVEN.get();
            default -> null;
        };
        if (targetBlock == null) {
            return;
        }

        BlockPos pos = new BlockPos(x, y, z);
        // 校验玩家当前打开的菜单属于支持快速切换的工作方块菜单，且坐标与交互距离合法
        if (!isValidSourceMenuAndPos(sender, level, pos)) {
            return;
        }

        BlockPos newPos = WorldUtil.findFirstIn5x5Cube(level, pos, targetBlock);
        if (newPos == null || !level.isLoaded(newPos) || !isWithinInteractDistance(sender, newPos)) {
            return;
        }

        BlockState blockState = level.getBlockState(newPos);
        if (!blockState.is(targetBlock)) {
            return;
        }

        if (flag == BUTTON_DOUGH_CRAFTING_TABLE) {
            MenuProvider menuProvider = blockState.getMenuProvider(level, newPos);
            if (menuProvider != null) {
                sender.openMenu(menuProvider);
                sender.awardStat(Stats.INTERACT_WITH_LOOM);
            }
            return;
        }

        BlockEntity blockEntity = level.getBlockEntity(newPos);
        if (flag == BUTTON_BLENDER && blockEntity instanceof BlenderBlockEntity blender && blender.stillValid(sender)) {
            BakeriesWorkBlock.openScreen(sender, blender, newPos, level, blockState, blender.getOpenSound());
        } else if (flag == BUTTON_OVEN && blockEntity instanceof OvenBlockEntity oven && oven.stillValid(sender)) {
            BakeriesWorkBlock.openScreen(sender, oven, newPos, level, blockState, oven.getOpenSound());
        }
    }

    /**
     * 校验玩家当前打开的来源菜单及其绑定的参考坐标是否合法，防止伪造任意坐标远程打开他人容器
     */
    private static boolean isValidSourceMenuAndPos(ServerPlayer sender, ServerLevel level, BlockPos pos) {
        if (!level.isLoaded(pos) || !isWithinInteractDistance(sender, pos)) {
            return false;
        }
        if (sender.containerMenu instanceof BlenderMenu blenderMenu) {
            return blenderMenu.stillValid(sender)
                    && blenderMenu.getBlockEntity() != null
                    && blenderMenu.getBlockEntity().getBlockPos().equals(pos);
        }
        if (sender.containerMenu instanceof OvenMenu ovenMenu) {
            return ovenMenu.stillValid(sender)
                    && ovenMenu.boundBlockEntity instanceof OvenBlockEntity oven
                    && oven.getBlockPos().equals(pos);
        }
        if (sender.containerMenu instanceof DoughCraftingTableMenu doughMenu) {
            return doughMenu.stillValid(sender);
        }
        return false;
    }

    private static boolean isWithinInteractDistance(ServerPlayer player, BlockPos pos) {
        return player.distanceToSqr(
                (double) pos.getX() + 0.5D,
                (double) pos.getY() + 0.5D,
                (double) pos.getZ() + 0.5D
        ) <= MAX_INTERACT_DISTANCE_SQR;
    }
}
