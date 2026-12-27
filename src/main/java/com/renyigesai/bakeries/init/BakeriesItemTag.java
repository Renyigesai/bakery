package com.renyigesai.bakeries.init;

import com.renyigesai.bakeries.BakeriesMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class BakeriesItemTag {

    public static final TagKey<Item> FLOUR = create("flour");
    public static final TagKey<Item> BREAD_KNIFE = create("bread_knife");
    public static final TagKey<Item> UPRIGHT_ON_OVEN = create("upright_on_oven");
    public static final TagKey<Item> NOT_CAKE_ROLL_INGREDIENTS = create("not_cake_roll_ingredients");
    public static final TagKey<Item> NOT_PIZZA_INGREDIENTS = create("not_pizza_ingredients");
    public static final TagKey<Item> NOT_CAKE_BOX_INGREDIENTS = create("not_cake_box_ingredients");

    // 复用 Forge 通用物品标签常量，避免在热路径中动态创建 TagKey
    public static final TagKey<Item> FORGE_TOOLS_KNIVES = createForge("tools/knives");
    public static final TagKey<Item> FORGE_SALT = createForge("salt");
    public static final TagKey<Item> FORGE_COFFEE_GROUNDS = createForge("coffee_grounds");
    public static final TagKey<Item> FORGE_CROPS_TOMATO = createForge("crops/tomato");
    public static final TagKey<Item> FORGE_CHEESE = createForge("cheese");
    public static final TagKey<Item> FORGE_FLOUR = createForge("flour");

    private static TagKey<Item> create(String name) {
        return ItemTags.create(BakeriesMod.prefix(name));
    }

    private static TagKey<Item> createForge(String name) {
        return ItemTags.create(new ResourceLocation("forge", name));
    }

}
