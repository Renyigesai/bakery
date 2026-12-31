package com.renyigesai.bakeries.common.blocks.pizza;

import com.renyigesai.bakeries.common.init.BakeriesBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class CustomPizzaBlockEntity extends BlockEntity {

    private final ItemStackHandler inventory = new ItemStackHandler(4) {
        @Override
        protected int getStackLimit(int slot, @NotNull ItemStack stack) {
            return 1;
        }

        @Override
        public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
            return super.insertItem(slot, stack, simulate);
        }

        @Override
        public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            return super.extractItem(slot, amount, simulate);
        }
    };

    private int nutrition;
    private float saturationMod;

    public CustomPizzaBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(BakeriesBlocks.Entities.CUSTOM_PIZZA_ENTITY.get(), pPos, pBlockState);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public int getNutrition() {
        return nutrition;
    }

    public float getSaturationMod() {
        return saturationMod;
    }

    public void setNutrition(int nutrition) {
        this.nutrition = nutrition;
    }

    public void setSaturationMod(float saturationMod) {
        this.saturationMod = saturationMod;
    }

    public void setFoodProperties(int nutrition, float saturationMod) {
        this.nutrition = nutrition;
        this.saturationMod = saturationMod;
    }

    public List<List<FoodProperties.PossibleEffect>> getEffects(LivingEntity livingEntity) {
        List<List<FoodProperties.PossibleEffect>> lists = new ArrayList<>();
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stackInSlot = inventory.getStackInSlot(i);
            if (!stackInSlot.isEmpty() && stackInSlot.has(DataComponents.FOOD)) {
                FoodProperties foodProperties = stackInSlot.get(DataComponents.FOOD);
                if (foodProperties != null) {
                    lists.add(foodProperties.effects());
                }
            }
        }
        return lists;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        nutrition = tag.getInt("Nutrition");
        saturationMod = tag.getFloat("SaturationMod");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.putInt("Nutrition", nutrition);
        tag.putFloat("SaturationMod", saturationMod);
    }
}
