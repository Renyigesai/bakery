package com.renyigesai.bakeries.compat.kaleidoscopecookery;

import com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;

/**
 * 森罗物语：厨房（Kaleidoscope Cookery）联动代理类，隔离药水效果与联动食物属性引用。
 */
public class KaleidoscopeCookeryCompat {
    private static FoodProperties creamMushroomSoupWithBaguetteFoodProperties;
    private static FoodProperties dongpoPorkHamburgFoodProperties;

    /**
     * 为食用奶油蘑菇汤配法棍方块的玩家附加森罗物语“热乎乎”效果。
     */
    public static void applyWarmthEffect(Player player, int duration) {
        if (player != null) {
            player.addEffect(new MobEffectInstance(ModEffects.WARMTH.get(), duration));
        }
    }

    /**
     * 按需获取附带森罗物语“热乎乎”效果的奶油蘑菇汤配法棍食物属性。
     */
    public static FoodProperties getCreamMushroomSoupWithBaguetteFoodProperties() {
        if (creamMushroomSoupWithBaguetteFoodProperties == null) {
            creamMushroomSoupWithBaguetteFoodProperties = new FoodProperties.Builder()
                    .nutrition(20)
                    .saturationMod(0.75F)
                    .effect(() -> new MobEffectInstance(ModEffects.WARMTH.get(), 6000), 1f)
                    .alwaysEat()
                    .build();
        }
        return creamMushroomSoupWithBaguetteFoodProperties;
    }

    /**
     * 按需获取附带森罗物语“饱腹护盾”效果的东坡肉汉堡食物属性。
     */
    public static FoodProperties getDongpoPorkHamburgFoodProperties() {
        if (dongpoPorkHamburgFoodProperties == null) {
            dongpoPorkHamburgFoodProperties = new FoodProperties.Builder()
                    .nutrition(15)
                    .saturationMod(0.5F)
                    .effect(() -> new MobEffectInstance(ModEffects.SATIATED_SHIELD.get(), 1200), 1F)
                    .alwaysEat()
                    .build();
        }
        return dongpoPorkHamburgFoodProperties;
    }
}
