package com.renyigesai.bakeries.compat.farmersdelight;

import com.renyigesai.bakeries.BakeriesMod;
import com.renyigesai.bakeries.init.BakeriesMobEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.RecipeWrapper;
import org.jetbrains.annotations.Nullable;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;
import vectorwing.farmersdelight.common.crafting.ingredient.ChanceResult;
import vectorwing.farmersdelight.common.registry.ModAdvancements;
import vectorwing.farmersdelight.common.registry.ModEffects;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;
import vectorwing.farmersdelight.common.utility.ItemUtils;
import vectorwing.farmersdelight.common.utility.TextUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 农夫乐事（Farmer's Delight）联动代理类，隔离切菜配方匹配与联动食物属性引用。
 */
public class FarmersDelightCompat {
    private static FoodProperties riceBreadFoodProperties;

    /**
     * 按需获取附带农夫乐事“舒适”效果的大米面包食物属性。
     */
    public static FoodProperties getRiceBreadFoodProperties() {
        if (riceBreadFoodProperties == null) {
            riceBreadFoodProperties = new FoodProperties.Builder()
                    .nutrition(12)
                    .saturationMod(0.4f)
                    .effect(() -> new MobEffectInstance(ModEffects.COMFORT.get(), 6000), 1f)
                    .effect(() -> new MobEffectInstance(BakeriesMobEffects.ENJOY.get(), 600), 1f)
                    .build();
        }
        return riceBreadFoodProperties;
    }

    /**
     * 使用面包刀尝试执行农夫乐事砧板切菜配方并生成掉落物与进度。
     */
    public static boolean processStoredItemUsingTool(Level level, ItemStack toolStack, ItemEntity item, @Nullable Player player, double x, double y, double z) {
        try {
            if (level == null) {
                return false;
            }
            ItemStackHandler helper = new ItemStackHandler(1);
            helper.setStackInSlot(0, item.getItem());
            Optional<CuttingBoardRecipe> matchingRecipe = getMatchingRecipe(level, new RecipeWrapper(helper), toolStack, player);
            matchingRecipe.ifPresent(recipe -> {
                List<ItemStack> results = rollResults(level.random, EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLOCK_FORTUNE, toolStack), matchingRecipe);
                for (ItemStack resultStack : results) {
                    ItemUtils.spawnItemEntity(level, resultStack.copy(), x, y, z, 0, 0, 0);
                }
                level.addParticle(
                        new ItemParticleOption(ParticleTypes.ITEM, item.getItem()),
                        x, y + 0.5, z,
                        ((double) level.random.nextFloat() - 0.5D) * 0.08D,
                        ((double) level.random.nextFloat() - 0.5D) * 0.08D,
                        ((double) level.random.nextFloat() - 0.5D) * 0.08D
                );
                item.remove(Entity.RemovalReason.KILLED);
                if (player != null) {
                    toolStack.hurtAndBreak(1, player, user -> user.broadcastBreakEvent(EquipmentSlot.MAINHAND));
                } else if (toolStack.hurt(1, level.random, null)) {
                    toolStack.setCount(0);
                }

                level.playSound(null, new BlockPos((int) x, (int) y, (int) z), SoundEvents.WOOL_BREAK, SoundSource.BLOCKS);
                if (player instanceof ServerPlayer serverPlayer) {
                    ModAdvancements.CUTTING_BOARD.trigger(serverPlayer);
                }
            });
            return matchingRecipe.isPresent();
        } catch (NoSuchFieldError error) {
            BakeriesMod.LOGGER.error(error);
        }
        return false;
    }

    private static List<ItemStack> rollResults(RandomSource rand, int fortuneLevel, Optional<CuttingBoardRecipe> cuttingBoardRecipe) {
        if (cuttingBoardRecipe.isEmpty()) {
            return List.of();
        }
        List<ItemStack> results = new ArrayList<>();
        NonNullList<ChanceResult> rollableResults = cuttingBoardRecipe.get().getRollableResults();
        for (ChanceResult output : rollableResults) {
            ItemStack stack = output.rollOutput(rand, fortuneLevel);
            if (!stack.isEmpty()) {
                results.add(stack);
            }
        }
        return results;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Optional<CuttingBoardRecipe> getMatchingRecipe(Level level, RecipeWrapper recipeWrapper, ItemStack toolStack, @Nullable Player player) {
        try {
            if (level == null) {
                return Optional.empty();
            }
            List<CuttingBoardRecipe> recipeList = level.getRecipeManager().getRecipesFor((RecipeType) ModRecipeTypes.CUTTING.get(), recipeWrapper, level);
            if (recipeList.isEmpty()) {
                if (player != null) {
                    player.displayClientMessage(Component.translatable("block.farmersdelight.cutting_board.invalid_item"), true);
                }
                return Optional.empty();
            }
            Optional<CuttingBoardRecipe> recipe = recipeList.stream()
                    .filter(cuttingRecipe -> cuttingRecipe.getTool().test(toolStack))
                    .findFirst();
            if (recipe.isEmpty()) {
                if (player != null) {
                    player.displayClientMessage(TextUtils.getTranslation("block.cutting_board.invalid_tool"), true);
                }
                return Optional.empty();
            }
            return recipe;
        } catch (NoSuchFieldError error) {
            BakeriesMod.LOGGER.error(error);
        }
        return Optional.empty();
    }
}
