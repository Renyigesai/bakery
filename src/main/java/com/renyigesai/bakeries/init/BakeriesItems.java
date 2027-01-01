package com.renyigesai.bakeries.init;

import com.renyigesai.bakeries.BakeriesMod;
import com.renyigesai.bakeries.api.block.PileBlock;
import com.renyigesai.bakeries.api.item.PileItem;
import com.renyigesai.bakeries.fluid.BakeriesFluids;
import com.renyigesai.bakeries.item.*;
import com.renyigesai.bakeries.util.ItemUtils;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;


public class BakeriesItems {
    public static final DeferredRegister<Item> REGISTER = DeferredRegister.create(ForgeRegistries.ITEMS, BakeriesMod.MODID);
    /*
    一般物品/食物
    */
    public static final RegistryObject<Item> FLOUR;
    public static final RegistryObject<Item> WHOLE_WHEAT_FLOUR;
    public static final RegistryObject<Item> SALT;
    public static final RegistryObject<Item> BUTTER_CUBE;
    public static final RegistryObject<Item> FOAMED_CREAM;
    public static final RegistryObject<Item> COCOA_CREAM;
    public static final RegistryObject<Item> CHEESE_CREAM;
    public static final RegistryObject<Item> BROWN_SUGAR_CUBE;
    public static final RegistryObject<Item> RAW_EGG_TART;
    public static final RegistryObject<Item> RAW_PUMPKIN_PIE;
    public static final RegistryObject<Item> RAW_TARE_CRUST;
    public static final RegistryObject<Item> OLIVE;
    public static final RegistryObject<Item> OLIVE_OIL;
    public static final RegistryObject<Item> MEAT_FLOSS;
    public static final RegistryObject<Item> COCOA_POWDER;
    public static final RegistryObject<Item> CHEESE_CUBE;
    public static final RegistryObject<Item> FRESH_CHEESE_CUBE;
    public static final RegistryObject<Item> TOMATO;
    public static final RegistryObject<Item> TARO;
    public static final RegistryObject<Item> COOKED_TARO;
    public static final RegistryObject<Item> MASHED_TARO;
    public static final RegistryObject<Item> GROUND_COFFEE;
    public static final RegistryObject<Item> RAW_COFFEE_BEAN;
    public static final RegistryObject<Item> COFFEE_BEAN;
    public static final RegistryObject<Item> PASTRY;
    public static final RegistryObject<Item> SALT_WATER_BUCKET;
    public static final RegistryObject<Item> BOTTLE_MILK;
    public static final RegistryObject<Item> BOTTLE_CREAM;
    public static final RegistryObject<Item> BOTTLE_BUTTER;
    public static final RegistryObject<Item> HONEY_BUTTER;
    public static final RegistryObject<Item> BUTTER_FLOUR_SAND;
    public static final RegistryObject<Item> WHOLE_EGG;
    public static final RegistryObject<Item> SALT_BUCKET;
    public static final RegistryObject<Item> BOXED_EGG;

    /*
    生物品/面团
    */
    public static final RegistryObject<Item> SWEET_DOUGH;
    public static final RegistryObject<Item> SWEET_DOUGH_FERMENTATION;
    public static final RegistryObject<Item> WHOLE_WHEAT_DOUGH;
    public static final RegistryObject<Item> WHOLE_WHEAT_DOUGH_FERMENTATION;
    public static final RegistryObject<Item> SALTED_DOUGH;
    public static final RegistryObject<Item> SALTED_DOUGH_FERMENTATION;
    public static final RegistryObject<Item> COCOA_DOUGH;
    public static final RegistryObject<Item> COCOA_DOUGH_FERMENTATION;
    public static final RegistryObject<Item> BAGEL_DOUGH;
    public static final RegistryObject<Item> BAGUETTE_DOUGH;
    public static final RegistryObject<Item> BROWN_SUGAR_ROLL_DOUGH;
    public static final RegistryObject<Item> COUNTRY_BREAD_DOUGH;
    public static final RegistryObject<Item> CROISSANT_DOUGH;
    public static final RegistryObject<Item> PINEAPPLE_BUN_DOUGH;
    public static final RegistryObject<Item> ROUND_BREAD_DOUGH;
    public static final RegistryObject<Item> BERRY_BREAD_DOUGH;
    public static final RegistryObject<Item> SALT_CROISSANT_DOUGH;
    public static final RegistryObject<Item> WHOLE_WHEAT_BAGEL_DOUGH;
    public static final RegistryObject<Item> CRISPY_DOUGH;
    public static final RegistryObject<Item> SCONE_DOUGH;
    public static final RegistryObject<Item> MATCHA_POWDER;
    public static final RegistryObject<Item> BEARNAISE;
    public static final RegistryObject<Item> CREAM_PUMPKIN_PIE_DOUGH;
    public static final RegistryObject<Item> RICE_BREAD_DOUGH;
    public static final RegistryObject<Item> MOULD_POUND_CAKE_PASTE;
    public static final RegistryObject<Item> MOULD_CARROT_CAKE_PASTE;
    public static final RegistryObject<Item> MOULD_BASQUE_CAKE_PASTE;
    public static final RegistryObject<Item> MOULD_RED_VELVET_CAKE_PASTE;
    public static final RegistryObject<Item> MOULD_MATCHA_CAKE_PASTE;
    public static final RegistryObject<Item> MOULD_CAKE_PASTE;
    public static final RegistryObject<Item> RAW_YUNTUI_MOONCAKE;
    public static final RegistryObject<Item> RAW_PIZZA;
    public static final RegistryObject<Item> RAW_CUSTOM_PIZZA;
    public static final RegistryObject<Item> RAW_MOONCAKE;
    public static final RegistryObject<Item> RAW_PORK_MOONCAKE;

    /*
    功能物品
    */
    public static final RegistryObject<Item> BREAD_KNIFE;
    public static final RegistryObject<Item> NETHERITE_BREAD_KNIFE;
    public static final RegistryObject<Item> FLOUR_SIEVE;
    public static final RegistryObject<Item> STONE_KILN_SHOVEL;
    public static final RegistryObject<Item> BAYSALT_FRAME;
    public static final RegistryObject<Item> ETERNAL_BAGUETTE;
    public static final RegistryObject<Item> MUSIC_DISC_BAKING_IN_PROGRESS;
    public static final RegistryObject<Item> FOX_DECORATION_TEMPLATE;
    public static final RegistryObject<Item> PINK_DECORATION_TEMPLATE;
    public static final RegistryObject<Item> CREATE_DECORATION_TEMPLATE;

