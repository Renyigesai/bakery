package com.renyigesai.bakeries.common.init;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import vectorwing.farmersdelight.common.registry.ModEffects;

public class BakeriesFoodProperties {
    public static final FoodProperties BAGEL;
    public static final FoodProperties WHOLE_WHEAT_BAGEL;
    public static final FoodProperties BAGUETTE;
    public static final FoodProperties BROWN_SUGAR_ROLL;
    public static final FoodProperties COUNTRY_BREAD;
    public static final FoodProperties CROISSANT;
    public static final FoodProperties CIABATTA;
    public static final FoodProperties PINEAPPLE_BUN;
    public static final FoodProperties ROUND_BREAD;
    public static final FoodProperties SALT_CROISSANT;
    public static final FoodProperties SLICED_TOAST;
    public static final FoodProperties BERRY_BREAD;
    public static final FoodProperties COUNTRY_BREAD_SLICE;
    public static final FoodProperties OLIVE;
    public static final FoodProperties TOMATO;
    public static final FoodProperties CHEESE_CUBE;
    public static final FoodProperties SLICED_CHEESE_COCOA_TOAST;
    public static final FoodProperties MEAT_FLOSS_BREAD;
    public static final FoodProperties MEAT_FLOSS;
    public static final FoodProperties ICED_AMERICAN;
    public static final FoodProperties ICED_LATTE;
    public static final FoodProperties BROWN_SUGAR_LATTE;
    public static final FoodProperties BUTTER_LATTE;
    public static final FoodProperties MILK_TEA;
    public static final FoodProperties FOCACCIA;
    public static final FoodProperties DIRTY_CHOCO_CROISSANT;
    public static final FoodProperties BAGUETTE_WITH_FILLING;
    public static final FoodProperties CREAM_BINGLE_COFFEE;
    public static final FoodProperties TOMATO_CHEESE_CROISSANT_SANDWICH;
    public static final FoodProperties BERRY_BAGEL;
    public static final FoodProperties HONEY_BUTTER_SPREAD_TOAST;
    public static final FoodProperties HONEY_BUTTER_SPREAD_COUNTRY_BREAD;
    public static final FoodProperties SCONE;
    public static final FoodProperties CHAR_SIU_PASTRY;
    public static final FoodProperties COCOA_CREAM;
    public static final FoodProperties CUP_CAKE;
    public static final FoodProperties CAKE_ROLL;
    public static final FoodProperties FOAMED_CREAM;
    public static final FoodProperties SLICED_POUND_CAKE;
    public static final FoodProperties CREAM_CAKE_CUBE;
    public static final FoodProperties CHEESE_CREAM_BREAD;
    public static final FoodProperties MATCHA_LATTE;
    public static final FoodProperties MATCHA_PARFAIT;
    public static final FoodProperties BAGEL_FILLED_SAUCE;
    public static final FoodProperties EGG_TART;
    public static final FoodProperties PINEAPPLE_OIL;
    public static final FoodProperties FLAT_CROISSANT;
    public static final FoodProperties COOKED_TARO;
    public static final FoodProperties MASHED_TARO;
    public static final FoodProperties TARO_SALT_YOLK_BREAD;
    public static final FoodProperties TARO_MILK;
    public static final FoodProperties TARO_CAKE;
    public static final FoodProperties MOONCAKE;
    public static final FoodProperties PORK_MOONCAKE;

    /*模组联动食物属性*/
    public static final FoodProperties RICE_BREAD;
    public static final FoodProperties RICE_BREAD_FARMERSDELIGHT;

    public static final FoodProperties ORANGE_AMERICAN;

    public static final FoodProperties GARLIC_FLAVORED_BAGUETTE;

    public static final FoodProperties YUNTUI_MOONCAKE;

    public static final FoodProperties CREAM_MUSHROOM_SOUP_WITH_BAGUETTE;
    public static final FoodProperties CREAM_MUSHROOM_SOUP_WITH_BAGUETTE_KALEIDOSCOPE_COOKERY;

    public static final FoodProperties DONGPO_PORK_HAMBURG;
    public static final FoodProperties DONGPO_PORK_HAMBURG_KALEIDOSCOPE_COOKERY;


