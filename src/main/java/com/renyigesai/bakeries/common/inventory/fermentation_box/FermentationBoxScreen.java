package com.renyigesai.bakeries.common.inventory.fermentation_box;

import com.renyigesai.bakeries.BakeriesMod;
import com.renyigesai.bakeries.common.blocks.fermentation_box.FermentationBoxBlockEntity;
import com.renyigesai.bakeries.common.network.to_server.FermentationBoxMessage;
import net.createmod.catnip.platform.NeoForgeNetworkHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class FermentationBoxScreen extends AbstractContainerScreen<FermentationBoxMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(BakeriesMod.MODID, "textures/gui/fermentation_box_gui.png");
    public final BlockEntity blockEntity;
    public FermentationBoxScreen(FermentationBoxMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
        super(pMenu, pPlayerInventory, pTitle);
        this.imageWidth = 176; // GUI 宽度
        this.imageHeight = 166; // GUI 高度
        this.titleLabelY = 4;// GUI标题高度
        this.blockEntity = menu.getBlockEntity();
    }

    @Override
    public void render(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        this.renderBackground(pGuiGraphics,pMouseX,pMouseY,pPartialTick);
        super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
        this.renderTooltip(pGuiGraphics, pMouseX, pMouseY);
        int x = this.leftPos;
        int y = this.topPos;
        // ★ 温度悬停检测：121~145 → 113~137，33~48 → 38~53
        if (pMouseX >= x + 113 && pMouseX <= x + 137 && pMouseY >= y + 38 && pMouseY <= y + 53){
            if (blockEntity instanceof FermentationBoxBlockEntity box) {
                renderTemperatureTooltip(pGuiGraphics, pMouseX, pMouseY,box);
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int p_282681_, int p_283686_) {
        guiGraphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 4210752, false);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int x = this.leftPos;
        int y = this.topPos;
        // 滚轮检测区域与第二个一致（121~145, 33~48），无需改动
        if (mouseX >= x + 121 && mouseX <= x + 145 && mouseY >= y + 33 && mouseY <= y + 48){
            if (scrollY == 0.0D) {
                return true;
            }
            boolean add = scrollY > 0.0D;
            PacketDistributor.sendToServer(new FermentationBoxMessage(add ? "add" : "sub",blockEntity.getBlockPos(),Screen.hasShiftDown() ? 1 : 10));
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_HAT, 2.0F));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    protected void renderBg(GuiGraphics pGuiGraphics, float pPartialTick, int pMouseX, int pMouseY) {
        FermentationBoxBlockEntity boxBlock = menu.getBlockEntity();
        pGuiGraphics.pose().pushPose();
        pGuiGraphics.blit(TEXTURE, this.leftPos, this.topPos,this.imageWidth,this.imageHeight, 0,0,this.imageWidth, this.imageHeight, 256, 256);
        pGuiGraphics.blit(TEXTURE,this.leftPos + 128, this.topPos + 19,22, 166,2,38, 256, 256);
        // ★ 6 个进度条位置：53/71/89 + 36/66 → 45/63/81 + 41/71
        pGuiGraphics.blit(TEXTURE, this.leftPos + 45, this.topPos + 41, 0, 166, getProgressbarW(boxBlock,0), 2, 256, 256);
        pGuiGraphics.blit(TEXTURE, this.leftPos + 63, this.topPos + 41, 0, 166, getProgressbarW(boxBlock,1), 2, 256, 256);
        pGuiGraphics.blit(TEXTURE, this.leftPos + 81, this.topPos + 41, 0, 166, getProgressbarW(boxBlock,2), 2, 256, 256);
        pGuiGraphics.blit(TEXTURE, this.leftPos + 45, this.topPos + 71, 0, 166, getProgressbarW(boxBlock,3), 2, 256, 256);
        pGuiGraphics.blit(TEXTURE, this.leftPos + 63, this.topPos + 71, 0, 166, getProgressbarW(boxBlock,4), 2, 256, 256);
        pGuiGraphics.blit(TEXTURE, this.leftPos + 81, this.topPos + 71, 0, 166, getProgressbarW(boxBlock,5), 2, 256, 256);
        pGuiGraphics.pose().popPose();
    }

    public int getProgressbarW(FermentationBoxBlockEntity boxBlock, int slot) {
        int max = boxBlock.getFermentationMaxTime();
        if (max == 0){
            return 0;
        }
        int time = boxBlock.getFermentationTime()[slot];
        return (int) (14.0 * time / max);
    }

    protected void renderTemperatureTooltip(GuiGraphics gui, int mouseX, int mouseY, FermentationBoxBlockEntity box) {
        if (this.minecraft != null && this.minecraft.player != null && this.menu.getCarried().isEmpty()) {
            List<Component> tooltip = new ArrayList<>();
            tooltip.add(Component.translatable("container.bakeries.today_temperature",box.getTemperature() + "°c").withStyle(ChatFormatting.BLUE));
            tooltip.add(Component.literal(box.getFermentationMaxTime() + "tick").withStyle(ChatFormatting.WHITE));
            int min = Math.max(box.getPerfectTime() - 200, 430);
            tooltip.add(Component.translatable("container.bakeries.suggested_time",min,box.getPerfectTime() + 200).withStyle(ChatFormatting.DARK_GRAY));
            tooltip.add(Component.translatable("container.bakeries.rolling").withStyle(ChatFormatting.DARK_GRAY).withStyle(ChatFormatting.ITALIC));
            gui.renderComponentTooltip(font, tooltip, mouseX,mouseY);
        }
    }
}