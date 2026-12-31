package com.renyigesai.bakeries.api.event;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.Event;

public class MaceHurtEvent extends Event {

    public final ItemStack stack;
    public final LivingEntity target;
    public final LivingEntity attacker;

    public MaceHurtEvent(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        this.stack = stack;
        this.target = target;
        this.attacker = attacker;
    }
}
