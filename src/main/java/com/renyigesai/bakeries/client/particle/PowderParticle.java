package com.renyigesai.bakeries.client.particle;

import com.renyigesai.bakeries.particle.PowderParticleOptions;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** 放入粉类时从罐口喷出的粉尘粒子，运动与寿命算法仿原版 DUST_PLUME（BaseAshSmokeParticle / DustPlumeParticle）。 */
@OnlyIn(Dist.CLIENT)
public class PowderParticle extends TextureSheetParticle {

    /** 寿命范围（tick）：每个粒子在 MIN~MAX 间随机，寿命到直接消失，约 0.4~1 秒 */
    public static final int MIN_LIFETIME = 8;
    public static final int MAX_LIFETIME = 20;
    /** 向上喷射初速 */
    public static final double UPWARD_SPEED = 0.15D;
    /** 粒子基础尺寸 */
    public static final float SIZE = 0.075F;
    /** 传入初速的缩放系数（水平 / 竖直） */
    public static final float HORIZONTAL_SCALE = 1.0F;
    public static final float VERTICAL_SCALE = 0.6F;
    /** 每个粒子额外随机水平散开初速的半幅（±该值），让粒子扇形散开 */
    public static final double HORIZONTAL_JITTER = 0.035D;
    /** 动态纹理总帧数与每帧停留 tick 范围（随机起始帧 + 随机播放速度，避免所有粒子同步播帧） */
    public static final int FRAME_COUNT = 6;
    public static final int FRAME_INTERVAL_MIN = 3;
    public static final int FRAME_INTERVAL_MAX = 5;
    /** 每 tick 重力与阻力的衰减倍率（DustPlumeParticle 写法：越喷越慢、越落越轻） */
    public static final float GRAVITY_DECAY = 0.88F;
    public static final float FRICTION_DECAY = 0.92F;

    private final SpriteSet sprites;
    /** 随机起始帧与每帧停留 tick 数：各粒子从不同帧起步、节奏也不同 */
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
        // 仿 DustPlumeParticle：每个粒子亮度略有差异，颜色仍为粉类色码
        float offset = level.random.nextFloat() * 0.2F;
        this.setColor(Mth.clamp(FastColor.ARGB32.red(color) / 255.0F - offset, 0.0F, 1.0F),
                Mth.clamp(FastColor.ARGB32.green(color) / 255.0F - offset, 0.0F, 1.0F),
                Mth.clamp(FastColor.ARGB32.blue(color) / 255.0F - offset, 0.0F, 1.0F));
        this.quadSize = SIZE;
        this.lifetime = MIN_LIFETIME + level.random.nextInt(MAX_LIFETIME - MIN_LIFETIME + 1);
        this.startFrame = level.random.nextInt(FRAME_COUNT);
        this.frameInterval = FRAME_INTERVAL_MIN + level.random.nextInt(FRAME_INTERVAL_MAX - FRAME_INTERVAL_MIN + 1);
        // SpriteSet.get(a, b) 按整数 a*(帧数-1)/b 取帧，传 b = 帧数-1 即可精确取第 startFrame 帧
        this.setSprite(sprites.get(this.startFrame, FRAME_COUNT - 1));
    }

    @Override
    public float getQuadSize(float partialTicks) {
        // 原版写法：出生后极短时间内从 0 长到全尺寸，之后保持全尺寸
        return this.quadSize * Mth.clamp(((float) this.age + partialTicks) / (float) this.lifetime * 32.0F, 0.0F, 1.0F);
    }

    @Override
    public void tick() {
        this.gravity = GRAVITY_DECAY * this.gravity;
        this.friction = FRICTION_DECAY * this.friction;
        super.tick();
        // 不跟寿命绑定：按各自节奏循环播放 6 帧纹理，寿命结束时直接消失
        int frame = (this.startFrame + this.age / this.frameInterval) % FRAME_COUNT;
        this.setSprite(this.sprites.get(frame, FRAME_COUNT - 1));
    }

    @Override
    public ParticleRenderType getRenderType() {
        // 6 张纹理背景为透明，用 TRANSLUCENT 避免透明像素被画成方块底色；alpha 恒为 1，不做淡出
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
