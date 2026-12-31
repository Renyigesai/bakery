package com.renyigesai.bakeries.common.client.screen;

import com.renyigesai.bakeries.common.blocks.powder_tank.PowderTankBlock;
import com.renyigesai.bakeries.common.blocks.powder_tank.PowderTankBlockEntity;

import com.renyigesai.bakeries.common.network.to_server.PowderNoteMessage;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 透明琴键界面：不画任何贴图，直接透出游戏画面。
 * 左键点击或按住划过音符盒上的罐子 -> 屏幕投影选罐 -> 发到服务端奏乐。
 * 每进入一个不同的瓶子立即敲一次；移开再回来可重新触发。
 * 键盘 Tab、Q、W、E、R、T、Y、U、I、O、P、[、]、\ 依次对应前排 14 个罐子；
 * 数字行 `、1、2、3、4、5、6、7、8、9、0、-、=、Backspace 依次对应后排 14 个罐子。
 * 右键或 ESC 关闭。
 */
public class PowderNoteScreen extends Screen {

    /** Tab 行 14 个键，从左到右对应前排 14 个罐子（从左到右） */
    private static final int[] FRONT_KEYS = {
            GLFW.GLFW_KEY_TAB,
            GLFW.GLFW_KEY_Q, GLFW.GLFW_KEY_W, GLFW.GLFW_KEY_E, GLFW.GLFW_KEY_R,
            GLFW.GLFW_KEY_T, GLFW.GLFW_KEY_Y, GLFW.GLFW_KEY_U, GLFW.GLFW_KEY_I,
            GLFW.GLFW_KEY_O, GLFW.GLFW_KEY_P,
            GLFW.GLFW_KEY_LEFT_BRACKET, GLFW.GLFW_KEY_RIGHT_BRACKET, GLFW.GLFW_KEY_BACKSLASH
    };

    /** 数字行 14 个键（` 到 Backspace），从左到右对应后排 14 个罐子 */
    private static final int[] BACK_KEYS = {
            GLFW.GLFW_KEY_GRAVE_ACCENT,
            GLFW.GLFW_KEY_1, GLFW.GLFW_KEY_2, GLFW.GLFW_KEY_3, GLFW.GLFW_KEY_4,
            GLFW.GLFW_KEY_5, GLFW.GLFW_KEY_6, GLFW.GLFW_KEY_7, GLFW.GLFW_KEY_8,
            GLFW.GLFW_KEY_9, GLFW.GLFW_KEY_0,
            GLFW.GLFW_KEY_MINUS, GLFW.GLFW_KEY_EQUAL, GLFW.GLFW_KEY_BACKSPACE
    };

    /** 与箱子容器相同的离开距离（8 格） */
    private static final double MAX_ANCHOR_DISTANCE_SQR = 64.0D;

    private final BlockPos anchor;
    private final ResourceKey<Level> dimension;
    private boolean dragging;
    private Target lastTarget;
    private final Set<Integer> heldKeys = new HashSet<>();
    private List<Target> frontTargets;
    private List<Target> backTargets;

    private record Target(BlockPos pos, int slot) {
    }

    public PowderNoteScreen(BlockPos anchor) {
        super(Component.translatable("gui.bakeries.powder_note.tip"));
        this.anchor = anchor;
        Minecraft mc = Minecraft.getInstance();
        this.dimension = mc.level != null ? mc.level.dimension() : null;
    }

    @Override
    public void tick() {
        super.tick();
        Minecraft mc = Minecraft.getInstance();
        // 类似原版容器界面：离乐器太远、切维度/死亡，或作为锚点的乐器被拆改时自动关闭
        if (mc.player == null || mc.level == null || !mc.player.isAlive()
                || this.dimension == null || mc.level.dimension() != this.dimension
                || mc.player.distanceToSqr(Vec3.atCenterOf(this.anchor)) > MAX_ANCHOR_DISTANCE_SQR
                || !isReadyGroup(mc.level, this.anchor.below())) {
            this.onClose();
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // 不绘制背景，保留游戏世界画面
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        int textWidth = this.font.width(this.title);
        int y = this.height - 32;
        guiGraphics.fill(this.width / 2 - textWidth / 2 - 4, y - 3,
                this.width / 2 + textWidth / 2 + 4, y + 9, 0x80000000);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, y, 0xFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 1) {
            this.onClose();
            return true;
        }
        if (button == 0) {
            this.dragging = true;
            this.lastTarget = null;
            this.playTarget(pickTarget(mouseX, mouseY));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button == 0 && this.dragging) {
            this.playTarget(pickTarget(mouseX, mouseY));
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            this.dragging = false;
            this.lastTarget = null;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        int frontIndex = keyIndex(FRONT_KEYS, keyCode);
        int backIndex = frontIndex < 0 ? keyIndex(BACK_KEYS, keyCode) : -1;
        if (frontIndex >= 0 || backIndex >= 0) {
            // 按住产生的重复按键不连发，只认按下的第一下
            if (this.heldKeys.add(keyCode)) {
                List<Target> targets;
                int index;
                if (frontIndex >= 0) {
                    if (this.frontTargets == null) {
                        this.frontTargets = findKeyTargets(2);
                    }
                    targets = this.frontTargets;
                    index = frontIndex;
                } else {
                    if (this.backTargets == null) {
                        this.backTargets = findKeyTargets(0);
                    }
                    targets = this.backTargets;
                    index = backIndex;
                }
                if (index < targets.size()) {
                    Target target = targets.get(index);
                    PacketDistributor.sendToServer(new PowderNoteMessage(target.pos(), target.slot()));
                }
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        this.heldKeys.remove(keyCode);
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose() {
        this.dragging = false;
        this.heldKeys.clear();
        super.onClose();
    }

    private static int keyIndex(int[] keys, int keyCode) {
        for (int i = 0; i < keys.length; i++) {
            if (keys[i] == keyCode) {
                return i;
            }
        }
        return -1;
    }

    /**
     * 找到当前乐器并取一排 14 个罐子：从离准星最近的一组四罐出发，沿相连的音符盒扩散出整组乐器，
     * 再把每组指定排的两个罐子（firstSlot=0 后排、2 前排）按 FACING 换算成世界坐标，投到屏幕上按从左到右排序。
     */
    private List<Target> findKeyTargets(int firstSlot) {
        List<Target> result = new ArrayList<>();
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return result;
        }
        Camera camera = mc.gameRenderer.getMainCamera();
        float partialTick = mc.getTimer().getGameTimeDeltaPartialTick(true);
        double fov = ClientHooks.getFieldOfView(mc.gameRenderer, camera, partialTick,
                mc.options.fov().get(), true);
        double tanHalfFov = Math.tan(Math.toRadians(fov) * 0.5D);
        double aspect = (double) mc.getWindow().getWidth() / (double) mc.getWindow().getHeight();
        Vec3 look = toVec3(camera.getLookVector());
        Vec3 up = toVec3(camera.getUpVector());
        Vec3 left = toVec3(camera.getLeftVector());
        Vec3 from = camera.getPosition();

        int cx = Mth.floor(from.x);
        int cy = Mth.floor(from.y);
        int cz = Mth.floor(from.z);
        BlockPos min = new BlockPos(cx - 12, cy - 8, cz - 12);
        BlockPos max = new BlockPos(cx + 12, cy + 8, cz + 12);

        // 先找离镜头视线（准星方向）最近的一组满四罐
        BlockPos seed = null;
        double bestScore = Double.MAX_VALUE;
        for (BlockPos notePos : BlockPos.betweenClosed(min, max)) {
            if (!isReadyGroup(mc.level, notePos)) {
                continue;
            }
            Vec3 rel = new Vec3(notePos.getX() + 0.5D, notePos.getY() + 1.0D, notePos.getZ() + 0.5D).subtract(from);
            double len = rel.length();
            if (len < 1.0E-4D) {
                seed = notePos.immutable();
                break;
            }
            double dot = rel.scale(1.0D / len).dot(look);
            double score = (1.0D - dot) * 64.0D + len * 0.01D;
            if (score < bestScore) {
                bestScore = score;
                seed = notePos.immutable();
            }
        }
        if (seed == null) {
            return result;
        }

        // 沿相邻音符盒收集同一组乐器
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(seed);
        seen.add(seed);
        List<BlockPos> groups = new ArrayList<>();
        while (!queue.isEmpty()) {
            BlockPos notePos = queue.poll();
            groups.add(notePos);
            for (Direction dir : Direction.values()) {
                BlockPos next = notePos.relative(dir);
                if (seen.add(next) && isReadyGroup(mc.level, next)) {
                    queue.add(next);
                }
            }
        }

        // 收集指定排的两个罐子并投影到屏幕，按 x 从小到大排序（groups 里是音符盒坐标，罐子在它上方一格）
        List<double[]> row = new ArrayList<>();
        for (BlockPos notePos : groups) {
            BlockPos pos = notePos.above();
            BlockState state = mc.level.getBlockState(pos);
            if (!(mc.level.getBlockEntity(pos) instanceof PowderTankBlockEntity be)) {
                continue;
            }
            Direction facing = state.getValue(PowderTankBlock.FACING);
            for (int slot = firstSlot; slot <= firstSlot + 1; slot++) {
                if (!be.tanks[slot].present) {
                    continue;
                }
                double[] offset = slotOffset(facing, slot);
                Vec3 center = new Vec3(pos.getX() + 0.5D + offset[0],
                        pos.getY() + 0.5D, pos.getZ() + 0.5D + offset[1]);
                double[] p = project(center, from, look, up, left, tanHalfFov, aspect);
                if (p != null) {
                    row.add(new double[]{p[0], pos.getX(), pos.getY(), pos.getZ(), slot});
                }
            }
        }
        row.sort(Comparator.comparingDouble(a -> a[0]));
        for (double[] f : row) {
            result.add(new Target(new BlockPos((int) f[1], (int) f[2], (int) f[3]), (int) f[4]));
        }
        return result;
    }

    /** 音符盒上方是装满四罐的堆叠粉罐 */
    private static boolean isReadyGroup(Level level, BlockPos notePos) {
        if (!(level.getBlockState(notePos).getBlock() instanceof NoteBlock)) {
            return false;
        }
        BlockPos pos = notePos.above();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof PowderTankBlock) || !state.getValue(PowderTankBlock.STACKED)) {
            return false;
        }
        return level.getBlockEntity(pos) instanceof PowderTankBlockEntity be && be.firstEmptySlot() < 0;
    }

    private void playTarget(Target target) {
        if (target != null && !target.equals(this.lastTarget)) {
            PacketDistributor.sendToServer(new PowderNoteMessage(target.pos(), target.slot()));
        }
        this.lastTarget = target;
    }

    /**
     * 按屏幕距离选罐子，而不是看射线撞到碰撞箱的哪一面：
     * 视角越靠边射线越斜，容易先撞到方块侧面或相邻方块，导致后排罐位选不中。
     * 这里把附近每组四罐的中心投到屏幕上，取离鼠标最近且在可视范围内的那个。
     */
    private Target pickTarget(double mouseX, double mouseY) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return null;
        }
        Camera camera = mc.gameRenderer.getMainCamera();
        float partialTick = mc.getTimer().getGameTimeDeltaPartialTick(true);
        double fov = ClientHooks.getFieldOfView(mc.gameRenderer, camera, partialTick,
                mc.options.fov().get(), true);
        double tanHalfFov = Math.tan(Math.toRadians(fov) * 0.5D);
        double aspect = (double) mc.getWindow().getWidth() / (double) mc.getWindow().getHeight();
        Vec3 look = toVec3(camera.getLookVector());
        Vec3 up = toVec3(camera.getUpVector());
        Vec3 left = toVec3(camera.getLeftVector());
        Vec3 from = camera.getPosition();

        Target best = null;
        double bestDist = Double.MAX_VALUE;
        int cx = Mth.floor(from.x);
        int cy = Mth.floor(from.y);
        int cz = Mth.floor(from.z);
        BlockPos min = new BlockPos(cx - 12, cy - 8, cz - 12);
        BlockPos max = new BlockPos(cx + 12, cy + 8, cz + 12);
        for (BlockPos notePos : BlockPos.betweenClosed(min, max)) {
            if (!(mc.level.getBlockState(notePos).getBlock() instanceof NoteBlock)) {
                continue;
            }
            BlockPos pos = notePos.above();
            BlockState state = mc.level.getBlockState(pos);
            if (!(state.getBlock() instanceof PowderTankBlock) || !state.getValue(PowderTankBlock.STACKED)) {
                continue;
            }
            if (!(mc.level.getBlockEntity(pos) instanceof PowderTankBlockEntity be) || be.firstEmptySlot() >= 0) {
                continue;
            }

            Direction facing = state.getValue(PowderTankBlock.FACING);
            double[][] screen = new double[4][];
            for (int slot = 0; slot < 4; slot++) {
                if (!be.tanks[slot].present) {
                    continue;
                }
                double[] offset = slotOffset(facing, slot);
                Vec3 center = new Vec3(pos.getX() + 0.5D + offset[0],
                        pos.getY() + 0.5D, pos.getZ() + 0.5D + offset[1]);
                double[] p = project(center, from, look, up, left, tanHalfFov, aspect);
                if (p != null && isVisible(mc.level, from, center, pos, mc.player)) {
                    screen[slot] = p;
                }
            }

            for (int slot = 0; slot < 4; slot++) {
                if (screen[slot] == null || screen[slot ^ 1] == null || screen[slot ^ 2] == null) {
                    continue;
                }
                double spacing = Math.min(
                        Math.hypot(screen[slot][0] - screen[slot ^ 1][0], screen[slot][1] - screen[slot ^ 1][1]),
                        Math.hypot(screen[slot][0] - screen[slot ^ 2][0], screen[slot][1] - screen[slot ^ 2][1]));
                double radius = Math.min(72.0D, Math.max(24.0D, spacing * 0.8D));
                double dist = Math.hypot(mouseX - screen[slot][0], mouseY - screen[slot][1]);
                if (dist <= radius && dist < bestDist) {
                    bestDist = dist;
                    best = new Target(pos, slot);
                }
            }
        }
        return best;
    }

    /** 与 PowderTankRenderer 一致的四角世界偏移（已按 FACING 旋转） */
    private static double[] slotOffset(Direction facing, int slot) {
        double lx = -0.25D + (slot & 1) * 0.5D;
        double lz = -0.25D + (slot >> 1) * 0.5D;
        return switch (facing) {
            case SOUTH -> new double[]{-lx, -lz};
            case WEST -> new double[]{lz, -lx};
            case EAST -> new double[]{-lz, lx};
            default -> new double[]{lx, lz};
        };
    }

    /** 世界坐标投影到 GUI 像素坐标；在镜头背后返回 null */
    private double[] project(Vec3 world, Vec3 camPos, Vec3 look, Vec3 up, Vec3 left,
                             double tanHalfFov, double aspect) {
        Vec3 rel = world.subtract(camPos);
        double depth = rel.dot(look);
        if (depth <= 0.1D) {
            return null;
        }
        double ndcX = -rel.dot(left) / (depth * tanHalfFov * aspect);
        double ndcY = rel.dot(up) / (depth * tanHalfFov);
        return new double[]{(ndcX + 1.0D) * 0.5D * this.width, (1.0D - ndcY) * 0.5D * this.height};
    }

    /** 排除被墙或其他方块挡住的罐子（撞到自身方块的碰撞轮廓即视为可见） */
    private static boolean isVisible(Level level, Vec3 from, Vec3 to, BlockPos pos, Player player) {
        BlockHitResult hit = level.clip(new ClipContext(from, to,
                ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        return hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(pos);
    }

    private static Vec3 toVec3(Vector3f v) {
        return new Vec3(v.x, v.y, v.z);
    }
}
