package com.renyigesai.bakeries.common.init;


import com.renyigesai.bakeries.BakeriesMod;
import com.renyigesai.bakeries.api.annotation.ItemData;
import com.renyigesai.bakeries.api.items.PileItem;
import com.renyigesai.bakeries.api.items.RawItem;
import com.renyigesai.bakeries.common.blocks.fluid.BakeriesFluids;
import com.renyigesai.bakeries.common.items.*;
import com.renyigesai.bakeries.common.utils.ModIsLoaded;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
public class BakeriesItems {
    public static final String BAKERIES_TAB = BakeriesMod.MODID + "_tab";
    public static final String SFP_TAB = "1_" + BakeriesMod.MODID + "_sfp";
    public static final String NOT = BakeriesMod.MODID + "_not";
    public static final String COMPAT_TAB = "2_" + BakeriesMod.MODID + "_compat";

    public static final DeferredRegister.Items REGISTER = DeferredRegister.createItems(BakeriesMod.MODID);
    private BakeriesItems(){

    }

    // ==================== BAKERY_TAB（默认 group，顺序与 1.20.1 创造栏一致） ====================

    @ItemData(zhCn = "烤炉", model = ItemData.ModelType.CUSTOM)
    public static final DeferredItem<Item> OVEN;

    @ItemData(itemType = ItemData.ItemType.BLOCK, zhCn = "石窑炉", model = ItemData.ModelType.CUSTOM)
    public static final DeferredItem<Item> STONE_KILN;

