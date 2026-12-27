package com.renyigesai.bakeries.block.cake;

import com.renyigesai.bakeries.api.block.BCakeBlock;
import com.renyigesai.bakeries.init.BakeriesItems;
import com.renyigesai.bakeries.item.CakeRollItem;
import com.renyigesai.bakeries.util.ItemUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public class CakeRollProcessingBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty ROLL = BooleanProperty.create("roll");
    public CakeRollProcessingBlock() {
        super(BCakeBlock.CAKE);
        this.registerDefaultState(this.stateDefinition.any().setValue(ROLL,false).setValue(FACING, Direction.NORTH));
    }

    @Override
    public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        return box(3.0, 0.0, 3.0, 13.0, 3.0, 13.0);
    }

    @Override
    public InteractionResult use(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit) {
        ItemStack hand = pPlayer.getItemInHand(pHand);
        if (hand.isEmpty()){
            if (pState.getValue(ROLL)){
                BlockEntity blockEntity = pLevel.getBlockEntity(pPos);
                if (blockEntity instanceof CakeRollProcessingBlockEntity cake){
                    summonCakeRollItem(cake,pLevel,pPos.getX() + 0.5,pPos.getY() + 0.5,pPos.getZ() + 0.5,new Vec3(0.0,0.0,0.0));
                    // 成品已序列化并生成，先清空槽位再移除方块，防止触发 onRemove 重复掉落食材
                    clearInventory(cake);
                }
                pLevel.removeBlock(pPos,false);
                return InteractionResult.SUCCESS;
            }
            pLevel.setBlock(pPos,pState.setValue(ROLL,true),3);
            return InteractionResult.SUCCESS;
        }
        boolean flag;
        BlockEntity blockEntity = pLevel.getBlockEntity(pPos);
        if (blockEntity instanceof CakeRollProcessingBlockEntity cake){
            flag = (!hand.is(ItemTags.create(new ResourceLocation("bakeries","not_cake_roll_ingredients"))) && hand.getItem().isEdible() && !(hand.getItem() instanceof BlockItem) && !hand.hasCraftingRemainingItem() && !hand.is(BakeriesItems.CAKE_ROLL.get()));
            if (flag){
                // 仅存入单个食材副本，避免手持整组物品时在库存内记录整组数量导致破坏刷物
                boolean trigger = cake.addItem(hand.copyWithCount(1));
                if (trigger){
                    if (!pPlayer.getAbilities().instabuild){
                        hand.shrink(1);
                    }
                    return InteractionResult.SUCCESS;
                }

            }
        }
        return super.use(pState, pLevel, pPos, pPlayer, pHand, pHit);
    }

    @Override
    public RenderShape getRenderShape(BlockState pState) {
        return RenderShape.MODEL;
    }


    private void summonCakeRollItem(CakeRollProcessingBlockEntity blockEntity, Level level, double x, double y, double z, Vec3 vec3){
        ItemStack roll = new ItemStack(BakeriesItems.CAKE_ROLL.get(),2);
        if (!blockEntity.isEmpty()){
            CompoundTag compoundTag = new CompoundTag();
            ItemStackHandler handler = new ItemStackHandler(4);
            for (int i = 0; i < blockEntity.inventory.getSlots(); i++) {
                handler.setStackInSlot(i,blockEntity.inventory.getStackInSlot(i));
            }
            compoundTag.put("Inventory",handler.serializeNBT());
            roll.setTag(compoundTag);
            CakeRollItem.setName(roll);
        }
        ItemUtils.spawnItemEntity(level,roll,x,y,z,vec3);
    }

    /**
     * 清空蛋糕卷加工方块实体中的全部食材槽位。
     */
    private void clearInventory(CakeRollProcessingBlockEntity blockEntity) {
        ItemStackHandler inventory = blockEntity.getInventory();
        for (int i = 0; i < inventory.getSlots(); i++) {
            inventory.setStackInSlot(i, ItemStack.EMPTY);
        }
        blockEntity.setChanged();
    }

    @Override
    public void onRemove(BlockState pState, Level pLevel, BlockPos pPos, BlockState pNewState, boolean pMovedByPiston) {
        if (!pState.is(pNewState.getBlock())) {
            if (!pLevel.isClientSide) {
                BlockEntity blockEntity = pLevel.getBlockEntity(pPos);
                if (blockEntity instanceof CakeRollProcessingBlockEntity cake) {
                    ItemStackHandler inventory = cake.getInventory();
                    for (int i = 0; i < inventory.getSlots(); i++) {
                        ItemStack stack = inventory.getStackInSlot(i);
                        if (!stack.isEmpty()) {
                            // 按单个食材掉落，兼容旧存档中可能残留的非 1 堆叠数量并防止刷物
                            Containers.dropItemStack(pLevel, pPos.getX(), pPos.getY(), pPos.getZ(), stack.copyWithCount(1));
                        }
                    }
                    pLevel.updateNeighbourForOutputSignal(pPos, this);
                }
            }
            super.onRemove(pState, pLevel, pPos, pNewState, pMovedByPiston);
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return new CakeRollProcessingBlockEntity(pPos,pState);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext pContext) {
        return this.defaultBlockState().setValue(FACING, pContext.getHorizontalDirection());
    }

    public BlockState rotate(BlockState pState, Rotation pRot) {
        return pState.setValue(FACING, pRot.rotate(pState.getValue(FACING)));
    }

    public BlockState mirror(BlockState pState, Mirror pMirror) {
        return pState.rotate(pMirror.getRotation(pState.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        pBuilder.add(FACING,ROLL);
    }

}
