package com.renyigesai.bakeries.common.event;

import com.renyigesai.bakeries.BakeriesConfig;
import com.renyigesai.bakeries.BakeriesMod;
import com.renyigesai.bakeries.api.block.IKnifeCutBlock;
import com.renyigesai.bakeries.api.event.*;
import com.renyigesai.bakeries.common.client.LookBlockEntityRegistries;
import com.renyigesai.bakeries.common.init.BakeriesAttributes;
import com.renyigesai.bakeries.common.init.BakeriesBlocks;
import com.renyigesai.bakeries.common.init.BakeriesDataComponents;
import com.renyigesai.bakeries.common.init.BakeriesItems;
import com.renyigesai.bakeries.common.items.BaguetteItem;
import com.renyigesai.bakeries.common.items.RepeatEatItem;
import com.renyigesai.bakeries.common.utils.ItemUtils;
import com.renyigesai.bakeries.common.utils.ModIsLoaded;
import com.renyigesai.bakeries.common.utils.WorldUtils;
import com.renyigesai.bakeries.common.utils.measurer.CakeEffectRules;
import com.renyigesai.bakeries.common.utils.measurer.CakePartMeasurer;
import com.renyigesai.bakeries.integration.create.CreateCompat;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

@EventBusSubscriber(modid = BakeriesMod.MODID)
public class BakeriesEvents {

