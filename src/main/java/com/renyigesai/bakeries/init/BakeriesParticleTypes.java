package com.renyigesai.bakeries.init;

import com.mojang.serialization.Codec;
import com.renyigesai.bakeries.BakeriesMod;
import com.renyigesai.bakeries.particle.PowderParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class BakeriesParticleTypes {
    public static final DeferredRegister<ParticleType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, BakeriesMod.MODID);
    public static final RegistryObject<SimpleParticleType> TOMATO_SAUCE = REGISTRY.register("tomato_sauce", () -> new SimpleParticleType(false));
    public static final RegistryObject<ParticleType<PowderParticleOptions>> POWDER =
            REGISTRY.register("powder", () -> new ParticleType<PowderParticleOptions>(false, PowderParticleOptions.DESERIALIZER) {
                @Override
                public Codec<PowderParticleOptions> codec() {
                    return Codec.INT.xmap(PowderParticleOptions::new, PowderParticleOptions::color);
                }
            });
}
