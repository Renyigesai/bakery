package com.renyigesai.bakeries.common.blocks.pizza;

import com.renyigesai.bakeries.common.init.BakeriesParticleTypes;
import com.renyigesai.bakeries.common.items.StoneKilnShovelItem;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class PizzaFlatbreadBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty SAUCE = BooleanProperty.create("sauce");
    public static final VoxelShape BOX = box(2.0D, 0.0D, 2.0D, 14.0D, 2.0D, 14.0D);

    public PizzaFlatbreadBlock() {
        this(BlockBehaviour.Properties.ofFullCopy(Blocks.CAKE));
    }

    public PizzaFlatbreadBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(SAUCE, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(PizzaFlatbreadBlock::new);
    }

    @Override
    public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        return BOX;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack pStack, BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit) {
        BlockEntity blockEntity = pLevel.getBlockEntity(pPos);
        if (!(blockEntity instanceof PizzaFlatbreadBlockEntity)) {
            return super.useItemOn(pStack, pState, pLevel, pPos, pPlayer, pHand, pHit);
        }
        ItemStack itemInHand = pPlayer.getItemInHand(pHand);
        PizzaFlatbreadBlockEntity pizza = (PizzaFlatbreadBlockEntity) blockEntity;
        if (pizza.isSynthesis()) {
            if (itemInHand.getItem() instanceof StoneKilnShovelItem shovelItem) {
                shovelItem.addItem(itemInHand, pizza.getSynthesisItem());
                pizza.removeItems();
                pLevel.removeBlock(pPos, false);
                useEvent(2, pLevel, pPos);
                return ItemInteractionResult.sidedSuccess(pLevel.isClientSide);
            }
            if (pizza.startSynthesis()) {
                useEvent(2, pLevel, pPos);
                return ItemInteractionResult.sidedSuccess(pLevel.isClientSide);
            }
            pPlayer.displayClientMessage(Component.translatable("tip.bakeries.pizza_stone_kiln_shovel"), true);
            return ItemInteractionResult.sidedSuccess(pLevel.isClientSide);
        }

        if (!pState.getValue(SAUCE)) {
            if (itemInHand.is(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "crops/tomato")))) {
                pLevel.scheduleTick(pPos, this, 8);
                if (!pPlayer.getAbilities().instabuild) {
                    itemInHand.shrink(1);
                }
                useEvent(4, pLevel, pPos);
                return ItemInteractionResult.sidedSuccess(pLevel.isClientSide);
            } else {
                pPlayer.displayClientMessage(Component.translatable("tip.bakeries.pizza_tomato"), true);
                return super.useItemOn(pStack, pState, pLevel, pPos, pPlayer, pHand, pHit);
            }
        }
        boolean flag = false;
        boolean isCheese = false;
        if (itemInHand.is(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "cheese")))) {
            if (pizza.getCheeses().getStackInSlot(0).isEmpty()) {
                pizza.getCheeses().setStackInSlot(0, itemInHand.copyWithCount(1));
                pizza.updateBlock();
                flag = true;
                isCheese = true;
            }
        } else {
            if (pizza.getCheeses().getStackInSlot(0).isEmpty()) {
                flag = pizza.addItem(itemInHand.copy(), pPlayer);
            }
        }
        if (flag) {
            if (!pPlayer.getAbilities().instabuild) {
                itemInHand.shrink(1);
            }
            if (isCheese) {
                useEvent(3, pLevel, pPos);
            } else {
                useEvent(1, pLevel, pPos);
            }
            return ItemInteractionResult.sidedSuccess(pLevel.isClientSide);
        } else {
            pPlayer.displayClientMessage(Component.translatable("tip.bakeries.pizza_cheese"), true);
        }
        return super.useItemOn(pStack, pState, pLevel, pPos, pPlayer, pHand, pHit);
    }

    private void useEvent(int state, Level level, BlockPos pos) {
        switch (state) {
            case 0:
                level.playSound(null, pos, SoundEvents.COMPOSTER_READY, SoundSource.BLOCKS, 0.8F, 0.8F);
                break;
            case 1:
                level.playSound(null, pos, SoundEvents.COMPOSTER_FILL, SoundSource.BLOCKS, 0.8F, 0.8F);
                break;
            case 2:
                level.playSound(null, pos, SoundEvents.COMPOSTER_EMPTY, SoundSource.BLOCKS, 0.8F, 0.8F);
                break;
            case 3:
                level.playSound(null, pos, SoundEvents.COMPOSTER_EMPTY, SoundSource.BLOCKS, 0.8F, 0.8F);
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.WAX_ON, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 32, 0.5, 0.5, 0.5, 0.0025);
                }
                break;
            case 4:
                level.playSound(null, pos, SoundEvents.COMPOSTER_READY, SoundSource.BLOCKS, 0.8F, 0.8F);
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(BakeriesParticleTypes.TOMATO_SAUCE.get(), pos.getX() + 0.5, pos.getY() + 0.063, pos.getZ() + 0.5, 1, 0, 0, 0, 0);
                }
        }
    }

    @Override
    protected void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.getBlock() != newState.getBlock()) {
            BlockEntity blockEntity = world.getBlockEntity(pos);
            if (blockEntity instanceof PizzaFlatbreadBlockEntity pizza) {
                pizza.drops(pizza);
                world.updateNeighbourForOutputSignal(pos, this);
            }
            super.onRemove(state, world, pos, newState, isMoving);
        }
    }

    @Override
    protected void tick(BlockState pState, ServerLevel pLevel, BlockPos pPos, RandomSource pRandom) {
        super.tick(pState, pLevel, pPos, pRandom);
        if (!pState.getValue(SAUCE)) {
            pLevel.setBlock(pPos, pState.setValue(SAUCE, true), 3);
        }
    }

    @Override
    protected RenderShape getRenderShape(BlockState pState) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext pContext) {
        return this.defaultBlockState().setValue(FACING, pContext.getHorizontalDirection());
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return new PizzaFlatbreadBlockEntity(pPos, pState);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        pBuilder.add(FACING, SAUCE);
    }

    @Override
    public BlockState mirror(BlockState pState, Mirror pMirror) {
        return pState.rotate(pMirror.getRotation(pState.getValue(FACING)));
    }

    @Override
    public BlockState rotate(BlockState state, LevelAccessor level, BlockPos pos, Rotation direction) {
        return state.setValue(FACING, direction.rotate(state.getValue(FACING)));
    }
}
