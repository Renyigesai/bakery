package com.renyigesai.bakeries.client.screen;

import com.renyigesai.bakeries.block.powder_tank.PowderTankBlock;
import com.renyigesai.bakeries.block.powder_tank.PowderTankBlockEntity;
import com.renyigesai.bakeries.network.Messages;
import com.renyigesai.bakeries.network.PowderNoteMessage;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.ForgeHooksClient;
import org.joml.Vector3f;

/**
 * 透明琴键界面：不画任何贴图，直接透出游戏画面。
 * 左键点击屏幕 -> 把鼠标屏幕坐标反投影成世界射线 -> 命中音符盒上的罐子堆得到罐子的世界坐标与罐位 -> 发到服务端奏乐。
 * 右键或 ESC 关闭。
 */
public class PowderNoteScreen extends Screen {

    public PowderNoteScreen() {
        super(Component.translatable("gui.bakeries.powder_note.tip"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics) {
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
            return this.playAt(mouseX, mouseY) || super.mouseClicked(mouseX, mouseY, button);
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean playAt(double mouseX, double mouseY) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return false;
        }
        Camera camera = mc.gameRenderer.getMainCamera();
        float partialTick = mc.getPartialTick();
        double fov = ForgeHooksClient.getFieldOfView(mc.gameRenderer, camera, partialTick,
                mc.options.fov().get(), true);
        double ndcX = mouseX / this.width * 2.0D - 1.0D;
        double ndcY = 1.0D - mouseY / this.height * 2.0D;
        double tanHalfFov = Math.tan(Math.toRadians(fov) * 0.5D);
        double aspect = (double) mc.getWindow().getWidth() / (double) mc.getWindow().getHeight();
        Vec3 look = toVec3(camera.getLookVector());
        Vec3 up = toVec3(camera.getUpVector());
        Vec3 left = toVec3(camera.getLeftVector());
        Vec3 dir = look
                .add(left.scale(-ndcX * tanHalfFov * aspect))
                .add(up.scale(ndcY * tanHalfFov))
                .normalize();
        Vec3 from = camera.getPosition();
        Vec3 to = from.add(dir.scale(64.0D));
        BlockHitResult hit = mc.level.clip(new ClipContext(from, to,
                ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player));
        if (hit.getType() != HitResult.Type.BLOCK) {
            return false;
        }
        BlockPos pos = hit.getBlockPos();
        BlockState state = mc.level.getBlockState(pos);
        if (state.getBlock() instanceof NoteBlock) {
            pos = pos.above();
            state = mc.level.getBlockState(pos);
        }
        if (!(state.getBlock() instanceof PowderTankBlock) || !state.getValue(PowderTankBlock.STACKED)) {
            return false;
        }
        if (!(mc.level.getBlockEntity(pos) instanceof PowderTankBlockEntity be) || be.firstEmptySlot() >= 0) {
            return false;
        }
        if (!(mc.level.getBlockState(pos.below()).getBlock() instanceof NoteBlock)) {
            return false;
        }
        int slot = PowderTankBlock.slotFromLocation(pos, state.getValue(PowderTankBlock.FACING),
                hit.getLocation().x, hit.getLocation().z);
        if (!be.tanks[slot].present) {
            return false;
        }
        Messages.sendToServer(new PowderNoteMessage(pos, slot));
        return true;
    }

    private static Vec3 toVec3(Vector3f v) {
        return new Vec3(v.x, v.y, v.z);
    }
}
