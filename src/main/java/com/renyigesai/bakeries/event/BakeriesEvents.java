package com.renyigesai.bakeries.event;

import com.renyigesai.bakeries.BakeriesMod;
import com.renyigesai.bakeries.api.block.IKnifeCutBlock;
import com.renyigesai.bakeries.api.event.AnvilLandingEvent;
import com.renyigesai.bakeries.api.event.CakeEffectRulesRegistrationEvent;
import com.renyigesai.bakeries.compat.CompatMod;
import com.renyigesai.bakeries.compat.create.CreateCompat;
import com.renyigesai.bakeries.config.BakeriesConfig;
import com.renyigesai.bakeries.init.BakeriesItems;
import com.renyigesai.bakeries.item.*;
import com.renyigesai.bakeries.util.ItemUtils;
import com.renyigesai.bakeries.util.WorldUtil;
import com.renyigesai.bakeries.util.measurer.CakeEffectRules;
import com.renyigesai.bakeries.util.measurer.CakePartMeasurer;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

import java.util.*;
import java.util.function.Function;

@Mod.EventBusSubscriber
public class BakeriesEvents {

    @SubscribeEvent
    public static void onUseCreeper(PlayerInteractEvent.EntityInteract event){
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        Player entity = event.getEntity();
        Entity target = event.getTarget();
        if (entity != null && entity.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof BaguetteItem baguetteItem && target instanceof Creeper creeper){
            Level level = entity.level();
            // 仅在服务端主手结算交互，避免客户端生成幽灵唱片及双端重复消耗法棍
            if (!level.isClientSide()) {
                double x = target.getX();
                double y = target.getY();
                double z = target.getZ();
                ItemStack hand = entity.getItemInHand(InteractionHand.MAIN_HAND);
                if (creeper.getRandom().nextInt(3) == 0) {
                    target.spawnAtLocation(new ItemStack(BakeriesItems.MUSIC_DISC_BAKING_IN_PROGRESS.get()));
                }
                baguetteItem.consume(hand, entity);
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.BREAD)), x, y + target.getBbHeight() / 2.0, z, 6, 0.15D, 0.15D, 0.15D, 0.05D);
                }
                level.playSound(null, BlockPos.containing(x, y, z), SoundEvents.GENERIC_EAT, SoundSource.PLAYERS);
            }
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onUseVillager(PlayerInteractEvent.EntityInteract event) {
        Player entity = event.getEntity();
        if (event.getHand() != entity.getUsedItemHand())
            return;
        ItemStack hand = entity.getItemInHand(InteractionHand.MAIN_HAND);
        Entity target = event.getTarget();
        if (hand.getItem() instanceof ColdDrinkItem drinkItem && target instanceof Villager villager){
            if (event.isCancelable()) {
                event.setCanceled(true);
            }
            // 仅在服务端执行补货与消耗，避免客户端状态不同步
            if (!villager.level().isClientSide()) {
                villager.restock();
                villager.numberOfRestocksToday = 0;
                ItemStack remaining = drinkItem.consume(hand, entity);
                // 仅当返回新的非空容器物品时返还给玩家，避免将原主手引用重复加入背包
                if (!remaining.isEmpty() && remaining != hand) {
                    ItemUtils.givePlayerItem(entity, remaining);
                }
                villager.level().playSound(null, BlockPos.containing(villager.getX(),villager.getY(),villager.getZ()), SoundEvents.GENERIC_DRINK, SoundSource.BLOCKS);
            }
        }
    }

    @SubscribeEvent
    public static void onRightClickEgg(PlayerInteractEvent.RightClickItem event) {
        Player entity = event.getEntity();
        Level level = event.getLevel();
        if (entity == null || level == null) {
            return;
        }
            ItemStack mainHandItem = entity.getMainHandItem();
            ItemStack offhandItem = entity.getOffhandItem();
            if (offhandItem.getItem() instanceof BreadKnifeItem && mainHandItem.is(Items.EGG)) {
                if (!level.isClientSide()) {
                    event.setCanceled(true);
                    mainHandItem.shrink(1);
                    ItemUtils.givePlayerItem(entity, new ItemStack(BakeriesItems.WHOLE_EGG.get()));
                    if (!entity.getAbilities().instabuild) {
                        offhandItem.hurtAndBreak(1,entity, (p_41300_) -> p_41300_.broadcastBreakEvent(entity.getUsedItemHand()));
                    }
                }
                level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), SoundEvents.TURTLE_EGG_BREAK, SoundSource.PLAYERS, 1.0F, 1.0F, false);
            }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!BakeriesConfig.provideTutorialBooks){
            return;
        }

        Player entity = event.getEntity();
        if (!ModList.get().isLoaded("patchouli")){
            if (!entity.level().isClientSide){
                entity.displayClientMessage(Component.translatable("tip.bakeries.player_logged_in"), false);
                return;
            }
        }
        boolean root = WorldUtil.isDoneAdvancement(entity,entity.level(),new ResourceLocation("bakeries","root"));
        if (!root){
            LootTable lootTables = WorldUtil.getLootTables("grant_patchi_book", entity.level(),"bakeries");
            List<ItemStack> fromLootTableItemStack = WorldUtil.getFromLootTableItemStack(lootTables, entity.level(), entity.getOnPos());
            for (ItemStack itemStack : fromLootTableItemStack) {
                ItemUtils.givePlayerItem(entity, itemStack);
            }
        }
    }

    @SubscribeEvent
    public static void onNewYearPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        boolean hasAdvancement = WorldUtil.isDoneAdvancement(player, player.level(), new ResourceLocation("bakeries","game/new_year"));
        Advancement advancement = player.server.getAdvancements().getAdvancement(new ResourceLocation("bakeries","game/new_year"));
        if (advancement == null) return;
        Calendar calendar = Calendar.getInstance();
        boolean newYear = (calendar.get(Calendar.MONTH) + 1 == 1 && calendar.get(Calendar.DATE) <= 3);
        if (newYear) {
            if (!hasAdvancement) {
                player.getAdvancements().award(advancement, "new_year");
                ItemUtils.givePlayerItem(player, new ItemStack(BakeriesItems.CHAR_SIU_PASTRY.get(),6));
                if (!player.level().isClientSide){
                    player.displayClientMessage(Component.translatable("tooltip.bakeries.new_year").withStyle(ChatFormatting.GOLD), false);
                }
            }
        } else {
            if (hasAdvancement) {
                player.getAdvancements().revoke(advancement, "new_year");
            }
        }
    }

    @SubscribeEvent
    public static void onAnvilLanding(AnvilLandingEvent event){
        Entity entity = event.getEntity();
        Level level = event.getLevel();
        List<Entity> entities = level.getEntities(entity, entity.getBoundingBox(), (e) -> e instanceof ItemEntity);
        for (Entity item : entities) {
            if (item instanceof ItemEntity itemEntity && itemEntity.getItem().is(BakeriesItems.CROISSANT.get())){
                double x = itemEntity.getX();
                double y = itemEntity.getY();
                double z = itemEntity.getZ();
                if (itemEntity.getItem().getCount() == 1){
                    itemEntity.remove(Entity.RemovalReason.DISCARDED);
                }else {
                    ItemStack itemStack = new ItemStack(BakeriesItems.CROISSANT.get());
                    itemStack.setCount(itemEntity.getItem().getCount()-1);
                    itemEntity.setItem(itemStack);
                }
                level.addFreshEntity(new ItemEntity(level,x,y,z,new ItemStack(BakeriesItems.FLAT_CROISSANT.get())));
                List<Player> players = level.getEntitiesOfClass(Player.class,entity.getBoundingBox().inflate(6));
                players.forEach(player -> {
                    if (!WorldUtil.isDoneAdvancement(player,level,new ResourceLocation("bakeries","get_flat_croissant"))){
                        if (player instanceof ServerPlayer serverPlayer){
                            Advancement advancement = serverPlayer.server.getAdvancements().getAdvancement(new ResourceLocation("bakeries","get_flat_croissant"));
                            if (advancement != null) {
                                serverPlayer.getAdvancements().award(advancement,"witness_anvil_fall");
                            }
                        }
                    }
                });
                break;
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerDrop(LivingDeathEvent event) {
        Entity entity = event.getEntity();
        Entity source = event.getSource().getEntity();
        if (entity instanceof Player player) {
            if (source instanceof LivingEntity living && living.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof EternalBaguetteItem){
                ItemStack headStack = new ItemStack(Items.PLAYER_HEAD);
                headStack.getOrCreateTag().putString("SkullOwner", player.getName().getString());
                player.drop(headStack, true, false);
            }
        }
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        CakePartMeasurer.cakePartMeasurerBuilder();
        initCakeEffectRules();
    }

    private static void initCakeEffectRules(){
        // 每次服务端启动时先清空旧规则，保证单人或局域网重进存档时的注册幂等性
        CakeEffectRules.clearRules();
        CakeEffectRulesRegistrationEvent event = new CakeEffectRulesRegistrationEvent();
        event.registerRule(CakeEffectRules::tooDisgusting);
        event.registerRule(CakeEffectRules::amplification);
        MinecraftForge.EVENT_BUS.post(event);

        for (Function<List<MobEffectInstance>, List<MobEffectInstance>> rule : event.getRules()) {
            CakeEffectRules.registerRule(rule);
        }
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event){
        CakePartMeasurer.loadAllClientPartsType(event);
    }

    @SubscribeEvent
    public static void onUseKnifeBlock(PlayerInteractEvent.RightClickBlock event){
        Player player = event.getEntity();
        ItemStack itemStack = event.getItemStack();
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState blockState = level.getBlockState(pos);
        Block block = blockState.getBlock();
        if (block instanceof IKnifeCutBlock iKnifeCutBlock){
            if (iKnifeCutBlock.isKnifeItem(itemStack) && iKnifeCutBlock.isCut(blockState)){
                event.setCanceled(true);
                iKnifeCutBlock.cut(level, blockState, pos,(LivingEntity) player,itemStack,event.getHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
                event.setCancellationResult(InteractionResult.SUCCESS);
            }
        }
    }

    @SubscribeEvent
    public static void onUseBlazeBurner(PlayerInteractEvent.RightClickBlock event){
        if (CompatMod.CREATE){
            CreateCompat.onUseBlazeBurner(event);
        }
    }

}
