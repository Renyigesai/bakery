package com.renyigesai.bakeries.util.measurer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.renyigesai.bakeries.BakeriesMod;
import com.renyigesai.bakeries.block.custom_cake.CakePartData;
import com.renyigesai.bakeries.network.CakePartTypeSyncS2CPacket;
import com.renyigesai.bakeries.network.Messages;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class CakePartMeasurer {
    public final Gson GSON;
    public static final String CAKE_BASE = "bakeries:cake_base";
    public static final String CAKE_FILLING = "bakeries:cake_filling";
    public static final String CAKE_CREAM = "bakeries:cake_cream";
    public static final String CAKE_TOPPING = "bakeries:cake_topping";
    private static final Map<String,CakePartData> SERVER_PARTS = new HashMap<>();
    private static final Map<ResourceLocation,String> CLIENT_PARTS_TYPE = new HashMap<>();
    // 客户端按物品直接索引的提示文本缓存，避免悬停事件每帧线性扫描
    private static final Map<Item, Component> CLIENT_PART_TOOLTIPS = new HashMap<>();

    private CakePartMeasurer() {
        GSON = new GsonBuilder().registerTypeAdapter(CakePartData.class, new CakePartData.Deserializer()).create();
    }

    public static void cakePartMeasurerBuilder(){
        new CakePartMeasurer().loadAllParts();
    }

    private void loadAllParts() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            BakeriesMod.LOGGER.warn("Cannot load cake parts: server not available");
            return;
        }
        ResourceManager manager = server.getResourceManager();
        SERVER_PARTS.clear();

        Map<ResourceLocation, Resource> resources = manager.listResources("cake_parts",
                rl -> rl.getPath().endsWith(".json"));

        if (resources.isEmpty()) {
            BakeriesMod.LOGGER.warn("No cake parts found via listResources. " +
                    "Custom directory may not be indexed. Consider using an index file.");
            return;
        }

        for (Map.Entry<ResourceLocation, Resource> entry : resources.entrySet()) {
            ResourceLocation fullPath = entry.getKey();
            String path = fullPath.getPath();
            String namespace = fullPath.getNamespace();
            String prefix = "cake_parts/";
            if (!path.startsWith(prefix) || !path.endsWith(".json")) {
                continue;
            }
            String relative = path.substring(prefix.length(), path.length() - 5);
            ResourceLocation partId = new ResourceLocation(namespace, relative);

            try (InputStream stream = entry.getValue().open();
                 Reader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {

                // 先解析为通用的 JsonObject，只读取 load_id
                JsonObject obj = JsonParser.parseReader(reader).getAsJsonObject();
                String loadId = "";
                if (obj.has("load_id") && !obj.get("load_id").isJsonNull()) {
                    loadId = obj.get("load_id").getAsString();
                }

                // 如果 load_id 不为空，且对应模组未加载，则跳过该部件
                if (!"".equals(loadId) && !ModList.get().isLoaded(loadId)) {
                    continue;
                }

                // 需要加载，再完整反序列化（此时使用同一个 JsonObject）
                CakePartData data = GSON.fromJson(obj, CakePartData.class);
                data.setId(partId.toString());
                SERVER_PARTS.put(partId.toString(), data);

            } catch (Exception e) {
                // 若文件本身语法错误，连 JsonObject 都解析不了，仍会报错，可调整日志级别
                BakeriesMod.LOGGER.error("Failed to parse cake part: {}", partId, e);
            }
        }
        BakeriesMod.LOGGER.info("Loaded {} cake parts via listResources", SERVER_PARTS.size());
    }

    public static void loadAllClientPartsType(OnDatapackSyncEvent event){
        HashMap<ResourceLocation, String> map = new HashMap<>();
        List<CakePartData> allParts = CakePartMeasurer.getAllParts();
        for (CakePartData data : allParts) {
            for (int slot = 0; slot < data.getIngredient().getItems().length; slot++) {
                map.put(ForgeRegistries.ITEMS.getKey(data.getIngredient().getItems()[slot].getItem()), data.getType());
            }
        }
        CakePartTypeSyncS2CPacket packet = new CakePartTypeSyncS2CPacket(map);
        if (event.getPlayer() != null){
            Messages.INSTANCE.send(PacketDistributor.PLAYER.with(event::getPlayer), packet);
        }else {
            Messages.INSTANCE.send(PacketDistributor.ALL.noArg(), packet);
        }
    }

    public static Map<String, CakePartData> getParts() {
        return SERVER_PARTS;
    }

    public static Map<ResourceLocation,String> getClientPartsType(){
        return CLIENT_PARTS_TYPE;
    }

    /**
     * 同步更新客户端蛋糕部件类型表并重建 O(1) 物品提示缓存。
     */
    public static void updateClientPartsType(Map<ResourceLocation, String> partsType) {
        CLIENT_PARTS_TYPE.clear();
        CLIENT_PARTS_TYPE.putAll(partsType);
        CLIENT_PART_TOOLTIPS.clear();
        for (Map.Entry<ResourceLocation, String> entry : CLIENT_PARTS_TYPE.entrySet()) {
            ResourceLocation itemKey = entry.getKey();
            if (itemKey != null && BuiltInRegistries.ITEM.containsKey(itemKey)) {
                Item item = BuiltInRegistries.ITEM.get(itemKey);
                CLIENT_PART_TOOLTIPS.put(item, Component.translatable("tooltip.bakeries.cake_part", getPartTypeName(entry.getValue())).withStyle(ChatFormatting.BLUE));
            }
        }
    }

    /**
     * 按物品 O(1) 查询客户端蛋糕部件提示文本。
     */
    public static Component getClientPartTooltip(Item item) {
        Component cached = CLIENT_PART_TOOLTIPS.get(item);
        if (cached != null) {
            return cached;
        }
        if (CLIENT_PART_TOOLTIPS.isEmpty() && !CLIENT_PARTS_TYPE.isEmpty()) {
            String partType = CLIENT_PARTS_TYPE.get(BuiltInRegistries.ITEM.getKey(item));
            if (partType != null) {
                return Component.translatable("tooltip.bakeries.cake_part", getPartTypeName(partType)).withStyle(ChatFormatting.BLUE);
            }
        }
        return null;
    }

    public static List<CakePartData> getAllParts() {
        return SERVER_PARTS.values().stream().toList();
    }

    public static Optional<CakePartData> isIngredient(ItemStack stack){
        List<CakePartData> allParts = getAllParts();
        for (CakePartData cakePartData : allParts) {
            if (cakePartData.getIngredient().test(stack)){
                return Optional.of(cakePartData);
            }
        }
        return Optional.empty();
    }

    public static Component getPartTypeName(String type){
        return Component.translatable("cake_part.bakeries." + type);
    }
}
