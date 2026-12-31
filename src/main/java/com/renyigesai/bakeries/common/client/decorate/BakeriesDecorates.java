package com.renyigesai.bakeries.common.client.decorate;

import com.renyigesai.bakeries.BakeriesMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.HashMap;
import java.util.Map;

public class BakeriesDecorates {

    private static final Map<Item, IDecorate> MAP = new HashMap<>();
    private static final Map<String, IDecorate> BY_NAME = new HashMap<>();

    public static void register(Item item, IDecorate iDecorate) {
        MAP.put(item, iDecorate);
        BY_NAME.put(iDecorate.getName().toString(), iDecorate);
    }

    public static Map<Item, IDecorate> map() {
        return MAP;
    }

    public static IDecorate getByName(String name) {
        return BY_NAME.get(name);
    }

    public static class Type {
        public static final ResourceLocation OVEN = ResourceLocation.fromNamespaceAndPath(BakeriesMod.MODID, "oven");
    }
}
