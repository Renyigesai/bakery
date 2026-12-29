package com.renyigesai.bakeries.api.event;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.Event;

import java.util.HashMap;
import java.util.Map;

/**
 * 粉类物品注册事件。
 * 监听此事件并调用 {@link #register(Item, int)} 或 {@link #register(String, int)} 即可把物品/标签登记为可装入粉罐的粉类，并指定其染色色码。
 */
public class PowderItemRegistrationEvent extends Event {

    private final Map<Item, Integer> powders = new HashMap<>();
    private final Map<TagKey<Item>, Integer> tagPowders = new HashMap<>();

    /**
     * @param item  粉类物品
     * @param color 0xRRGGBB 颜色，渲染时与黑白粉层纹理相乘
     */
    public void register(Item item, int color) {
        powders.put(item, color);
    }

    /**
     * 按物品标签登记：标签内的所有物品都视为该颜色的粉类（物品单独登记优先于标签）。
     * 示例：{@code register("forge:flour", 0xF5EBE9)}
     *
     * @param tag   物品标签 id，如 "forge:flour"
     * @param color 0xRRGGBB 颜色
     */
    public void register(String tag, int color) {
        tagPowders.put(TagKey.create(Registries.ITEM, new ResourceLocation(tag)), color);
    }

    public Map<Item, Integer> getPowders() {
        return powders;
    }

    public Map<TagKey<Item>, Integer> getTagPowders() {
        return tagPowders;
    }
}
