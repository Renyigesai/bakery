package com.renyigesai.bakeries.block.powder_tank;

import com.renyigesai.bakeries.block.YeastTankBlock;
import com.renyigesai.bakeries.init.BakeriesBlocks;
import com.renyigesai.bakeries.init.BakeriesItems;
import com.renyigesai.bakeries.network.Messages;
import com.renyigesai.bakeries.network.OpenPowderNoteScreenMessage;
import com.renyigesai.bakeries.particle.PowderParticleOptions;
import com.renyigesai.bakeries.util.ItemUtils;
import com.renyigesai.bakeries.util.PowderRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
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
import org.jetbrains.annotations.Nullable;

/**
 * 粉罐方块。
 * stacked=false：一格一个罐子，居中显示（level=0~3 对应空罐与三档装载）。
 * stacked=true ：一格最多四个罐子，放在四个角落。
 * 两种形态都交给 PowderTankRenderer 渲染（放粉时带下压回弹动画）。
 */
public class PowderTankBlock extends Block implements EntityBlock {

    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 3);
    public static final BooleanProperty STACKED = BooleanProperty.create("stacked");
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    private static final VoxelShape SINGLE_SHAPE = Block.box(4.0D, 0.0D, 4.0D, 12.0D, 11.5D, 12.0D);
    private static final VoxelShape STACKED_SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 11.25D, 16.0D);

    /** 放入粉时的喷射参数（仿原版装饰陶罐 DUST_PLUME）：数量 / 位置散布 / 初速散布 */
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
        // 单罐和堆叠统一交给 PowderTankRenderer 渲染，便于放粉时做下压回弹动画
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
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(pos) instanceof PowderTankBlockEntity be)) {
            return InteractionResult.PASS;
        }
        boolean stacked = state.getValue(STACKED);
        ItemStack held = player.getItemInHand(hand);
        boolean holdingTank = held.is(BakeriesItems.FERMENTATION_TANK.get());

        // 四罐堆叠在音符盒上：烈焰棒打开透明琴键界面（任意面），木棍直接敲击顶面罐位发声
        if ((held.is(Items.BLAZE_ROD) || held.is(Items.STICK)) && stacked && be.firstEmptySlot() < 0
                && level.getBlockState(pos.below()).getBlock() instanceof NoteBlock) {
            if (held.is(Items.BLAZE_ROD)) {
                if (player instanceof ServerPlayer serverPlayer) {
                    Messages.sendToPlayer(new OpenPowderNoteScreenMessage(pos), serverPlayer);
                }
                return InteractionResult.SUCCESS;
            }
            int noteSlot = slotFromHit(hit, pos, state.getValue(FACING));
            if (noteSlot < 0) {
                return InteractionResult.PASS;
            }
            if (level instanceof ServerLevel serverLevel) {
                playNote(serverLevel, pos, noteSlot);
            }
            return InteractionResult.SUCCESS;
        }

        // 蹲下空手右键：取出一个空罐，罐里的粉直接掉出来（任意面）
        if (held.isEmpty() && player.isShiftKeyDown()) {
            int takeSlot;
            if (!stacked) {
                takeSlot = 0;
            } else {
                // 顶面点到哪个罐位就取哪个，否则取最后一个有罐的槽位
                takeSlot = slotFromHit(hit, pos, state.getValue(FACING));
                if (takeSlot < 0 || !be.tanks[takeSlot].present) {
                    takeSlot = lastPresentSlot(be);
                }
            }
            if (takeSlot < 0 || !be.tanks[takeSlot].present) {
                return InteractionResult.PASS;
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
            return InteractionResult.SUCCESS;
        }

        int slot;
        if (!stacked) {
            slot = 0;
        } else if (holdingTank) {
            // 手持空罐堆叠：不限制点击面，直接放进下一个空位
            slot = be.firstEmptySlot();
        } else if (be.firstEmptySlot() == 1) {
            // 只剩一个罐子：放粉、取粉、水/奶转换都不限制点击面
            slot = 0;
        } else {
            slot = slotFromHit(hit, pos, state.getValue(FACING));
        }
        if (slot < 0) {
            return InteractionResult.PASS;
        }
        PowderTankBlockEntity.Tank tank = be.tanks[slot];

        // 1. 手持空罐子：单罐切堆叠 / 堆叠空格加入一罐
        if (holdingTank) {
            if (!stacked) {
                int free = be.firstEmptySlot();
                if (free < 0) {
                    return InteractionResult.PASS;
                }
                be.tanks[free].present = true;
                state = state.setValue(STACKED, true);
                level.setBlock(pos, state, 3);
            } else {
                if (tank.present) {
                    return InteractionResult.PASS;
                }
                tank.present = true;
            }
            ItemUtils.shrink(held, 1, player);
            level.playSound(null, pos, SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 0.8F, 0.8F);
            refresh(level, pos, state, be);
            return InteractionResult.SUCCESS;
        }

        if (!tank.present) {
            return InteractionResult.PASS;
        }

        // 2. 放入粉类
        if (PowderRegistry.isPowder(held)) {
            if (tank.powder.isEmpty()) {
                tank.powder = new ItemStack(held.getItem(), 1);
            } else if (tank.powder.is(held.getItem()) && tank.powder.getCount() < 64) {
                tank.powder.grow(1);
            } else {
                return InteractionResult.PASS;
            }
            ItemUtils.shrink(held, 1, player);
            tank.pressCount++;
            level.playSound(null, pos, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 0.8F, 1.2F);
            refresh(level, pos, state, be);
            spawnPowderParticles((ServerLevel) level, pos, state, slot, PowderRegistry.getColor(held));
            return InteractionResult.SUCCESS;
        }

        if (be.firstEmptySlot() == 1) {
            if ((PotionUtils.getPotion(held) == Potions.WATER && tank.powder.is(ItemTags.create(new ResourceLocation("forge","flour/wheat"))) && tank.powder.getCount() >= 3)){
                clearTanks(be);
                level.setBlock(pos, BakeriesBlocks.YEAST_TANK.get().defaultBlockState().setValue(YeastTankBlock.YEAST,0), 3);
                ItemUtils.shrink(held, 1, player);
                ItemUtils.givePlayerItem(player, new ItemStack(Items.GLASS_BOTTLE));
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 0.8F, 0.8F);
                return InteractionResult.SUCCESS;
            }
            if (held.is(Items.MILK_BUCKET) && tank.powder.getCount() == 0) {
                clearTanks(be);
                level.setBlock(pos, BakeriesBlocks.Milk_TANK.get().defaultBlockState(), 3);
                ItemUtils.shrink(held, 1, player);
                ItemUtils.givePlayerItem(player, new ItemStack(Items.BUCKET));
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.PLAYERS, 0.8F, 0.8F);
                return InteractionResult.SUCCESS;
            }
        }


        // 3. 空手取出一个
        if (held.isEmpty()) {
            if (tank.powder.isEmpty()) {
                return InteractionResult.PASS;
            }
            ItemUtils.givePlayerItem(player, new ItemStack(tank.powder.getItem(), 1));
            tank.powder.shrink(1);
            if (tank.powder.isEmpty()) {
                tank.powder = ItemStack.EMPTY;
            }
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.8F, 1.0F);
            refresh(level, pos, state, be);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    /**
     * 7 个音符盒（NOTE 调 0~6）的键位表：[音符盒 NOTE][slot 0~3]。
     * slot 0/1 是后排（黑键），slot 2/3 是前排（白键），同朝向一字排开：
     * 前排 = 14 个自然音 G3~F5，后排 = 11 个变化音 F#3~F#5，多出的 3 格重复最高音 24。
     */
    private static final int[][] NOTE_MAP = {
            {0, 2, 1, 3},
            {4, 7, 5, 6},
            {9, 12, 8, 10},
            {14, 16, 11, 13},
            {19, 21, 15, 17},
            {24, 24, 18, 20},
            {24, 24, 22, 23}
    };

    /** 音符盒当前 NOTE 与罐位对应的音高（演奏与客户端简谱显示共用） */
    public static int stackedNote(BlockState noteState, int slot) {
        int group = Math.min(noteState.getValue(NoteBlock.NOTE), NOTE_MAP.length - 1);
        return NOTE_MAP[group][slot];
    }

    /** 服务端处理 GUI 点击：校验后播放该罐位的音，并触发被敲罐子的按压回弹动画 */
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

    /** 四罐堆叠在音符盒上：用木棍敲击罐位，奏出音符盒当前音色 */
    private static void playStackedNote(Level level, BlockPos notePos, BlockState noteState, int slot) {
        NoteBlockInstrument instrument = noteState.getValue(NoteBlock.INSTRUMENT);
        int note = stackedNote(noteState, slot);
        level.playSound(null, notePos.getX() + 0.5D, notePos.getY() + 0.5D, notePos.getZ() + 0.5D,
                instrument.getSoundEvent().value(), SoundSource.RECORDS, 3.0F, NoteBlock.getPitchFromNote(note));
    }

    /** 由世界坐标的点击位置算出堆叠罐位（换算回方块本地坐标，再按四象限取 0~3） */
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

    /** 顶面四等分：0=左上，1=右上，2=左下，3=右下；非顶面返回 -1 */
    private static int slotFromHit(BlockHitResult hit, BlockPos pos, Direction facing) {
        if (hit.getDirection() != Direction.UP) {
            return -1;
        }
        return slotFromLocation(pos, facing, hit.getLocation().x, hit.getLocation().z);
    }

    /** 最后一个有罐子的罐位，没有返回 -1 */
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

    /** 从对应罐口向上喷出带粉类颜色的粒子；四角偏移按朝向旋转，与堆叠渲染一致 */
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

    /** 主动替换成酵母罐/奶罐前清空罐子数据，避免 onRemove 把罐子本身和粉当掉落物弹出来 */
    private static void clearTanks(PowderTankBlockEntity be) {
        for (PowderTankBlockEntity.Tank tank : be.tanks) {
            tank.present = false;
            tank.powder = ItemStack.EMPTY;
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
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
