package com.renyigesai.bakeries.block.powder_tank;

import com.renyigesai.bakeries.init.BakeriesBlocks;
import com.renyigesai.bakeries.util.PowderRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.NotNull;

/**
 * 粉罐方块实体：保存最多 4 个罐位的数据。
 * 单罐形态只使用 0 号位，堆叠形态使用 0~3 号位（分别对应左上、右上、左下、右下）。
 */
public class PowderTankBlockEntity extends BlockEntity {

    public static final ModelProperty<Integer> POWDER_COLOR = new ModelProperty<>();

    public static class Tank {
        /** 该位置是否放着罐子 */
        public boolean present;
        /** 罐内粉类，数量 1~64，空栈表示空罐 */
        public ItemStack powder = ItemStack.EMPTY;
        /** 放粉次数，客户端检测到变化就播放下压回弹动画 */
        public int pressCount;
    }

    public final Tank[] tanks = {new Tank(), new Tank(), new Tank(), new Tank()};

    /** 客户端每个罐位的动画开始时间（毫秒），0 表示未播放 */
    public final long[] pressAnimStart = new long[4];
    private final int[] lastPressCount = new int[4];
    private boolean clientSynced;

    public PowderTankBlockEntity(BlockPos pos, BlockState state) {
        super(BakeriesBlocks.POWDER_TANK_ENTITY.get(), pos, state);
        // 新放置的方块默认是一个空罐
        tanks[0].present = true;
    }

    public boolean isEmpty() {
        for (Tank tank : tanks) {
            if (tank.present) {
                return false;
            }
        }
        return true;
    }

    public int firstEmptySlot() {
        for (int i = 0; i < tanks.length; i++) {
            if (!tanks[i].present) {
                return i;
            }
        }
        return -1;
    }

    /** 装入数量对应的模型档位：0=空罐，1~21=一档，22~42=二档，43~64=三档 */
    public static int stageOf(int count) {
        if (count <= 0) {
            return 0;
        }
        if (count <= 21) {
            return 1;
        }
        if (count <= 42) {
            return 2;
        }
        return 3;
    }

    @Override
    public @NotNull ModelData getModelData() {
        ItemStack powder = tanks[0].powder;
        int color = powder.isEmpty() ? 0xFFFFFF : PowderRegistry.getColor(powder);
        return ModelData.builder().with(POWDER_COLOR, color).build();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ListTag list = new ListTag();
        for (Tank tank : tanks) {
            CompoundTag tankTag = new CompoundTag();
            tankTag.putBoolean("Present", tank.present);
            tankTag.put("Powder", tank.powder.save(new CompoundTag()));
            tankTag.putInt("Press", tank.pressCount);
            list.add(tankTag);
        }
        tag.put("Tanks", list);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        ListTag list = tag.getList("Tanks", Tag.TAG_COMPOUND);
        for (int i = 0; i < tanks.length; i++) {
            CompoundTag tankTag = list.getCompound(i);
            tanks[i].present = tankTag.getBoolean("Present");
            tanks[i].powder = ItemStack.of(tankTag.getCompound("Powder"));
            tanks[i].pressCount = tankTag.getInt("Press");
        }
        // 客户端：首次同步只记基准，之后 pressCount 变化就从头播放一次动画
        if (this.level != null && this.level.isClientSide) {
            long now = System.currentTimeMillis();
            for (int i = 0; i < tanks.length; i++) {
                if (clientSynced && tanks[i].pressCount != lastPressCount[i]) {
                    pressAnimStart[i] = now;
                }
                lastPressCount[i] = tanks[i].pressCount;
            }
            clientSynced = true;
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        return this.saveWithoutMetadata();
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        this.load(tag);
        this.refreshClientModel();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) {
        if (pkt.getTag() != null) {
            this.load(pkt.getTag());
            this.refreshClientModel();
        }
    }

    /** 客户端数据更新后，刷新 ModelData 并强制该位置重新烘焙（单罐染色依赖区块模型） */
    private void refreshClientModel() {
        this.requestModelDataUpdate();
        if (this.level != null && this.level.isClientSide) {
            // 注意：setBlocksDirty 传入相同状态会被判定无需重绘，这里借客户端 sendBlockUpdated 直接标记区块脏
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
        }
    }
}
