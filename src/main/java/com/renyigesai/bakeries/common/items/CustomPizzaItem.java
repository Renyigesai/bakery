package com.renyigesai.bakeries.common.items;

import com.renyigesai.bakeries.common.blocks.pizza.CustomPizzaBlockEntity;
import com.renyigesai.bakeries.common.init.BakeriesItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

public class CustomPizzaItem extends BlockItem {
    public CustomPizzaItem(Block block) {
        super(block, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
    }

    public CustomPizzaItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    public List<ItemStack> getInventoryList(ItemStack stack) {
        List<ItemStack> stacks = new ArrayList<>();
        ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
        if (contents != null) {
            for (int i = 0; i < Math.min(4, contents.getSlots()); i++) {
                stacks.add(contents.getStackInSlot(i));
            }
        }
        return stacks;
    }

    @Override
    public InteractionResult place(BlockPlaceContext pContext) {
        if (!pContext.getItemInHand().is(BakeriesItems.CUSTOM_PIZZA.get())) {
            return InteractionResult.FAIL;
        }
        super.place(pContext);
        List<ItemStack> inventoryList = getInventoryList(pContext.getItemInHand());
        if (!inventoryList.isEmpty()) {
            Level level = pContext.getLevel();
            BlockPos pos = pContext.getClickedPos();
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof CustomPizzaBlockEntity entity) {
                for (int i = 0; i < entity.getInventory().getSlots(); i++) {
                    ItemStack itemStack = i < inventoryList.size() ? inventoryList.get(i) : ItemStack.EMPTY;
                    if (!itemStack.isEmpty()) {
                        entity.getInventory().setStackInSlot(i, itemStack);
                    }
                }
                List<Object> nutritionAndSaturationMod = getNutritionAndSaturationMod(inventoryList);
                entity.setFoodProperties((int) nutritionAndSaturationMod.get(0), (float) nutritionAndSaturationMod.get(1));
            }
        }
        return InteractionResult.SUCCESS;
    }

    public List<Object> getNutritionAndSaturationMod(List<ItemStack> stacks) {
        List<Object> list = new ArrayList<>();
        int nutrition = 0;
        float saturationMod = 0.0f;
        int i = 0;
        for (ItemStack itemStack : stacks) {
            FoodProperties foodProperties = itemStack.get(DataComponents.FOOD);
            if (foodProperties != null) {
                nutrition += foodProperties.nutrition();
                saturationMod += foodProperties.saturation();
                i++;
            }
        }
        int x = 1;
        if (i != 0) {
            x = i;
        }
        list.add(nutrition / x + 4);
        list.add(saturationMod / x + 0.5F);
        return list;
    }

    @Override
    public void appendHoverText(ItemStack pStack, Item.TooltipContext pContext, List<Component> pTooltip, TooltipFlag pFlag) {
        super.appendHoverText(pStack, pContext, pTooltip, pFlag);
        pTooltip.add(Component.literal(Component.translatable("item.bakeries.custom_containing.tips").getString()).withStyle(ChatFormatting.BLUE));
        List<ItemStack> inventoryList = getInventoryList(pStack);
        if (!inventoryList.isEmpty()) {
            for (ItemStack itemStack : inventoryList) {
                if (!itemStack.isEmpty()) {
                    pTooltip.add(Component.literal(itemStack.getItem().getName(itemStack).getString()).withStyle(ChatFormatting.GRAY));
                }
            }
        }
    }
}
