package com.renyigesai.bakeries.common.event;

import com.renyigesai.bakeries.common.client.particle.PowderParticle;
import com.renyigesai.bakeries.common.client.particle.TomatoSauceParticle;
import com.renyigesai.bakeries.common.init.BakeriesParticleTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

@EventBusSubscriber(bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class BakeriesParticles {
    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(BakeriesParticleTypes.TOMATO_SAUCE.get(), TomatoSauceParticle::provider);
        event.registerSpriteSet(BakeriesParticleTypes.POWDER.get(), PowderParticle.Provider::new);
    }
}
