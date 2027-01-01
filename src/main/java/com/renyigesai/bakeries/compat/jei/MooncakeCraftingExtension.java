package com.renyigesai.bakeries.compat.jei;

import com.renyigesai.bakeries.recipe.MooncakeRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * 基于 JEI 公开 API 实现的月饼工作台合成展示扩展，避免依赖 JEI 内部实现类。
 */
public class MooncakeCraftingExtension implements ICraftingCategoryExtension {
    private final MooncakeRecipe recipe;

    public MooncakeCraftingExtension(MooncakeRecipe recipe) {
        this.recipe = recipe;
    }

    @Override
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull ICraftingGridHelper craftingGridHelper, @NotNull IFocusGroup focuses) {
        List<List<ItemStack>> inputs = new ArrayList<>();
        for (Ingredient ingredient : this.recipe.getIngredients()) {
            inputs.add(List.of(ingredient.getItems()));
        }
        ClientLevel level = Minecraft.getInstance().level;
        RegistryAccess registryAccess = level != null ? level.registryAccess() : RegistryAccess.EMPTY;
        ItemStack resultItem = this.recipe.getResultItem(registryAccess);
        craftingGridHelper.createAndSetOutputs(builder, List.of(resultItem));
        craftingGridHelper.createAndSetInputs(builder, inputs, getWidth(), getHeight());
    }

    @Override
    public @Nullable ResourceLocation getRegistryName() {
        return this.recipe.getId();
    }
}
