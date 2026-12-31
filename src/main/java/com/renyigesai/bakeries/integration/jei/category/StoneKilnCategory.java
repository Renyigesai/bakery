package com.renyigesai.bakeries.integration.jei.category;

import com.renyigesai.bakeries.BakeriesMod;
import com.renyigesai.bakeries.common.init.BakeriesItems;
import com.renyigesai.bakeries.common.init.BakeriesRecipeTypes;
import com.renyigesai.bakeries.common.recipe.StoneKilnRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class StoneKilnCategory implements IRecipeCategory<RecipeHolder<StoneKilnRecipe>> {
    public final static ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(BakeriesMod.MODID, "stone_kiln");
    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(BakeriesMod.MODID, "textures/gui/jei_stone_kiln.png");

    public final IDrawable back;
    public final IDrawable icon;

    public StoneKilnCategory(IGuiHelper helper) {
        this.back = helper.createDrawable(TEXTURE, 0, 0, 148, 78);
        this.icon = helper.createDrawableItemStack(new ItemStack(BakeriesItems.STONE_KILN.get()));
    }

    @Override
    public RecipeType<RecipeHolder<StoneKilnRecipe>> getRecipeType() {
        return BakeriesRecipeTypes.JEI.STONE_KILN;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("container.stone_kiln");
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return this.icon;
    }

    @SuppressWarnings("removal")
    @Override
    public IDrawable getBackground() {
        return this.back;
    }

    @Override
    public void draw(RecipeHolder<StoneKilnRecipe> recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        Minecraft minecraft = Minecraft.getInstance();
        int length = recipe.value().getTime().length;
        if (length > 1) {
            String string = "X" + (length - 1);
            guiGraphics.drawString(minecraft.font, string, 98, 48, 16777215);
        }
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<StoneKilnRecipe> recipe, IFocusGroup iFocusGroup) {
        NonNullList<Ingredient> recipeIngredients = recipe.value().getIngredients();
        builder.addSlot(RecipeIngredientRole.INPUT, 72, 32).addItemStacks(List.of(recipeIngredients.get(0).getItems()));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 119, 32).addItemStack(recipe.value().getResultItem(null));
    }
}
