package com.renyigesai.bakeries.compat.create;

import com.renyigesai.bakeries.item.CustomCakeItem;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

public class CreateCompat {

    public static void onUseBlazeBurner(PlayerInteractEvent.RightClickBlock event){
        Player player = event.getEntity();
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        ItemStack itemInHand = player.getItemInHand(event.getHand());
        BlockState blockState = level.getBlockState(pos);
        Block block = BuiltInRegistries.BLOCK.get(new ResourceLocation("create","blaze_burner"));
        if (CustomCakeItem.contains(itemInHand,"bakeries:blaze_cake") && blockState.is(block)){
            event.setCanceled(true);
            Item cake = BuiltInRegistries.ITEM.get(new ResourceLocation("create", "blaze_cake"));
            boolean doNotConsume = player.isCreative();
            boolean forceOverflow = !(player instanceof FakePlayer);
            // 客户端仅模拟校验，避免在客户端误改燃烧室状态或重复消耗蛋糕
            InteractionResultHolder<ItemStack> res = BlazeBurnerBlock.tryInsert(blockState, level, pos, new ItemStack(cake), doNotConsume, forceOverflow, level.isClientSide);
            if (!level.isClientSide && res.getResult().consumesAction()){
                ((CustomCakeItem)itemInHand.getItem()).consume(itemInHand,player);
            }
            event.setCancellationResult(res.getResult().consumesAction() ? InteractionResult.SUCCESS : InteractionResult.PASS);
        }
    }

}
