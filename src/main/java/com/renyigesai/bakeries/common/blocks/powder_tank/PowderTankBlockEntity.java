package com.renyigesai.bakeries.common.blocks.powder_tank;

import com.renyigesai.bakeries.common.init.BakeriesBlocks;
import com.renyigesai.bakeries.common.utils.PowderRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.NotNull;

public class PowderTankBlockEntity extends BlockEntity {

    public static final ModelProperty<Integer> POWDER_COLOR = new ModelProperty<>();

    public static class Tank {
        public boolean present;
        public ItemStack powder = ItemStack.EMPTY;
        public int pressCount;
    }

    public final Tank[] tanks = {new Tank(), new Tank(), new Tank(), new Tank()};

    public final long[] pressAnimStart = new long[4];
    private final int[] lastPressCount = new int[4];
    private boolean clientSynced;

    public PowderTankBlockEntity(BlockPos pos, BlockState state) {
        super(BakeriesBlocks.Entities.POWDER_TANK_ENTITY.get(), pos, state);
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
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ListTag list = new ListTag();
        for (Tank tank : tanks) {
            CompoundTag tankTag = new CompoundTag();
            tankTag.putBoolean("Present", tank.present);
            if (!tank.powder.isEmpty()) {
                tankTag.put("Powder", tank.powder.save(registries));
            }
            tankTag.putInt("Press", tank.pressCount);
            list.add(tankTag);
        }
        tag.put("Tanks", list);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ListTag list = tag.getList("Tanks", Tag.TAG_COMPOUND);
        for (int i = 0; i < tanks.length; i++) {
            CompoundTag tankTag = list.getCompound(i);
            tanks[i].present = tankTag.getBoolean("Present");
            tanks[i].powder = ItemStack.parseOptional(registries, tankTag.getCompound("Powder"));
            tanks[i].pressCount = tankTag.getInt("Press");
        }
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
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        this.loadAdditional(tag, registries);
        this.refreshClientModel();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider registries) {
        if (pkt.getTag() != null) {
            this.loadAdditional(pkt.getTag(), registries);
            this.refreshClientModel();
        }
    }

    private void refreshClientModel() {
        this.requestModelDataUpdate();
        if (this.level != null && this.level.isClientSide) {
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
        }
    }
}
