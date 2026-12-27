package com.renyigesai.bakeries.block.fermentation_box;

import com.renyigesai.bakeries.BakeriesMod;
import com.renyigesai.bakeries.api.block.WrappedHandler;
import com.renyigesai.bakeries.api.item.IFermentationItem;
import com.renyigesai.bakeries.block.blender.BlenderBlockEntity;
import com.renyigesai.bakeries.init.BakeriesBlocks;
import com.renyigesai.bakeries.init.BakeriesRecipeTypes;
import com.renyigesai.bakeries.inventory.fermentation_box.FermentationBoxMenu;
import com.renyigesai.bakeries.recipe.FermentationBoxRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Optional;

public class FermentationBoxBlockEntity extends BaseContainerBlockEntity {

    private final ItemStackHandler items = new ItemStackHandler(6){
        @Override
        protected int getStackLimit(int slot, @NotNull ItemStack stack) {
            return 1;
        }

        @Override
        protected void onContentsChanged(int slot) {
            // 仅在服务端槽位变动时同步客户端渲染与进度
            if (level != null && !level.isClientSide) {
                updateBlock();
            }
        }
    };

    private static final int[] SLOTS_FOR_DOWN = new int[]{0,1,2,3,4,5};
    private LazyOptional<IItemHandler> lazyItemHandler = LazyOptional.empty();
    private final Map<Direction, LazyOptional<WrappedHandler>> directionWrappedHandlerMap =
            Map.of(
                    Direction.DOWN, LazyOptional.of(() -> new WrappedHandler(
                            items,
                            (i) -> getIntList(i, SLOTS_FOR_DOWN),
                            (i, s) -> false
                    )),
                    Direction.UP, LazyOptional.of(() -> new WrappedHandler(
                            items,
                            (i) -> false,
                            (i, s) -> true
                    ))
            );

    private final int[] fermentationTime;
    private int fermentationMaxTime;
    private int temperature;
    private int perfectTime;
    public float progress;
    public float progressOld;
    public FermentationBoxBlockEntity.State state = FermentationBoxBlockEntity.State.CLOSE;

    // 为每个发酵箱槽位维护独立的配方缓存查询器并复用单槽容器
    @SuppressWarnings("unchecked")
    private final RecipeManager.CachedCheck<SimpleContainer, FermentationBoxRecipe>[] quickChecks = new RecipeManager.CachedCheck[6];
    private final SimpleContainer recipeCheckContainer = new SimpleContainer(1);

