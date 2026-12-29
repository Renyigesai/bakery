package com.renyigesai.bakeries.client.decorate;

import com.renyigesai.bakeries.BakeriesMod;
import com.renyigesai.bakeries.client.model.OvenModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.HashMap;
import java.util.Map;

public class BakeriesDecorates {

    private static final Map<Item,IDecorate> MAP = new HashMap<>();
    private static final Map<String, IDecorate> BY_NAME = new HashMap<>();

    public static void register(Item item,IDecorate iDecorate){
        MAP.put(item, iDecorate);
        BY_NAME.put(iDecorate.getName().toString(),iDecorate);
    }

    public static Map<Item,IDecorate> map(){
        return MAP;
    }

    public static IDecorate getByName(String name){
        return BY_NAME.get(name);
    }

//    public static final DeferredRegister<IDecorate> REGISTER = DeferredRegister.create(new ResourceLocation(BakeriesMod.MODID,"decorate"), BakeriesMod.MODID);
//
//    public static final RegistryObject<IDecorate> PINK_OVEN = REGISTER.register("pink_oven",()-> new OvenDecorate(Type.OVEN,new ResourceLocation(BakeriesMod.MODID,"textures/entity/oven/pink_oven/pink_oven.png")));
//
//    public static final RegistryObject<IDecorate> PINK_OVEN = REGISTER.register("pink_oven",()-> new OvenDecorate(
//            Type.OVEN,
//            new ResourceLocation(BakeriesMod.MODID,"textures/entity/oven/pink_oven/pink_oven.png"),
//            context -> new OvenModel<>(context.bakeLayer(OvenModel.OVEN)),
//            new ResourceLocation(BakeriesMod.MODID,"textures/entity/oven/pink_oven/pink_oven.png")
//            ));

    public static class Type{
        public static final ResourceLocation OVEN = new ResourceLocation(BakeriesMod.MODID,"oven");
    }
}