    static {
        BAGEL = new FoodProperties.Builder().nutrition(6).saturationModifier(0.5f).build();

        WHOLE_WHEAT_BAGEL = new FoodProperties.Builder().nutrition(8).saturationModifier(0.35f)
                .effect(new MobEffectInstance(MobEffects.SATURATION, 20, 0), 1.0F).build();

        BAGUETTE = new FoodProperties.Builder().nutrition(8).saturationModifier(0.25f).build();

        BROWN_SUGAR_ROLL = new FoodProperties.Builder().nutrition(7).saturationModifier(0.5f)
                .effect(()-> new MobEffectInstance(BakeriesMobEffects.ENJOY, 600, 0), 1.0F)
                .build();

        COUNTRY_BREAD = new FoodProperties.Builder().nutrition(4).saturationModifier(0.4f).build();

        CROISSANT = new FoodProperties.Builder().nutrition(6).saturationModifier(1f)
                .effect(()-> new MobEffectInstance(BakeriesMobEffects.ENJOY,1200),1F)
                .build();

        PINEAPPLE_BUN = new FoodProperties.Builder().nutrition(6).saturationModifier(1.5f)
                .effect(()-> new MobEffectInstance(BakeriesMobEffects.ENJOY,1200),1F)
                .build();

        ROUND_BREAD = new FoodProperties.Builder().nutrition(3).saturationModifier(0.6f).build();

        SALT_CROISSANT = new FoodProperties.Builder().nutrition(6).saturationModifier(1.0f)
                .effect(()-> new MobEffectInstance(BakeriesMobEffects.ENJOY,600),1F)
                .effect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 600, 0), 1.0F).build();

        SLICED_TOAST = new FoodProperties.Builder().nutrition(4).saturationModifier(0.4f).alwaysEdible()
                .build();

        SLICED_CHEESE_COCOA_TOAST = new FoodProperties.Builder().nutrition(4).saturationModifier(0.8f)
                .effect(() -> new MobEffectInstance(BakeriesMobEffects.COCOA_MANIA,600,0),1f)
                .effect(() -> new MobEffectInstance(BakeriesMobEffects.CHEESE_POWER,600,0),1f)
                .alwaysEdible()
                .build();

        BERRY_BREAD = new FoodProperties.Builder().nutrition(3).saturationModifier(0.7f).build();

        COUNTRY_BREAD_SLICE = new FoodProperties.Builder().nutrition(4).saturationModifier(0.4f).fast().build();

        CIABATTA = new FoodProperties.Builder().nutrition(4).saturationModifier(0.4f).build();

        MEAT_FLOSS_BREAD = new FoodProperties.Builder().nutrition(7).saturationModifier(0.75f).build();

        FOCACCIA = new FoodProperties.Builder().nutrition(8).saturationModifier(1f)
                .effect(()-> new MobEffectInstance(BakeriesMobEffects.ENJOY,600,1),1F)
                .build();

        OLIVE = new FoodProperties.Builder().nutrition(2).saturationModifier(0.5f).build();

        TOMATO = new FoodProperties.Builder().nutrition(2).saturationModifier(0.5f).build();

        CHEESE_CUBE = new FoodProperties.Builder().nutrition(1).saturationModifier(1f).build();

        MEAT_FLOSS = new FoodProperties.Builder().nutrition(2).saturationModifier(0.8f).fast().build();

        ICED_AMERICAN = new FoodProperties.Builder().effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,600),1f).alwaysEdible().build();

        ICED_LATTE = new FoodProperties.Builder().effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,600),1f).alwaysEdible().build();

        BROWN_SUGAR_LATTE = new FoodProperties.Builder().effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,600),1f).alwaysEdible().build();

        CREAM_BINGLE_COFFEE = new FoodProperties.Builder().effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,600),1f).nutrition(1).saturationModifier(0.5f).alwaysEdible().build();

        MATCHA_LATTE = new FoodProperties.Builder().effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,600),1f).effect(new MobEffectInstance(MobEffects.DIG_SPEED,600),1f).effect(()-> new MobEffectInstance(BakeriesMobEffects.TEA_ASTRINGENT,1200),1f).nutrition(1).saturationModifier(0.5f).alwaysEdible().build();
        MATCHA_PARFAIT = new FoodProperties.Builder().effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,600),1f).effect(new MobEffectInstance(MobEffects.DIG_SPEED,600),1f).effect(()-> new MobEffectInstance(BakeriesMobEffects.TEA_ASTRINGENT,1200),1f).nutrition(9).saturationModifier(0.5f).alwaysEdible().build();

        DIRTY_CHOCO_CROISSANT = new FoodProperties.Builder().nutrition(6).saturationModifier(1f)
                .effect(()-> new MobEffectInstance(BakeriesMobEffects.ENJOY,1200),1F)
                .effect(()-> new MobEffectInstance(BakeriesMobEffects.COCOA_MANIA,1200),1F)
                .build();

        BAGUETTE_WITH_FILLING = new FoodProperties.Builder().nutrition(13).saturationModifier(0.4f).build();

        TOMATO_CHEESE_CROISSANT_SANDWICH = new FoodProperties.Builder().nutrition(10).saturationModifier(0.9f)
                .effect(()->new MobEffectInstance(BakeriesMobEffects.ENJOY,6000,2),1F)
                .build();

        BERRY_BAGEL = new FoodProperties.Builder().nutrition(8).saturationModifier(0.625f)
                .effect(new MobEffectInstance(MobEffects.REGENERATION,1200),1F)
                .effect(()-> new MobEffectInstance(BakeriesMobEffects.BERRY_SOUR,600),1F)
                .build();

        HONEY_BUTTER_SPREAD_TOAST = new FoodProperties.Builder().nutrition(8).saturationModifier(0.5f).alwaysEdible().build();

        HONEY_BUTTER_SPREAD_COUNTRY_BREAD = new FoodProperties.Builder().nutrition(6).saturationModifier(0.65f).alwaysEdible().build();

        SCONE = new FoodProperties.Builder().nutrition(4).saturationModifier(0.5f).alwaysEdible().build();

        CHAR_SIU_PASTRY = new FoodProperties.Builder().nutrition(8).saturationModifier(0.9f).build();

        COCOA_CREAM = new FoodProperties.Builder().nutrition(1).saturationModifier(1f).effect(() -> new MobEffectInstance(BakeriesMobEffects.COCOA_MANIA, 400), 1F).alwaysEdible().build();

        CUP_CAKE = new FoodProperties.Builder().nutrition(4).saturationModifier(0.5f)
                .effect(()->new MobEffectInstance(BakeriesMobEffects.SOFT,1200),1f)
                .alwaysEdible().build();

        CAKE_ROLL = new FoodProperties.Builder().nutrition(12).saturationModifier(0.3f)
                .effect(()->new MobEffectInstance(BakeriesMobEffects.SOFT,1200),1f)
                .alwaysEdible().build();

        FOAMED_CREAM = new FoodProperties.Builder().nutrition(1).saturationModifier(1f).alwaysEdible().build();

        SLICED_POUND_CAKE = new FoodProperties.Builder().nutrition(1).saturationModifier(1f).alwaysEdible().build();

        CREAM_CAKE_CUBE = new FoodProperties.Builder().nutrition(5).saturationModifier(0.4f)
                .effect(()->new MobEffectInstance(BakeriesMobEffects.SOFT,1200),1f)
                .effect(new MobEffectInstance(MobEffects.REGENERATION,1200),1f).alwaysEdible().build();

        CHEESE_CREAM_BREAD = new FoodProperties.Builder().nutrition(6).saturationModifier(1f)
                .effect(()->new MobEffectInstance(BakeriesMobEffects.CHEESE_POWER,1200),1f)
                .build();

        BAGEL_FILLED_SAUCE = new FoodProperties.Builder().nutrition(12).saturationModifier(0.4f).build();

        EGG_TART = new FoodProperties.Builder().nutrition(8).saturationModifier(0.5f).effect(new MobEffectInstance(MobEffects.HEAL,1),1f).build();

        PINEAPPLE_OIL = new FoodProperties.Builder().nutrition(8).saturationModifier(1.5f).effect(()-> new MobEffectInstance(BakeriesMobEffects.ENJOY,1800,1),1F).alwaysEdible().build();

        FLAT_CROISSANT = new FoodProperties.Builder().nutrition(6).saturationModifier(1f).effect(()-> new MobEffectInstance(BakeriesMobEffects.ENJOY,600),1F).effect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,600),1f).build();

        COOKED_TARO = new FoodProperties.Builder().nutrition(6).saturationModifier(0.6f).build();

        MASHED_TARO = new FoodProperties.Builder().nutrition(1).saturationModifier(0.5f).build();

        TARO_SALT_YOLK_BREAD = new FoodProperties.Builder().nutrition(10).saturationModifier(1f).effect(()-> new MobEffectInstance(BakeriesMobEffects.ENJOY,1800),1F).alwaysEdible().build();

        TARO_MILK = new FoodProperties.Builder().effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,600),1f).effect(new MobEffectInstance(MobEffects.DIG_SPEED,600),1f).nutrition(9).saturationModifier(0.5f).alwaysEdible().build();

        TARO_CAKE = new FoodProperties.Builder().nutrition(8).saturationModifier(1f).effect(()-> new MobEffectInstance(BakeriesMobEffects.SOFT,1800),1F).alwaysEdible().build();

        MOONCAKE = new FoodProperties.Builder().nutrition(6).saturationModifier(0.5f).effect(()-> new MobEffectInstance(BakeriesMobEffects.ENJOY,600),1f).build();

        PORK_MOONCAKE = new FoodProperties.Builder().nutrition(6).saturationModifier(0.5f).build();

        BUTTER_LATTE = new FoodProperties.Builder().effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,600),1f).effect(new MobEffectInstance(MobEffects.SATURATION,5),1f).nutrition(1).saturationModifier(0.5f).alwaysEdible().build();

        MILK_TEA = new FoodProperties.Builder().effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,600),1f).effect(new MobEffectInstance(MobEffects.DIG_SPEED,600),1f).effect(()-> new MobEffectInstance(BakeriesMobEffects.TEA_ASTRINGENT,1200),1f).nutrition(1).saturationModifier(0.5f).alwaysEdible().build();


        /*模组联动食物属性*/
        RICE_BREAD = new FoodProperties.Builder().nutrition(12).saturationModifier(0.4f)
                .effect(()-> new MobEffectInstance(BakeriesMobEffects.ENJOY,600),1f)
                .build();

        RICE_BREAD_FARMERSDELIGHT = new FoodProperties.Builder().nutrition(12).saturationModifier(0.4f)
                .effect(()-> new MobEffectInstance(BakeriesMobEffects.ENJOY,600),1f)
                .effect(()-> new MobEffectInstance(ModEffects.NOURISHMENT,6000),1f)
                .build();

        ORANGE_AMERICAN = new FoodProperties.Builder().effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,600),1f).effect(new MobEffectInstance(MobEffects.REGENERATION,600),1f).alwaysEdible().build();

        GARLIC_FLAVORED_BAGUETTE = new FoodProperties.Builder().effect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,600),1f).nutrition(8).saturationModifier(0.5f).build();

        YUNTUI_MOONCAKE = new FoodProperties.Builder().nutrition(3).saturationModifier(1.0f).build();

        CREAM_MUSHROOM_SOUP_WITH_BAGUETTE = new FoodProperties.Builder().nutrition(20).saturationModifier(0.75F).alwaysEdible().build();
        CREAM_MUSHROOM_SOUP_WITH_BAGUETTE_KALEIDOSCOPE_COOKERY = new FoodProperties.Builder().nutrition(20).saturationModifier(0.75F).effect(()-> new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.WARMTH,6000),1f).alwaysEdible().build();

        DONGPO_PORK_HAMBURG = new FoodProperties.Builder().nutrition(15).saturationModifier(0.5F).alwaysEdible().build();
        DONGPO_PORK_HAMBURG_KALEIDOSCOPE_COOKERY = new FoodProperties.Builder().nutrition(15).saturationModifier(0.5F).effect(()-> new MobEffectInstance(com.github.ysbbbbbb.kaleidoscopecookery.init.ModEffects.SATIATED_SHIELD,1200),1F).alwaysEdible().build();
    }
}
