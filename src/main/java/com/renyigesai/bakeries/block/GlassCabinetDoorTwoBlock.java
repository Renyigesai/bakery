package com.renyigesai.bakeries.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class GlassCabinetDoorTwoBlock extends HorizontalDirectionalBlock {
    private static final VoxelShape CLOSED_SOUTH = box(0, 0, 13, 16, 16, 16);
    private static final VoxelShape CLOSED_NORTH = box(0, 0, 0, 16, 16, 3);
    private static final VoxelShape CLOSED_EAST = box(13, 0, 0, 16, 16, 16);
    private static final VoxelShape CLOSED_WEST = box(0, 0, 0, 3, 16, 16);
    private static final VoxelShape OPEN_SOUTH = box(14, 0, 13, 16, 16, 16);
    private static final VoxelShape OPEN_NORTH = box(0, 0, 0, 2, 16, 3);
    private static final VoxelShape OPEN_EAST = box(13, 0, 0, 16, 16, 2);
    private static final VoxelShape OPEN_WEST = box(0, 0, 14, 3, 16, 16);

    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;

    public GlassCabinetDoorTwoBlock(Properties pProperties) {
        super(pProperties);
        this.registerDefaultState(defaultBlockState().setValue(OPEN,false).setValue(FACING, Direction.NORTH));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        if (!state.getValue(OPEN)){
            return switch (state.getValue(FACING)) {
                default -> CLOSED_SOUTH;
                case NORTH -> CLOSED_NORTH;
                case EAST -> CLOSED_EAST;
                case WEST -> CLOSED_WEST;
            };
        }
        return switch (state.getValue(FACING)) {
            default -> OPEN_SOUTH;
            case NORTH -> OPEN_NORTH;
            case EAST -> OPEN_EAST;
            case WEST -> OPEN_WEST;
        };

    }

    @Override
    public InteractionResult use(BlockState pState, Level level, BlockPos pos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit) {
        if (pState.getValue(OPEN)){
            level.setBlock(pos,pState.setValue(OPEN,false),3);
            level.playSound(null, pos, SoundEvents.IRON_DOOR_CLOSE, SoundSource.PLAYERS, 0.8F, 0.8F);
        }else {
            level.setBlock(pos,pState.setValue(OPEN,true),3);
            level.playSound(null, pos, SoundEvents.IRON_DOOR_OPEN, SoundSource.PLAYERS, 0.8F, 0.8F);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext pContext) {
        return this.defaultBlockState().setValue(FACING, pContext.getHorizontalDirection());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        pBuilder.add(OPEN,FACING);
    }
}