    @ItemData(zhCn = "烤吐司机", model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> TOASTER;

    @ItemData(zhCn = "搅拌机", model = ItemData.ModelType.CUSTOM)
    public static final DeferredItem<Item> BLENDER;

    @ItemData(zhCn = "醒发箱", model = ItemData.ModelType.CUSTOM)
    public static final DeferredItem<Item> FERMENTATION_BOX;

    @ItemData(zhCn = "摩卡壶", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.CUSTOM)
    public static final DeferredItem<Item> MOKA_POT;

    @ItemData(zhCn = "装有咖啡的摩卡壶", model = ItemData.ModelType.CUSTOM)
    public static final DeferredItem<Item> MOKA_POT_FILL;

    @ItemData(zhCn = "面胚制作台", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> DOUGH_CRAFTING_TABLE;

    @ItemData(zhCn = "发酵罐", itemType = ItemData.ItemType.BLOCK,model = ItemData.ModelType.CUSTOM)
    public static final DeferredItem<Item> FERMENTATION_TANK;

    @ItemData(zhCn = "满装酵母罐", itemType = ItemData.ItemType.BLOCK,model = ItemData.ModelType.CUSTOM)
    public static final DeferredItem<Item> YEAST_TANK;

    @ItemData(zhCn = "满装奶酪罐", itemType = ItemData.ItemType.BLOCK,model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> CHEESE_TANK;

    @ItemData(zhCn = "厨台", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> CUPBOARD;

    @ItemData(zhCn = "木制柜台", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> WOOD_COUNTER;

    @ItemData(zhCn = "咖啡桌", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> COFFEE_TABLE;

    @ItemData(zhCn = "沙发", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> SOFA_WHITE;

    @ItemData(zhCn = "淡灰色沙发", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> SOFA_LIGHT_GRAY;

    @ItemData(zhCn = "红色沙发", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> SOFA_RED;

    @ItemData(zhCn = "收银电脑", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> CASH_REGISTER_COMPUTER;

    @ItemData(zhCn = "发光灯牌", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> LUMINOUS_LIGHT_SIGN;

    @ItemData(zhCn = "磁板", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.CUSTOM)
    public static final DeferredItem<Item> MAGNETIC_PLATE;

    @ItemData(zhCn = "黑白混凝土", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> BLACK_WHITE_CONCRETE;

    @ItemData(zhCn = "菜单", model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> MENU;

    @ItemData(zhCn = "木盘", model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> WOOD_TRAY;

    @ItemData(zhCn = "玻璃饮料杯", enUs = "Glass Drink Cup", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.CUSTOM)
    public static final DeferredItem<Item> DRINK_CUP;

    @ItemData(zhCn = "面包夹架", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> BREAD_HOLDERS;

    @ItemData(zhCn = "面包筐", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> BREAD_BASKET;

    @ItemData(zhCn = "面包架", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> BREAD_RACK;

    @ItemData(zhCn = "玻璃面包架", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> GLASS_BREAD_RACK;

    @ItemData(zhCn = "玻璃橱柜门", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> GLASS_CABINET_DOOR;

    @ItemData(itemType = ItemData.ItemType.BLOCK, zhCn = "玻璃橱柜门", enUs = "Glass Cabinet Door", model = ItemData.ModelType.CUSTOM)
    public static final DeferredItem<Item> GLASS_CABINET_DOOR_TWO;

    @ItemData(zhCn = "全麦面粉袋", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> WHOLE_WHEAT_FLOUR_BAG;

    @ItemData(zhCn = "面粉袋", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> FLOUR_BAG;

    @ItemData(zhCn = "面粉筛", model = ItemData.ModelType.CUSTOM)
    public static final DeferredItem<Item> FLOUR_SIEVE;

    @ItemData(zhCn = "面包刀", model = ItemData.ModelType.TOOL)
    public static final DeferredItem<Item> BREAD_KNIFE;

    @ItemData(zhCn = "下界合金面包刀", model = ItemData.ModelType.TOOL)
    public static final DeferredItem<Item> NETHERITE_BREAD_KNIFE;

    @ItemData(zhCn = "炉铲", model = ItemData.ModelType.CUSTOM)
    public static final DeferredItem<Item> STONE_KILN_SHOVEL;

    @ItemData(zhCn = "模具", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> MOULD;

    @ItemData(zhCn = "模具", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> MOULD_TWO;

    @ItemData(zhCn = "圆形模具")
    public static final DeferredItem<Item> ROUND_MOULD;

    @ItemData(zhCn = "纸杯")
    public static final DeferredItem<Item> PAPER_CUP;

    @ItemData(zhCn = "油纸")
    public static final DeferredItem<Item> SILICONE_PAPER;

    @ItemData(zhCn = "盐矿石", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> SALT_ORE;

    @ItemData(zhCn = "深层盐矿石", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> DEEPSLATE_SALT_ORE;

    @ItemData(zhCn = "盐水桶")
    public static final DeferredItem<Item> SALT_WATER_BUCKET;

    @ItemData(zhCn = "盐桶")
    public static final DeferredItem<Item> SALT_BUCKET;

    @ItemData(zhCn = "盐块", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> RAW_SALT_BLOCK;

    @ItemData(zhCn = "盐")
    public static final DeferredItem<Item> SALT;

    @ItemData(zhCn = "全麦面粉")
    public static final DeferredItem<Item> WHOLE_WHEAT_FLOUR;

    @ItemData(zhCn = "面粉")
    public static final DeferredItem<Item> FLOUR;

    @ItemData(zhCn = "可可粉")
    public static final DeferredItem<Item> COCOA_POWDER;

    @ItemData(zhCn = "抹茶粉")
    public static final DeferredItem<Item> MATCHA_POWDER;

    @ItemData(zhCn = "瓶装鲜酵母")
    public static final DeferredItem<Item> BOTTLE_YEAST;

    @ItemData(zhCn = "瓶装奶")
    public static final DeferredItem<Item> BOTTLE_MILK;

    @ItemData(zhCn = "瓶装淡奶油")
    public static final DeferredItem<Item> BOTTLE_CREAM;

    @ItemData(zhCn = "瓶装黄油")
    public static final DeferredItem<Item> BOTTLE_BUTTER;

    @ItemData(zhCn = "黄油块")
    public static final DeferredItem<Item> BUTTER_CUBE;

    @ItemData(zhCn = "打发奶油")
    public static final DeferredItem<Item> FOAMED_CREAM;

    @ItemData(zhCn = "可可奶油")
    public static final DeferredItem<Item> COCOA_CREAM;

    @ItemData(zhCn = "奶酪奶油")
    public static final DeferredItem<Item> CHEESE_CREAM;

    @ItemData(zhCn = "黄油面砂")
    public static final DeferredItem<Item> BUTTER_FLOUR_SAND;

    @ItemData(zhCn = "蜂蜜黄油")
    public static final DeferredItem<Item> HONEY_BUTTER;

    @ItemData(zhCn = "全蛋")
    public static final DeferredItem<Item> WHOLE_EGG;

    @ItemData(zhCn = "生蛋白")
    public static final DeferredItem<Item> RAW_PROTEIN;

    @ItemData(zhCn = "生蛋黄", enUs = "Raw Yolk")
    public static final DeferredItem<Item> RAW_EGG_YOLK;

    @ItemData(zhCn = "咸蛋黄")
    public static final DeferredItem<Item> SALT_YOLK;

    @ItemData(zhCn = "干酪块")
    public static final DeferredItem<Item> CHEESE_CUBE;

    @ItemData(zhCn = "鲜奶酪块")
    public static final DeferredItem<Item> FRESH_CHEESE_CUBE;

    @ItemData(zhCn = "红糖块")
    public static final DeferredItem<Item> BROWN_SUGAR_CUBE;

    @ItemData(zhCn = "番茄", itemType = ItemData.ItemType.BLOCK)
    public static final DeferredItem<Item> TOMATO;

    @ItemData(zhCn = "芋头")
    public static final DeferredItem<Item> TARO;

    @ItemData(zhCn = "熟芋头")
    public static final DeferredItem<Item> COOKED_TARO;

    @ItemData(zhCn = "芋泥")
    public static final DeferredItem<Item> MASHED_TARO;

    @ItemData(zhCn = "橄榄")
    public static final DeferredItem<Item> OLIVE;

    @ItemData(zhCn = "生咖啡豆", itemType = ItemData.ItemType.BLOCK)
    public static final DeferredItem<Item> RAW_COFFEE_BEAN;

    @ItemData(zhCn = "咖啡豆")
    public static final DeferredItem<Item> COFFEE_BEAN;

    @ItemData(zhCn = "咖啡粉")
    public static final DeferredItem<Item> GROUND_COFFEE;

    @ItemData(zhCn = "橄榄油")
    public static final DeferredItem<Item> OLIVE_OIL;

    @ItemData(zhCn = "蛋黄酱")
    public static final DeferredItem<Item> BEARNAISE;

    @ItemData(zhCn = "肉松")
    public static final DeferredItem<Item> MEAT_FLOSS;

    @ItemData(zhCn = "司康")
    public static final DeferredItem<Item> SCONE;

    @ItemData(zhCn = "月饼")
    public static final DeferredItem<Item> MOONCAKE;

    @ItemData(zhCn = "鲜肉月饼")
    public static final DeferredItem<Item> PORK_MOONCAKE;

    @ItemData(zhCn = "叉烧酥")
    public static final DeferredItem<Item> CHAR_SIU_PASTRY;

    @ItemData(zhCn = "贝果", model = ItemData.ModelType.BREAD)
    public static final DeferredItem<Item> BAGEL;

    @ItemData(zhCn = "全麦贝果", model = ItemData.ModelType.BREAD)
    public static final DeferredItem<Item> WHOLE_WHEAT_BAGEL;

    @ItemData(zhCn = "浆果贝果", model = ItemData.ModelType.BREAD)
    public static final DeferredItem<Item> BERRY_BAGEL;

    @ItemData(zhCn = "圆面包", model = ItemData.ModelType.BREAD)
    public static final DeferredItem<Item> ROUND_BREAD;

    @ItemData(zhCn = "莓果面包", model = ItemData.ModelType.BREAD)
    public static final DeferredItem<Item> BERRY_BREAD;

    @ItemData(zhCn = "乳酪面包", model = ItemData.ModelType.BREAD)
    public static final DeferredItem<Item> CHEESE_CREAM_BREAD;

    @ItemData(zhCn = "红糖卷", model = ItemData.ModelType.BREAD)
    public static final DeferredItem<Item> BROWN_SUGAR_ROLL;

    @ItemData(zhCn = "菠萝包", model = ItemData.ModelType.BREAD)
    public static final DeferredItem<Item> PINEAPPLE_BUN;

    @ItemData(zhCn = "冰火菠萝油", model = ItemData.ModelType.BREAD)
    public static final DeferredItem<Item> PINEAPPLE_OIL;

    @ItemData(zhCn = "肉松面包卷", model = ItemData.ModelType.BREAD)
    public static final DeferredItem<Item> MEAT_FLOSS_BREAD_ROLL;

    @ItemData(zhCn = "可颂", model = ItemData.ModelType.BREAD)
    public static final DeferredItem<Item> CROISSANT;

    @ItemData(zhCn = "扁可颂", model = ItemData.ModelType.BREAD)
    public static final DeferredItem<Item> FLAT_CROISSANT;

    @ItemData(zhCn = "脏脏包", model = ItemData.ModelType.BREAD)
    public static final DeferredItem<Item> DIRTY_CHOCO_CROISSANT;

    @ItemData(zhCn = "盐可颂", model = ItemData.ModelType.BREAD)
    public static final DeferredItem<Item> SALT_CROISSANT;

    @ItemData(zhCn = "法棍", model = ItemData.ModelType.BREAD)
    public static final DeferredItem<Item> BAGUETTE;

    @ItemData(zhCn = "恰巴塔面包", model = ItemData.ModelType.BREAD)
    public static final DeferredItem<Item> CIABATTA;

    @ItemData(zhCn = "佛卡夏面包", model = ItemData.ModelType.BREAD)
    public static final DeferredItem<Item> FOCACCIA;

    @ItemData(zhCn = "乡村面包", model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> COUNTRY_BREAD;

    @ItemData(zhCn = "乡村面包片")
    public static final DeferredItem<Item> COUNTRY_BREAD_SLICE;

    @ItemData(zhCn = "芋泥咸蛋黄面包", model = ItemData.ModelType.BREAD)
    public static final DeferredItem<Item> TARO_SALT_YOLK_BREAD;

    @ItemData(zhCn = "吐司", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> TOAST;

    @ItemData(zhCn = "吐司片")
    public static final DeferredItem<Item> SLICED_TOAST;

    @ItemData(zhCn = "烤吐司片")
    public static final DeferredItem<Item> BAKE_SLICED_TOAST;

    @ItemData(zhCn = "蜂蜜黄油抹吐司片")
    public static final DeferredItem<Item> HONEY_BUTTER_SPREAD_TOAST;

    @ItemData(zhCn = "奶酪可可吐司", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BLOCK)
    public static final DeferredItem<Item> CHEESE_COCOA_TOAST;

    @ItemData(zhCn = "奶酪可可吐司片")
    public static final DeferredItem<Item> SLICED_CHEESE_COCOA_TOAST;

    @ItemData(zhCn = "蜂蜜黄油抹乡村面包片")
    public static final DeferredItem<Item> HONEY_BUTTER_SPREAD_COUNTRY_BREAD;

    @ItemData(zhCn = "填酱贝果", model = ItemData.ModelType.BREAD)
    public static final DeferredItem<Item> BAGEL_FILLED_SAUCE;

    @ItemData(zhCn = "填馅法棍", model = ItemData.ModelType.BREAD)
    public static final DeferredItem<Item> BAGUETTE_WITH_FILLING;

    @ItemData(zhCn = "番茄奶酪可颂三明治", model = ItemData.ModelType.BREAD)
    public static final DeferredItem<Item> TOMATO_CHEESE_CROISSANT_SANDWICH;

    @ItemData(zhCn = "蛋糕胚")
    public static final DeferredItem<Item> CAKE_BASE;

    @ItemData(zhCn = "蛋糕胚切片")
    public static final DeferredItem<Item> CUT_CAKE_BASE;

    @ItemData(zhCn = "红丝绒蛋糕胚")
    public static final DeferredItem<Item> RED_VELVET_CAKE_BASE;

    @ItemData(zhCn = "浸润咖啡液的蛋糕胚切片")
    public static final DeferredItem<Item> SOAK_COFFEE_CUT_CAKE_BASE;

    @ItemData(zhCn = "抹茶蛋糕")
    public static final DeferredItem<Item> MATCHA_CAKE;

    @ItemData(zhCn = "纸杯蛋糕")
    public static final DeferredItem<Item> CUP_CAKE;

    @ItemData(zhCn = "磅蛋糕")
    public static final DeferredItem<Item> POUND_CAKE;

    @ItemData(zhCn = "磅蛋糕切片")
    public static final DeferredItem<Item> SLICED_POUND_CAKE;

    @ItemData(zhCn = "奶油蛋糕")
    public static final DeferredItem<Item> CREAM_CAKE;

    @ItemData(zhCn = "奶油蛋糕切块")
    public static final DeferredItem<Item> CREAM_CAKE_CUBE;

    @ItemData(zhCn = "提拉米苏")
    public static final DeferredItem<Item> TIRAMISU;

    @ItemData(zhCn = "胡萝卜蛋糕")
    public static final DeferredItem<Item> CARROT_CAKE;

    @ItemData(zhCn = "红丝绒蛋糕")
    public static final DeferredItem<Item> RED_VELVET_CAKE;

    @ItemData(zhCn = "巴斯克蛋糕")
    public static final DeferredItem<Item> BASQUE_CAKE;

    @ItemData(zhCn = "芋泥蛋糕")
    public static final DeferredItem<Item> TARO_CAKE;

    @ItemData(zhCn = "年糕糕")
    public static final DeferredItem<Item> NIANGAO_CAKE;

    @ItemData(itemType = ItemData.ItemType.BLOCK, zhCn = "奶油南瓜派", model = ItemData.ModelType.CUSTOM)
    public static final DeferredItem<Item> CREAM_PUMPKIN_PIE;

    @ItemData(zhCn = "蛋挞")
    public static final DeferredItem<Item> EGG_TART;

    @ItemData(itemType = ItemData.ItemType.BLOCK, zhCn = "披萨", model = ItemData.ModelType.CUSTOM)
    public static final DeferredItem<Item> PIZZA;

    @ItemData(itemType = ItemData.ItemType.BLOCK, zhCn = "披萨", enUs = "Pizza", model = ItemData.ModelType.CUSTOM)
    public static final DeferredItem<Item> CUSTOM_PIZZA;

    @ItemData(zhCn = "冰美式", model = ItemData.ModelType.CUSTOM)
    public static final DeferredItem<Item> ICED_AMERICAN;

    @ItemData(zhCn = "冰拿铁", model = ItemData.ModelType.CUSTOM)
    public static final DeferredItem<Item> ICED_LATTE;

    @ItemData(zhCn = "黑糖拿铁", model = ItemData.ModelType.CUSTOM)
    public static final DeferredItem<Item> BROWN_SUGAR_LATTE;

    @ItemData(zhCn = "黄油拿铁",model = ItemData.ModelType.CUSTOM)
    public static final DeferredItem<Item> BUTTER_LATTE;

    @ItemData(zhCn = "奶油冰冰乐", model = ItemData.ModelType.CUSTOM)
    public static final DeferredItem<Item> CREAM_BINGLE_COFFEE;

    @ItemData(zhCn = "抹茶拿铁", model = ItemData.ModelType.CUSTOM)
    public static final DeferredItem<Item> MATCHA_LATTE;

    @ItemData(zhCn = "抹茶芭菲", model = ItemData.ModelType.CUSTOM)
    public static final DeferredItem<Item> MATCHA_PARFAIT;

    @ItemData(zhCn = "芋泥牛乳", model = ItemData.ModelType.CUSTOM)
    public static final DeferredItem<Item> TARO_MILK;

    @ItemData(zhCn = "珍珠奶茶",model = ItemData.ModelType.CUSTOM)
    public static final DeferredItem<Item> MILK_TEA;

    @ItemData(zhCn = "音乐唱片", enUs = "Music Disc", model = ItemData.ModelType.CUSTOM)
    public static final DeferredItem<Item> MUSIC_DISC_BAKING_IN_PROGRESS;

    // ==================== COMPAT_TAB（group = COMPAT_TAB） ====================

    @ItemData(zhCn = "米面包面胚", model = ItemData.ModelType.CUSTOM, group = COMPAT_TAB)
    public static final DeferredItem<Item> RICE_BREAD_DOUGH;

    @ItemData(zhCn = "生云腿月饼", group = COMPAT_TAB)
    public static final DeferredItem<Item> RAW_YUNTUI_MOONCAKE;

    @ItemData(zhCn = "米面包", model = ItemData.ModelType.BREAD, group = COMPAT_TAB)
    public static final DeferredItem<Item> RICE_BREAD;

    @ItemData(zhCn = "鲑鱼三明治", model = ItemData.ModelType.BREAD, group = COMPAT_TAB)
    public static final DeferredItem<Item> SALMON_SANDWICH;

    @ItemData(itemType = ItemData.ItemType.BLOCK, zhCn = "蒜香法棍", model = ItemData.ModelType.CUSTOM, group = COMPAT_TAB)
    public static final DeferredItem<Item> GARLIC_FLAVORED_BAGUETTE;

    @ItemData(zhCn = "云腿月饼", group = COMPAT_TAB)
    public static final DeferredItem<Item> YUNTUI_MOONCAKE;

    @ItemData(zhCn = "奶油蘑菇汤配法棍", group = COMPAT_TAB)
    public static final DeferredItem<Item> CREAM_MUSHROOM_SOUP_WITH_BAGUETTE;

    @ItemData(zhCn = "东坡肉汉堡", group = COMPAT_TAB)
    public static final DeferredItem<Item> DONGPO_PORK_HAMBURG;

    @ItemData(zhCn = "橙子美式", model = ItemData.ModelType.CUSTOM, group = COMPAT_TAB)
    public static final DeferredItem<Item> ORANGE_AMERICAN;

    // ==================== SFP_TAB（group = SFP_TAB） ====================

    @ItemData(zhCn = "蛋糕糊桶", group = SFP_TAB)
    public static final DeferredItem<Item> CAKE_PASTE_BUCKET;

    @ItemData(zhCn = "蛋黄糊桶", group = SFP_TAB)
    public static final DeferredItem<Item> EGG_YOLK_PASTE_BUCKET;

    @ItemData(zhCn = "打发蛋白桶", group = SFP_TAB)
    public static final DeferredItem<Item> FOAMED_PROTEIN_BUCKET;

    @ItemData(zhCn = "甜面团", group = SFP_TAB)
    public static final DeferredItem<Item> SWEET_DOUGH;

    @ItemData(zhCn = "发酵甜面团", group = SFP_TAB)
    public static final DeferredItem<Item> SWEET_DOUGH_FERMENTATION;

    @ItemData(zhCn = "可可面团", group = SFP_TAB)
    public static final DeferredItem<Item> COCOA_DOUGH;

    @ItemData(zhCn = "发酵可可面团", group = SFP_TAB)
    public static final DeferredItem<Item> COCOA_DOUGH_FERMENTATION;

    @ItemData(zhCn = "咸面团", group = SFP_TAB)
    public static final DeferredItem<Item> SALTED_DOUGH;

    @ItemData(zhCn = "发酵咸面团", group = SFP_TAB)
    public static final DeferredItem<Item> SALTED_DOUGH_FERMENTATION;

    @ItemData(zhCn = "全麦面团", group = SFP_TAB)
    public static final DeferredItem<Item> WHOLE_WHEAT_DOUGH;

    @ItemData(zhCn = "发酵全麦面团", group = SFP_TAB)
    public static final DeferredItem<Item> WHOLE_WHEAT_DOUGH_FERMENTATION;

    @ItemData(zhCn = "酥面团", group = SFP_TAB)
    public static final DeferredItem<Item> CRISPY_DOUGH;

    @ItemData(zhCn = "酥皮", group = SFP_TAB)
    public static final DeferredItem<Item> PASTRY;

    @ItemData(zhCn = "蛋挞壳", group = SFP_TAB)
    public static final DeferredItem<Item> EGG_TART_SHELL;

    @ItemData(zhCn = "生蛋挞", group = SFP_TAB)
    public static final DeferredItem<Item> RAW_EGG_TART;

    @ItemData(zhCn = "司康面胚", group = SFP_TAB)
    public static final DeferredItem<Item> SCONE_DOUGH;

    @ItemData(zhCn = "生月饼", group = SFP_TAB)
    public static final DeferredItem<Item> RAW_MOONCAKE;

    @ItemData(zhCn = "生鲜肉月饼", group = SFP_TAB)
    public static final DeferredItem<Item> RAW_PORK_MOONCAKE;

    @ItemData(zhCn = "吐司面胚", model = ItemData.ModelType.CUSTOM, group = SFP_TAB)
    public static final DeferredItem<Item> MOULD_TOAST_DOUGH;

    @ItemData(zhCn = "奶酪可可吐司面胚", model = ItemData.ModelType.CUSTOM, group = SFP_TAB)
    public static final DeferredItem<Item> MOULD_CHEESE_COCOA_TOAST_DOUGH;

    @ItemData(zhCn = "蛋糕胚面糊", model = ItemData.ModelType.CUSTOM, group = SFP_TAB)
    public static final DeferredItem<Item> MOULD_CAKE_PASTE;

    @ItemData(zhCn = "胡萝卜蛋糕面糊", model = ItemData.ModelType.CUSTOM, group = SFP_TAB)
    public static final DeferredItem<Item> MOULD_CARROT_CAKE_PASTE;

    @ItemData(zhCn = "巴斯克芝士蛋糕面糊", model = ItemData.ModelType.CUSTOM, group = SFP_TAB)
    public static final DeferredItem<Item> MOULD_BASQUE_CAKE_PASTE;

    @ItemData(zhCn = "红丝绒蛋糕面糊", model = ItemData.ModelType.CUSTOM, group = SFP_TAB)
    public static final DeferredItem<Item> MOULD_RED_VELVET_CAKE_PASTE;

    @ItemData(zhCn = "抹茶蛋糕面糊", model = ItemData.ModelType.CUSTOM, group = SFP_TAB)
    public static final DeferredItem<Item> MOULD_MATCHA_CAKE_PASTE;

    @ItemData(zhCn = "磅蛋糕面糊", model = ItemData.ModelType.CUSTOM, group = SFP_TAB)
    public static final DeferredItem<Item> MOULD_POUND_CAKE_PASTE;

    @ItemData(zhCn = "装有蛋糕糊的纸杯", group = SFP_TAB)
    public static final DeferredItem<Item> PAPER_CUP_CAKE_PASTE;

    @ItemData(zhCn = "贝果面胚", model = ItemData.ModelType.CUSTOM, group = SFP_TAB)
    public static final DeferredItem<Item> BAGEL_DOUGH;

    @ItemData(zhCn = "全麦贝果面胚", model = ItemData.ModelType.CUSTOM, group = SFP_TAB)
    public static final DeferredItem<Item> WHOLE_WHEAT_BAGEL_DOUGH;

    @ItemData(zhCn = "圆面包面胚", model = ItemData.ModelType.CUSTOM, group = SFP_TAB)
    public static final DeferredItem<Item> ROUND_BREAD_DOUGH;

    @ItemData(zhCn = "莓果面包面胚", group = SFP_TAB)
    public static final DeferredItem<Item> BERRY_BREAD_DOUGH;

    @ItemData(zhCn = "红糖卷面胚", model = ItemData.ModelType.CUSTOM, group = SFP_TAB)
    public static final DeferredItem<Item> BROWN_SUGAR_ROLL_DOUGH;

    @ItemData(zhCn = "菠萝包面胚", model = ItemData.ModelType.CUSTOM, group = SFP_TAB)
    public static final DeferredItem<Item> PINEAPPLE_BUN_DOUGH;

    @ItemData(zhCn = "可颂面胚", model = ItemData.ModelType.CUSTOM, group = SFP_TAB)
    public static final DeferredItem<Item> CROISSANT_DOUGH;

    @ItemData(zhCn = "盐可颂面胚", model = ItemData.ModelType.CUSTOM, group = SFP_TAB)
    public static final DeferredItem<Item> SALT_CROISSANT_DOUGH;

    @ItemData(zhCn = "法棍面胚", model = ItemData.ModelType.CUSTOM, group = SFP_TAB)
    public static final DeferredItem<Item> BAGUETTE_DOUGH;

    @ItemData(zhCn = "恰巴塔面胚", model = ItemData.ModelType.CUSTOM, group = SFP_TAB)
    public static final DeferredItem<Item> CIABATTA_DOUGH;

    @ItemData(zhCn = "佛卡夏面胚", model = ItemData.ModelType.CUSTOM, group = SFP_TAB)
    public static final DeferredItem<Item> FOCACCIA_DOUGH;

    @ItemData(zhCn = "乡村面包面胚", model = ItemData.ModelType.CUSTOM, group = SFP_TAB)
    public static final DeferredItem<Item> COUNTRY_BREAD_DOUGH;

    @ItemData(zhCn = "奶油南瓜派面胚", model = ItemData.ModelType.CUSTOM, group = SFP_TAB)
    public static final DeferredItem<Item> CREAM_PUMPKIN_PIE_DOUGH;

    @ItemData(itemType = ItemData.ItemType.BLOCK, zhCn = "披萨面饼", model = ItemData.ModelType.CUSTOM, group = SFP_TAB)
    public static final DeferredItem<Item> PIZZA_FLATBREAD;

    @ItemData(itemType = ItemData.ItemType.BLOCK, zhCn = "生披萨", model = ItemData.ModelType.CUSTOM, group = SFP_TAB)
    public static final DeferredItem<Item> RAW_PIZZA;

    @ItemData(itemType = ItemData.ItemType.BLOCK, zhCn = "生披萨", group = SFP_TAB)
    public static final DeferredItem<Item> RAW_CUSTOM_PIZZA;

    // ==================== NOT（不在创造栏显示） ====================

    @ItemData(zhCn = "盒装鸡蛋", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BREAD, group = NOT)
    public static final DeferredItem<Item> BOXED_EGG;

    @ItemData(zhCn = "超长蛋挞", model = ItemData.ModelType.CUSTOM, group = NOT)
    public static final DeferredItem<Item> LONG_EGG_TART;

    @ItemData(zhCn = "灯箱", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BLOCK, group = NOT)
    public static final DeferredItem<Item> LIGHT_BOX;

    @ItemData(zhCn = "狐狸装饰模板", model = ItemData.ModelType.CUSTOM, group = NOT)
    public static final DeferredItem<Item> FOX_DECORATION_TEMPLATE;

    @ItemData(zhCn = "pink装饰模板", model = ItemData.ModelType.CUSTOM, group = NOT)
    public static final DeferredItem<Item> PINK_DECORATION_TEMPLATE;

    @ItemData(zhCn = "Create装饰模板", model = ItemData.ModelType.CUSTOM, group = NOT)
    public static final DeferredItem<Item> CREATE_DECORATION_TEMPLATE;

    @ItemData(itemType = ItemData.ItemType.BLOCK, zhCn = "香肠披萨", model = ItemData.ModelType.CUSTOM, group = NOT)
    public static final DeferredItem<Item> SAUSAGE_PIZZA;

    @ItemData(itemType = ItemData.ItemType.BLOCK, zhCn = "肉酱披萨", model = ItemData.ModelType.CUSTOM, group = NOT)
    public static final DeferredItem<Item> MEAT_PASTE_PIZZA;

    @ItemData(itemType = ItemData.ItemType.BLOCK, zhCn = "吊灯", model = ItemData.ModelType.CUSTOM, group = NOT)
    public static final DeferredItem<Item> CHANDELIER;

    @ItemData(zhCn = "南瓜派", model = ItemData.ModelType.CUSTOM, group = NOT)
    public static final DeferredItem<Item> RAW_PUMPKIN_PIE;

    @ItemData(zhCn = "生派壳", model = ItemData.ModelType.CUSTOM, group = NOT)
    public static final DeferredItem<Item> RAW_TARE_CRUST;

    @ItemData(zhCn = "粗盐", model = ItemData.ModelType.CUSTOM, group = NOT)
    public static final DeferredItem<Item> COARSE_SALT;

    @ItemData(itemType = ItemData.ItemType.BLOCK, zhCn = "盘装云腿月饼", model = ItemData.ModelType.CUSTOM, group = NOT)
    public static final DeferredItem<Item> TRAY_YUNTUI_MOONCAKE;

    @ItemData(zhCn = "满装牛奶罐", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.CUSTOM, group = NOT)
    public static final DeferredItem<Item> MILK_TANK;

    @ItemData(zhCn = "冰块", group = NOT)
    public static final DeferredItem<Item> ICE_CUBES;

    @ItemData(zhCn = "吐司", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BLOCK, group = NOT)
    public static final DeferredItem<Item> MOULD_TOAST;

    @ItemData(zhCn = "奶酪可可吐司", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BLOCK, group = NOT)
    public static final DeferredItem<Item> MOULD_CHEESE_COCOA_TOAST;

    @ItemData(zhCn = "磅蛋糕", itemType = ItemData.ItemType.BLOCK, model = ItemData.ModelType.BLOCK, group = NOT)
    public static final DeferredItem<Item> MOULD_POUND_CAKE;

    @ItemData(zhCn = "自定义蛋糕", model = ItemData.ModelType.CUSTOM, group = NOT)
    public static final DeferredItem<Item> CUSTOM_CAKE;

    @ItemData(zhCn = "蛋糕胚", model = ItemData.ModelType.CUSTOM, group = NOT)
    public static final DeferredItem<MouldCakeBlockItem> MOULD_CAKE_BASE;

    @ItemData(zhCn = "红丝绒蛋糕胚", model = ItemData.ModelType.CUSTOM, group = NOT)
    public static final DeferredItem<MouldCakeBlockItem> MOULD_RED_VELVET_CAKE_BASE;

    @ItemData(zhCn = "抹茶蛋糕", model = ItemData.ModelType.CUSTOM, group = NOT)
    public static final DeferredItem<MouldCakeBlockItem> MOULD_MATCHA_CAKE;

    @ItemData(zhCn = "巴斯克蛋糕", model = ItemData.ModelType.CUSTOM, group = NOT)
    public static final DeferredItem<MouldCakeBlockItem> MOULD_BASQUE_CAKE;

    @ItemData(zhCn = "胡萝卜蛋糕", model = ItemData.ModelType.CUSTOM, group = NOT)
    public static final DeferredItem<MouldCakeBlockItem> MOULD_CARROT_CAKE;

    @ItemData(zhCn = "永恒法棍", model = ItemData.ModelType.CUSTOM, group = NOT)
    public static final DeferredItem<Item> ETERNAL_BAGUETTE;

    public static final List<String> MOULD_CAKES;




    static {

        MOULD_CAKES = new ArrayList<>();

        OVEN = block(BakeriesBlocks.OVEN);
        TOASTER = block(BakeriesBlocks.TOASTER);
        BLENDER = block(BakeriesBlocks.BLENDER);
        FERMENTATION_BOX = block(BakeriesBlocks.FERMENTATION_BOX);
        MOKA_POT = block(BakeriesBlocks.MOKA_POT);
        MOKA_POT_FILL = REGISTER.register("moka_pot_fill",()-> new Item(new Item.Properties().craftRemainder(BakeriesItems.MOKA_POT.get()).stacksTo(1)));
        DOUGH_CRAFTING_TABLE = block(BakeriesBlocks.DOUGH_CRAFTING_TABLE);
        CUPBOARD = block(BakeriesBlocks.CUPBOARD);
        FERMENTATION_TANK = block(BakeriesBlocks.FERMENTATION_TANK);
        YEAST_TANK = block(BakeriesBlocks.YEAST_TANK);
        MILK_TANK = block(BakeriesBlocks.MILk_TANK);
        CHEESE_TANK = block(BakeriesBlocks.CHEESE_TANK);
        DRINK_CUP = block(BakeriesBlocks.DRINK_CUP);
        WOOD_COUNTER = block(BakeriesBlocks.WOOD_COUNTER);
        COFFEE_TABLE = block(BakeriesBlocks.COFFEE_TABLE);
        BREAD_RACK = block(BakeriesBlocks.BREAD_RACK);
        GLASS_BREAD_RACK = block(BakeriesBlocks.GLASS_BREAD_RACK);
        BLACK_WHITE_CONCRETE = block(BakeriesBlocks.BLACK_WHITE_CONCRETE);
        SOFA_WHITE = block(BakeriesBlocks.SOFA_WHITE);
        SOFA_RED = block(BakeriesBlocks.SOFA_RED);
        SOFA_LIGHT_GRAY = block(BakeriesBlocks.SOFA_LIGHT_GRAY);
        CASH_REGISTER_COMPUTER = block(BakeriesBlocks.CASH_REGISTER_COMPUTER);
        LUMINOUS_LIGHT_SIGN = block(BakeriesBlocks.LUMINOUS_LIGHT_SIGN);
        MAGNETIC_PLATE = block(BakeriesBlocks.MAGNETIC_PLATE);
        BREAD_HOLDERS = block(BakeriesBlocks.BREAD_HOLDERS);
        GLASS_CABINET_DOOR = block(BakeriesBlocks.GLASS_CABINET_DOOR);
        BREAD_BASKET = block(BakeriesBlocks.BREAD_BASKET);
        WHOLE_WHEAT_FLOUR_BAG = block(BakeriesBlocks.WHOLE_WHEAT_FLOUR_BAG);
        FLOUR_BAG = block(BakeriesBlocks.FLOUR_BAG);
        MENU = block(BakeriesBlocks.MENU);
        WOOD_TRAY = block(BakeriesBlocks.WOOD_TRAY);
        BREAD_KNIFE = REGISTER.register("bread_knife",()-> new BreadKnifeItem(Tiers.IRON,new Item.Properties()));
        NETHERITE_BREAD_KNIFE = REGISTER.register("netherite_bread_knife",()-> new BreadKnifeItem(Tiers.NETHERITE,new Item.Properties()));
        FLOUR_SIEVE = REGISTER.register("flour_sieve",()-> new FlourSieveItem(new Item.Properties().stacksTo(1).durability(250)));
        MOULD = block(BakeriesBlocks.MOULD);
        MOULD_TWO = block(BakeriesBlocks.MOULD_TWO);
        ROUND_MOULD = REGISTER.register("round_mould",()-> new RoundMouldItem(new Item.Properties().durability(64)));
        PAPER_CUP = item("paper_cup");
        SILICONE_PAPER = block(BakeriesBlocks.SILICONE_PAPER);
        FLOUR = item("flour");
        WHOLE_WHEAT_FLOUR = item("whole_wheat_flour");
        COCOA_POWDER = item("cocoa_powder");
        MATCHA_POWDER = item("matcha_powder");
        SALT_ORE = block(BakeriesBlocks.SALT_ORE);
        DEEPSLATE_SALT_ORE = block(BakeriesBlocks.DEEPSLATE_SALT_ORE);
        SALT = item("salt");
        SALT_BUCKET = REGISTER.register("salt_bucket",()-> new Item(new Item.Properties().stacksTo(16).craftRemainder(Items.BUCKET)));
        BOXED_EGG = REGISTER.register("boxed_egg",()-> new PileItem(BakeriesBlocks.BOXED_EGG.get(), new Item.Properties()));
        RAW_SALT_BLOCK = block(BakeriesBlocks.RAW_SALT_BLOCK);
        SALT_WATER_BUCKET = REGISTER.register("salt_water_bucket",()-> new BucketItem(BakeriesFluids.SALT_WATER.get(),new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
        BOTTLE_YEAST = REGISTER.register("bottle_yeast",()-> new Item(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE)));
        BOTTLE_MILK = REGISTER.register("bottle_milk",()-> new ShakeItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE),BakeriesItems.BOTTLE_CREAM));
        BOTTLE_CREAM = REGISTER.register("bottle_cream",()-> new ShakeItem(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE),BakeriesItems.BOTTLE_BUTTER));
        BOTTLE_BUTTER = REGISTER.register("bottle_butter", BottleButterItem::new);
        BUTTER_CUBE = item("butter_cube");
        FOAMED_CREAM = foodItem("foamed_cream",BakeriesFoodProperties.FOAMED_CREAM);
        CHEESE_CREAM = foodItem("cheese_cream",BakeriesFoodProperties.FOAMED_CREAM);
        BUTTER_FLOUR_SAND = item("butter_flour_sand");
        HONEY_BUTTER = item("honey_butter");
        WHOLE_EGG = REGISTER.register("whole_egg", WholeEggItem::new);
        RAW_PROTEIN = item("raw_protein");
        RAW_EGG_YOLK = item("raw_egg_yolk");
        SALT_YOLK = item("salt_yolk");
        CHEESE_CUBE = foodItem("cheese_cube",BakeriesFoodProperties.CHEESE_CUBE);
        FRESH_CHEESE_CUBE = foodItem("fresh_cheese_cube",BakeriesFoodProperties.CHEESE_CUBE);
        BROWN_SUGAR_CUBE = item("brown_sugar_cube");
        RAW_COFFEE_BEAN = REGISTER.register("raw_coffee_bean",()-> new BlockItem(BakeriesBlocks.COFFEE_PLANT.get(),new Item.Properties()));
        COFFEE_BEAN = item("coffee_bean");
        GROUND_COFFEE = item("ground_coffee");
        BEARNAISE = registerItem("bearnaise",()->new PileItem(BakeriesBlocks.BEARNAISE.get(),new PileItem.PileProperties().placeSound(SoundEvents.GLASS_PLACE).itemProperties(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE).stacksTo(16))));
        OLIVE_OIL = registerItem("olive_oil", OliveOilItem::new);
        MEAT_FLOSS = foodItem("meat_floss",BakeriesFoodProperties.MEAT_FLOSS);
        ICE_CUBES = item("ice_cubes");
        SCONE = foodItem("scone",BakeriesFoodProperties.SCONE);
        CHAR_SIU_PASTRY = foodItem("char_siu_pastry",BakeriesFoodProperties.CHAR_SIU_PASTRY);
        COCOA_CREAM = foodItem("cocoa_cream",BakeriesFoodProperties.COCOA_CREAM);
        TOMATO = REGISTER.register("tomato",()-> new BlockItem(BakeriesBlocks.TOMATO.get(),new Item.Properties().food(BakeriesFoodProperties.TOMATO)));
        OLIVE = foodItem("olive",BakeriesFoodProperties.OLIVE);
        TARO = REGISTER.register("taro",()-> new ItemNameBlockItem(BakeriesBlocks.TARO.get(), new Item.Properties()));
        COOKED_TARO = foodItem("cooked_taro",BakeriesFoodProperties.COOKED_TARO);
        MASHED_TARO = foodItem("mashed_taro",BakeriesFoodProperties.MASHED_TARO);
        TOAST = block(BakeriesBlocks.TOAST);
        SLICED_TOAST = foodItem("sliced_toast",BakeriesFoodProperties.SLICED_TOAST);
        BAKE_SLICED_TOAST = foodItem("bake_sliced_toast",BakeriesFoodProperties.SLICED_TOAST);
        HONEY_BUTTER_SPREAD_TOAST = registerItem("honey_butter_spread_toast",()-> new Item(new Item.Properties().food(BakeriesFoodProperties.HONEY_BUTTER_SPREAD_TOAST)));
        CHEESE_COCOA_TOAST = block(BakeriesBlocks.CHEESE_COCOA_TOAST);
        SLICED_CHEESE_COCOA_TOAST = foodItem("sliced_cheese_cocoa_toast",BakeriesFoodProperties.SLICED_CHEESE_COCOA_TOAST);

        MOONCAKE = REGISTER.register("mooncake",()-> new MooncakeItem(BakeriesBlocks.MOONCAKE.get(),new Item.Properties().stacksTo(16).food(BakeriesFoodProperties.MOONCAKE)));
        PORK_MOONCAKE = foodBreadBlock(BakeriesBlocks.PORK_MOONCAKE,BakeriesFoodProperties.PORK_MOONCAKE);
        BAGEL = foodBreadBlock(BakeriesBlocks.BAGEL,BakeriesFoodProperties.BAGEL);
        WHOLE_WHEAT_BAGEL = foodBreadBlock(BakeriesBlocks.WHOLE_WHEAT_BAGEL, BakeriesFoodProperties.WHOLE_WHEAT_BAGEL,true);
        ROUND_BREAD = foodBreadBlock(BakeriesBlocks.ROUND_BREAD, BakeriesFoodProperties.ROUND_BREAD);
        BERRY_BREAD = foodBreadBlock(BakeriesBlocks.BERRY_BREAD, BakeriesFoodProperties.BERRY_BREAD);
        CHEESE_CREAM_BREAD = foodBreadBlock(BakeriesBlocks.CHEESE_CREAM_BREAD, BakeriesRarity.getAdvanced(), BakeriesFoodProperties.CHEESE_CREAM_BREAD,true);
        BROWN_SUGAR_ROLL = foodBreadBlock(BakeriesBlocks.BROWN_SUGAR_ROLL, BakeriesFoodProperties.BROWN_SUGAR_ROLL,true);
        PINEAPPLE_BUN = foodBreadBlock(BakeriesBlocks.PINEAPPLE_BUN, BakeriesFoodProperties.PINEAPPLE_BUN,true);
        PINEAPPLE_OIL = foodBreadBlock(BakeriesBlocks.PINEAPPLE_OIL,BakeriesRarity.getAdvanced(),BakeriesFoodProperties.PINEAPPLE_OIL,true);
        MEAT_FLOSS_BREAD_ROLL = foodBreadBlock(BakeriesBlocks.MEAT_FLOSS_BREAD_ROLL, BakeriesRarity.getAdvanced(), BakeriesFoodProperties.MEAT_FLOSS_BREAD);
        CROISSANT = foodBreadBlock(BakeriesBlocks.CROISSANT, BakeriesFoodProperties.CROISSANT,true);
        DIRTY_CHOCO_CROISSANT = foodBreadBlock(BakeriesBlocks.DIRTY_CHOCO_CROISSANT, BakeriesFoodProperties.DIRTY_CHOCO_CROISSANT,true);
        SALT_CROISSANT = foodBreadBlock(BakeriesBlocks.SALT_CROISSANT, BakeriesFoodProperties.SALT_CROISSANT,true);
        FLAT_CROISSANT = foodBreadBlock(BakeriesBlocks.FLAT_CROISSANT,BakeriesRarity.getAdvanced(),BakeriesFoodProperties.FLAT_CROISSANT,true);
        CIABATTA = foodBreadBlock(BakeriesBlocks.CIABATTA, BakeriesFoodProperties.CIABATTA);
        FOCACCIA = foodBreadBlock(BakeriesBlocks.FOCACCIA, BakeriesFoodProperties.FOCACCIA,true);
        BERRY_BAGEL = foodBreadBlock(BakeriesBlocks.BERRY_BAGEL, BakeriesRarity.getAdvanced(), BakeriesFoodProperties.BERRY_BAGEL,true);
        BAGEL_FILLED_SAUCE = foodBreadBlock(BakeriesBlocks.BAGEL_FILLED_SAUCE, BakeriesRarity.getAdvanced(), BakeriesFoodProperties.BAGEL_FILLED_SAUCE);
        BAGUETTE_WITH_FILLING = foodBreadBlock(BakeriesBlocks.BAGUETTE_WITH_FILLING, BakeriesRarity.getAdvanced(), BakeriesFoodProperties.BAGUETTE_WITH_FILLING);
        TOMATO_CHEESE_CROISSANT_SANDWICH = foodBreadBlock(BakeriesBlocks.TOMATO_CHEESE_CROISSANT_SANDWICH, BakeriesRarity.getAdvanced(), BakeriesFoodProperties.TOMATO_CHEESE_CROISSANT_SANDWICH,true);
        BAGUETTE = REGISTER.register("baguette",()-> new BaguetteItem(BakeriesBlocks.BAGUETTE.get(),new Item.Properties().food(BakeriesFoodProperties.BAGUETTE).attributes(BaguetteItem.createAttributes()).stacksTo(1),4));
        COUNTRY_BREAD = block(BakeriesBlocks.COUNTRY_BREAD);
        COUNTRY_BREAD_SLICE = foodItem("country_bread_slice",BakeriesFoodProperties.COUNTRY_BREAD_SLICE);
        HONEY_BUTTER_SPREAD_COUNTRY_BREAD = registerItem("honey_butter_spread_country_bread",()-> new Item(new Item.Properties().food(BakeriesFoodProperties.HONEY_BUTTER_SPREAD_COUNTRY_BREAD)));
        MOULD_TOAST = mouldBlock(BakeriesBlocks.MOULD_TOAST);
        MOULD_CHEESE_COCOA_TOAST = mouldBlock(BakeriesBlocks.MOULD_CHEESE_COCOA_TOAST);
        MOULD_POUND_CAKE = mouldBlock(BakeriesBlocks.MOULD_POUND_CAKE);
        EGG_TART = foodBreadBlock(BakeriesBlocks.EGG_TART,BakeriesFoodProperties.EGG_TART);
        LONG_EGG_TART = REGISTER.register("long_egg_tart", () -> new LongEggTartItem(BakeriesBlocks.LONG_EGG_TART.get(), new Item.Properties().food(BakeriesFoodProperties.EGG_TART).stacksTo(1), 4, true, false));
        FOX_DECORATION_TEMPLATE = item("fox_decoration_template");
        PINK_DECORATION_TEMPLATE = item("pink_decoration_template");
        CREATE_DECORATION_TEMPLATE = item("create_decoration_template");
        TARO_SALT_YOLK_BREAD = REGISTER.register("taro_salt_yolk_bread",()-> new PileItem(BakeriesBlocks.TARO_SALT_YOLK_BREAD.get(), new Item.Properties().food(BakeriesFoodProperties.TARO_SALT_YOLK_BREAD).rarity(BakeriesRarity.getTaro()),true));
        CREAM_MUSHROOM_SOUP_WITH_BAGUETTE = REGISTER.register("cream_mushroom_soup_with_baguette",()-> new BlockItem((BakeriesBlocks.CREAM_MUSHROOM_SOUP_WITH_BAGUETTE.get()),new Item.Properties().food(conditionReturnFood(ModIsLoaded.isKaleidoscopeCookery(),BakeriesFoodProperties.CREAM_MUSHROOM_SOUP_WITH_BAGUETTE_KALEIDOSCOPE_COOKERY,BakeriesFoodProperties.CREAM_MUSHROOM_SOUP_WITH_BAGUETTE)).stacksTo(16).craftRemainder(Items.FLOWER_POT)));
        DONGPO_PORK_HAMBURG = foodBreadBlock(BakeriesBlocks.DONGPO_PORK_HAMBURG,conditionReturnFood(ModIsLoaded.isKaleidoscopeCookery(),BakeriesFoodProperties.DONGPO_PORK_HAMBURG_KALEIDOSCOPE_COOKERY,BakeriesFoodProperties.DONGPO_PORK_HAMBURG));

        ICED_AMERICAN = drinkItem(BakeriesBlocks.ICED_AMERICAN,BakeriesFoodProperties.ICED_AMERICAN,1);
        ICED_LATTE = drinkItem(BakeriesBlocks.ICED_LATTE,BakeriesFoodProperties.ICED_LATTE,4);
        BROWN_SUGAR_LATTE = drinkItem(BakeriesBlocks.BROWN_SUGAR_LATTE,BakeriesFoodProperties.BROWN_SUGAR_LATTE,2);
        BUTTER_LATTE = drinkItem(BakeriesBlocks.BUTTER_LATTE,BakeriesFoodProperties.BUTTER_LATTE,4);
        CREAM_BINGLE_COFFEE = drinkItem(BakeriesBlocks.CREAM_BINGLE_COFFEE,BakeriesFoodProperties.CREAM_BINGLE_COFFEE,4);
        MATCHA_LATTE = drinkItem(BakeriesBlocks.MATCHA_LATTE,BakeriesFoodProperties.MATCHA_LATTE,3);
        MATCHA_PARFAIT = drinkItem(BakeriesBlocks.MATCHA_PARFAIT,BakeriesFoodProperties.MATCHA_PARFAIT,4);
        TARO_MILK = REGISTER.register("taro_milk",()-> new DrinkItem(BakeriesBlocks.TARO_MILK.get(),new Item.Properties().stacksTo(1).food(BakeriesFoodProperties.TARO_MILK).craftRemainder(BakeriesItems.DRINK_CUP.get()).rarity(BakeriesRarity.getTaro()),6,true,5));

        MILK_TEA = drinkItem(BakeriesBlocks.MILK_TEA,BakeriesFoodProperties.MILK_TEA,3);
        ORANGE_AMERICAN = drinkItem(BakeriesBlocks.ORANGE_AMERICAN,BakeriesFoodProperties.ORANGE_AMERICAN,4);

        /**蛋糕*/

        CUSTOM_CAKE = REGISTER.register("custom_cake",CustomCakeItem::new);
        CAKE_BASE = block(BakeriesBlocks.CAKE_BASE);
        RED_VELVET_CAKE_BASE = block(BakeriesBlocks.RED_VELVET_CAKE_BASE);
        MATCHA_CAKE = block(BakeriesBlocks.MATCHA_CAKE);
        CREAM_CAKE = block(BakeriesBlocks.CREAM_CAKE);
        CREAM_CAKE_CUBE = foodItem("cream_cake_cube",BakeriesFoodProperties.CREAM_CAKE_CUBE);
        TIRAMISU = block(BakeriesBlocks.TIRAMISU);
        CARROT_CAKE = block(BakeriesBlocks.CARROT_CAKE);
        BASQUE_CAKE = block(BakeriesBlocks.BASQUE_CAKE);
        NIANGAO_CAKE = block(BakeriesBlocks.NIANGAO_CAKE);
        RED_VELVET_CAKE = block(BakeriesBlocks.RED_VELVET_CAKE);
        TARO_CAKE = REGISTER.register("taro_cake",()-> new PileItem(BakeriesBlocks.TARO_CAKE.get(),new Item.Properties().food(BakeriesFoodProperties.TARO_CAKE).rarity(BakeriesRarity.getTaro())));
        CUT_CAKE_BASE = item("cut_cake_base");
        SOAK_COFFEE_CUT_CAKE_BASE = item("soak_coffee_cut_cake_base");
        CUP_CAKE = REGISTER.register("cup_cake",()-> new PileItem(BakeriesBlocks.CUP_CAKE.get(),new Item.Properties().food(BakeriesFoodProperties.CUP_CAKE).craftRemainder(PAPER_CUP.get()),true));
        POUND_CAKE = block(BakeriesBlocks.POUND_CAKE);
        SLICED_POUND_CAKE = foodItem("sliced_pound_cake",BakeriesFoodProperties.SLICED_POUND_CAKE);

        /**模具蛋糕*/
        MOULD_CAKE_BASE = mouldCakeItem("mould_cake_base", CAKE_BASE);
        MOULD_RED_VELVET_CAKE_BASE = mouldCakeItem("mould_red_velvet_base", RED_VELVET_CAKE_BASE);
        MOULD_MATCHA_CAKE = mouldCakeItem("mould_matcha_cake", MATCHA_CAKE);
        MOULD_BASQUE_CAKE = mouldCakeItem("mould_basque_cake", BASQUE_CAKE);
        MOULD_CARROT_CAKE = mouldCakeItem("mould_carrot_cake", CARROT_CAKE);

        CAKE_PASTE_BUCKET = REGISTER.register("cake_paste_bucket",()-> new Item(new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));
        EGG_YOLK_PASTE_BUCKET = REGISTER.register("egg_yolk_paste_bucket",()-> new Item(new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));
        FOAMED_PROTEIN_BUCKET = REGISTER.register("foamed_protein_bucket",()-> new Item(new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));

        SWEET_DOUGH = item("sweet_dough");
        SWEET_DOUGH_FERMENTATION = REGISTER.register("sweet_dough_fermentation",()-> new DoughItem(2));
        COCOA_DOUGH = item("cocoa_dough");
        COCOA_DOUGH_FERMENTATION = REGISTER.register("cocoa_dough_fermentation",()-> new DoughItem(2));
        SALTED_DOUGH = item("salted_dough");
        SALTED_DOUGH_FERMENTATION = REGISTER.register("salted_dough_fermentation",()-> new DoughItem(2));
        WHOLE_WHEAT_DOUGH = item("whole_wheat_dough");
        WHOLE_WHEAT_DOUGH_FERMENTATION = REGISTER.register("whole_wheat_dough_fermentation",()-> new DoughItem(2));
        CRISPY_DOUGH = item("crispy_dough");
        PASTRY = item("pastry");
        EGG_TART_SHELL = item("egg_tart_shell");
        RAW_EGG_TART = rawItem("raw_egg_tart",180);
        SCONE_DOUGH = rawItem("scone_dough",180);
        RAW_MOONCAKE = REGISTER.register("raw_mooncake",()-> new MooncakeItem(BakeriesBlocks.MOONCAKE.get(),new Item.Properties().stacksTo(16)));
        BERRY_BREAD_DOUGH = rawItem("berry_bread_dough",185);
        RAW_PORK_MOONCAKE = rawItem("raw_pork_mooncake",170);
        BAGEL_DOUGH = rawItem("bagel_dough",200);
        WHOLE_WHEAT_BAGEL_DOUGH = rawItem("whole_wheat_bagel_dough",200);
        ROUND_BREAD_DOUGH = rawItem("round_bread_dough", 155);
        BROWN_SUGAR_ROLL_DOUGH = rawItem("brown_sugar_roll_dough",155);
        PINEAPPLE_BUN_DOUGH = rawItem("pineapple_bun_dough",170);
        CROISSANT_DOUGH = rawItem("croissant_dough",175);
        SALT_CROISSANT_DOUGH = rawItem("salt_croissant_dough",180);
        BAGUETTE_DOUGH = rawItem("baguette_dough",230);
        CIABATTA_DOUGH = rawItem("ciabatta_dough",210);
        FOCACCIA_DOUGH = rawItem("focaccia_dough",230);
        COUNTRY_BREAD_DOUGH = rawItem("country_bread_dough",225);
        MOULD_TOAST_DOUGH = rawItem("mould_toast_dough",135);
        MOULD_CHEESE_COCOA_TOAST_DOUGH = rawItem("mould_cheese_cocoa_toast_dough",135);

        MOULD_CAKE_PASTE = REGISTER.register("mould_cake_paste",()-> new MouldPasteItem(170,0XFFF8CA));
        MOULD_RED_VELVET_CAKE_PASTE = REGISTER.register("mould_red_velvet_cake_paste",()-> new MouldPasteItem(170,0XB8322B));
        MOULD_MATCHA_CAKE_PASTE = REGISTER.register("mould_matcha_cake_paste",()-> new MouldPasteItem(170,0X6CB325));
        MOULD_BASQUE_CAKE_PASTE = REGISTER.register("mould_basque_cake_paste",()-> new MouldPasteItem(200,0XEDA840));
        MOULD_CARROT_CAKE_PASTE = REGISTER.register("mould_carrot_cake_paste",()-> new MouldPasteItem(170,0XBD6E30));

        PAPER_CUP_CAKE_PASTE = rawItem("paper_cup_cake_paste",160);

        MOULD_POUND_CAKE_PASTE = rawItem("mould_pound_cake_paste",170);
        /*功能物品*/
        ETERNAL_BAGUETTE = REGISTER.register("eternal_baguette", EternalBaguetteItem::new);

        /*联动物品*/
        RICE_BREAD = foodBreadBlock(BakeriesBlocks.RICE_BREAD,BakeriesRarity.getAdvanced(), ModIsLoaded.isFarmerSDelight() ? BakeriesFoodProperties.RICE_BREAD_FARMERSDELIGHT : BakeriesFoodProperties.RICE_BREAD,true);
        RICE_BREAD_DOUGH = rawItem("rice_bread_dough",155);
        RAW_YUNTUI_MOONCAKE = rawItem("raw_yuntui_mooncake",170);

        SALMON_SANDWICH = foodBreadBlock(BakeriesBlocks.SALMON_SANDWICH,BakeriesRarity.getAdvanced(),BakeriesFoodProperties.RICE_BREAD,true);

        YUNTUI_MOONCAKE = foodBreadBlock(BakeriesBlocks.YUNTUI_MOONCAKE,BakeriesFoodProperties.YUNTUI_MOONCAKE);

        /*石窑炉*/
        STONE_KILN = block(BakeriesBlocks.STONE_KILN);
        STONE_KILN_SHOVEL = REGISTER.register("stone_kiln_shovel", StoneKilnShovelItem::new);

        /*披萨*/
        PIZZA_FLATBREAD = block(BakeriesBlocks.PIZZA_FLATBREAD);
        RAW_PIZZA = REGISTER.register("raw_pizza", () -> new BlockItem(BakeriesBlocks.RAW_PIZZA.get(), new Item.Properties().stacksTo(16)));
        RAW_CUSTOM_PIZZA = REGISTER.register("raw_custom_pizza", () -> new CustomPizzaItem(BakeriesBlocks.RAW_PIZZA.get()));
        CUSTOM_PIZZA = REGISTER.register("custom_pizza", () -> new CustomPizzaItem(BakeriesBlocks.CUSTOM_PIZZA.get()));
        PIZZA = block(BakeriesBlocks.PIZZA);
        SAUSAGE_PIZZA = block(BakeriesBlocks.SAUSAGE_PIZZA);
        MEAT_PASTE_PIZZA = block(BakeriesBlocks.MEAT_PASTE_PIZZA);

        /*装饰与杂项*/
        CHANDELIER = block(BakeriesBlocks.CHANDELIER);
        GLASS_CABINET_DOOR_TWO = block(BakeriesBlocks.GLASS_CABINET_DOOR_TWO);
        CREAM_PUMPKIN_PIE = block(BakeriesBlocks.CREAM_PUMPKIN_PIE);
        LIGHT_BOX = block(BakeriesBlocks.LIGHT_BOX);
        CREAM_PUMPKIN_PIE_DOUGH = rawItem("cream_pumpkin_pie_dough", 150);
        RAW_PUMPKIN_PIE = item("raw_pumpkin_pie");
        RAW_TARE_CRUST = item("raw_tare_crust");
        COARSE_SALT = item("coarse_salt");
        MUSIC_DISC_BAKING_IN_PROGRESS = REGISTER.register("music_disc_baking_in_progress", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(net.minecraft.resources.ResourceKey.create(Registries.JUKEBOX_SONG, ResourceLocation.fromNamespaceAndPath(BakeriesMod.MODID, "baking_in_progress")))));

        /*联动物品*/
        TRAY_YUNTUI_MOONCAKE = block(BakeriesBlocks.TRAY_YUNTUI_MOONCAKE);
        GARLIC_FLAVORED_BAGUETTE = REGISTER.register("garlic_flavored_baguette", () -> new GarlicFlavoredBaguetteItem(BakeriesBlocks.GARLIC_FLAVORED_BAGUETTE.get(), new Item.Properties().food(BakeriesFoodProperties.GARLIC_FLAVORED_BAGUETTE).attributes(BaguetteItem.createAttributes()).stacksTo(1).rarity(BakeriesRarity.getAdvanced()), 4));
    }

    private static FoodProperties conditionReturnFood(boolean condition,FoodProperties a,FoodProperties b){
        if (condition){
            return a;
        }
        return b;
    }

    private static DeferredItem<MouldCakeBlockItem> mouldCakeItem(String name,Supplier<Item> mouldContent){
        DeferredItem<MouldCakeBlockItem> item = REGISTER.register(name, () -> new MouldCakeBlockItem(BakeriesBlocks.MOULD_CAKE.get(), new Item.Properties().stacksTo(1), mouldContent));
        MOULD_CAKES.add(name);
        return item;
    }

    private static DeferredItem<Item> drinkItem(Holder<Block> block,FoodProperties foodProperties,int upEffect){
        return REGISTER.register(block.unwrapKey().orElseThrow().location().getPath(),()-> new DrinkItem(block.value(),new PileItem.PileProperties().itemProperties(new Item.Properties().food(foodProperties).craftRemainder(BakeriesItems.DRINK_CUP.get()).stacksTo(1)).effectTooltip().placeSound(SoundEvents.GLASS_PLACE),6,upEffect));
    }

    private static DeferredItem<Item> foodBreadBlock(Holder<Block> block, Rarity rarity, FoodProperties foodProperties) {
        return REGISTER.register(block.unwrapKey().orElseThrow().location().getPath(),()-> new PileItem(block.value(),new Item.Properties().component(BakeriesDataComponents.PERFECT.get(),false).food(foodProperties).rarity(rarity)));
    }

    private static DeferredItem<Item> foodBreadBlock(Holder<Block> block, Rarity rarity, FoodProperties foodProperties,boolean effectTool) {
        return REGISTER.register(block.unwrapKey().orElseThrow().location().getPath(),()-> new PileItem(block.value(),new Item.Properties().component(BakeriesDataComponents.PERFECT.get(),false).food(foodProperties).rarity(rarity),effectTool));
    }

    private static DeferredItem<Item> foodBreadBlock(Holder<Block> block, FoodProperties foodProperties,boolean effectTool) {
        return REGISTER.register(block.unwrapKey().orElseThrow().location().getPath(),()-> new PileItem(block.value(),new Item.Properties().component(BakeriesDataComponents.PERFECT.get(),false).food(foodProperties),effectTool));
    }

    private static DeferredItem<Item> foodBreadBlock(Holder<Block> block, FoodProperties foodProperties) {
        return REGISTER.register(block.unwrapKey().orElseThrow().location().getPath(),()-> new PileItem(block.value(),new Item.Properties().component(BakeriesDataComponents.PERFECT.get(),false).food(foodProperties)));
    }

    private static DeferredItem<Item> mouldBlock(Holder<Block> block) {
        return REGISTER.register(block.unwrapKey().orElseThrow().location().getPath(), () -> new MouldBlockItem(block.value(), new Item.Properties()));
    }

    private static DeferredItem<Item> item(String name) {
        return REGISTER.register(name, () -> new Item(new Item.Properties()));
    }

    private static DeferredItem<Item> foodItem(String name, FoodProperties foodProperties) {
        return REGISTER.register(name, () -> new Item(new Item.Properties().food(foodProperties)));
    }

    private static DeferredItem<Item> block(Holder<Block> block) {
        return block(block, new Item.Properties());
    }

    private static DeferredItem<Item> block(String name, Supplier<BlockItem> blockItem) {
        return registerItem(name, blockItem);
    }

    public static DeferredItem<Item> block(Holder<Block> block, final Supplier<? extends Block>... others) {
        return block(block.unwrapKey().orElseThrow().location().getPath(), () -> new BlockItem(block.value(), new Item.Properties()) {
            public void registerBlocks(Map<Block, Item> map, Item self) {
                super.registerBlocks(map, self);

                for (Supplier<? extends Block> b : others) {
                    map.put(b.get(), self);
                }

            }

            @SuppressWarnings("removal")
            @Override
            public void removeFromBlockToItemMap(Map<Block, Item> map, Item self) {
                super.removeFromBlockToItemMap(map, self);

                for (Supplier<? extends Block> b : others) {
                    map.remove(b.get());
                }

            }
        });
    }
    private static DeferredItem<Item> rawItem(String pName, int temperature) {
        return REGISTER.register(pName, () -> new RawItem(new Item.Properties(), temperature));
    }
    private static DeferredItem<Item> itemRarity(String name, Rarity rarity){
        return REGISTER.register(name, ()-> new Item(new Item.Properties().rarity(rarity)));
    }
    private static DeferredItem<Item> block(Holder<Block> block, Item.Properties properties) {
        return block(block.unwrapKey().orElseThrow().location().getPath(), block::value, properties);
    }
    private static DeferredItem<Item> registerItemNameBlockItem(String name, Supplier<? extends Block> block) {
        return registerItem(name, () -> new ItemNameBlockItem(block.get(), new Item.Properties()));
    }
    private static DeferredItem<Item> registerItemNameBlockItemHasAppendHoverText(String name, Supplier<? extends Block> block, Supplier<List<Component>> tooltip) {
        return registerItem(name, () -> new ItemNameBlockItem(block.get(), new Item.Properties()) {
            @Override
            public void appendHoverText(@NotNull ItemStack pStack, @NotNull Item.@NotNull TooltipContext pContext, @NotNull List<Component> pTooltip, @NotNull TooltipFlag pFlag) {
                super.appendHoverText(pStack, pContext, pTooltip, pFlag);
                pTooltip.addAll(tooltip.get());
            }
        });
    }

    private static DeferredItem<Item> block(String name, Supplier<? extends Block> block, Item.Properties properties) {
        return registerItem(name, ()-> new BlockItem(block.get(), properties));
    }
    private static DeferredItem<Item> registerItem(String name, Supplier<? extends Item> item){
        return REGISTER.register(name, item);
    }

}