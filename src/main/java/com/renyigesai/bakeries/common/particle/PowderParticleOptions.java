package com.renyigesai.bakeries.common.particle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.renyigesai.bakeries.common.init.BakeriesParticleTypes;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record PowderParticleOptions(int color) implements ParticleOptions {

    public static final MapCodec<PowderParticleOptions> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.fieldOf("color").forGetter(PowderParticleOptions::color)
    ).apply(instance, PowderParticleOptions::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, PowderParticleOptions> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, PowderParticleOptions::color, PowderParticleOptions::new);

    @Override
    public ParticleType<?> getType() {
        return BakeriesParticleTypes.POWDER.get();
    }
}
