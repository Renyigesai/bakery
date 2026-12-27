package com.renyigesai.bakeries.block.sofa;

import com.renyigesai.bakeries.block.HorizontalConnectBlock;
import com.renyigesai.bakeries.init.BakeriesBlockTag;
import com.renyigesai.bakeries.init.BakeriesEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SofaBlock extends HorizontalConnectBlock {
    private static final VoxelShape SHAPE_SOUTH = box(0, 0, 1, 16, 12, 16);
    private static final VoxelShape SHAPE_NORTH = box(0, 0, 0, 16, 12, 15);
    private static final VoxelShape SHAPE_EAST = box(1, 0, 0, 16, 12, 16);
    private static final VoxelShape SHAPE_WEST = box(0, 0, 0, 15, 12, 16);

    public SofaBlock(Properties pProperties) {
        super(pProperties);
    }


    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            default -> SHAPE_SOUTH;
            case NORTH -> SHAPE_NORTH;
            case EAST -> SHAPE_EAST;
            case WEST -> SHAPE_WEST;
        };
    }

    @Override
    public InteractionResult use(BlockState pState, Level pLevel, BlockPos pPos, Player player, InteractionHand pHand, BlockHitResult pHit) {
        if (player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        sit(pLevel,pPos,player);
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean matchConnect(BlockState state) {
        return state.is(BakeriesBlockTag.SOFA);
    }

    private void sit(Level world, BlockPos pos, Player pPlayer){
        if (world.isClientSide)
            return;
        SofaEntity seat = new SofaEntity(BakeriesEntityTypes.SOFA.get(), world);
        seat.setPos(pos.getX() + 0.5f, pos.getY(), pos.getZ() + 0.5f);
        world.addFreshEntity(seat);
        pPlayer.startRiding(seat, true);
    }
}
