package com.renyigesai.bakeries.common.blocks.pizza;

import com.renyigesai.bakeries.common.init.BakeriesBlocks;
import com.renyigesai.bakeries.common.init.BakeriesItems;
import com.renyigesai.bakeries.common.recipe.PizzaRecipe;
import com.renyigesai.bakeries.common.utils.ItemUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec2;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PizzaFlatbreadBlockEntity extends BlockEntity {

    private final ItemStackHandler inventory = new ItemStackHandler(4) {
        @Override
        protected int getStackLimit(int slot, @NotNull ItemStack stack) {
            return 1;
        }
    };

    private final ItemStackHandler cheeses = new ItemStackHandler(1) {
        @Override
        protected int getStackLimit(int slot, @NotNull ItemStack stack) {
            return 1;
        }
    };

    public PizzaFlatbreadBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(BakeriesBlocks.Entities.PIZZA_FLATBREAD_ENTITY.get(), pPos, pBlockState);
    }

    public ItemStackHandler getInventory() {
        return this.inventory;
    }

    public ItemStackHandler getCheeses() {
        return this.cheeses;
    }

    public int getContainerSize() {
        return inventory.getSlots();
    }

    public boolean isEmpty() {
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stackInSlot = inventory.getStackInSlot(i);
            if (!stackInSlot.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public ItemStack getItem(int pSlot) {
        return this.inventory.getStackInSlot(pSlot);
    }

    public ItemStack removeItem(int pSlot, int pAmount) {
        return inventory.extractItem(pSlot, pAmount, false);
    }

    public ItemStack removeItemNoUpdate(int pSlot) {
        return null;
    }

    public void setItem(int pSlot, ItemStack pStack) {
        this.inventory.setStackInSlot(pSlot, pStack);
    }

    public void drops(PizzaFlatbreadBlockEntity blockEntity) {
        SimpleContainer inventory = new SimpleContainer(blockEntity.inventory.getSlots() + 1);
        for (int i = 0; i < blockEntity.inventory.getSlots(); i++) {
            ItemStack stackInSlot = blockEntity.inventory.getStackInSlot(i);
            if (!stackInSlot.hasCraftingRemainingItem()) {
                inventory.setItem(i, blockEntity.inventory.getStackInSlot(i));
            }
        }
        inventory.setItem(4, cheeses.getStackInSlot(0));
        if (this.level != null) {
            Containers.dropContents(this.level, this.worldPosition, inventory);
        }
    }

    public void removeItems() {
        for (int i = 0; i < inventory.getSlots(); i++) {
            inventory.setStackInSlot(i, ItemStack.EMPTY);
        }
        cheeses.setStackInSlot(0, ItemStack.EMPTY);
        updateBlock();
    }

    public boolean isSynthesis() {
        if (level != null) {
            return !cheeses.getStackInSlot(0).isEmpty() && level.getBlockState(worldPosition).getValue(PizzaFlatbreadBlock.SAUCE);
        }
        return false;
    }

    public boolean addItem(ItemStack stack, Player player) {
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stackInSlot = inventory.getStackInSlot(i);
            if (stackInSlot.isEmpty()) {
                if (stack.has(DataComponents.FOOD) && !stack.is(ItemTags.create(ResourceLocation.fromNamespaceAndPath("bakeries", "not_pizza_ingredients")))) {
                    if (stack.hasCraftingRemainingItem()) {
                        ItemUtils.givePlayerItem(player, stack.getCraftingRemainingItem());
                    }
                    stack.setCount(1);
                    inventory.setStackInSlot(i, stack);
                    updateBlock();
                    return true;
                } else {
                    return false;
                }
            }
        }
        return false;
    }

    public boolean startSynthesis() {
        if (level == null) {
            return false;
        }
        if (isSynthesis() && isEmpty()) {
            removeItems();
            level.setBlockAndUpdate(worldPosition, BakeriesBlocks.RAW_PIZZA.get().defaultBlockState());
            return true;
        }
        Optional<RecipeHolder<PizzaRecipe>> currentRecipe = getCurrentRecipe();
        if (currentRecipe.isPresent()) {
            PizzaRecipe pizzaRecipe = currentRecipe.get().value();
            ItemStack resultItem = pizzaRecipe.getResultItem(level.registryAccess());
            removeItems();
            if (resultItem.getItem() instanceof BlockItem blockItem) {
                level.setBlock(worldPosition, blockItem.getBlock().defaultBlockState(), 3);
            } else {
                level.removeBlock(worldPosition, false);
                ItemUtils.spawnItemEntity(level, resultItem, worldPosition);
            }
            return true;
        }
        return false;
    }

    public ItemStack getSynthesisItem() {
        if (level == null) {
            return ItemStack.EMPTY;
        }
        if (isSynthesis() && isEmpty()) {
            return new ItemStack(BakeriesItems.RAW_PIZZA.get());
        }
        Optional<RecipeHolder<PizzaRecipe>> currentRecipe = getCurrentRecipe();
        if (currentRecipe.isPresent()) {
            PizzaRecipe pizzaRecipe = currentRecipe.get().value();
            return pizzaRecipe.getResultItem(level.registryAccess());
        } else {
            ItemStack pizza = new ItemStack(BakeriesItems.RAW_CUSTOM_PIZZA.get(), 1);
            NonNullList<ItemStack> list = NonNullList.withSize(4, ItemStack.EMPTY);
            for (int i = 0; i < this.inventory.getSlots(); i++) {
                list.set(i, this.inventory.getStackInSlot(i));
            }
            pizza.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(list));
            return pizza;
        }
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.put("Cheeses", cheeses.serializeNBT(registries));
        return tag;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        if (tag.contains("Cheeses")) {
            cheeses.deserializeNBT(registries, tag.getCompound("Cheeses"));
        } else if (tag.contains("Cheese")) {
            cheeses.deserializeNBT(registries, tag.getCompound("Cheese"));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.put("Cheeses", cheeses.serializeNBT(registries));
    }

    public Optional<RecipeHolder<PizzaRecipe>> getCurrentRecipe() {
        if (level == null) {
            return Optional.empty();
        }
        List<ItemStack> stacks = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            stacks.add(this.inventory.getStackInSlot(i));
        }
        return level.getRecipeManager()
                .getRecipeFor(PizzaRecipe.Type.INSTANCE, new net.minecraft.world.item.crafting.RecipeInput() {
                    @Override
                    public ItemStack getItem(int index) {
                        return stacks.get(index);
                    }

                    @Override
                    public int size() {
                        return 4;
                    }
                }, level);
    }

    public void updateBlock() {
        if (level == null) {
            return;
        }
        BlockState state = level.getBlockState(worldPosition);
        setChanged(level, worldPosition, state);
        level.sendBlockUpdated(worldPosition, state, state, 3);
    }

    public Vec2[] getVec2() {
        Vec2[] vec2s;
        float size = 0.15f;
        vec2s = new Vec2[]{
                new Vec2(0.5f, 0.5f + size),
                new Vec2(0.5f, 0.5f - size),
                new Vec2(0.5f + size, 0.5f),
                new Vec2(0.5f - size, 0.5f),
        };
        return vec2s;
    }

    public Vec2[] getCheeseVec2() {
        Vec2[] vec2s;
        float size = 0.2f;
        vec2s = new Vec2[]{
                new Vec2(0.46875f, 0.46875f),
                new Vec2(0.5f + size, 0.5f + size),
                new Vec2(0.5f - size, 0.5f + size),
                new Vec2(0.5f + size, 0.5f - size),
                new Vec2(0.5f - size, 0.5f - size),
        };
        return vec2s;
    }
}
