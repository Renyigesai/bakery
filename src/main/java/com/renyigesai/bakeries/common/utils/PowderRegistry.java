package com.renyigesai.bakeries.common.utils;

import com.renyigesai.bakeries.BakeriesMod;
import com.renyigesai.bakeries.api.event.PowderItemRegistrationEvent;
import com.renyigesai.bakeries.common.init.BakeriesItems;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.HashMap;
import java.util.Map;

@EventBusSubscriber(modid = BakeriesMod.MODID, bus = EventBusSubscriber.Bus.MOD)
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
            powderEvent.register(BakeriesItems.FLOUR.get(), 0xF5EBE9);
            powderEvent.register(BakeriesItems.WHOLE_WHEAT_FLOUR.get(), 0xCCB8AD);
            powderEvent.register(BakeriesItems.MATCHA_POWDER.get(), 0x5BAB1D);
            powderEvent.register(BakeriesItems.COCOA_POWDER.get(), 0x5D2C26);
            powderEvent.register(BakeriesItems.GROUND_COFFEE.get(), 0x472C22);
            powderEvent.register("c:matcha", 0x5BAB1D);
            powderEvent.register("c:coffee_grounds", 0x472C22);
            powderEvent.register("c:flours/wheat", 0xCCB8AD);
            powderEvent.register("c:flours", 0xF5EBE9);
            NeoForge.EVENT_BUS.post(powderEvent);
            COLORS.putAll(powderEvent.getPowders());
            TAG_COLORS.putAll(powderEvent.getTagPowders());
        });
    }
}
