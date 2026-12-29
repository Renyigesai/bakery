package com.renyigesai.bakeries.particle;

import com.renyigesai.bakeries.init.BakeriesParticleTypes;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;

/** 粉罐粒子参数：只携带粉类色码（0xRRGGBB），由服务端随粒子包发给客户端。 */
public record PowderParticleOptions(int color) implements ParticleOptions {

    public static final Deserializer<PowderParticleOptions> DESERIALIZER = new Deserializer<>() {
        @Override
        public PowderParticleOptions fromCommand(ParticleType<PowderParticleOptions> type, StringReader reader) throws CommandSyntaxException {
            return new PowderParticleOptions(0xFFFFFF);
        }

        @Override
        public PowderParticleOptions fromNetwork(ParticleType<PowderParticleOptions> type, FriendlyByteBuf buf) {
            return new PowderParticleOptions(buf.readInt());
        }
    };

    @Override
    public ParticleType<?> getType() {
        return BakeriesParticleTypes.POWDER.get();
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buf) {
        buf.writeInt(this.color);
    }

    @Override
    public String writeToString() {
        return "bakeries:powder " + Integer.toHexString(this.color);
    }
}
