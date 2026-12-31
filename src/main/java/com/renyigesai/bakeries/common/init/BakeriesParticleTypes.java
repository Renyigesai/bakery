package com.renyigesai.bakeries.common.init;

import com.mojang.serialization.MapCodec;
import com.renyigesai.bakeries.BakeriesMod;
import com.renyigesai.bakeries.common.particle.PowderParticleOptions;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class BakeriesParticleTypes {
    public static final DeferredRegister<ParticleType<?>> REGISTRY = DeferredRegister.create(Registries.PARTICLE_TYPE, BakeriesMod.MODID);
    public static final Supplier<SimpleParticleType> TOMATO_SAUCE = REGISTRY.register("tomato_sauce", () -> new SimpleParticleType(false));
    public static final Supplier<ParticleType<PowderParticleOptions>> POWDER = REGISTRY.register("powder", () -> new ParticleType<PowderParticleOptions>(false) {
        @Override
        public MapCodec<PowderParticleOptions> codec() {
            return PowderParticleOptions.CODEC;
        }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, PowderParticleOptions> streamCodec() {
            return PowderParticleOptions.STREAM_CODEC;
        }
    });
}
