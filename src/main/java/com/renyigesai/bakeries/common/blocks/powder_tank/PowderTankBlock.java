package com.renyigesai.bakeries.common.blocks.powder_tank;

import com.renyigesai.bakeries.common.blocks.YeastTankBlock;
import com.renyigesai.bakeries.common.init.BakeriesBlocks;
import com.renyigesai.bakeries.common.init.BakeriesItems;
import com.renyigesai.bakeries.common.network.to_client.OpenPowderNoteScreenMessage;
import com.renyigesai.bakeries.common.particle.PowderParticleOptions;
import com.renyigesai.bakeries.common.utils.ItemUtils;
import com.renyigesai.bakeries.common.utils.PowderRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

public class PowderTankBlock extends Block implements EntityBlock {

    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 3);
    public static final BooleanProperty STACKED = BooleanProperty.create("stacked");
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    private static final VoxelShape SINGLE_SHAPE = Block.box(4.0D, 0.0D, 4.0D, 12.0D, 11.5D, 12.0D);
    private static final VoxelShape STACKED_SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 11.25D, 16.0D);

    private static final int POWDER_PARTICLE_COUNT = 9;
    private static final double POWDER_SPREAD = 0.07D;
    private static final double POWDER_SPEED = 0.04D;

    public PowderTankBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(LEVEL, 0).setValue(STACKED, false).setValue(FACING, Direction.NORTH));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(STACKED) ? STACKED_SHAPE : SINGLE_SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LEVEL, STACKED, FACING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PowderTankBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(pos) instanceof PowderTankBlockEntity be)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        boolean stacked = state.getValue(STACKED);
        boolean holdingTank = held.is(BakeriesItems.FERMENTATION_TANK.get());

        if ((held.is(Items.BLAZE_ROD) || held.is(Items.STICK)) && stacked && be.firstEmptySlot() < 0
                && level.getBlockState(pos.below()).getBlock() instanceof NoteBlock) {
            if (held.is(Items.BLAZE_ROD)) {
                if (player instanceof ServerPlayer serverPlayer) {
                    PacketDistributor.sendToPlayer(serverPlayer, new OpenPowderNoteScreenMessage(pos));
                }
                return ItemInteractionResult.SUCCESS;
            }
            int noteSlot = slotFromHit(hit, pos, state.getValue(FACING));
            if (noteSlot < 0) {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            if (level instanceof ServerLevel serverLevel) {
                playNote(serverLevel, pos, noteSlot);
            }
            return ItemInteractionResult.SUCCESS;
        }

        if (held.isEmpty() && player.isShiftKeyDown()) {
            int takeSlot;
            if (!stacked) {
                takeSlot = 0;
            } else {
                takeSlot = slotFromHit(hit, pos, state.getValue(FACING));
                if (takeSlot < 0 || !be.tanks[takeSlot].present) {
                    takeSlot = lastPresentSlot(be);
                }
            }
            if (takeSlot < 0 || !be.tanks[takeSlot].present) {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            PowderTankBlockEntity.Tank taken = be.tanks[takeSlot];
            ItemUtils.givePlayerItem(player, new ItemStack(BakeriesItems.FERMENTATION_TANK.get()));
            if (!taken.powder.isEmpty()) {
                popResource(level, pos, taken.powder.copy());
            }
            taken.present = false;
            taken.powder = ItemStack.EMPTY;
            level.playSound(null, pos, SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 0.8F, 0.8F);
            if (be.isEmpty()) {
                level.removeBlock(pos, false);
            } else {
                refresh(level, pos, state, be);
            }
            return ItemInteractionResult.SUCCESS;
        }

        int slot;
        if (!stacked) {
            slot = 0;
        } else if (holdingTank) {
            slot = be.firstEmptySlot();
        } else if (be.firstEmptySlot() == 1) {
            slot = 0;
        } else {
            slot = slotFromHit(hit, pos, state.getValue(FACING));
        }
        if (slot < 0) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        PowderTankBlockEntity.Tank tank = be.tanks[slot];

        if (holdingTank) {
            if (!stacked) {
                int free = be.firstEmptySlot();
                if (free < 0) {
                    return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
                }
                be.tanks[free].present = true;
                state = state.setValue(STACKED, true);
                level.setBlock(pos, state, 3);
            } else {
                if (tank.present) {
                    return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
                }
                tank.present = true;
            }
            ItemUtils.shrink(held, 1, player);
            level.playSound(null, pos, SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 0.8F, 0.8F);
            refresh(level, pos, state, be);
            return ItemInteractionResult.SUCCESS;
        }

        if (!tank.present) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (PowderRegistry.isPowder(held)) {
            if (tank.powder.isEmpty()) {
                tank.powder = new ItemStack(held.getItem(), 1);
            } else if (tank.powder.is(held.getItem()) && tank.powder.getCount() < 64) {
                tank.powder.grow(1);
            } else {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            ItemUtils.shrink(held, 1, player);
            tank.pressCount++;
            level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 0.8F, 1.2F);
            refresh(level, pos, state, be);
            spawnPowderParticles((ServerLevel) level, pos, state, slot, PowderRegistry.getColor(held));
            return ItemInteractionResult.SUCCESS;
        }

        if (be.firstEmptySlot() == 1) {
            PotionContents potion = held.get(DataComponents.POTION_CONTENTS);
            if (potion != null && potion.is(Potions.WATER) && tank.powder.is(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "flours/wheat"))) && tank.powder.getCount() >= 3) {
                clearTanks(be);
                level.setBlock(pos, BakeriesBlocks.YEAST_TANK.get().defaultBlockState().setValue(YeastTankBlock.YEAST, 0), 3);
                ItemUtils.shrink(held, 1, player);
                ItemUtils.givePlayerItem(player, new ItemStack(Items.GLASS_BOTTLE));
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 0.8F, 0.8F);
                return ItemInteractionResult.SUCCESS;
            }
            if (held.is(Items.MILK_BUCKET) && tank.powder.getCount() == 0) {
                clearTanks(be);
                level.setBlock(pos, BakeriesBlocks.MILk_TANK.get().defaultBlockState(), 3);
                ItemUtils.shrink(held, 1, player);
                ItemUtils.givePlayerItem(player, new ItemStack(Items.BUCKET));
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.PLAYERS, 0.8F, 0.8F);
                return ItemInteractionResult.SUCCESS;
            }
        }

        if (held.isEmpty()) {
            if (tank.powder.isEmpty()) {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            ItemUtils.givePlayerItem(player, new ItemStack(tank.powder.getItem(), 1));
            tank.powder.shrink(1);
            if (tank.powder.isEmpty()) {
                tank.powder = ItemStack.EMPTY;
            }
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.8F, 1.0F);
            refresh(level, pos, state, be);
            return ItemInteractionResult.SUCCESS;
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    private static final int[][] NOTE_MAP = {
            {0, 2, 1, 3},
            {4, 7, 5, 6},
            {9, 12, 8, 10},
            {14, 16, 11, 13},
            {19, 21, 15, 17},
            {24, 24, 18, 20},
            {24, 24, 22, 23}
    };

    public static int stackedNote(BlockState noteState, int slot) {
        int group = Math.min(noteState.getValue(NoteBlock.NOTE), NOTE_MAP.length - 1);
        return NOTE_MAP[group][slot];
    }

    public static void playNote(ServerLevel level, BlockPos pos, int slot) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof PowderTankBlock) || !state.getValue(STACKED)) {
            return;
        }
        if (slot < 0 || slot >= 4 || !(level.getBlockEntity(pos) instanceof PowderTankBlockEntity be)) {
            return;
        }
        if (!be.tanks[slot].present || be.firstEmptySlot() >= 0) {
            return;
        }
        BlockPos notePos = pos.below();
        BlockState noteState = level.getBlockState(notePos);
        if (!(noteState.getBlock() instanceof NoteBlock)) {
            return;
        }
        playStackedNote(level, notePos, noteState, slot);
        be.tanks[slot].pressCount++;
        refresh(level, pos, state, be);
    }

    private static void playStackedNote(Level level, BlockPos notePos, BlockState noteState, int slot) {
        NoteBlockInstrument instrument = noteState.getValue(NoteBlock.INSTRUMENT);
        int note = stackedNote(noteState, slot);
        level.playSound(null, notePos.getX() + 0.5D, notePos.getY() + 0.5D, notePos.getZ() + 0.5D,
                instrument.getSoundEvent().value(), SoundSource.RECORDS, 3.0F, NoteBlock.getPitchFromNote(note));
    }

    public static int slotFromLocation(BlockPos pos, Direction facing, double hitX, double hitZ) {
        double rx = hitX - pos.getX() - 0.5D;
        double rz = hitZ - pos.getZ() - 0.5D;
        double lx;
        double lz;
        switch (facing) {
            case SOUTH -> { lx = -rx; lz = -rz; }
            case WEST -> { lx = -rz; lz = rx; }
            case EAST -> { lx = rz; lz = -rx; }
            default -> { lx = rx; lz = rz; }
        }
        return (lz >= 0.0D ? 2 : 0) + (lx >= 0.0D ? 1 : 0);
    }

    private static int slotFromHit(BlockHitResult hit, BlockPos pos, Direction facing) {
        if (hit.getDirection() != Direction.UP) {
            return -1;
        }
        return slotFromLocation(pos, facing, hit.getLocation().x, hit.getLocation().z);
    }

    private static int lastPresentSlot(PowderTankBlockEntity be) {
        for (int i = be.tanks.length - 1; i >= 0; i--) {
            if (be.tanks[i].present) {
                return i;
            }
        }
        return -1;
    }

    private static void refresh(Level level, BlockPos pos, BlockState state, PowderTankBlockEntity be) {
        be.setChanged();
        if (!state.getValue(STACKED)) {
            state = state.setValue(LEVEL, PowderTankBlockEntity.stageOf(be.tanks[0].powder.getCount()));
            level.setBlock(pos, state, 3);
        }
        level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
        be.requestModelDataUpdate();
    }

    private static void spawnPowderParticles(ServerLevel level, BlockPos pos, BlockState state, int slot, int color) {
        boolean stacked = state.getValue(STACKED);
        double lx = stacked ? -0.25D + (slot & 1) * 0.5D : 0.0D;
        double lz = stacked ? -0.25D + (slot >> 1) * 0.5D : 0.0D;
        double rx;
        double rz;
        switch (state.getValue(FACING)) {
            case SOUTH -> { rx = -lx; rz = -lz; }
            case WEST -> { rx = lz; rz = -lx; }
            case EAST -> { rx = -lz; rz = lx; }
            default -> { rx = lx; rz = lz; }
        }
        level.sendParticles(new PowderParticleOptions(color),
                pos.getX() + 0.5D + rx, pos.getY() + 0.72D, pos.getZ() + 0.5D + rz,
                POWDER_PARTICLE_COUNT, POWDER_SPREAD, POWDER_SPREAD, POWDER_SPREAD, POWDER_SPEED);
    }

    private static void clearTanks(PowderTankBlockEntity be) {
        for (PowderTankBlockEntity.Tank tank : be.tanks) {
            tank.present = false;
            tank.powder = ItemStack.EMPTY;
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && !level.isClientSide && level.getBlockEntity(pos) instanceof PowderTankBlockEntity be) {
            for (PowderTankBlockEntity.Tank tank : be.tanks) {
                if (!tank.present) {
                    continue;
                }
                popResource(level, pos, new ItemStack(BakeriesItems.FERMENTATION_TANK.get()));
                if (!tank.powder.isEmpty()) {
                    popResource(level, pos, tank.powder.copy());
                }
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }
}
