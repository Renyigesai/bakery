package com.renyigesai.bakeries.common.items;

import com.renyigesai.bakeries.BakeriesMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.block.Block;

public class LongEggTartItem extends RepeatEatItem {

    public LongEggTartItem(Block block, Properties properties, int eatCount, boolean effectTooltip, boolean canDrink) {
        super(block, properties.attributes(createAttributes()), eatCount, effectTooltip, canDrink);
    }

    public static ItemAttributeModifiers createAttributes() {
        return ItemAttributeModifiers.builder()
                .add(Attributes.BLOCK_INTERACTION_RANGE, new AttributeModifier(ResourceLocation.fromNamespaceAndPath(BakeriesMod.MODID, "long_egg_tart_reach"), 3.0D, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.OFFHAND)
                .build();
    }
}
