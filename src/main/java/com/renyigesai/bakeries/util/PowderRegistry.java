package com.renyigesai.bakeries.util;

import com.renyigesai.bakeries.BakeriesMod;
import com.renyigesai.bakeries.api.event.PowderItemRegistrationEvent;
import com.renyigesai.bakeries.init.BakeriesItems;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * 粉类物品注册表：维护 "物品 / 标签 -> 颜色" 的映射。
 */
@Mod.EventBusSubscriber(modid = BakeriesMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class PowderRegistry {

    private static final Map<Item, Integer> COLORS = new HashMap<>();
    private static final Map<TagKey<Item>, Integer> TAG_COLORS = new HashMap<>();

    public static boolean isPowder(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (COLORS.containsKey(stack.getItem())) {
            return true;
        }
        // 标签内容要等数据包加载后才确定，所以在这里按物品当前所属标签判断
        for (TagKey<Item> tag : TAG_COLORS.keySet()) {
            if (stack.is(tag)) {
                return true;
            }
        }
        return false;
    }

    public static int getColor(ItemStack stack) {
        Integer color = COLORS.get(stack.getItem());
        if (color != null) {
            return color;
        }
        for (Map.Entry<TagKey<Item>, Integer> entry : TAG_COLORS.entrySet()) {
            if (stack.is(entry.getKey())) {
                return entry.getValue();
            }
        }
        return 0xFFFFFF;
    }

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            PowderItemRegistrationEvent powderEvent = new PowderItemRegistrationEvent();
            // 内置粉类，色码为占位值，后续按需调整
            powderEvent.register(BakeriesItems.FLOUR.get(), 0xF5EBE9);
            powderEvent.register(BakeriesItems.WHOLE_WHEAT_FLOUR.get(), 0xCCB8AD);
            powderEvent.register(BakeriesItems.MATCHA_POWDER.get(), 0x5BAB1D);
            powderEvent.register(BakeriesItems.COCOA_POWDER.get(), 0x5D2C26);
            powderEvent.register(BakeriesItems.GROUND_COFFEE.get(), 0x472C22);
            // 同类物品按标签登记：其他模组加入这些标签的对应物品也能当作粉类装入
            powderEvent.register("forge:matcha", 0x5BAB1D);
            powderEvent.register("forge:coffee_grounds", 0x472C22);
            powderEvent.register("forge:flour/wheat", 0xCCB8AD);
            powderEvent.register("forge:flour", 0xF5EBE9);
            MinecraftForge.EVENT_BUS.post(powderEvent);
            COLORS.putAll(powderEvent.getPowders());
            TAG_COLORS.putAll(powderEvent.getTagPowders());
        });
    }
}