    /*
    面包物品
    */
    public static final RegistryObject<Item> BAGEL;
    public static final RegistryObject<Item> WHOLE_WHEAT_BAGEL;
    public static final RegistryObject<Item> BAGUETTE;
    public static final RegistryObject<Item> BROWN_SUGAR_ROLL;
    public static final RegistryObject<Item> COUNTRY_BREAD;
    public static final RegistryObject<Item> COUNTRY_BREAD_SLICE;
    public static final RegistryObject<Item> CROISSANT;
    public static final RegistryObject<Item> CIABATTA;
    public static final RegistryObject<Item> PINEAPPLE_BUN;
    public static final RegistryObject<Item> ROUND_BREAD;
    public static final RegistryObject<Item> SALT_CROISSANT;
    public static final RegistryObject<Item> BERRY_BREAD;
    public static final RegistryObject<Item> FOCACCIA;
    public static final RegistryObject<Item> TOAST;
    public static final RegistryObject<Item> SLICED_TOAST;
    public static final RegistryObject<Item> BAKE_SLICED_TOAST;
    public static final RegistryObject<Item> CHEESE_COCOA_TOAST;
    public static final RegistryObject<Item> SLICED_CHEESE_COCOA_TOAST;
    public static final RegistryObject<Item> CIABATTA_DOUGH;
    public static final RegistryObject<Item> PIZZA;
    public static final RegistryObject<Item> SAUSAGE_PIZZA;
    public static final RegistryObject<Item> MEAT_PASTE_PIZZA;
    public static final RegistryObject<Item> BAGUETTE_WITH_FILLING;
    public static final RegistryObject<Item> MEAT_FLOSS_BREAD_ROLL;
    public static final RegistryObject<Item> DIRTY_CHOCO_CROISSANT;
    public static final RegistryObject<Item> TOMATO_CHEESE_CROISSANT_SANDWICH;
    public static final RegistryObject<Item> BERRY_BAGEL;
    public static final RegistryObject<Item> HONEY_BUTTER_SPREAD_TOAST;
    public static final RegistryObject<Item> HONEY_BUTTER_SPREAD_COUNTRY_BREAD;
    public static final RegistryObject<Item> CHEESE_CREAM_BREAD;
    public static final RegistryObject<Item> BAGEL_FILLED_SAUCE;
    public static final RegistryObject<Item> PINEAPPLE_OIL;
    public static final RegistryObject<Item> FLAT_CROISSANT;
    public static final RegistryObject<Item> TARO_SALT_YOLK_BREAD;


    /*
    蛋糕物品
    */
    public static final RegistryObject<Item> CUP_CAKE;
    public static final RegistryObject<Item> CAKE_BASE;
    public static final RegistryObject<Item> CREAM_CAKE;
    public static final RegistryObject<Item> CUT_CAKE_BASE;
    public static final RegistryObject<Item> TIRAMISU;
    public static final RegistryObject<Item> SOAK_COFFEE_CUT_CAKE_BASE;
    public static final RegistryObject<Item> POUND_CAKE;
    public static final RegistryObject<Item> MOULD_POUND_CAKE;
    public static final RegistryObject<Item> MOULD_CAKE_BASE;
    public static final RegistryObject<Item> MOULD_BASQUE_CAKE;
    public static final RegistryObject<Item> MOULD_CARROT_CAKE;
    public static final RegistryObject<Item> MOULD_MATCHA_CAKE;
    public static final RegistryObject<Item> MATCHA_CAKE;
    public static final RegistryObject<Item> CARROT_CAKE;
    public static final RegistryObject<Item> CAKE_ROLL;
    public static final RegistryObject<Item> SLICED_POUND_CAKE;
    public static final RegistryObject<Item> BASQUE_CAKE;
    public static final RegistryObject<Item> CREAM_CAKE_CUBE;
    public static final RegistryObject<Item> MOULD_RED_VELVET_CAKE;
    public static final RegistryObject<Item> RED_VELVET_CAKE_BASE;
    public static final RegistryObject<Item> RED_VELVET_CAKE;
    public static final RegistryObject<Item> NIANGAO_CAKE;
    public static final RegistryObject<Item> TARO_CAKE;

    public static final RegistryObject<Item> CUSTOM_CAKE;

    /*
    其他烘焙食物物品
    */
    public static final RegistryObject<Item> SCONE;
    public static final RegistryObject<Item> CHAR_SIU_PASTRY;
    public static final RegistryObject<Item> TRAY_SCONE;
    public static final RegistryObject<Item> CREAM_PUMPKIN_PIE;
    public static final RegistryObject<Item> EGG_TART;
    public static final RegistryObject<Item> LONG_EGG_TART;
    public static final RegistryObject<Item> CUSTOM_PIZZA;
    public static final RegistryObject<Item> MOONCAKE;
    public static final RegistryObject<Item> PORK_MOONCAKE;

