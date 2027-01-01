package com.renyigesai.bakeries.compat.patchouli;

import com.renyigesai.bakeries.BakeriesMod;
import com.renyigesai.bakeries.util.ItemUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * 帕秋莉手册（Patchouli）联动代理类。
 * 通过注册表与 NBT 软联动构造手册物品，避免对可选运行时依赖 Patchouli 的编译期强绑定。
 */
public class PatchouliCompat {
    private static final ResourceLocation GUIDE_BOOK_ITEM_ID = new ResourceLocation("patchouli", "guide_book");
    private static final ResourceLocation BAKING_GUIDE_ID = new ResourceLocation(BakeriesMod.MODID, "baking_guide");
    private static final String BOOK_NBT_KEY = "patchouli:book";

    /**
     * 构造带有 bakeries:baking_guide 标签的帕秋莉手册物品堆；若未注册 guide_book 物品则返回空物品堆。
     */
    public static ItemStack createBakingGuideStack() {
        Item guideBook = ForgeRegistries.ITEMS.getValue(GUIDE_BOOK_ITEM_ID);
        if (guideBook == null || guideBook == Items.AIR) {
            return ItemStack.EMPTY;
        }
        ItemStack bookStack = new ItemStack(guideBook);
        bookStack.getOrCreateTag().putString(BOOK_NBT_KEY, BAKING_GUIDE_ID.toString());
        return bookStack;
    }

    /**
     * 向玩家发放带有 bakeries:baking_guide 标签的烘焙指南手册（仅在服务端执行）。
     */
    public static void giveBakingGuide(Player player) {
        if (player == null || player.level().isClientSide()) {
            return;
        }
        ItemStack bookStack = createBakingGuideStack();
        if (!bookStack.isEmpty()) {
            ItemUtils.givePlayerItem(player, bookStack);
        }
    }
}
