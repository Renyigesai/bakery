package com.renyigesai.bakeries.item;

import com.renyigesai.bakeries.BakeriesMod;
import com.renyigesai.bakeries.block.ColdDrinkBlock;
import com.renyigesai.bakeries.init.BakeriesMobEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.capabilities.CapabilityDispatcher;
import net.minecraftforge.common.capabilities.CapabilityProvider;
import net.minecraftforge.common.util.INBTSerializable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

public class ColdDrinkItem extends RepeatEatItem{
    private static final String THIRST_CAPABILITY_KEY = "thirst:thirst";
    private static final Method GET_CAPABILITIES_METHOD;
    private static final Field CAPABILITY_NAMES_FIELD;
    private static final Field CAPABILITY_WRITERS_FIELD;

    static {
        Method getCaps = null;
        Field namesField = null;
        Field writersField = null;
        try {
            getCaps = CapabilityProvider.class.getDeclaredMethod("getCapabilities");
            getCaps.setAccessible(true);
            namesField = CapabilityDispatcher.class.getDeclaredField("names");
            namesField.setAccessible(true);
            writersField = CapabilityDispatcher.class.getDeclaredField("writers");
            writersField.setAccessible(true);
        } catch (ReflectiveOperationException e) {
            BakeriesMod.LOGGER.warn("初始化口渴能力访问反射句柄失败，将跳过冷饮口渴联动", e);
        }
        GET_CAPABILITIES_METHOD = getCaps;
        CAPABILITY_NAMES_FIELD = namesField;
        CAPABILITY_WRITERS_FIELD = writersField;
    }

    private final boolean is_thirst;
    private final int thirst;
    private final int quenched;
    private final int upEffect;

    public ColdDrinkItem(Block block, Properties pProperties, boolean effectTooltip, boolean customField, int upEffect) {
        super(block, ColdDrinkBlock.integerProperty, pProperties, 6,effectTooltip, customField);
        this.upEffect = upEffect;
        this.is_thirst = false;
        this.thirst = 0;
        this.quenched = 0;
    }

    public ColdDrinkItem(Block block, Properties pProperties, boolean is_thirst, int thirst, int quenched, boolean effectTooltip, boolean customField, int upEffect) {
        super(block, ColdDrinkBlock.integerProperty, pProperties, 6,effectTooltip, customField);
        this.is_thirst = is_thirst;
        this.thirst = thirst;
        this.quenched = quenched;
        this.upEffect = upEffect;
    }

    public boolean isThirst() {
        return is_thirst;
    }

    public int getThirst() {
        return thirst;
    }

    public int getQuenched() {
        return quenched;
    }

    @Override
    public SoundEvent getPlaceSound() {
        return SoundEvents.GLASS_PLACE;
    }

    @Override
    public boolean canDrink() {
        return true;
    }

    public int getUpEffect() {
        return upEffect;
    }

    @Override
    public void addAllEffect(FoodProperties foodProperties, LivingEntity player, Level level) {
        super.addAllEffect(foodProperties, player, level);
        if (this.upEffect > 0){
            if (!level.isClientSide()) {
                if (player.hasEffect(BakeriesMobEffects.ENJOY.get()) && player.getEffect(BakeriesMobEffects.ENJOY.get()).getAmplifier() < this.upEffect) {
                    int amplifier = player.getEffect(BakeriesMobEffects.ENJOY.get()).getAmplifier();
                    player.addEffect(new MobEffectInstance(BakeriesMobEffects.ENJOY.get(), player.getEffect(BakeriesMobEffects.ENJOY.get()).getDuration() + 200, amplifier + 1), player);
                }
            }
        }
    }

    @Override
    public void repeatEat(Level level, ItemStack food, LivingEntity living) {
        // 仅在服务端更新口渴模组的目标能力，避免双端全量反序列化实体 NBT 破坏其他模组状态
        if (!this.isThirst() || level.isClientSide()) {
            return;
        }
        INBTSerializable<Tag> thirstCapability = findThirstCapabilityWriter(living);
        if (thirstCapability == null) {
            return;
        }
        Tag rawTag = thirstCapability.serializeNBT();
        if (rawTag instanceof CompoundTag thirstTag && thirstTag.contains("thirst") && thirstTag.contains("quenched")) {
            int nbtThirst = thirstTag.getInt("thirst");
            int thirstDelta = getThirst() + nbtThirst > 20 ? Math.max(0, 20 - nbtThirst) : getThirst();
            int nbtQuenched = thirstTag.getInt("quenched");
            int quenchedDelta = getQuenched() + nbtQuenched > 20 ? Math.max(0, 20 - nbtQuenched) : getQuenched();
            thirstTag.putInt("thirst", nbtThirst + thirstDelta);
            thirstTag.putInt("quenched", nbtQuenched + quenchedDelta);
            thirstCapability.deserializeNBT(thirstTag);
        }
    }

    @SuppressWarnings("unchecked")
    @Nullable
    private static INBTSerializable<Tag> findThirstCapabilityWriter(LivingEntity living) {
        if (GET_CAPABILITIES_METHOD == null || CAPABILITY_NAMES_FIELD == null || CAPABILITY_WRITERS_FIELD == null) {
            return null;
        }
        try {
            CapabilityDispatcher dispatcher = (CapabilityDispatcher) GET_CAPABILITIES_METHOD.invoke(living);
            if (dispatcher == null) {
                return null;
            }
            String[] names = (String[]) CAPABILITY_NAMES_FIELD.get(dispatcher);
            INBTSerializable<Tag>[] writers = (INBTSerializable<Tag>[]) CAPABILITY_WRITERS_FIELD.get(dispatcher);
            if (names == null || writers == null) {
                return null;
            }
            int limit = Math.min(names.length, writers.length);
            for (int i = 0; i < limit; i++) {
                if (THIRST_CAPABILITY_KEY.equals(names[i])) {
                    return writers[i];
                }
            }
        } catch (ReflectiveOperationException e) {
            BakeriesMod.LOGGER.warn("读取实体口渴能力失败，已跳过本次口渴数值更新", e);
        }
        return null;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltip, @NotNull TooltipFlag isAdvanced) {
        super.appendHoverText(stack, level, tooltip, isAdvanced);
        tooltip.add(Component.translatable("item.bakeries.tips.cold_drink").withStyle(ChatFormatting.BLUE));
        if (this.upEffect > 0) {
            tooltip.add(Component.translatable("item.bakeries.tips.cold_drink_2", Component.translatable("potion.potency." + this.upEffect)).withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
