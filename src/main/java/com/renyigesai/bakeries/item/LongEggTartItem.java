package com.renyigesai.bakeries.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraftforge.common.ForgeMod;

import java.util.UUID;

public class LongEggTartItem extends RepeatEatItem{
    private static final UUID MAINHAND_REACH_UUID = UUID.fromString("6b4fb0ef-ece9-4e63-a861-aba5d815cc02");
    public LongEggTartItem(Block block, IntegerProperty integerProperty, Properties pProperties, int eatCountMax, boolean effectTooltip, boolean customField) {
        super(block, integerProperty, pProperties, eatCountMax, effectTooltip, customField);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot equipmentSlot) {
        if (equipmentSlot == EquipmentSlot.OFFHAND) {
            ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
            builder.putAll(super.getDefaultAttributeModifiers(EquipmentSlot.MAINHAND));
            builder.put(ForgeMod.BLOCK_REACH.get(), new AttributeModifier(MAINHAND_REACH_UUID, "Tool modifier", 3f, AttributeModifier.Operation.ADDITION));
            return builder.build();
        }
        return super.getDefaultAttributeModifiers(equipmentSlot);
    }
}
