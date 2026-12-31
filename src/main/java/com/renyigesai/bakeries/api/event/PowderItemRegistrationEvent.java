package com.renyigesai.bakeries.api.event;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.Event;

import java.util.HashMap;
import java.util.Map;

public class PowderItemRegistrationEvent extends Event {

    private final Map<Item, Integer> powders = new HashMap<>();
    private final Map<TagKey<Item>, Integer> tagPowders = new HashMap<>();

    public void register(Item item, int color) {
        powders.put(item, color);
    }

    public void register(String tag, int color) {
        tagPowders.put(TagKey.create(Registries.ITEM, ResourceLocation.parse(tag)), color);
    }

    public Map<Item, Integer> getPowders() {
        return powders;
    }

    public Map<TagKey<Item>, Integer> getTagPowders() {
        return tagPowders;
    }
}
