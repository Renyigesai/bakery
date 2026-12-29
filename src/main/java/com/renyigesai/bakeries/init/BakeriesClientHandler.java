package com.renyigesai.bakeries.init;

import com.google.common.collect.ImmutableList;
import com.renyigesai.bakeries.BakeriesMod;
import com.renyigesai.bakeries.client.model.decorate.FoxOvenModel;
import com.renyigesai.bakeries.client.render.block.*;
import com.renyigesai.bakeries.block.cake.CakeRollProcessingBlockEntityRender;
import com.renyigesai.bakeries.client.model.*;
import com.renyigesai.bakeries.block.powder_tank.PowderTankBlock;
import com.renyigesai.bakeries.client.render.entity.SofaEntityRender;
import com.renyigesai.bakeries.inventory.blender.BlenderScreen;
import com.renyigesai.bakeries.inventory.dough_crafting_table.DoughCraftingTableScreen;
import com.renyigesai.bakeries.inventory.fermentation_barrel.FermentationBarrelScreen;
import com.renyigesai.bakeries.inventory.fermentation_box.FermentationBoxScreen;
import com.renyigesai.bakeries.inventory.oven.OvenScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import java.util.Map;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class BakeriesClientHandler {

    /** 在客户端初始化阶段统一注册全部容器界面，避免公共菜单注册类引用客户端 Screen */
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(BakeriesMenuType.OVEN_MENU.get(), OvenScreen::new);
            MenuScreens.register(BakeriesMenuType.DOUGH_CRAFTING_TABLE_MENU.get(), DoughCraftingTableScreen::new);
            MenuScreens.register(BakeriesMenuType.BLENDER_MENU.get(), BlenderScreen::new);
            MenuScreens.register(BakeriesMenuType.FERMENTATION_BARREL_MENU.get(), FermentationBarrelScreen::new);
            MenuScreens.register(BakeriesMenuType.FERMENTATION_BOX_MENU.get(), FermentationBoxScreen::new);
        });
    }

    @SubscribeEvent
    public static void onRenders(EntityRenderersEvent.RegisterRenderers event){
        event.registerBlockEntityRenderer(BakeriesBlocks.MENU_ENTITY.get(), MenuBlockEntityRender::new);
        event.registerBlockEntityRenderer(BakeriesBlocks.WOOD_TRAY_ENTITY.get(), WoodTrayBlockEntityRender::new);
        event.registerBlockEntityRenderer(BakeriesBlocks.CAKE_ROLL_PROCESSING_ENTITY.get(), CakeRollProcessingBlockEntityRender::new);
        event.registerBlockEntityRenderer(BakeriesBlocks.CAKE_BOX_ENTITY.get(), CakeBoxBlockEntityRender::new);
        event.registerBlockEntityRenderer(BakeriesBlocks.STONE_KILN_ENTITY.get(), StoneKilnBlockEntityRender::new);
        event.registerBlockEntityRenderer(BakeriesBlocks.PIZZA_FLATBREAD_ENTITY.get(), PizzaFlatbreadBlockEntityRender::new);
        event.registerBlockEntityRenderer(BakeriesBlocks.MIX_BLOCK_ENTITY.get(), MixBlockEntityRender::new);
        event.registerBlockEntityRenderer(BakeriesBlocks.LUMINOUS_LIGHT_SIGN_ENTITY.get(), LuminousLightSignBlockEntityRender::new);
        event.registerBlockEntityRenderer(BakeriesBlocks.TOASTER_ENTITY.get(), ToasterBlockEntityRender::new);
        event.registerBlockEntityRenderer(BakeriesBlocks.BLENDER_ENTITY.get(), BlenderRenderer::new);
        event.registerBlockEntityRenderer(BakeriesBlocks.OVEN_BLOCK_ENTITY.get(), OvenRender::new);
        event.registerBlockEntityRenderer(BakeriesBlocks.MOKA_POT_ENTITY.get(), MokaPotRender::new);
        event.registerBlockEntityRenderer(BakeriesBlocks.FERMENTATION_BOX_ENTITY.get(), FermentationBoxRender::new);
        event.registerBlockEntityRenderer(BakeriesBlocks.BREAD_RACK_ENTITY.get(), BreadRackRender::new);
        event.registerBlockEntityRenderer(BakeriesBlocks.MAGNETIC_PLATE_ENTITY.get(), MagneticPlateRenderer::new);
        event.registerBlockEntityRenderer(BakeriesBlocks.CUSTOM_CAKE_ENTITY.get(), CustomCakeRenderer::new);
        event.registerBlockEntityRenderer(BakeriesBlocks.LIGHT_BOX_ENTITY.get(), LightBoxRender::new);
        event.registerBlockEntityRenderer(BakeriesBlocks.POWDER_TANK_ENTITY.get(), PowderTankRenderer::new);
        event.registerEntityRenderer(BakeriesEntityTypes.SOFA.get(), SofaEntityRender::new);
    }

    @SubscribeEvent
    public static void registerLayer(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BlenderModel.BLENDER, BlenderModel::createBodyLayer);
        event.registerLayerDefinition(OvenModel.OVEN, OvenModel::createBodyLayer);
        event.registerLayerDefinition(MokaPotModel.MOKA_POT, MokaPotModel::createBodyLayer);
        event.registerLayerDefinition(FermentationBoxModel.FERMENTATION_BOX, FermentationBoxModel::createBodyLayer);
        event.registerLayerDefinition(GlassBreadRackDoorModel.LAYER_LOCATION, GlassBreadRackDoorModel::createBodyLayer);

        event.registerLayerDefinition(FoxOvenModel.LAYER_LOCATION, FoxOvenModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void onRegisterModifyModel(ModelEvent.ModifyBakingResult event) {

        registerItemModel(new ResourceLocation(BakeriesMod.MODID, "eternal_baguette"),event);
        registerItemModel(new ResourceLocation(BakeriesMod.MODID, "long_egg_tart"),event);
        renderBlockModel(BakeriesBlocks.LUMINOUS_LIGHT_SIGN.get(), event);
        renderBlockModel(BakeriesBlocks.LIGHT_BOX.get(), event);

        Map<ResourceLocation, BakedModel> modelRegistry = event.getModels();
        ModelResourceLocation baseLocation = new ModelResourceLocation(new ResourceLocation(BakeriesMod.MODID,"custom_cake"), "inventory");
        BakedModel model = modelRegistry.get(baseLocation);
        if (model != null) {
            modelRegistry.put(baseLocation, new CustomCakeModel(model));
        }

        for (BlockState state : BakeriesBlocks.POWDER_TANK.get().getStateDefinition().getPossibleStates()) {
            if (state.getValue(PowderTankBlock.STACKED) || state.getValue(PowderTankBlock.LEVEL) == 0) {
                continue;
            }
            ModelResourceLocation location = BlockModelShaper.stateToModelLocation(state);
            BakedModel blockModel = modelRegistry.get(location);
            if (blockModel != null) {
                modelRegistry.put(location, new PowderTankBakedModel(blockModel));
            }
        }

    }

    @SubscribeEvent
    public static void onAdditionalModel(ModelEvent.RegisterAdditional event) {
        Minecraft minecraft = Minecraft.getInstance();
        ResourceManager manager = minecraft.getResourceManager();

        Map<ResourceLocation, Resource> resources = manager.listResources(
                "models/cake_part",
                rl -> rl.getPath().endsWith(".json")
        );

        for (Map.Entry<ResourceLocation, Resource> entry : resources.entrySet()) {
            ResourceLocation fullPath = entry.getKey();
            if (!fullPath.getNamespace().equals(BakeriesMod.MODID)){
                continue;
            }
            String path = fullPath.getPath();
            String prefix = "models/cake_part/";
            if (!path.startsWith(prefix) || !path.endsWith(".json")){
                continue;
            }

            String fileName = path.substring(prefix.length(), path.length() - 5);
            ResourceLocation modelId = new ResourceLocation(BakeriesMod.MODID, "cake_part/" + fileName);
            event.register(modelId);
        }

    }

    private static void registerItemModel(ResourceLocation itemId, ModelEvent.ModifyBakingResult event){
        ModelResourceLocation itemModelKey = new ModelResourceLocation(itemId, "inventory");
        BakedModel originalModel = event.getModels().get(itemModelKey);
        if (originalModel != null) {
            FullbrightBakedModel fullbrightModel = new FullbrightBakedModel(originalModel);
            event.getModels().put(itemModelKey, fullbrightModel);
        }

    }

    private static void renderBlockModel(Block block,ModelEvent.ModifyBakingResult event){
        ImmutableList<BlockState> possibleStates = block.getStateDefinition().getPossibleStates();
        for (BlockState state : possibleStates) {
            ModelResourceLocation modelResourceLocation = BlockModelShaper.stateToModelLocation(state);
            BakedModel bakedModel = event.getModels().get(modelResourceLocation);
            FullbrightBakedModel fullbrightBakedModel = new FullbrightBakedModel(bakedModel);
            event.getModels().put(modelResourceLocation,fullbrightBakedModel);
        }
    }
}
