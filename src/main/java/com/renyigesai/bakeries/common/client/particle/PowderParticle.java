package com.renyigesai.bakeries.common.client.particle;

import com.renyigesai.bakeries.common.particle.PowderParticleOptions;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PowderParticle extends TextureSheetParticle {

    public static final int MIN_LIFETIME = 8;
    public static final int MAX_LIFETIME = 20;
    public static final double UPWARD_SPEED = 0.15D;
    public static final float SIZE = 0.075F;
    public static final float HORIZONTAL_SCALE = 1.0F;
    public static final float VERTICAL_SCALE = 0.6F;
    public static final double HORIZONTAL_JITTER = 0.035D;
    public static final int FRAME_COUNT = 6;
    public static final int FRAME_INTERVAL_MIN = 3;
    public static final int FRAME_INTERVAL_MAX = 5;
    public static final float GRAVITY_DECAY = 0.88F;
    public static final float FRICTION_DECAY = 0.92F;

    private final SpriteSet sprites;
    private final int startFrame;
    private final int frameInterval;

    public static class Provider implements ParticleProvider<PowderParticleOptions> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(PowderParticleOptions type, ClientLevel level, double x, double y, double z,
                                       double vx, double vy, double vz) {
            return new PowderParticle(level, x, y, z, vx, vy, vz, this.sprites, type.color());
        }
    }

    protected PowderParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz,
                             SpriteSet sprites, int color) {
        super(level, x, y, z, 0.0D, 0.0D, 0.0D);
        this.sprites = sprites;
        this.friction = 0.96F;
        this.gravity = 0.5F;
        this.speedUpWhenYMotionIsBlocked = true;
        this.hasPhysics = false;
        this.xd = vx * HORIZONTAL_SCALE + (level.random.nextDouble() * 2.0D - 1.0D) * HORIZONTAL_JITTER;
        this.yd = vy * VERTICAL_SCALE + UPWARD_SPEED;
        this.zd = vz * HORIZONTAL_SCALE + (level.random.nextDouble() * 2.0D - 1.0D) * HORIZONTAL_JITTER;
        float offset = level.random.nextFloat() * 0.2F;
        this.setColor(Mth.clamp(FastColor.ARGB32.red(color) / 255.0F - offset, 0.0F, 1.0F),
                Mth.clamp(FastColor.ARGB32.green(color) / 255.0F - offset, 0.0F, 1.0F),
                Mth.clamp(FastColor.ARGB32.blue(color) / 255.0F - offset, 0.0F, 1.0F));
        this.quadSize = SIZE;
        this.lifetime = MIN_LIFETIME + level.random.nextInt(MAX_LIFETIME - MIN_LIFETIME + 1);
        this.startFrame = level.random.nextInt(FRAME_COUNT);
        this.frameInterval = FRAME_INTERVAL_MIN + level.random.nextInt(FRAME_INTERVAL_MAX - FRAME_INTERVAL_MIN + 1);
        this.setSprite(sprites.get(this.startFrame, FRAME_COUNT - 1));
    }

    @Override
    public float getQuadSize(float partialTicks) {
        return this.quadSize * Mth.clamp(((float) this.age + partialTicks) / (float) this.lifetime * 32.0F, 0.0F, 1.0F);
    }

    @Override
    public void tick() {
        this.gravity = GRAVITY_DECAY * this.gravity;
        this.friction = FRICTION_DECAY * this.friction;
        super.tick();
        int frame = (this.startFrame + this.age / this.frameInterval) % FRAME_COUNT;
        this.setSprite(this.sprites.get(frame, FRAME_COUNT - 1));
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