    /*
    方块物品/一般物品
    */
    public static final RegistryObject<Item> OVEN;
    public static final RegistryObject<Item> STONE_KILN;
    public static final RegistryObject<Item> FERMENTATION_TANK;
    public static final RegistryObject<Item> YEAST_TANK;
    public static final RegistryObject<Item> CHEESE_TANK;
    public static final RegistryObject<Item> FERMENTATION_BARREL;
    public static final RegistryObject<Item> BOTTLE_YEAST;
    public static final RegistryObject<Item> GLASS_CABINET_DOOR;
    public static final RegistryObject<Item> GLASS_CABINET_DOOR_TWO;
    public static final RegistryObject<Item> COARSE_SALT;
    public static final RegistryObject<Item> SALT_ORE;
    public static final RegistryObject<Item> DEEPSLATE_SALT_ORE;
    public static final RegistryObject<Item> DOUGH_CRAFTING_TABLE;
    public static final RegistryObject<Item> MOULD;
    public static final RegistryObject<Item> MOULD_TWO;
    public static final RegistryObject<Item> ROUND_MOULD;
    public static final RegistryObject<Item> MOULD_TOAST_DOUGH;
    public static final RegistryObject<Item> MOULD_TOAST;
    public static final RegistryObject<Item> MOULD_CHEESE_COCOA_TOAST;
    public static final RegistryObject<Item> RAW_SALT_BLOCK;
    public static final RegistryObject<Item> MILK_TANK;
    public static final RegistryObject<Item> WOOD_COUNTER;
    public static final RegistryObject<Item> BLACK_WHITE_CONCRETE;
    public static final RegistryObject<Item> BREAD_BASKET;
    public static final RegistryObject<Item> TOASTER;
    public static final RegistryObject<Item> CUPBOARD;
    public static final RegistryObject<Item> SALT_SCRAPER_RAKE;
    public static final RegistryObject<Item> MOULD_CHEESE_COCOA_TOAST_DOUGH;
    public static final RegistryObject<Item> BREAD_HOLDERS;
    public static final RegistryObject<Item> FLOUR_BAG;
    public static final RegistryObject<Item> WHOLE_WHEAT_FLOUR_BAG;
    public static final RegistryObject<Item> BLENDER;
    public static final RegistryObject<Item> MOKA_POT;
    public static final RegistryObject<Item> MOKA_POT_FILL;
    public static final RegistryObject<Item> FOCACCIA_DOUGH;
    public static final RegistryObject<Item> MENU;
    public static final RegistryObject<Item> WOOD_TRAY;
    public static final RegistryObject<Item> DRINK_CUP;
    public static final RegistryObject<Item> PAPER_CUP;
    public static final RegistryObject<Item> PAPER_CUP_CAKE_PASTE;
    public static final RegistryObject<Item> EGG_YOLK_PASTE_BUCKET;
    public static final RegistryObject<Item> FOAMED_PROTEIN_BUCKET;
    public static final RegistryObject<Item> CAKE_PASTE_BUCKET;
    public static final RegistryObject<Item> RAW_PROTEIN;
    public static final RegistryObject<Item> RAW_EGG_YOLK;
    public static final RegistryObject<Item> SALT_YOLK;
    public static final RegistryObject<Item> COFFEE_TABLE;
    public static final RegistryObject<Item> SOFA;
    public static final RegistryObject<Item> SOFA_RED;
    public static final RegistryObject<Item> SOFA_LIGHT_GRAY;
    public static final RegistryObject<Item> CASH_REGISTER_COMPUTER;
    public static final RegistryObject<Item> CAKE_BOX;
    public static final RegistryObject<Item> SILICONE_PAPER;
    public static final RegistryObject<Item> EGG_TART_SHELL;
    public static final RegistryObject<Item> PIZZA_FLATBREAD;
    public static final RegistryObject<Item> LUMINOUS_LIGHT_SIGN;
    public static final RegistryObject<Item> LIGHT_BOX;
    public static final RegistryObject<Item> FERMENTATION_BOX;
    public static final RegistryObject<Item> CHANDELIER;
    public static final RegistryObject<Item> SWEET_BERRIES_JAM;
    public static final RegistryObject<Item> BREAD_RACK;
    public static final RegistryObject<Item> GLASS_BREAD_RACK;
    public static final RegistryObject<Item> MAGNETIC_PLATE;

    /*
    饮料物品
    */
    public static final RegistryObject<Item> ICED_LATTE;
    public static final RegistryObject<Item> BROWN_SUGAR_LATTE;
    public static final RegistryObject<Item> BUTTER_LATTE;
    public static final RegistryObject<Item> ICED_AMERICAN;
    public static final RegistryObject<Item> CREAM_BINGLE_COFFEE;
    public static final RegistryObject<Item> MATCHA_LATTE;
    public static final RegistryObject<Item> MATCHA_PARFAIT;
    public static final RegistryObject<Item> TARO_MILK;
    public static final RegistryObject<Item> MILK_TEA;

    public static final RegistryObject<Item> DEBUG_ITEM = item("debug_item");