    public FermentationBoxBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(BakeriesBlocks.FERMENTATION_BOX_ENTITY.get(), pPos, pBlockState);
        this.fermentationTime = new int[6];
        for (int i = 0; i < this.quickChecks.length; i++) {
            this.quickChecks[i] = RecipeManager.createCheck(BakeriesRecipeTypes.FERMENTATION_BOX.get());
        }
    }

    @Override
    public int getContainerSize() {
        return 6;
    }

    public boolean isEmpty(){
        for (int i = 0; i < this.items.getSlots(); i++) {
            if (!this.items.getStackInSlot(i).isEmpty()){
                return false;
            }
        }
        return true;
    }

    public ItemStackHandler getItems() {
        return items;
    }

    public ItemStack getItem(int slot){
        return items.getStackInSlot(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack stack = items.getStackInSlot(slot);
        return stack.isEmpty() ? ItemStack.EMPTY : stack.split(amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack stack = items.getStackInSlot(slot);
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        items.setStackInSlot(slot, ItemStack.EMPTY);
        return stack;
    }

    @Override
    public void setItem(int pSlot, ItemStack pStack) {
        this.items.setStackInSlot(pSlot, pStack);
        this.fermentationTime[pSlot] = 0;
        updateBlock();
    }

    public int getTemperature() {
        return temperature;
    }

    public void setTemperature(int temperature) {
        this.temperature = temperature;
    }

    /** 发酵箱允许设置的最小与最大发酵时长（tick） */
    public static final int MIN_FERMENTATION_MAX_TIME = 0;
    public static final int MAX_FERMENTATION_MAX_TIME = 1200;

    public void addFermentationMaxTime(FermentationBoxBlockEntity box, int amount) {
        // 先更新目标发酵时长再标记脏数据并同步区块，避免客户端收到旧状态
        box.fermentationMaxTime = Math.min(Math.max(box.fermentationMaxTime + amount, MIN_FERMENTATION_MAX_TIME), MAX_FERMENTATION_MAX_TIME);
        box.updateBlock();
    }

    public void subFermentationMaxTime(FermentationBoxBlockEntity box, int amount) {
        box.fermentationMaxTime = Math.min(Math.max(box.fermentationMaxTime - amount, MIN_FERMENTATION_MAX_TIME), MAX_FERMENTATION_MAX_TIME);
        box.updateBlock();
    }

    public void setFermentationMaxTime(FermentationBoxBlockEntity box, int fermentationMaxTime) {
        box.fermentationMaxTime = Math.min(Math.max(fermentationMaxTime, MIN_FERMENTATION_MAX_TIME), MAX_FERMENTATION_MAX_TIME);
        box.updateBlock();
    }

    public int getPerfectTime() {
        return perfectTime;
    }

    public void setPerfectTime(int perfectTime) {
        this.perfectTime = perfectTime;
    }

    public int getFermentationMaxTime() {
        return fermentationMaxTime;
    }

    public int[] getFermentationTime() {
        return fermentationTime;
    }

    public boolean getIntList(int i, int[] intList){
        for (int j = 0; j < intList.length; j++) {
            if (intList[j] == i){
                return true;
            }
        }
        return false;
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER && side != null && directionWrappedHandlerMap.containsKey(side)) {
            return directionWrappedHandlerMap.get(side).cast();
        }
        return super.getCapability(cap, side);
    }

    public void updateBlock() {
        if (level == null){
            return;
        }
        BlockState state = level.getBlockState(worldPosition);
        setChanged(level, worldPosition, state);
        if (!level.isClientSide) {
            level.sendBlockUpdated(worldPosition, state, state, 3);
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

    public void drops(FermentationBoxBlockEntity blockEntity) {
        SimpleContainer inventory = new SimpleContainer(blockEntity.items.getSlots());
        for (int i = 0; i < blockEntity.items.getSlots(); i++) {
            inventory.setItem(i, blockEntity.items.getStackInSlot(i));
        }
        if (this.level != null) {
            Containers.dropContents(this.level, this.worldPosition, inventory);
        }
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) {
        CompoundTag tag = pkt.getTag();
        if (tag != null) {
            load(tag);
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        tag.put("Items", items.serializeNBT());
        tag.putInt("Temperature",temperature);
        tag.putInt("PerfectTime",perfectTime);
        tag.putIntArray("FermentationTime", fermentationTime);
        tag.putInt("FermentationMaxTime", fermentationMaxTime);
        return tag;
    }

    public void load(CompoundTag pTag) {
        super.load(pTag);
        if (pTag.contains("Items")) {
            items.deserializeNBT(pTag.getCompound("Items"));
        }
        temperature = pTag.getInt("Temperature");
        perfectTime = pTag.getInt("PerfectTime");
        int[] $$2;
        if (pTag.contains("FermentationTime", 11)) {
            $$2 = pTag.getIntArray("FermentationTime");
            System.arraycopy($$2, 0, fermentationTime, 0, Math.min(fermentationTime.length, $$2.length));
        }
        fermentationMaxTime = pTag.getInt("FermentationMaxTime");
    }

    protected void saveAdditional(CompoundTag pTag) {
        super.saveAdditional(pTag);
        pTag.put("Items", items.serializeNBT());
        pTag.putInt("Temperature",temperature);
        pTag.putInt("PerfectTime",perfectTime);
        pTag.putIntArray("FermentationTime", fermentationTime);
        pTag.putInt("FermentationMaxTime", fermentationMaxTime);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable(  "container.fermentation_box");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new FermentationBoxMenu(containerId,inventory,this.worldPosition,this);
    }

    public float getProgress(float pPartialTicks) {
        return Mth.lerp(pPartialTicks, this.progressOld, this.progress);
    }

    @Override
    public boolean triggerEvent(int pId, int pType) {
        if (pId == 0) {
            if (pType == 0) {
                this.state = FermentationBoxBlockEntity.State.OPEN_PROCESS;
            }
            if (pType == 1) {
                this.state = FermentationBoxBlockEntity.State.CLOSE_PROCESS;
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

    public static void clientTick(Level level, BlockPos pos, BlockState state, FermentationBoxBlockEntity blockEntity){
        blockEntity.progressOld = blockEntity.progress;
        if (!state.getValue(FermentationBoxBlock.POWERED)) {
            switch (blockEntity.state) {
                case OPEN_PROCESS:
                    blockEntity.progress += 0.25F;
                    if (blockEntity.progress >= 1.0F) {
                        blockEntity.progress = 1.0F;
                        blockEntity.state = FermentationBoxBlockEntity.State.OPEN;
                    }
                    break;
                case OPEN:
                    blockEntity.progress = 1.0F;
                    break;
                case CLOSE_PROCESS:
                    blockEntity.progress -= 0.25F;
                    if (blockEntity.progress <= 0F) {
                        blockEntity.progress = 0F;
                        blockEntity.state = FermentationBoxBlockEntity.State.CLOSE;
                    }
                    break;
                case CLOSE:
                    blockEntity.progress = 0.0F;
                    break;
            }
        }else {
            if (blockEntity.progress > 0F){
                blockEntity.progress -= 0.25F;
            }
            if (blockEntity.progress <= 0){
                blockEntity.progress = 0F;
            }
            blockEntity.state = FermentationBoxBlockEntity.State.CLOSE;
        }
    }

    public static void tick(Level pLevel, BlockPos pPos, BlockState pState, FermentationBoxBlockEntity box) {
        if (!box.isEmpty() && box.fermentationMaxTime >= 430) {
            cookTick(pLevel, pPos, pState, box);
        }
        box.refreshTemperature(pLevel, pPos, box);
    }

    public static void cookTick(Level pLevel, BlockPos pPos, BlockState pState, FermentationBoxBlockEntity fermentation) {
        boolean update = false;
        for (int i = 0; i < fermentation.items.getSlots(); i++) {
            ItemStack stackInSlot = fermentation.items.getStackInSlot(i);
            if (stackInSlot.isEmpty()) {
                continue;
            }
            Optional<FermentationBoxRecipe> currentRecipe = fermentation.getCurrentRecipe(i, stackInSlot);
            if (currentRecipe.isPresent()){
                int time = fermentation.fermentationTime[i];
                if (time < fermentation.fermentationMaxTime){
                    fermentation.fermentationTime[i] ++;
                }else {
                    // 拷贝配方产物实例再写入 NBT，防止污染全局配方单例
                    ItemStack resultItem = currentRecipe.get().getResultItem(pLevel.registryAccess()).copy();
                    boolean isPerfect = fermentation.isPerfectFermentation(fermentation);
                    boolean isFermentationItem = resultItem.getItem() instanceof IFermentationItem;
                    if (isPerfect && isFermentationItem){
                        //设置完美发酵nbt
                        resultItem.getOrCreateTag().putBoolean("PerfectFermentation",true);
                    }
                    fermentation.setItem(i,resultItem);
                }
                update = true;
            }
        }
        if (update){
            fermentation.updateBlock();
        }
    }

    private void refreshTemperature(Level pLevel, BlockPos pPos,FermentationBoxBlockEntity fermentation){
        if (pLevel != null && !pLevel.isClientSide && pLevel.getDayTime() % 24000L == 23999L) {
            // 按世界日周期同步全局浮动温度，避免多台发酵箱在同一刻互相覆写
            BakeriesMod.refreshFloatingTemperatureForDay(pLevel.getDayTime() / 24000L);
            fermentation.setNowPerfectTime(pLevel, pPos, fermentation);
            updateBlock();
        }
    }

    public void setNowPerfectTime(Level pLevel, BlockPos pPos, FermentationBoxBlockEntity fermentation) {
        fermentation.setTemperature(getNowTemperature(pLevel, pPos));
        fermentation.setPerfectTime(getNowPerfectTime(fermentation.getTemperature()));
        if (!pLevel.isClientSide) {
            fermentation.updateBlock();
        }
    }

    public int getNowTemperature(Level pLevel, BlockPos pPos){
        Holder<Biome> biome = pLevel.getBiome(pPos);
        float biomeTemperature = biome.value().getTemperature(pPos);
        //小于等于0.2寒冷，大于等于1.5炎热，其余正常气温
        //浮动温度
        int temperature;
        if (biomeTemperature <= 0.2f){
            temperature = BakeriesMod.floatingTemperature;
        }else if (biomeTemperature >= 1.5f){
            temperature = 30 + BakeriesMod.floatingTemperature;
        }else {
            temperature = 23 + BakeriesMod.floatingTemperature;
        }
        return temperature;
    }

    private int getNowPerfectTime(double currentTemp) {
        double temp = Math.max(-5.0, Math.min(40.0, currentTemp));
        final int BASE_TICKS = 600;
        final int MIN_TICKS = 100;
        final int MAX_TICKS = 1200;

        if (temp > 23.0) {
            int ticks = (int) (BASE_TICKS - (temp - 23.0) * 10);
            return Math.min(MAX_TICKS, Math.max(MIN_TICKS, ticks));
        } else {
            int ticks = (int) (BASE_TICKS + (23.0 - temp) * 20);
            return Math.min(MAX_TICKS, Math.max(MIN_TICKS, ticks));
        }
    }

    /*通过时间检测是否为完美发酵*/
    private boolean isPerfectFermentation(FermentationBoxBlockEntity box) {
        int deviation = Math.abs(box.fermentationMaxTime - perfectTime);
        return deviation <= 100;
    }

    private Optional<FermentationBoxRecipe> getCurrentRecipe(int slot, ItemStack stack) {
        if (this.level == null || stack.isEmpty() || slot < 0 || slot >= this.quickChecks.length) {
            return Optional.empty();
        }
        this.recipeCheckContainer.setItem(0, stack);
        Optional<FermentationBoxRecipe> recipe = this.quickChecks[slot].getRecipeFor(this.recipeCheckContainer, this.level);
        this.recipeCheckContainer.setItem(0, ItemStack.EMPTY);
        return recipe;
    }

    @Override
    public void clearContent() {
        for (int i = 0; i < this.items.getSlots(); i++) {
            this.items.setStackInSlot(i, ItemStack.EMPTY);
        }
    }

    @Override
    public boolean canPlaceItem(int pIndex, @NotNull ItemStack pStack) {
        return items.getStackInSlot(pIndex).isEmpty();
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    public enum State {
        OPEN_PROCESS,
        OPEN,
        CLOSE_PROCESS,
        CLOSE,
    }
}
