package com.renyigesai.bakeries.block.blender;

import com.renyigesai.bakeries.BakeriesMod;
import com.renyigesai.bakeries.api.block.BakeriesWorkBlock;
import com.renyigesai.bakeries.api.block.WrappedHandler;
import com.renyigesai.bakeries.init.BakeriesBlocks;
import com.renyigesai.bakeries.inventory.blender.BlenderMenu;
import com.renyigesai.bakeries.recipe.BlenderRecipe;
import com.renyigesai.bakeries.util.ItemUtils;
import net.minecraft.core.*;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class BlenderBlockEntity extends BaseContainerBlockEntity implements BakeriesWorkBlock {

    private static final int CONTAINER_SLOT = 9;
    private static final int OUTPUT_SLOT = 10;
    private static final int[] SLOTS_FOR_DOWN = new int[]{10};

    protected final ItemStackHandler inventory = new ItemStackHandler(11);//11个槽位
    public ItemStackHandler cacheInventory = new ItemStackHandler(10);

    protected final ItemStackHandler filtrationinventory = new ItemStackHandler(10){
        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public void setStackInSlot(int slot, @NotNull ItemStack stack) {
            super.setStackInSlot(slot, stack);
        }
    };//9个过滤槽位
    private LazyOptional<IItemHandler> lazyItemHandler = LazyOptional.empty();
    // 输入端单件过滤包装器，确保漏斗与物流管道每次仅按过滤槽提取 1 个物品并保留多余堆叠
    private final LazyOptional<IItemHandler> inputItemHandler = LazyOptional.of(
            () -> new IItemHandler() {
                @Override
                public int getSlots() {
                    return inventory.getSlots();
                }

                @Override
                public @NotNull ItemStack getStackInSlot(int slot) {
                    return inventory.getStackInSlot(slot);
                }

                @Override
                public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
                    if (!canPlaceItem(slot, stack)) {
                        return stack;
                    }
                    ItemStack singleStack = stack.copy();
                    singleStack.setCount(1);
                    ItemStack remainder = inventory.insertItem(slot, singleStack, simulate);
                    if (!remainder.isEmpty()) {
                        return stack;
                    }
                    if (!simulate) {
                        setChanged();
                    }
                    if (stack.getCount() == 1) {
                        return ItemStack.EMPTY;
                    }
                    ItemStack leftover = stack.copy();
                    leftover.shrink(1);
                    return leftover;
                }

                @Override
                public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
                    return ItemStack.EMPTY;
                }

                @Override
                public int getSlotLimit(int slot) {
                    return slot >= 0 && slot < filtrationinventory.getSlots() ? 1 : inventory.getSlotLimit(slot);
                }

                @Override
                public boolean isItemValid(int slot, @NotNull ItemStack stack) {
                    return canPlaceItem(slot, stack);
                }
            }
    );
    private final Map<Direction, LazyOptional<WrappedHandler>> directionWrappedHandlerMap =
            Map.of(
                    Direction.DOWN, LazyOptional.of(
                            () -> new WrappedHandler(inventory, (i) -> getIntList(i,SLOTS_FOR_DOWN), (i, s) -> false)
                    )
            );

    public int cookingTotalTime;
    public int filtrationIndex;
    public String cacheRecipeId;

    public State state = State.CLOSE;
    public float progress;
    public float progressOld;
    public float rProgress;
    public float rProgressOld;

    public BlenderBlockEntity(BlockPos pos, BlockState state) {
        super(BakeriesBlocks.BLENDER_ENTITY.get(), pos, state);
    }

    public ItemStackHandler getInventory() {
        return this.inventory;
    }

    public ItemStackHandler getFiltrationinventory() {
        return this.filtrationinventory;
    }

    @Override
    protected @NotNull Component getDefaultName() {
        return Component.translatable("container.blender");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory playerInventory) {
        return new BlenderMenu(containerId, playerInventory, this.worldPosition,this);
    }

    @Override
    public int getContainerSize() {
        return inventory.getSlots();
    }

    @Override
    public boolean isEmpty() {
        for (int i = 0; i < inventory.getSlots(); i++) {
            if (!inventory.getStackInSlot(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public boolean getIntList(int i,int[] intList){
        for (int j = 0; j < intList.length; j++) {
            if (intList[j] == i){
                return true;
            }
        }
        return false;
    }

    @Override
    public ItemStack getItem(int slot) {
        return inventory.getStackInSlot(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack stack = inventory.getStackInSlot(slot);
        return stack.isEmpty() ? ItemStack.EMPTY : stack.split(amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack stack = inventory.getStackInSlot(slot);
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        inventory.setStackInSlot(slot, ItemStack.EMPTY);
        return stack;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        // 严格按入参槽位写入并支持 ItemStack.EMPTY 清空，不再吞掉多余堆叠或错位写入
        if (slot < 0 || slot >= inventory.getSlots()) {
            return;
        }
        inventory.setStackInSlot(slot, stack);
        setChanged();
    }

    private boolean hasInput() {
        for(int i = 0; i < 9; ++i) {
            if (!this.inventory.getStackInSlot(i).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public void setFiltrationIndex(int filtrationIndex) {
        this.filtrationIndex = filtrationIndex;
    }

    public int getFiltrationIndex() {
        return filtrationIndex;
    }

    @Override
    public void clearContent() {
        for (int i = 0; i < inventory.getSlots(); i++) {
            inventory.setStackInSlot(i, ItemStack.EMPTY);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("Inventory")) {
            inventory.deserializeNBT(tag.getCompound("Inventory"));
        }
        if (tag.contains("FiltrationInventory")) {
            filtrationinventory.deserializeNBT(tag.getCompound("FiltrationInventory"));
        }
        cookingTotalTime = tag.getInt("CookingTotalTime");
        filtrationIndex = tag.getInt("FiltrationIndex");
        cacheRecipeId = tag.getString("CacheRecipeId");
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Inventory", inventory.serializeNBT());
        tag.put("FiltrationInventory", filtrationinventory.serializeNBT());
        tag.putInt("CookingTotalTime", cookingTotalTime);
        tag.putInt("FiltrationIndex", filtrationIndex);
        tag.putString("CacheRecipeId", Objects.requireNonNullElse(cacheRecipeId, ""));
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) {
        load(pkt.getTag());
    }

    public float getProgress(float pPartialTicks) {
        return Mth.lerp(pPartialTicks, this.progressOld, this.progress);
    }

    public float getRprogress(float pPartialTicks) {
        return Mth.lerp(pPartialTicks, this.rProgressOld, this.rProgress);
    }

    @Override
    public boolean triggerEvent(int pId, int pType) {
        if (pId == 0) {
            if (pType == 0) {
                this.state = State.OPEN_PROCESS;
            }
            if (pType == 1) {
                this.state = State.CLOSE_PROCESS;
            }
            doNeighborUpdates(this.getLevel(), this.worldPosition, this.getBlockState());
            return true;
        } else {
            return super.triggerEvent(pId, pType);
        }
    }

    private static void doNeighborUpdates(Level pLevel, BlockPos pPos, BlockState pState) {
        pState.updateNeighbourShapes(pLevel, pPos, 3);
    }

    public void drops(BlenderBlockEntity blockEntity) {
        SimpleContainer inventory = new SimpleContainer(blockEntity.inventory.getSlots());
        for (int i = 0; i < blockEntity.inventory.getSlots(); i++) {
            inventory.setItem(i, blockEntity.inventory.getStackInSlot(i));
        }
        if (this.level != null) {
            Containers.dropContents(this.level, this.worldPosition, inventory);
        }
    }

    public boolean stillValid(Player player) {
        if (this.level == null || this.level.getBlockEntity(this.worldPosition) != this) {
            return false;
        }
        return player.distanceToSqr((double) this.worldPosition.getX() + 0.5D,
                (double) this.worldPosition.getY() + 0.5D,
                (double) this.worldPosition.getZ() + 0.5D) <= 64.0D;
    }

    private Optional<BlenderRecipe> getCurrentRecipe() {
        SimpleContainer inventory = new SimpleContainer(9);
        List<ItemStack> inputs = new ArrayList<>();

        for (int i = 0; i < 9; i++) {
            ItemStack stack = this.inventory.getStackInSlot(i);
            if (!stack.isEmpty()) {
                inputs.add(stack);
            }
        }

        for (int i = 0; i < inputs.size(); i++) {
            inventory.setItem(i, inputs.get(i));
        }

        return level.getRecipeManager()
                .getRecipeFor(BlenderRecipe.Type.INSTANCE, inventory, level);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, BlenderBlockEntity blockEntity){
        blockEntity.progressOld = blockEntity.progress;
        blockEntity.rProgressOld = blockEntity.rProgress;
        if (!state.getValue(BlenderBlock.POWERED)) {
            switch (blockEntity.state) {
                case OPEN_PROCESS:
                    blockEntity.progress += 0.5F;
                    if (blockEntity.progress >= 1.0F) {
                        blockEntity.progress = 1.0F;
                        blockEntity.state = State.OPEN;
                    }
                    break;
                case OPEN:
                    blockEntity.progress = 1.0F;
                    break;
                case CLOSE_PROCESS:
                    blockEntity.progress -= 0.5F;
                    if (blockEntity.progress <= 0F) {
                        blockEntity.progress = 0F;
                        blockEntity.state = State.CLOSE;
                    }
                    break;
                case CLOSE:
                    blockEntity.progress = 0.0F;
                    break;
            }
        }else {
            blockEntity.rProgress += 0.1F;
            if (blockEntity.rProgress >= 1.0F){
                blockEntity.rProgress = 0.0F;
            }
            if (blockEntity.progress > 0F){
                blockEntity.progress -= 0.25F;
            }
            if (blockEntity.progress <= 0){
                blockEntity.progress = 0F;
            }
            blockEntity.state = State.CLOSE;
        }
    }

    public static void craftTick(Level level, BlockPos pos, BlockState state, BlenderBlockEntity blockEntity) {
        if (blockEntity.hasInput()) {
            boolean isCraftItem = blockEntity.craftItem();
            boolean temp = blockEntity.cookingTotalTime > 0;
            level.setBlock(pos, state.setValue(BlenderBlock.POWERED, temp), 3);
            if (isCraftItem){
                setChanged(level, pos, state);
                if (!level.isClientSide) {
                    level.sendBlockUpdated(pos, state, state, 3);
                }
            }
        }else {
            blockEntity.cookingTotalTime = 0;
            level.setBlock(pos, state.setValue(BlenderBlock.POWERED, false), 3);
        }
    }

    private boolean craftItem() {
        Optional<? extends Recipe<?>> recipeOptional = Optional.empty();
        boolean save = false;
        if (theSameRecipe()){
            Optional<? extends Recipe<?>> recipe = this.level.getRecipeManager().byKey(new ResourceLocation(BakeriesMod.MODID, cacheRecipeId));
            if (recipe.isPresent()){
                recipeOptional = recipe;
            }
        }else {
            recipeOptional = getCurrentRecipe();
            save = true;
        }
        if (recipeOptional.isEmpty()) {
            cookingTotalTime = 0;
            return false;
        }
        if (recipeOptional.get() instanceof BlenderRecipe blenderRecipe){

        }else {
            cookingTotalTime = 0;
            return false;
        }
        if (save){
            saveRecipe(blenderRecipe);
        }
        ItemStack resultItem = blenderRecipe.getResultItem(null);
        ItemStack outputStack = inventory.getStackInSlot(OUTPUT_SLOT);
        if (!canCraft(resultItem, outputStack) || !isContainer(blenderRecipe)) {
            cookingTotalTime = 0;
            return false;
        }

        if (cookingTotalTime < 100) {
            cookingTotalTime++;
            spawnParticle();
        }else {
            for (int i = 0; i < 9; i++) {
                ItemStack stack = inventory.getStackInSlot(i);
                if (!stack.is(Items.WATER_BUCKET)){
                    if (stack.hasCraftingRemainingItem()) {
                        ejectIngredientRemainder(stack.getCraftingRemainingItem());
                    }
                    stack.shrink(1);
                }
            }

            if (!blenderRecipe.getContainer().isEmpty()) {
                ItemStack stackInSlot = inventory.getStackInSlot(CONTAINER_SLOT);
                stackInSlot.shrink(1);
            }

            if (outputStack.isEmpty()) {
                inventory.setStackInSlot(OUTPUT_SLOT, resultItem);
            } else {
                outputStack.grow(resultItem.getCount());
            }

            cookingTotalTime = 0;
            return true;
        }
        return false;
    }

    protected void ejectIngredientRemainder(ItemStack remainderStack) {
        BlockPos pos = this.getBlockPos();
        Level level = this.level;
        Direction facing = level.getBlockState(pos).getValue(HorizontalDirectionalBlock.FACING).getClockWise();
        double x = pos.getX() + 0.5D;
        double z = pos.getZ() + 0.5D;
        double newX = x + (facing.getStepX()*1.0D);
        double newZ = z + (facing.getStepZ()*1.0D);
        ItemUtils.spawnItemEntity(this.level,remainderStack, newX, pos.getY(), newZ,new Vec3(0.0D,0.0D,0.0D));
    }

    private boolean isContainer(BlenderRecipe recipe){
        if (recipe.getContainer().is(this.inventory.getStackInSlot(CONTAINER_SLOT).getItem())){
            return true;
        }
        return recipe.getContainer().isEmpty();
    }

    private boolean canCraft(ItemStack resultItem,ItemStack outputStack){
        if (outputStack.isEmpty()){
            return true;
        }
        if (resultItem.is(outputStack.getItem())){
            int count = resultItem.getCount();
            return outputStack.getCount() + count <= outputStack.getMaxStackSize();
        }
        return false;
    }

    private boolean theSameRecipe(){
        if (cacheRecipeId == null){
            return false;
        }
        for (int i = 0; i < cacheInventory.getSlots(); i++) {
            if (!cacheInventory.getStackInSlot(i).is(inventory.getStackInSlot(i).getItem())){
                return false;
            }
        }
        return true;
    }

    private void saveRecipe(BlenderRecipe blenderRecipe){
        cacheRecipeId = blenderRecipe.getId().getPath();
        for (int i = 0; i < 9; i++) {
            cacheInventory.setStackInSlot(i,inventory.getStackInSlot(i).copy());
        }
    }

    private void spawnParticle(){
        BlockPos pos = this.getBlockPos();
        Level pLevel = this.level;
        if (pLevel instanceof ServerLevel serverLevel){
            ArrayList<ItemStack> stacks = new ArrayList<>();
            for (int i = 0; i < inventory.getSlots(); i++) {
                ItemStack stackInSlot = inventory.getStackInSlot(i);
                if (!stackInSlot.isEmpty()){
                    stacks.add(stackInSlot);
                }
            }
            for (int i = 0; i < stacks.size(); i++) {
                serverLevel.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, stacks.get(i)),
                        pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 1, 0.0, 0.0, 0.0, 0.075);
            }
        }
    }

    @Override
    public boolean canPlaceItem(int pIndex, ItemStack stack) {
        // 严格校验目标槽位是否处于可过滤范围、过滤匹配且当前槽位为空
        if (stack.isEmpty() || pIndex < 0 || pIndex >= filtrationinventory.getSlots()) {
            return false;
        }
        ItemStack filtrationStack = filtrationinventory.getStackInSlot(pIndex);
        return !filtrationStack.isEmpty()
                && stack.is(filtrationStack.getItem())
                && inventory.getStackInSlot(pIndex).isEmpty();
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            if (side == null) {
                return lazyItemHandler.cast();
            }

            if (side == Direction.DOWN && directionWrappedHandlerMap.containsKey(side)) {
                return directionWrappedHandlerMap.get(side).cast();
            }
            // 上方与水平侧面统一暴露单件过滤输入包装器
            return inputItemHandler.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyItemHandler.invalidate();
        inputItemHandler.invalidate();
        directionWrappedHandlerMap.values().forEach(LazyOptional::invalidate);
    }

    @Override
    public SoundEvent getOpenSound() {
        return SoundEvents.IRON_TRAPDOOR_OPEN;
    }

    @Override
    public SoundEvent getCloseSound() {
        return SoundEvents.IRON_TRAPDOOR_CLOSE;
    }

    public void sendBlockEvent(int eventId,int ventParam){
        if (level != null) {
            level.blockEvent(this.getBlockPos(),this.getBlockState().getBlock(),eventId,ventParam);
        }
    }

    public enum State {
        OPEN_PROCESS,
        OPEN,
        CLOSE_PROCESS,
        CLOSE,
    }
}