    static {
        /*
        一般物品/食物/食材
        */
        FLOUR = item("flour");
        WHOLE_WHEAT_FLOUR = item("whole_wheat_flour");
        SALT = item("salt");
        BUTTER_CUBE = item("butter_cube");
        FOAMED_CREAM = foodItem("foamed_cream",BakeriesFoodProperties.FOAMED_CREAM);
        COCOA_CREAM = foodItem("cocoa_cream",BakeriesFoodProperties.COCOA_CREAM);
        CHEESE_CREAM = foodItem("cheese_cream",BakeriesFoodProperties.FOAMED_CREAM);
        BROWN_SUGAR_CUBE = item("brown_sugar_cube");
        COARSE_SALT = item("coarse_salt");
        SWEET_DOUGH = item("sweet_dough");
        SWEET_DOUGH_FERMENTATION = REGISTER.register("sweet_dough_fermentation",()-> new DoughItem(new Item.Properties(),2));
        WHOLE_WHEAT_DOUGH = item("whole_wheat_dough");
        WHOLE_WHEAT_DOUGH_FERMENTATION = REGISTER.register("whole_wheat_dough_fermentation",()-> new DoughItem(new Item.Properties(),2));
        SALTED_DOUGH = item("salted_dough");
        SALTED_DOUGH_FERMENTATION =  REGISTER.register("salted_dough_fermentation",()-> new DoughItem(new Item.Properties(),2));
        COCOA_DOUGH = item("cocoa_dough");
        COCOA_DOUGH_FERMENTATION = REGISTER.register("cocoa_dough_fermentation",()-> new DoughItem(new Item.Properties(),2));
        CRISPY_DOUGH = item("crispy_dough");
        SALT_WATER_BUCKET = REGISTER.register("salt_water_bucket",()->new BucketItem(BakeriesFluids.SALT_WATER,new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
        BOTTLE_MILK = REGISTER.register("bottle_milk",()->new ShakeItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16), BakeriesItems.BOTTLE_CREAM));
        BOTTLE_CREAM = REGISTER.register("bottle_cream",()->new ShakeItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16), BakeriesItems.BOTTLE_BUTTER));
        BOTTLE_BUTTER = REGISTER.register("bottle_butter", BottleButterItem::new);
        HONEY_BUTTER = item("honey_butter");
        BUTTER_FLOUR_SAND = item("butter_flour_sand");
        WHOLE_EGG = REGISTER.register("whole_egg",WholeEggItem::new);
        SALT_BUCKET = REGISTER.register("salt_bucket",()-> new Item(new Item.Properties().stacksTo(16).craftRemainder(Items.BUCKET)));
        BOXED_EGG = REGISTER.register("boxed_egg",()-> new PileItem(BakeriesBlocks.BOXED_EGG.get(),new PileItem.PileProperties()));
        MATCHA_POWDER = item("matcha_powder");
        BEARNAISE = REGISTER.register("bearnaise",()-> new PileItem(BakeriesBlocks.BEARNAISE.get(),new PileItem.PileProperties().placeSound(SoundEvents.GLASS_PLACE).itemProperties(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16))));
        MOULD = block(BakeriesBlocks.MOULD);
        MOULD_TWO = block(BakeriesBlocks.MOULD_TWO);
        ROUND_MOULD = REGISTER.register("round_mould",()-> new RoundMouldItem(new Item.Properties().durability(64)));
        RAW_SALT_BLOCK = block(BakeriesBlocks.RAW_SALT_BLOCK);
        WOOD_COUNTER = block(BakeriesBlocks.WOOD_COUNTER);
        PASTRY = item("pastry");
        BLACK_WHITE_CONCRETE = block(BakeriesBlocks.BLACK_WHITE_CONCRETE);
        OLIVE = foodItem("olive",BakeriesFoodProperties.OLIVE);
        OLIVE_OIL = REGISTER.register("olive_oil", OliveOilItem::new);
        CUPBOARD = block(BakeriesBlocks.CUPBOARD);
        SALT_SCRAPER_RAKE = item("salt_scraper_rake");
        COCOA_POWDER = item("cocoa_powder");
        CHEESE_CUBE = foodItem("cheese_cube",BakeriesFoodProperties.CHEESE_CUBE);
        FRESH_CHEESE_CUBE = foodItem("fresh_cheese_cube",BakeriesFoodProperties.CHEESE_CUBE);
        MEAT_FLOSS = foodItem("meat_floss",BakeriesFoodProperties.MEAT_FLOSS);
        DRINK_CUP = block(BakeriesBlocks.DRINK_CUP);
        GROUND_COFFEE = item("ground_coffee");
        MOKA_POT = REGISTER.register("moka_pot",()-> new BlockItem(BakeriesBlocks.MOKA_POT.get(),new Item.Properties().stacksTo(1)));
        MOKA_POT_FILL = REGISTER.register("moka_pot_fill", MokaPotFillItem::new);
        RAW_COFFEE_BEAN = REGISTER.register("raw_coffee_bean",()-> new ItemNameBlockItem(BakeriesBlocks.COFFEE_PLANT.get(),new Item.Properties()));
        COFFEE_BEAN = item("coffee_bean");
        EGG_TART_SHELL = item("egg_tart_shell");
        SILICONE_PAPER = block(BakeriesBlocks.SILICONE_PAPER);

        /*
        生物品
        */
        BAGEL_DOUGH = rawItem("bagel_dough","200");
        BAGUETTE_DOUGH = rawItem("baguette_dough","230");
        BROWN_SUGAR_ROLL_DOUGH = rawItem("brown_sugar_roll_dough","155");
        COUNTRY_BREAD_DOUGH = rawItem("country_bread_dough","225");
        CROISSANT_DOUGH = rawItem("croissant_dough","175");
        PINEAPPLE_BUN_DOUGH = rawItem("pineapple_bun_dough","170");
        RAW_PUMPKIN_PIE = item("raw_pumpkin_pie");
        RAW_TARE_CRUST = item("raw_tare_crust");
        ROUND_BREAD_DOUGH = rawItem("round_bread_dough","155");
        BERRY_BREAD_DOUGH = rawItem("berry_bread_dough","185");
        SALT_CROISSANT_DOUGH = rawItem("salt_croissant_dough","180");
        WHOLE_WHEAT_BAGEL_DOUGH = rawItem("whole_wheat_bagel_dough","200");
        CREAM_PUMPKIN_PIE_DOUGH = rawItem("cream_pumpkin_pie_dough","150");
        SCONE_DOUGH = rawItem("scone_dough","180");
        RICE_BREAD_DOUGH = rawItem("rice_bread_dough","155");
        RAW_EGG_TART = rawItem("raw_egg_tart","180");
        MOULD_TOAST_DOUGH = rawItem("mould_toast_dough","135");
        CIABATTA_DOUGH = rawItem("ciabatta_dough","210");
        MOULD_CHEESE_COCOA_TOAST_DOUGH = rawItem("mould_cheese_cocoa_toast_dough","135");
        FOCACCIA_DOUGH = rawItem("focaccia_dough","230");
        PAPER_CUP_CAKE_PASTE = rawItem("paper_cup_cake_paste","160");
        MOULD_CAKE_PASTE = rawItem("mould_cake_paste","170");
        MOULD_CARROT_CAKE_PASTE = rawItem("mould_carrot_cake_paste","170");
        MOULD_BASQUE_CAKE_PASTE = rawItem("mould_basque_cake_paste","200");
        MOULD_POUND_CAKE_PASTE = rawItem("mould_pound_cake_paste","170");
        MOULD_RED_VELVET_CAKE_PASTE = rawItem("mould_red_velvet_cake_paste","170");
        MOULD_MATCHA_CAKE_PASTE = rawItem("mould_matcha_cake_paste","170");
        RAW_YUNTUI_MOONCAKE = rawItem("raw_yuntui_mooncake","170");
        RAW_PIZZA = block(BakeriesBlocks.RAW_PIZZA,16);
        RAW_CUSTOM_PIZZA = REGISTER.register("raw_custom_pizza", ()-> new CustomPizzaItem(BakeriesBlocks.RAW_PIZZA.get()));
        RAW_MOONCAKE = REGISTER.register("raw_mooncake",()-> new MooncakeItem(BakeriesBlocks.MOONCAKE.get(),new Item.Properties().stacksTo(16)));
        RAW_PORK_MOONCAKE = rawItem("raw_pork_mooncake","170");

        /*
        功能物品
        */
        BREAD_KNIFE = REGISTER.register("bread_knife",()-> new BreadKnifeItem(0.5F,-0.2F,Tiers.IRON,new Item.Properties()));
        NETHERITE_BREAD_KNIFE = REGISTER.register("netherite_bread_knife",()-> new BreadKnifeItem(0.5F,-0.2F,Tiers.NETHERITE,new Item.Properties()));
        FLOUR_SIEVE = REGISTER.register("flour_sieve",()->new FlourSieveItem(new Item.Properties().stacksTo(1).defaultDurability(250)));
        STONE_KILN_SHOVEL = REGISTER.register("stone_kiln_shovel", StoneKilnShovelItem::new);
        ETERNAL_BAGUETTE = REGISTER.register("eternal_baguette", EternalBaguetteItem::new);
        MUSIC_DISC_BAKING_IN_PROGRESS = REGISTER.register("music_disc_baking_in_progress", MusicDiscBakingInProgress::new);
        FOX_DECORATION_TEMPLATE = item("fox_decoration_template");
        PINK_DECORATION_TEMPLATE = item("pink_decoration_template");
        CREATE_DECORATION_TEMPLATE = item("create_decoration_template");

        /*
        方块物品/一般物品
        */
        OVEN = block(BakeriesBlocks.OVEN);
        STONE_KILN = block(BakeriesBlocks.STONE_KILN);
        BLENDER = block(BakeriesBlocks.BLENDER);
        FERMENTATION_TANK = block(BakeriesBlocks.POWDER_TANK);
        YEAST_TANK = block(BakeriesBlocks.YEAST_TANK);
        CHEESE_TANK = block(BakeriesBlocks.CHEESE_TANK);
        FERMENTATION_BARREL = block(BakeriesBlocks.FERMENTATION_BARREL);
        MILK_TANK = block(BakeriesBlocks.Milk_TANK);
        BOTTLE_YEAST = REGISTER.register("bottle_yeast",()-> new Item(new Item.Properties().stacksTo(16).craftRemainder(Items.GLASS_BOTTLE)));
        GLASS_CABINET_DOOR = block(BakeriesBlocks.GLASS_CABINET_DOOR);
        GLASS_CABINET_DOOR_TWO = block(BakeriesBlocks.GLASS_CABINET_DOOR_TWO);
        SALT_ORE = block(BakeriesBlocks.SALT_ORE);
        DEEPSLATE_SALT_ORE = block(BakeriesBlocks.DEEPSLATE_SALT_ORE);
        DOUGH_CRAFTING_TABLE = block(BakeriesBlocks.DOUGH_CRAFTING_TABLE);
        BREAD_BASKET = block(BakeriesBlocks.BREAD_BASKET);
        TOASTER = block(BakeriesBlocks.TOASTER);
        TOMATO = REGISTER.register("tomato",()->new ItemNameBlockItem(BakeriesBlocks.TOMATO.get(),new Item.Properties().food(BakeriesFoodProperties.TOMATO)));
        TARO = REGISTER.register("taro",()-> new ItemNameBlockItem(BakeriesBlocks.TARO.get(),new Item.Properties().food(BakeriesFoodProperties.TARO)));
        COOKED_TARO = foodItem("cooked_taro",BakeriesFoodProperties.COOKED_TARO);
        MASHED_TARO = foodItem("mashed_taro",BakeriesFoodProperties.MASHED_TARO);
        MENU = block(BakeriesBlocks.MENU_BLOCK);
        MOULD_TOAST = mouldBlock(BakeriesBlocks.MOULD_TOAST);
        MOULD_CHEESE_COCOA_TOAST = mouldBlock(BakeriesBlocks.MOULD_CHEESE_COCOA_TOAST);
        BAYSALT_FRAME = block(BakeriesBlocks.BAYSALT_FRAME);
        BREAD_HOLDERS = block(BakeriesBlocks.BREAD_HOLDERS);
        FLOUR_BAG = block(BakeriesBlocks.FLOUR_BAG);
        WHOLE_WHEAT_FLOUR_BAG = block(BakeriesBlocks.WHOLE_WHEAT_FLOUR_BAG);
        WOOD_TRAY = block(BakeriesBlocks.WOOD_TRAY);
        PAPER_CUP = REGISTER.register("paper_cup",()->new PaperCupItem(BakeriesBlocks.PAPER_CUP.get(),PileBlock.integerProperty,new Item.Properties(),false,false));
        EGG_YOLK_PASTE_BUCKET = REGISTER.register("egg_yolk_paste_bucket",()-> new Item(new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
        FOAMED_PROTEIN_BUCKET = REGISTER.register("foamed_protein_bucket",()-> new Item(new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
        CAKE_PASTE_BUCKET = REGISTER.register("cake_paste_bucket",()-> new Item(new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
        RAW_PROTEIN = item("raw_protein");
        RAW_EGG_YOLK = item("raw_egg_yolk");
        SALT_YOLK = item("salt_yolk");
        COFFEE_TABLE = block(BakeriesBlocks.COFFEE_TABLE);
        SOFA = block(BakeriesBlocks.SOFA);
        SOFA_RED = block(BakeriesBlocks.SOFA_RED);
        SOFA_LIGHT_GRAY = block(BakeriesBlocks.SOFA_LIGHT_GRAY);
        CASH_REGISTER_COMPUTER = block(BakeriesBlocks.CASH_REGISTER_COMPUTER);
        PIZZA_FLATBREAD = block(BakeriesBlocks.PIZZA_FLATBREAD);
        LUMINOUS_LIGHT_SIGN = block(BakeriesBlocks.LUMINOUS_LIGHT_SIGN);
        LIGHT_BOX = block(BakeriesBlocks.LIGHT_BOX);
        FERMENTATION_BOX = block(BakeriesBlocks.FERMENTATION_BOX);
        CHANDELIER = block(BakeriesBlocks.CHANDELIER);
        SWEET_BERRIES_JAM = REGISTER.register("sweet_berries_jam",()-> new PileItem(BakeriesBlocks.SWEET_BERRIES_JAM.get(),new PileItem.PileProperties().placeSound(SoundEvents.GLASS_PLACE).itemProperties(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16))));
        BREAD_RACK = block(BakeriesBlocks.BREAD_RACK);
        GLASS_BREAD_RACK = block(BakeriesBlocks.GLASS_BREAD_RACK);
        MAGNETIC_PLATE = block(BakeriesBlocks.MAGNETIC_PLATE);

        /*
        面包物品
        */
        BAGEL = foodBlockItem(BakeriesBlocks.BAGEL, BakeriesFoodProperties.BAGEL);
        WHOLE_WHEAT_BAGEL = foodBlockItem(BakeriesBlocks.WHOLE_WHEAT_BAGEL, BakeriesFoodProperties.WHOLE_WHEAT_BAGEL,true,false);
        BAGUETTE = REGISTER.register("baguette",()-> new BaguetteItem(BakeriesBlocks.BAGUETTE.get(),new Item.Properties().food(BakeriesFoodProperties.BAGUETTE)));
        BROWN_SUGAR_ROLL = foodBlockItem(BakeriesBlocks.BROWN_SUGAR_ROLL, BakeriesFoodProperties.BROWN_SUGAR_ROLL,true,false);
        COUNTRY_BREAD = block(BakeriesBlocks.COUNTRY_BREAD);
        COUNTRY_BREAD_SLICE = foodItem("country_bread_slice",BakeriesFoodProperties.COUNTRY_BREAD_SLICE);
        CROISSANT = foodBlockItem(BakeriesBlocks.CROISSANT, BakeriesFoodProperties.CROISSANT,true,false);
        CIABATTA = foodBlockItem(BakeriesBlocks.CIABATTA, BakeriesFoodProperties.CIABATTA);
        PINEAPPLE_BUN = foodBlockItem(BakeriesBlocks.PINEAPPLE_BUN,BakeriesFoodProperties.PINEAPPLE_BUN,true,false);
        ROUND_BREAD = foodBlockItem(BakeriesBlocks.ROUND_BREAD,BakeriesFoodProperties.ROUND_BREAD);
        SALT_CROISSANT = foodBlockItem(BakeriesBlocks.SALT_CROISSANT,BakeriesFoodProperties.SALT_CROISSANT,true,false);
        TOAST = block(BakeriesBlocks.TOAST);
        CHEESE_COCOA_TOAST = block(BakeriesBlocks.CHEESE_COCOA_TOAST);
        SLICED_TOAST = foodItem("sliced_toast",BakeriesFoodProperties.SLICED_TOAST);
        BAKE_SLICED_TOAST = foodItem("bake_sliced_toast",BakeriesFoodProperties.SLICED_TOAST);
        SLICED_CHEESE_COCOA_TOAST = foodItem("sliced_cheese_cocoa_toast",BakeriesFoodProperties.SLICED_CHEESE_COCOA_TOAST,true);
        BERRY_BREAD = foodBlockItem(BakeriesBlocks.BERRY_BREAD,BakeriesFoodProperties.BERRY_BREAD);
        FOCACCIA = foodBlockItem(BakeriesBlocks.FOCACCIA,BakeriesFoodProperties.FOCACCIA,true,false);
        MEAT_FLOSS_BREAD_ROLL = foodBlockItem(BakeriesBlocks.MEAT_FLOSS_BREAD_ROLL,BakeriesFoodProperties.MEAT_FLOSS_BREAD, ItemUtils.ADVANCED);
        PIZZA = block(BakeriesBlocks.PIZZA);
        SAUSAGE_PIZZA = block(BakeriesBlocks.SAUSAGE_PIZZA);
        MEAT_PASTE_PIZZA = block(BakeriesBlocks.MEAT_PASTE_PIZZA);
        DIRTY_CHOCO_CROISSANT = foodBlockItem(BakeriesBlocks.DIRTY_CHOCO_CROISSANT,BakeriesFoodProperties.DIRTY_CHOCO_CROISSANT,true,false);
        BAGUETTE_WITH_FILLING = foodBlockItem(BakeriesBlocks.BAGUETTE_WITH_FILLING,BakeriesFoodProperties.BAGUETTE_WITH_FILLING, ItemUtils.ADVANCED);
        TOMATO_CHEESE_CROISSANT_SANDWICH = foodBlockItem(BakeriesBlocks.TOMATO_CHEESE_CROISSANT_SANDWICH,BakeriesFoodProperties.TOMATO_CHEESE_CROISSANT_SANDWICH,true,false, ItemUtils.ADVANCED);
        BERRY_BAGEL = foodBlockItem(BakeriesBlocks.BERRY_BAGEL,BakeriesFoodProperties.BERRY_BAGEL,true,false, ItemUtils.ADVANCED);
        HONEY_BUTTER_SPREAD_TOAST = REGISTER.register("honey_butter_spread_toast",()-> new HoneyFoodItem(new Item.Properties().food(BakeriesFoodProperties.HONEY_BUTTER_SPREAD_TOAST)));
        HONEY_BUTTER_SPREAD_COUNTRY_BREAD = REGISTER.register("honey_butter_spread_country_bread",()-> new HoneyFoodItem(new Item.Properties().food(BakeriesFoodProperties.HONEY_BUTTER_SPREAD_COUNTRY_BREAD)));
        BAGEL_FILLED_SAUCE = foodBlockItem(BakeriesBlocks.BAGEL_FILLED_SAUCE,BakeriesFoodProperties.BAGEL_FILLED_SAUCE, ItemUtils.ADVANCED);
        PINEAPPLE_OIL = foodBlockItem(BakeriesBlocks.PINEAPPLE_OIL,BakeriesFoodProperties.PINEAPPLE_OIL,true,false, ItemUtils.ADVANCED);
        FLAT_CROISSANT = foodBlockItem(BakeriesBlocks.FLAT_CROISSANT,BakeriesFoodProperties.FLAT_CROISSANT,true,false, ItemUtils.ADVANCED);
        TARO_SALT_YOLK_BREAD = foodBlockItem(BakeriesBlocks.TARO_SALT_YOLK_BREAD,BakeriesFoodProperties.TARO_SALT_YOLK_BREAD,true,false, ItemUtils.TARO);

        /*
        蛋糕物品
        */
        CUP_CAKE = REGISTER.register("cup_cake", () -> new CupCakeItem(BakeriesBlocks.CUP_CAKE.get(), PileBlock.integerProperty,new Item.Properties().food(BakeriesFoodProperties.CUP_CAKE).craftRemainder(BakeriesItems.PAPER_CUP.get()),true,false));
        CAKE_BASE = block(BakeriesBlocks.CAKE_BASE,16);
        CREAM_CAKE = block(BakeriesBlocks.CREAM_CAKE,16);
        CUT_CAKE_BASE = item("cut_cake_base");
        TIRAMISU = block(BakeriesBlocks.TIRAMISU,16);
        SOAK_COFFEE_CUT_CAKE_BASE = item("soak_coffee_cut_cake_base");
        POUND_CAKE = block(BakeriesBlocks.POUND_CAKE);
        MOULD_POUND_CAKE = mouldBlock(BakeriesBlocks.MOULD_POUND_CAKE);
        MOULD_CAKE_BASE = mouldBlock(BakeriesBlocks.MOULD_CAKE_BASE);
        MOULD_BASQUE_CAKE = mouldBlock(BakeriesBlocks.MOULD_BASQUE_CAKE);
        MOULD_CARROT_CAKE = mouldBlock(BakeriesBlocks.MOULD_CARROT_CAKE);
        MOULD_MATCHA_CAKE = mouldBlock(BakeriesBlocks.MOULD_MATCHA_CAKE);
        MATCHA_CAKE = block(BakeriesBlocks.MATCHA_CAKE,16);
        CARROT_CAKE = block(BakeriesBlocks.CARROT_CAKE,16);
        CAKE_ROLL = REGISTER.register("cake_roll",()-> new CakeRollItem(new Item.Properties().stacksTo(1).food(BakeriesFoodProperties.CAKE_ROLL).rarity(ItemUtils.ADVANCED)));
        SLICED_POUND_CAKE = foodItem("sliced_pound_cake",BakeriesFoodProperties.SLICED_POUND_CAKE);
        BASQUE_CAKE = block(BakeriesBlocks.BASQUE_CAKE,16);
        CREAM_CAKE_CUBE = foodItem("cream_cake_cube",BakeriesFoodProperties.CREAM_CAKE_CUBE,true);
        CHEESE_CREAM_BREAD = foodBlockItem(BakeriesBlocks.CHEESE_CREAM_BREAD,BakeriesFoodProperties.CHEESE_CREAM_BREAD,true,false, ItemUtils.ADVANCED);
        CAKE_BOX = REGISTER.register("cake_box",()-> new CakeBoxItem(BakeriesBlocks.CAKE_BOX.get(),new Item.Properties().stacksTo(1)));
        MOULD_RED_VELVET_CAKE = block(BakeriesBlocks.MOULD_RED_VELVET_CAKE);
        RED_VELVET_CAKE_BASE = block(BakeriesBlocks.RED_VELVET_CAKE_BASE,16);
        RED_VELVET_CAKE = block(BakeriesBlocks.RED_VELVET_CAKE,16);
        TARO_CAKE = foodBlockItem(BakeriesBlocks.TARO_CAKE,BakeriesFoodProperties.TARO_CAKE,true,false,ItemUtils.TARO);
        NIANGAO_CAKE = block(BakeriesBlocks.NIANGAO_CAKE,16);

        CUSTOM_CAKE = REGISTER.register("custom_cake",()-> new CustomCakeItem(BakeriesBlocks.CUSTOM_CAKE.get(),new Item.Properties().stacksTo(1).rarity(ItemUtils.ADVANCED)));

        /*
        其他烘焙食物物品
        */
        SCONE = foodItem("scone",BakeriesFoodProperties.SCONE);
        CHAR_SIU_PASTRY = foodItem("char_siu_pastry",BakeriesFoodProperties.CHAR_SIU_PASTRY);
        TRAY_SCONE = REGISTER.register("tray_scone",()->new BlockItem(BakeriesBlocks.TRAY_SCONE.get(),new Item.Properties().craftRemainder(BakeriesItems.WOOD_TRAY.get()).stacksTo(1)));
        CREAM_PUMPKIN_PIE = block(BakeriesBlocks.CREAM_PUMPKIN_PIE);
        EGG_TART = foodBlockItem(BakeriesBlocks.EGG_TART,BakeriesFoodProperties.EGG_TART,true,false);
        LONG_EGG_TART = REGISTER.register("long_egg_tart",()-> new LongEggTartItem(BakeriesBlocks.LONG_EGG_TART.get(), PileBlock.integerProperty,new Item.Properties().food(BakeriesFoodProperties.EGG_TART).stacksTo(1),4,true,false) {

        });
        CUSTOM_PIZZA = REGISTER.register("custom_pizza", ()-> new CustomPizzaItem(BakeriesBlocks.CUSTOM_PIZZA.get()));
        MOONCAKE = REGISTER.register("mooncake",()-> new MooncakeItem(BakeriesBlocks.MOONCAKE.get(),new Item.Properties().stacksTo(16).food(BakeriesFoodProperties.MOONCAKE)));
        PORK_MOONCAKE = foodBlockItem(BakeriesBlocks.PORK_MOONCAKE,BakeriesFoodProperties.PORK_MOONCAKE);

        /*饮料物品*/
        ICED_LATTE = coldDrinkItem(BakeriesBlocks.ICED_LATTE,BakeriesFoodProperties.ICED_LATTE,true,2,2,true,4);
        BROWN_SUGAR_LATTE = coldDrinkItem(BakeriesBlocks.BROWN_SUGAR_LATTE,BakeriesFoodProperties.BROWN_SUGAR_LATTE,true,2,2,true,2);
        BUTTER_LATTE = coldDrinkItem(BakeriesBlocks.BUTTER_LATTE,BakeriesFoodProperties.BUTTER_LATTE,true,2,2,true,4);
        ICED_AMERICAN = coldDrinkItem(BakeriesBlocks.ICED_AMERICAN,BakeriesFoodProperties.ICED_AMERICAN,true,3,3,true,1);
        CREAM_BINGLE_COFFEE = coldDrinkItem(BakeriesBlocks.CREAM_BINGLE_COFFEE,BakeriesFoodProperties.CREAM_BINGLE_COFFEE,true,2,2,true,4);
        MATCHA_LATTE = coldDrinkItem(BakeriesBlocks.MATCHA_LATTE,BakeriesFoodProperties.MATCHA_LATTE,true,2,2,true,3);
        MATCHA_PARFAIT = coldDrinkItem(BakeriesBlocks.MATCHA_PARFAIT,BakeriesFoodProperties.MATCHA_PARFAIT,true,4);
        TARO_MILK = REGISTER.register("taro_milk", () -> new ColdDrinkItem(BakeriesBlocks.TARO_MILK.get(),new Item.Properties().craftRemainder(BakeriesItems.DRINK_CUP.get()).food(BakeriesFoodProperties.TARO_MILK).rarity(ItemUtils.TARO),true,false,4));
        MILK_TEA = coldDrinkItem(BakeriesBlocks.MILK_TEA,BakeriesFoodProperties.MILK_TEA,true,2,2,true,3);
    }

    private static RegistryObject<Item> rawItem(String pName,String tips) {
        return REGISTER.register(pName, () -> new RawItem(new Item.Properties(),tips));
    }

    private static RegistryObject<Item> item(String pName) {
        return REGISTER.register(pName, () -> new Item(new Item.Properties()));
    }

    private static RegistryObject<Item> block(RegistryObject<Block> block) {
        return REGISTER.register(block.getId().getPath(), () -> new BlockItem(block.get(), new Item.Properties()));
    }

    private static RegistryObject<Item> mouldBlock(RegistryObject<Block> block) {
        return REGISTER.register(block.getId().getPath(), () -> new MouldBlockItem(block.get(), new Item.Properties()));
    }

    private static RegistryObject<Item> block(RegistryObject<Block> block,int pMaxStackSize) {
        return REGISTER.register(block.getId().getPath(), () -> new BlockItem(block.get(), new Item.Properties().stacksTo(pMaxStackSize)));
    }

    private static RegistryObject<Item> foodBlockItem(RegistryObject<Block> block, FoodProperties foodProperties) {
        return REGISTER.register(block.getId().getPath(), () -> new PileItem(block.get(), PileBlock.integerProperty,new Item.Properties().food(foodProperties)));
    }

    private static RegistryObject<Item> foodBlockItem(RegistryObject<Block> block, FoodProperties foodProperties,Rarity rarity) {
        return REGISTER.register(block.getId().getPath(), () -> new PileItem(block.get(), PileBlock.integerProperty,new Item.Properties().food(foodProperties).rarity(rarity)));
    }

    private static RegistryObject<Item> foodBlockItem(RegistryObject<Block> block, FoodProperties foodProperties,boolean effectTooltip,boolean customField) {
        return REGISTER.register(block.getId().getPath(), () -> new PileItem(block.get(), PileBlock.integerProperty, new Item.Properties().food(foodProperties),effectTooltip,customField));
    }

    private static RegistryObject<Item> foodBlockItem(RegistryObject<Block> block, FoodProperties foodProperties,boolean effectTooltip,boolean customField,Rarity rarity) {
        return REGISTER.register(block.getId().getPath(), () -> new PileItem(block.get(), PileBlock.integerProperty, new Item.Properties().food(foodProperties).rarity(rarity),effectTooltip,customField));
    }

    private static RegistryObject<Item> foodItem(String pName, FoodProperties foodProperties) {
        return REGISTER.register(pName, () -> new Item(new Item.Properties().food(foodProperties)));
    }

    private static RegistryObject<Item> foodItem(String pName, FoodProperties foodProperties,boolean effectTooltip) {
        return REGISTER.register(pName, () -> new EffectTooltipItem(new Item.Properties().food(foodProperties),effectTooltip));
    }

    private static RegistryObject<Item> drawingItem(String pName) {
        return REGISTER.register(pName, () -> new DrawingItem(new Item.Properties().stacksTo(16)));
    }

    private static RegistryObject<Item> coldDrinkItem(RegistryObject<Block> block,FoodProperties foodProperties,boolean toolTips,int upEffect) {
        return REGISTER.register(block.getId().getPath(), () -> new ColdDrinkItem(block.get(),new Item.Properties().craftRemainder(BakeriesItems.DRINK_CUP.get()).food(foodProperties),toolTips,false,upEffect));
    }

    private static RegistryObject<Item> coldDrinkItem(RegistryObject<Block> block,FoodProperties foodProperties,boolean is_thirst,int thirst,int quenched,boolean toolTips,int upEffect) {
        return REGISTER.register(block.getId().getPath(), () -> new ColdDrinkItem(block.get(),new Item.Properties().craftRemainder(BakeriesItems.DRINK_CUP.get()).food(foodProperties),is_thirst,thirst,quenched,toolTips,false,upEffect));
    }


//先留着
    private static<T extends Comparable<T>, V extends T> RegistryObject<Item>  blockState(String name, RegistryObject<Block> block
            , Property<T> integerProperty, V vaul) {
        return REGISTER.register(name, () -> new ItemNameBlockItem(block.get(), new Item.Properties())
                {
                    @Nullable
                    @Override
                    protected BlockState getPlacementState(BlockPlaceContext placeContext) {
                        return this.canPlace(placeContext, this.getBlock().defaultBlockState().setValue(integerProperty,vaul)) ?
                                this.getBlock().defaultBlockState().setValue(integerProperty,vaul) : null;
                    }
                    @Override
                    protected boolean placeBlock(BlockPlaceContext placeContext, BlockState state) {
                        return placeContext.getLevel().setBlock(placeContext.getClickedPos(),
                                this.getBlock().defaultBlockState().setValue(integerProperty,vaul), 11);
                    }
                }
        );
    }
    private static <T extends Comparable<T>, U extends Comparable<U>> RegistryObject<Item>  blockState(String name, RegistryObject<Block> block
            , Property<T> integerProperty, T vaul
            , Property<U> integerProperty1, U vaul1) {
        return REGISTER.register(name, () -> new ItemNameBlockItem(block.get(), new Item.Properties())
                {
                    @Nullable
                    @Override
                    protected BlockState getPlacementState(BlockPlaceContext placeContext) {
                        return this.canPlace(placeContext, this.getBlock().defaultBlockState().setValue(integerProperty,vaul).setValue(integerProperty1,vaul1)) ?
                                this.getBlock().defaultBlockState().setValue(integerProperty,vaul).setValue(integerProperty1,vaul1) : null;
                    }
                    @Override
                    protected boolean placeBlock(BlockPlaceContext placeContext, BlockState state) {
                        return placeContext.getLevel().setBlock(placeContext.getClickedPos(),
                                this.getBlock().defaultBlockState().setValue(integerProperty,vaul).setValue(integerProperty1,vaul1), 11);
                    }
                }
        );
    }
    private static<T extends Comparable<T>, U extends Comparable<U>,A extends Comparable<A>> RegistryObject<Item>  blockState(String name, RegistryObject<Block> block
            , Property<T> integerProperty, T vaul
            , Property<U> integerProperty1, U vaul1
            , Property<A> integerProperty2, A vaul2) {
        return REGISTER.register(name, () -> new ItemNameBlockItem(block.get(), new Item.Properties())
                {
                    @Nullable
                    @Override
                    protected BlockState getPlacementState(BlockPlaceContext placeContext) {
                        return this.canPlace(placeContext, this.getBlock().defaultBlockState().setValue(integerProperty,vaul).setValue(integerProperty1,vaul1).setValue(integerProperty2,vaul2)) ?
                                this.getBlock().defaultBlockState().setValue(integerProperty,vaul).setValue(integerProperty1,vaul1).setValue(integerProperty2,vaul2) : null;
                    }
                    @Override
                    protected boolean placeBlock(BlockPlaceContext placeContext, BlockState state) {
                        return placeContext.getLevel().setBlock(placeContext.getClickedPos(),
                                this.getBlock().defaultBlockState().setValue(integerProperty,vaul).setValue(integerProperty1,vaul1).setValue(integerProperty2,vaul2), 11);
                    }
                }
        );
    }
}
