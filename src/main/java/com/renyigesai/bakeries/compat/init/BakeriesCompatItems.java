package com.renyigesai.bakeries.compat.init;

import com.renyigesai.bakeries.BakeriesMod;
import com.renyigesai.bakeries.api.block.PileBlock;
import com.renyigesai.bakeries.api.item.PileItem;
import com.renyigesai.bakeries.compat.CompatMod;
import com.renyigesai.bakeries.compat.farmersdelight.FarmersDelightCompat;
import com.renyigesai.bakeries.compat.kaleidoscopecookery.KaleidoscopeCookeryCompat;
import com.renyigesai.bakeries.init.BakeriesBlocks;
import com.renyigesai.bakeries.init.BakeriesFoodProperties;
import com.renyigesai.bakeries.init.BakeriesItems;
import com.renyigesai.bakeries.item.ColdDrinkItem;
import com.renyigesai.bakeries.item.EffectTooltipBlockItem;
import com.renyigesai.bakeries.item.GarlicFlavoredBaguetteItem;
import com.renyigesai.bakeries.util.ItemUtils;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class BakeriesCompatItems {
    public static final DeferredRegister<Item> REGISTER = DeferredRegister.create(ForgeRegistries.ITEMS, BakeriesMod.MODID);
    public static final RegistryObject<Item> RICE_BREAD;
    public static final RegistryObject<Item> SALMON_SANDWICH;
    public static final RegistryObject<Item> GARLIC_FLAVORED_BAGUETTE;
    public static final RegistryObject<Item> ORANGE_AMERICAN;
    public static final RegistryObject<Item> YUNTUI_MOONCAKE;
    public static final RegistryObject<Item> TRAY_YUNTUI_MOONCAKE;
    public static final RegistryObject<Item> CREAM_MUSHROOM_SOUP_WITH_BAGUETTE;
    public static final RegistryObject<Item> DONGPO_PORK_HAMBURG;

    static {
        RICE_BREAD = foodBlockItem(BakeriesBlocks.RICE_BREAD,
                CompatMod.FARMER_S_DELIGHT ? FarmersDelightCompat.getRiceBreadFoodProperties() : BakeriesFoodProperties.RICE_BREAD,
                true, false);
        SALMON_SANDWICH = foodBlockItem(BakeriesBlocks.SALMON_SANDWICH,BakeriesFoodProperties.SALMON_SANDWICH,true,false, ItemUtils.ADVANCED);
        ORANGE_AMERICAN = coldDrinkItem(BakeriesBlocks.ORANGE_AMERICAN,BakeriesFoodProperties.ORANGE_AMERICAN,true,3,3,true,4);
        GARLIC_FLAVORED_BAGUETTE = REGISTER.register("garlic_flavored_baguette",()->new GarlicFlavoredBaguetteItem(BakeriesBlocks.GARLIC_FLAVORED_BAGUETTE.get(),PileBlock.integerProperty,new Item.Properties().food(BakeriesFoodProperties.GARLIC_FLAVORED_BAGUETTE).rarity(ItemUtils.ADVANCED),true,false));
        YUNTUI_MOONCAKE = foodBlockItem(BakeriesBlocks.YUNTUI_MOONCAKE,BakeriesFoodProperties.YUNTUI_MOONCAKE);
        TRAY_YUNTUI_MOONCAKE = block(BakeriesBlocks.TRAY_YUNTUI_MOONCAKE);
        CREAM_MUSHROOM_SOUP_WITH_BAGUETTE = REGISTER.register("cream_mushroom_soup_with_baguette", () -> new EffectTooltipBlockItem(
                BakeriesBlocks.CREAM_MUSHROOM_SOUP_WITH_BAGUETTE.get(),
                new Item.Properties()
                        .food(CompatMod.KALEIDOSCOPE_COOKERY
                                ? KaleidoscopeCookeryCompat.getCreamMushroomSoupWithBaguetteFoodProperties()
                                : BakeriesFoodProperties.CREAM_MUSHROOM_SOUP_WITH_BAGUETTE)
                        .stacksTo(16)
                        .craftRemainder(Items.FLOWER_POT),
                true));
        DONGPO_PORK_HAMBURG = foodBlockItem(BakeriesBlocks.DONGPO_PORK_HAMBURG,
                CompatMod.KALEIDOSCOPE_COOKERY
                        ? KaleidoscopeCookeryCompat.getDongpoPorkHamburgFoodProperties()
                        : BakeriesFoodProperties.DONGPO_PORK_HAMBURG,
                true, false, ItemUtils.ADVANCED);
    }

    private static RegistryObject<Item> foodBlockItem(RegistryObject<Block> block, FoodProperties foodProperties) {
        return REGISTER.register(block.getId().getPath(), () -> new PileItem(block.get(), PileBlock.integerProperty,new Item.Properties().food(foodProperties)));
    }

    private static RegistryObject<Item> foodBlockItem(RegistryObject<Block> block, FoodProperties foodProperties, Rarity rarity) {
        return REGISTER.register(block.getId().getPath(), () -> new PileItem(block.get(), PileBlock.integerProperty,new Item.Properties().food(foodProperties).rarity(rarity)));
    }

    private static RegistryObject<Item> foodBlockItem(RegistryObject<Block> block, FoodProperties foodProperties,boolean effectTooltip,boolean customField) {
        return REGISTER.register(block.getId().getPath(), () -> new PileItem(block.get(), PileBlock.integerProperty, new Item.Properties().food(foodProperties),effectTooltip,customField));
    }

    private static RegistryObject<Item> foodBlockItem(RegistryObject<Block> block, FoodProperties foodProperties,boolean effectTooltip,boolean customField,Rarity rarity) {
        return REGISTER.register(block.getId().getPath(), () -> new PileItem(block.get(), PileBlock.integerProperty, new Item.Properties().food(foodProperties).rarity(rarity),effectTooltip,customField));
    }

    private static RegistryObject<Item> coldDrinkItem(RegistryObject<Block> block,FoodProperties foodProperties,boolean is_thirst,int thirst,int quenched,boolean toolTips,int upEffect) {
        // 修正末尾实参为 upEffect，确保冷饮效果等级上限生效
        return REGISTER.register(block.getId().getPath(), () -> new ColdDrinkItem(block.get(),new Item.Properties().craftRemainder(BakeriesItems.DRINK_CUP.get()).food(foodProperties),is_thirst,thirst,quenched,toolTips,false,upEffect));
    }

    private static RegistryObject<Item> block(RegistryObject<Block> block) {
        return REGISTER.register(block.getId().getPath(), () -> new BlockItem(block.get(), new Item.Properties()));
    }

}