    @SubscribeEvent
    public static void createDefaultAttributes(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER,BakeriesAttributes.DOWN);
    }

    @SubscribeEvent
    public static void onUseCreeper(PlayerInteractEvent.EntityInteract event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        Player entity = event.getEntity();
        Entity target = event.getTarget();
        if (entity != null && entity.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof BaguetteItem && target instanceof Creeper creeper) {
            Level level = entity.level();
            if (!level.isClientSide()) {
                double x = target.getX();
                double y = target.getY();
                double z = target.getZ();
                ItemStack hand = entity.getItemInHand(InteractionHand.MAIN_HAND);
                if (creeper.getRandom().nextInt(3) == 0) {
                    target.spawnAtLocation(new ItemStack(BakeriesItems.MUSIC_DISC_BAKING_IN_PROGRESS.get()));
                }
                consumeBaguette(entity, hand);
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.BREAD)), x, y + target.getBbHeight() / 2.0, z, 6, 0.15D, 0.15D, 0.15D, 0.05D);
                }
                level.playSound(null, BlockPos.containing(x, y, z), SoundEvents.GENERIC_EAT, SoundSource.PLAYERS);
            }
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    private static void consumeBaguette(Player player, ItemStack hand) {
        if (player.getAbilities().instabuild) {
            return;
        }
        if (RepeatEatItem.isRepeatEat(hand)) {
            int eatCount = hand.getOrDefault(BakeriesDataComponents.EAT_COUNT, -1);
            if (eatCount - 1 <= 0) {
                hand.shrink(1);
            } else {
                hand.set(BakeriesDataComponents.EAT_COUNT, eatCount - 1);
            }
        } else if (hand.isDamageableItem()) {
            if (hand.getDamageValue() == hand.getMaxDamage() - 1) {
                hand.shrink(1);
            } else {
                hand.hurtAndBreak(1, player, LivingEntity.getSlotForHand(InteractionHand.MAIN_HAND));
            }
        }
    }

    @SubscribeEvent
    public static void onUseVillager(PlayerInteractEvent.EntityInteract event) {
        Player entity = event.getEntity();
        if (event.getHand() != entity.getUsedItemHand())
            return;
        ItemStack hand = entity.getItemInHand(InteractionHand.MAIN_HAND);
        Entity target = event.getTarget();
        if (hand.is(BakeriesItems.ICED_LATTE.get()) && target instanceof Villager villager){
            if (event.isCanceled()) {
                event.setCanceled(true);
            }
            if (!villager.level().isClientSide()){
                villager.restock();
                villager.numberOfRestocksToday = 0;
            }
            RepeatEatItem.repeatEatItemHurt(entity,hand,new ItemStack(BakeriesItems.DRINK_CUP.get()));
            villager.level().playSound(null, BlockPos.containing(villager.getX(),villager.getY(),villager.getZ()), SoundEvents.GENERIC_DRINK, SoundSource.BLOCKS);
        }
    }

    @SubscribeEvent
    public static void onRightClickEgg(PlayerInteractEvent.RightClickItem event) {
        Player entity = event.getEntity();
        Level level = event.getLevel();
            ItemStack mainHandItem = entity.getMainHandItem();
            ItemStack offhandItem = entity.getOffhandItem();
            if (offhandItem.is(BakeriesItems.BREAD_KNIFE.get()) && mainHandItem.is(Items.EGG)) {
                if (!level.isClientSide()) {
                    event.setCanceled(true);
                    mainHandItem.shrink(1);
                    ItemUtils.givePlayerItem(entity, new ItemStack(BakeriesItems.WHOLE_EGG.get()));
                    if (!entity.getAbilities().instabuild) {
                        offhandItem.hurtAndBreak(1,entity, EquipmentSlot.OFFHAND);
                    }
                }
                level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), SoundEvents.TURTLE_EGG_BREAK, SoundSource.PLAYERS, 1.0F, 1.0F, false);
            }
    }

    @SubscribeEvent
    public static void onLookBlock(PlayerLookBlockEvent event){
        Level level = event.getPlayer().level();
        Player player = event.getPlayer();
        BlockPos blockPos = event.getBlockPos();
        BlockEntity blockEntity = level.getBlockEntity(blockPos);
        if (blockEntity != null){
            LookBlockEntityRegistries.setBlocks(player,blockEntity);
            return;
        }
        Map<UUID, BlockEntity> blocks = LookBlockEntityRegistries.getBlocks();
        if (blocks.get(player.getUUID()) != null){
            blocks.remove(player.getUUID());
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
                    if (!WorldUtils.isDoneAdvancement(player,level,ResourceLocation.fromNamespaceAndPath("bakeries","get_flat_croissant"))){
                        if (player instanceof ServerPlayer serverPlayer){
                            AdvancementHolder advancement = serverPlayer.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath("bakeries","get_flat_croissant"));
                            if (advancement != null) {
                                serverPlayer.getAdvancements().award(advancement, "witness_anvil_fall");
                            }
                        }
                    }
                });
                break;
            }
        }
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
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!BakeriesConfig.provideTutorialBooks){
            return;
        }

        Player entity = event.getEntity();
        if (!ModList.get().isLoaded("patchouli")){
            if (!entity.level().isClientSide){
                entity.displayClientMessage(Component.translatable("tooltips.bakeries.player_logged_in"), false);
                return;
            }
        }
        boolean root = WorldUtils.isDoneAdvancement(entity,entity.level(),ResourceLocation.fromNamespaceAndPath("bakeries","root"));
        if (!root){
            LootTable lootTables = WorldUtils.getLootTables( ResourceLocation.fromNamespaceAndPath("bakeries","game/grant_patchi_book"), entity.level());
            List<ItemStack> fromLootTableItemStack = WorldUtils.getFromLootTableItemStack(lootTables, entity.level(), entity.getOnPos());
            for (ItemStack itemStack : fromLootTableItemStack) {
                ItemUtils.givePlayerItem(entity, itemStack);
            }
        }
    }

    @SubscribeEvent
    public static void onNewYearPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        boolean hasAdvancement = WorldUtils.isDoneAdvancement(player, player.level(), ResourceLocation.fromNamespaceAndPath("bakeries", "game/new_year"));
        AdvancementHolder advancement = player.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath("bakeries", "game/new_year"));
        if (advancement == null) return;
        Calendar calendar = Calendar.getInstance();
        boolean newYear = (calendar.get(Calendar.MONTH) + 1 == 1 && calendar.get(Calendar.DATE) <= 3);
        if (newYear) {
            if (!hasAdvancement) {
                player.getAdvancements().award(advancement, "new_year");
                ItemUtils.givePlayerItem(player, new ItemStack(BakeriesItems.CHAR_SIU_PASTRY.get(), 6));
                player.displayClientMessage(Component.translatable("tooltip.bakeries.new_year").withStyle(ChatFormatting.GOLD), false);
            }
        } else {
            if (hasAdvancement) {
                player.getAdvancements().revoke(advancement, "new_year");
            }
        }
    }

    @SubscribeEvent
    public static void addPackFinders(AddPackFindersEvent event) {
        event.addPackFinders(ResourceLocation.fromNamespaceAndPath("bakeries","resourcepacks/b_2d_icon"),PackType.CLIENT_RESOURCES,Component.translatable("pack.bakeries.2d_icon"),PackSource.DEFAULT,false,Pack.Position.TOP);
        event.addPackFinders(ResourceLocation.fromNamespaceAndPath("bakeries","resourcepacks/b_gui"),PackType.CLIENT_RESOURCES,Component.translatable("pack.bakeries.gui"),PackSource.DEFAULT,false,Pack.Position.TOP);
        event.addPackFinders(ResourceLocation.fromNamespaceAndPath("bakeries","resourcepacks/b_xiris"),PackType.CLIENT_RESOURCES,Component.translatable("pack.bakeries.xiris"),PackSource.DEFAULT,false,Pack.Position.TOP);
    }

    @SubscribeEvent
    public static void onDropSeed(SnifferDropSeedEvent event){
        if (event.getLevel() instanceof ServerLevel serverLevel){
            BlockPos pos = event.getBlockPos();
            Holder<Biome> biomeHolder = event.getLevel().getBiome(pos);
            if (biomeHolder.is(BiomeTags.IS_JUNGLE)) {
                ItemEntity itemEntity = new ItemEntity(event.getLevel(), pos.getX(), pos.getY(), pos.getZ(), new ItemStack(BakeriesItems.RAW_COFFEE_BEAN.get()));
                serverLevel.addFreshEntity(itemEntity);
            }
        }
    }

    @SubscribeEvent
    public static void onMaceHurt(MaceHurtEvent event){
        LivingEntity attacker = event.attacker;
        Level level = attacker.level();
        if (level instanceof ServerLevel serverLevel){
            serverLevel.getEntitiesOfClass(ItemEntity.class,attacker.getBoundingBox().inflate(3.5)).forEach(item -> {
                Item itemStack = maceCraftMap().get(item.getItem().getItem());
                if (itemStack != null){
                    double x = item.getX();
                    double y = item.getY();
                    double z = item.getZ();
                    int count = item.getItem().getCount();
                    item.remove(Entity.RemovalReason.DISCARDED);
                    ItemUtils.spawnItemEntity(level, new ItemStack(itemStack,count),x,y,z, Vec3.ZERO);
                }
            });
        }
    }

    private static Map<Item,Item> maceCraftMap(){
        Map<Item,Item> items = new HashMap<>();
        items.put(Items.WHEAT,BakeriesItems.WHOLE_WHEAT_FLOUR.get());
        items.put(Items.COCOA_BEANS,BakeriesItems.COCOA_POWDER.get());
        items.put(BakeriesItems.CROISSANT.get(),BakeriesItems.FLAT_CROISSANT.get());
        return items;
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        CakePartMeasurer.cakePartMeasurerBuilder();
        initCakeEffectRules();
    }

    private static void initCakeEffectRules(){
        CakeEffectRules.clearRules();
        CakeEffectRulesRegistrationEvent event = new CakeEffectRulesRegistrationEvent();
        event.registerRule(CakeEffectRules::tooDisgusting);
        event.registerRule(CakeEffectRules::amplification);
        NeoForge.EVENT_BUS.post(event);

        for (Function<List<MobEffectInstance>, List<MobEffectInstance>> rule : event.getRules()) {
            CakeEffectRules.registerRule(rule);
        }
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // Register Oven
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                BakeriesBlocks.Entities.OVEN_BLOCK_ENTITY.get(),
                (blockEntity, side) -> blockEntity.getItemHandler()
        );

        // Register Blender
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                BakeriesBlocks.Entities.BLENDER_ENTITY.get(),
                (blockEntity, side) -> blockEntity.getCapabilitieHandler()
        );

        // Register Toaster
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                BakeriesBlocks.Entities.TOASTER_ENTITY.get(),
                (blockEntity, side) -> blockEntity.getItems()
        );

        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                BakeriesBlocks.Entities.FERMENTATION_BOX_ENTITY.get(),
                (blockEntity, side) -> blockEntity.getHandlerItems()
        );
    }

    @SubscribeEvent
    public static void onUseBlazeBurner(PlayerInteractEvent.RightClickBlock event){
        if (ModIsLoaded.CREATE){
            CreateCompat.onUseBlazeBurner(event);
        }
    }
}
