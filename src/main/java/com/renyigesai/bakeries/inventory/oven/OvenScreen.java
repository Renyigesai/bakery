package com.renyigesai.bakeries.inventory.oven;

import com.renyigesai.bakeries.BakeriesMod;
import com.renyigesai.bakeries.api.MouseFix;
import com.renyigesai.bakeries.block.oven.OvenBlockEntity;
import com.renyigesai.bakeries.network.SwitchButtonMessage;
import com.renyigesai.bakeries.network.Messages;
import com.renyigesai.bakeries.network.OvenButtonMessage;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@OnlyIn(Dist.CLIENT)
public class OvenScreen extends AbstractContainerScreen<OvenMenu> {
    private final static HashMap<String, String> textstate = new HashMap<>();
    private final BlockEntity boundBlockEntity;
    private final int x, y, z;
    private final Player player;
    public OvenScreen(OvenMenu container, Inventory inventory, Component text) {
        super(container, inventory, text);
        Level world = container.world;
        this.player = container.entity;
        this.boundBlockEntity = container.boundBlockEntity;
        this.x = container.x;
        this.y = container.y;
        this.z = container.z;
        this.imageWidth = 176;//设置GUI宽度
        this.imageHeight = 166;//设置GUI高度
        this.titleLabelX = 6;
        this.titleLabelY = 4;// GUI标题高度
    }
    private static final ResourceLocation TEXTURE = new ResourceLocation(BakeriesMod.MODID,"textures/gui/oven_gui.png");

    @Override
    public void render(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        this.renderBackground(pGuiGraphics);
        super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
        this.renderTooltip(pGuiGraphics, pMouseX, pMouseY);
        int x = this.leftPos;
        int y = this.topPos;
        if (pMouseX >= x + 125 && pMouseX <= x + 132 && pMouseY >= y + 20 && pMouseY <= y + 66){
            if (boundBlockEntity instanceof OvenBlockEntity oven) {
                renderTemperatureTooltip(pGuiGraphics, pMouseX, pMouseY,oven);
            }
        }
    }

    @Override
    protected void renderBg(GuiGraphics pGuiGraphics, float pPartialTick, int pMouseX, int pMouseY) {
        pGuiGraphics.pose().pushPose();
        pGuiGraphics.blit(TEXTURE, this.leftPos, this.topPos,this.imageWidth,this.imageHeight, 0,0,this.imageWidth, this.imageHeight, 256, 256);

        int progressH = (int) (38 * ((float)this.menu.data.get(0) / 500.0f));
        pGuiGraphics.blit(TEXTURE,this.leftPos + 128, this.topPos + (61 - progressH),20, 166,2,progressH, 256, 256);
        pGuiGraphics.blit(TEXTURE,this.leftPos + 128, this.topPos + 23,22, 166,2,38, 256, 256);

        pGuiGraphics.blit(TEXTURE, this.leftPos + 53, this.topPos + 40, 0, 181, this.menu.data.get(1), 2, 256, 256);

        pGuiGraphics.blit(TEXTURE, this.leftPos + 71, this.topPos + 40, 0, 181, this.menu.data.get(2), 2, 256, 256);

        pGuiGraphics.blit(TEXTURE, this.leftPos + 89, this.topPos + 40, 0, 181, this.menu.data.get(3), 2, 256, 256);

        pGuiGraphics.blit(TEXTURE, this.leftPos + 53, this.topPos + 70, 0, 181, this.menu.data.get(4), 2, 256, 256);

        pGuiGraphics.blit(TEXTURE, this.leftPos + 71, this.topPos + 70, 0, 181, this.menu.data.get(5), 2, 256, 256);

        pGuiGraphics.blit(TEXTURE, this.leftPos + 89, this.topPos + 70, 0, 181, this.menu.data.get(6), 2, 256, 256);
        pGuiGraphics.pose().popPose();
    }

    @Override
    public boolean mouseScrolled(double pMouseX, double pMouseY, double pDelta) {
        int x = this.leftPos;
        int y = this.topPos;
        // 滚轮调温热区与温度条渲染范围保持一致（y + 20 至 y + 66）
        if (pMouseX >= x + 125 && pMouseX <= x + 132 && pMouseY >= y + 20 && pMouseY <= y + 66){
            if (pDelta == 0.0D) {
                return true;
            }
            // 滚轮增量不一定是 ±1（灵敏度、触控板、平滑滚动都会给出小数或大于 1 的值），只按正负判断方向
            boolean add = pDelta > 0.0D;
            Messages.sendToServer(new OvenButtonMessage(add ? OvenButtonMessage.ADD : OvenButtonMessage.SUBTRACT, this.x, this.y, this.z, Screen.hasShiftDown() ? 1 : 10, textstate));
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_HAT, 2.0F));
            return true;
        }
        return super.mouseScrolled(pMouseX, pMouseY, pDelta);
    }

    @Override
    public void init() {

        super.init();

        ImageButton imagebutton_add = new ImageButton(this.leftPos + 123, this.topPos + 69, 5, 6, 0, 166, 6, TEXTURE, 256, 256, e -> {
            if (boundBlockEntity instanceof OvenBlockEntity) {
                Messages.sendToServer(new OvenButtonMessage(OvenButtonMessage.ADD, x, y, z, 1, textstate));
            }
        });
        this.addRenderableWidget(imagebutton_add);

        ImageButton imagebutton_sub = new ImageButton(this.leftPos + 130, this.topPos + 69, 5, 6, 5, 166, 6, TEXTURE, 256, 256, e -> {
            if (boundBlockEntity instanceof OvenBlockEntity) {
                Messages.sendToServer(new OvenButtonMessage(OvenButtonMessage.SUBTRACT, x, y, z,1, textstate));
            }
        });
        this.addRenderableWidget(imagebutton_sub);

        for (int i = 0; i < 3; i++) {
            int finalI = i;
            ImageButton button = new ImageButton(this.leftPos + i * 17, this.topPos - 17, 18, 18, 0, 0, 1, new ResourceLocation(BakeriesMod.MODID, "textures/gui/switch_button_" + (i + 1) + ".png"), 18, 18, e -> {
                if (!(boundBlockEntity instanceof OvenBlockEntity && finalI == 2)) {
                    MouseFix.mouseSaved();
                    Messages.sendToServer(new SwitchButtonMessage(finalI,x,y,z));
                }
            });
            this.addRenderableWidget(button);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY) {
        pGuiGraphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 4210752, false);
    }

    protected void renderTemperatureTooltip(GuiGraphics gui, int mouseX, int mouseY, OvenBlockEntity oven) {
        if (this.minecraft != null && this.minecraft.player != null && this.menu.getCarried().isEmpty()) {
            List<Component> tooltip = new ArrayList<>();
            String string = Component.translatable("gui.bakeries.oven.temperature").getString();
            tooltip.add(Component.translatable(string).withStyle(ChatFormatting.BLUE));
            tooltip.add(Component.literal(this.getMenu().data.get(0) + "°C").withStyle(ChatFormatting.WHITE));
            tooltip.add(Component.translatable("gui.bakeries.rolling").withStyle(ChatFormatting.DARK_GRAY));
            gui.renderComponentTooltip(font, tooltip, mouseX,mouseY);
        }
    }
}
