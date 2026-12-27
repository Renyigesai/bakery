package com.renyigesai.bakeries;

import com.renyigesai.bakeries.capabilities.PlayerKeyAuxiliary;
import com.renyigesai.bakeries.client.ClientOnlyHandler;
import com.renyigesai.bakeries.compat.init.BakeriesCompatItems;
import com.renyigesai.bakeries.conditions.ConfigCondition;
import com.renyigesai.bakeries.config.BakeriesConfig;
import com.renyigesai.bakeries.fluid.BakeriesFluidTypes;
import com.renyigesai.bakeries.fluid.BakeriesFluids;
import com.renyigesai.bakeries.init.*;
import com.renyigesai.bakeries.network.Messages;
import com.renyigesai.bakeries.util.measurer.CakeEffectRules;
import com.renyigesai.bakeries.util.measurer.IUtilsMeasurer;
import com.renyigesai.bakeries.util.measurer.ServerUtilsMeasurer;
import com.renyigesai.bakeries.villager.BakeriesVillagers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.annotation.Nullable;
import java.time.LocalDate;
import java.util.*;

@Mod(BakeriesMod.MODID)
public class BakeriesMod {

    public static final String MODID = "bakeries";
    public static final Logger LOGGER = LogManager.getLogger(MODID);
    public static boolean aprilFoolsDay;
    public static int floatingTemperature;
    private static long lastFloatingTemperatureDay = Long.MIN_VALUE;

    @Nullable
    public static IUtilsMeasurer utilsMeasurer;

    @SuppressWarnings("removal")
    public BakeriesMod() {
        MinecraftForge.EVENT_BUS.register(this);
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BakeriesItems.REGISTER.register(bus);
        BakeriesCompatItems.REGISTER.register(bus);
        BakeriesBlocks.BLOCK_REGISTRY.register(bus);
        BakeriesBlocks.BLOCK_ENTITY_REGISTRY.register(bus);
        BakeriesGroup.REGISTER.register(bus);
        BakeriesMobEffects.REGISTRY.register(bus);
        BakeriesMenuType.REGISTRY.register(bus);
        BakeriesSounds.REGISTRY.register(bus);
        BakeriesFluids.REGISTRY.register(bus);
        BakeriesFluidTypes.REGISTRY.register(bus);
        BakeriesEntityTypes.ENTITY.register(bus);
        BakeriesParticleTypes.REGISTRY.register(bus);
        BakeriesRecipeTypes.RECIPE_TYPES.register(bus);
        BakeriesRecipeSerializers.RECIPE_SERIALIZERS.register(bus);
        BakeriesVillagers.register(bus);
        bus.addListener(this::commonSetup);
        bus.addListener(this::clientSetup);
        initUtilsMeasurer();
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, BakeriesConfig.SPEC, "bakeries-common.toml");
    }
    private void commonSetup(FMLCommonSetupEvent event) {
        Messages.register();
        BakeriesConfig.ConfigMapping.init();
        CraftingHelper.register(ConfigCondition.Serializer.INSTANCE);
        updateAprilFoolsDay();
        refreshFloatingTemperature();
    }

    /**
     * 结合当前配置开关与系统日期动态判定当日是否为愚人节。
     */
    public static boolean isAprilFoolsDay() {
        if (!BakeriesConfig.aprilFoolsDayEffect) {
            return false;
        }
        LocalDate today = LocalDate.now();
        return today.getMonthValue() == 4 && today.getDayOfMonth() == 1;
    }

    /**
     * 同步愚人节状态缓存，供配置加载与热重载时即时刷新。
     */
    public static void updateAprilFoolsDay() {
        aprilFoolsDay = isAprilFoolsDay();
    }

    public void initUtilsMeasurer(){
        // 通过 DistExecutor 隔离客户端与专服侧测量器实例化，避免专服加载客户端类
        utilsMeasurer = DistExecutor.unsafeRunForDist(
                () -> () -> ClientOnlyHandler.createClientUtilsMeasurer(),
                () -> () -> new ServerUtilsMeasurer()
        );
    }

    public static void refreshFloatingTemperature(){
        floatingTemperature = new Random().nextInt(-5,10);
    }

    /**
     * 按世界天数统一刷新每日浮动温度，确保同一游戏日内仅刷新一次。
     */
    public static void refreshFloatingTemperatureForDay(long worldDay) {
        if (lastFloatingTemperatureDay != worldDay) {
            lastFloatingTemperatureDay = worldDay;
            refreshFloatingTemperature();
        }
    }

    /**
     * 重置每日浮动温度的日期缓存，防止切换存档时沿用旧世界天数。
     */
    public static void resetFloatingTemperatureDay() {
        lastFloatingTemperatureDay = Long.MIN_VALUE;
    }

    public static boolean onAuxiliaryKey(Player player){
        return player.getCapability(BakeriesCapabilities.PLAYER_KEY_AUXILIARY).orElse(new PlayerKeyAuxiliary()).key;
    }

    public static String getAuxiliaryKeyName(){
        // 仅在客户端侧查询按键映射名称，专服侧安全返回空字符串
        String keyName = DistExecutor.unsafeCallWhenOn(Dist.CLIENT, () -> () -> ClientOnlyHandler.getAuxiliaryKeyName());
        return keyName != null ? keyName : "";
    }

    private void clientSetup(FMLClientSetupEvent event) {

    }

    public static ResourceLocation prefix(String name) {
        return new ResourceLocation(MODID, name.toLowerCase(Locale.ROOT));
    }
}
