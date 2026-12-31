package com.renyigesai.bakeries.common.recipe;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.Arrays;
import java.util.List;

public class StoneKilnRecipe implements Recipe<RecipeInput> {

    private final NonNullList<Ingredient> inputItems;
    private final ItemStack output;
    private final int[] time;

    public static final String ID = "stone_kiln";

    public StoneKilnRecipe(NonNullList<Ingredient> ingredient, ItemStack output, int[] time) {
        this.inputItems = ingredient;
        this.output = output;
        this.time = time;
    }

    public int[] getTime() {
        return time;
    }

    @Override
    public boolean matches(RecipeInput recipeInput, Level level) {
        return this.inputItems.get(0).test(recipeInput.getItem(0));
    }

    @Override
    public ItemStack assemble(RecipeInput recipeInput, HolderLookup.Provider provider) {
        return output.copy();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return inputItems;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider provider) {
        return output.copy();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Serializer.INSTANCE;
    }

    @Override
    public RecipeType<?> getType() {
        return Type.INSTANCE;
    }

    public enum Type implements RecipeType<StoneKilnRecipe> {
        INSTANCE
    }

    public static class Serializer implements RecipeSerializer<StoneKilnRecipe> {
        public static final Serializer INSTANCE = new Serializer();

        private static final Codec<int[]> TIME_CODEC = Codec.either(Codec.INT, Codec.INT.listOf()).xmap(
                either -> either.map(i -> new int[]{i}, list -> list.stream().mapToInt(Integer::intValue).toArray()),
                array -> array.length == 1 ? Either.left(array[0]) : Either.right(Arrays.stream(array).boxed().toList())
        );

        public static final MapCodec<StoneKilnRecipe> CODEC = RecordCodecBuilder.mapCodec(instance ->
                instance.group(
                        Ingredient.CODEC_NONEMPTY.listOf().fieldOf("ingredients").forGetter(recipe -> recipe.inputItems),
                        ItemStack.CODEC.fieldOf("output").forGetter(recipe -> recipe.output),
                        TIME_CODEC.fieldOf("cooking_time").forGetter(recipe -> recipe.time)
                ).apply(instance, (ingredients, output, time) -> {
                    NonNullList<Ingredient> inputs = NonNullList.create();
                    inputs.addAll(ingredients);
                    return new StoneKilnRecipe(inputs, output, time);
                })
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, StoneKilnRecipe> STREAM_CODEC = StreamCodec.of(
                Serializer::toNetwork, Serializer::fromNetwork
        );

        @Override
        public MapCodec<StoneKilnRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, StoneKilnRecipe> streamCodec() {
            return STREAM_CODEC;
        }

        private static StoneKilnRecipe fromNetwork(RegistryFriendlyByteBuf buffer) {
            int ingredientCount = buffer.readVarInt();
            NonNullList<Ingredient> inputs = NonNullList.withSize(ingredientCount, Ingredient.EMPTY);
            for (int i = 0; i < ingredientCount; i++) {
                inputs.set(i, Ingredient.CONTENTS_STREAM_CODEC.decode(buffer));
            }
            int timeLength = buffer.readVarInt();
            int[] time = new int[timeLength];
            for (int i = 0; i < timeLength; i++) {
                time[i] = buffer.readVarInt();
            }
            ItemStack output = ItemStack.STREAM_CODEC.decode(buffer);
            return new StoneKilnRecipe(inputs, output, time);
        }

        private static void toNetwork(RegistryFriendlyByteBuf buffer, StoneKilnRecipe recipe) {
            buffer.writeVarInt(recipe.inputItems.size());
            for (Ingredient ingredient : recipe.inputItems) {
                Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, ingredient);
            }
            buffer.writeVarInt(recipe.time.length);
            for (int t : recipe.time) {
                buffer.writeVarInt(t);
            }
            ItemStack.STREAM_CODEC.encode(buffer, recipe.output);
        }
    }
}
