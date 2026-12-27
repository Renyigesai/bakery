package com.renyigesai.bakeries.util;

import com.renyigesai.bakeries.BakeriesMod;
import com.renyigesai.bakeries.api.LazyMobEffectInstance;
import com.renyigesai.bakeries.util.measurer.CakePartMeasurer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 核心工具类纯逻辑单元测试，不依赖完整 Minecraft 客户端或服务端启动。
 */
@DisplayName("核心工具类纯逻辑测试")
class UtilLogicTest {

    @Test
    @DisplayName("TextUtils.getTranslation 应拼接模组命名空间并保留格式化参数")
    void textUtilsGetTranslationBuildsNamespacedComponent() {
        MutableComponent component = TextUtils.getTranslation("tooltip.oven.temperature", 180, "℃");
        TranslatableContents contents = assertInstanceOf(TranslatableContents.class, component.getContents());

        assertEquals(BakeriesMod.MODID + ".tooltip.oven.temperature", contents.getKey());
        assertArrayEquals(new Object[]{180, "℃"}, contents.getArgs());
    }

    @Test
    @DisplayName("TextUtils.getLength 在空字符串或非法最大长度时应抛出参数异常")
    void textUtilsGetLengthValidatesArguments() {
        assertThrows(IllegalArgumentException.class, () -> TextUtils.getLength(null, 16));
        assertThrows(IllegalArgumentException.class, () -> TextUtils.getLength("bread", 0));
        assertThrows(IllegalArgumentException.class, () -> TextUtils.getLength("bread", 1025));
    }

    @Test
    @DisplayName("TextUtils.getPixelLength 在输入为空时应抛出参数异常")
    void textUtilsGetPixelLengthRejectsNullInput() {
        assertThrows(IllegalArgumentException.class, () -> TextUtils.getPixelLength(null));
    }

    @Test
    @DisplayName("LazyMobEffectInstance 应保留持续时间并对效果等级上限做 255 裁剪")
    void lazyMobEffectInstanceClampsAmplifierAndPreservesFields() {
        LazyMobEffectInstance defaultAmp = new LazyMobEffectInstance(() -> null, 200);
        assertEquals(200, defaultAmp.getDuration());
        assertEquals(0, defaultAmp.getAmplifier());

        LazyMobEffectInstance normalAmp = new LazyMobEffectInstance(() -> null, 400, 3);
        assertEquals(400, normalAmp.getDuration());
        assertEquals(3, normalAmp.getAmplifier());

        LazyMobEffectInstance clampedAmp = new LazyMobEffectInstance(() -> null, 600, 512);
        assertEquals(600, clampedAmp.getDuration());
        assertEquals(255, clampedAmp.getAmplifier());
    }

    @Test
    @DisplayName("CakePartMeasurer.getPartTypeName 应生成规范的蛋糕部件翻译键")
    void cakePartMeasurerGetPartTypeNameBuildsExpectedTranslationKey() {
        Component component = CakePartMeasurer.getPartTypeName("cake_base");
        TranslatableContents contents = assertInstanceOf(TranslatableContents.class, component.getContents());
        assertEquals("cake_part.bakeries.cake_base", contents.getKey());
    }

    @Test
    @DisplayName("CakePartMeasurer 静态常量与空初始集合应保持预期")
    void cakePartMeasurerConstantsAndCollectionsAreConsistent() {
        assertEquals("bakeries:cake_base", CakePartMeasurer.CAKE_BASE);
        assertEquals("bakeries:cake_filling", CakePartMeasurer.CAKE_FILLING);
        assertEquals("bakeries:cake_cream", CakePartMeasurer.CAKE_CREAM);
        assertEquals("bakeries:cake_topping", CakePartMeasurer.CAKE_TOPPING);
        assertTrue(CakePartMeasurer.getAllParts().isEmpty());
        assertSame(CakePartMeasurer.getClientPartsType(), CakePartMeasurer.getClientPartsType());
    }

    @Test
    @DisplayName("不可变效果列表构造辅助行为验证")
    void lazyEffectListPreservesOrderAndImmutability() {
        LazyMobEffectInstance first = new LazyMobEffectInstance(() -> null, 100, 1);
        LazyMobEffectInstance second = new LazyMobEffectInstance(() -> null, 200, 2);
        List<LazyMobEffectInstance> effects = List.of(first, second);

        assertEquals(2, effects.size());
        assertSame(first, effects.get(0));
        assertSame(second, effects.get(1));
        assertThrows(UnsupportedOperationException.class, () -> effects.add(first));
    }
}
