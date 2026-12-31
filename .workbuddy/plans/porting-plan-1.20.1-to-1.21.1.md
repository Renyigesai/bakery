# Bakery 1.20.1 → 1.21.1 移植分析与实施计划

> 本文件只做分析与计划，不含实现代码。所有"缺失项"均来自对两侧源码/资源的逐文件比对，已逐条核实。

## 0. 基线与核对方法

| 项 | 1.21.1（本仓库，目标） | 1.20.1（来源） |
|---|---|---|
| 仓库/分支 | 本地分支 `NeoForge-1.21.1`（远端 `origin/NeoForge-1.21.1` = d8413a7） | `origin/master`（c841b62）；本地快照 `../bakeries1.20.1`（e39b969 ≈ 1.20.1-forge-1.2.9） |
| 加载器/版本 | NeoForge 21.1.197 / MC 1.21.1 | Forge 47.3.11 / MC 1.20.1 |
| 包结构 | `com.renyigesai.bakeries.{api,common,data,integration}` | `com.renyigesai.bakeries.{api,block,item,event,init,recipe,compat,util,...}` |
| 资源 | `src/main/resources`（手写 json）+ `src/generated`（DataGen 产出） | 全部手写 json |
| 第三方依赖 | JEI(compileOnly)、Jade、Farmer's Delight、Patchouli、Kaleidoscope Cookery、Create + Ponder(compileOnly) | 同左（无 Ponder） |

核对维度（均已执行）：Java 类名集合 diff、方块/物品注册 id grep、语言文件键集合 diff、配方文件路径 diff（main + generated）、资源目录 diff（blockstates/models/textures/lang/patchouli/advancements/loot_tables/tags/worldgen）、配方 type 统计、配置键 diff、事件处理器清单 diff。

**总判断**：1.21.1 是对 1.20.1 的**重写式升级**，约 80% 内容已存在（多数换了写法与包名）。真正缺失的是 **8 个功能系统 + 一批装饰/杂项条目 + 若干数据文件**，集中在：

1. 石窑炉（Stone Kiln，含配方类型、铲子物品、进度覆盖层、JEI 类别）
2. 披萨线（披萨面饼/生披萨/自定义披萨/固定披萨，含 `bakeries:pizza` 配方类型）
3. 蛋糕盒（Cake Box）
4. 蛋糕卷加工（Cake Roll Processing + CakeRollItem）
5. 发酵桶（Fermentation Barrel + Menu/Screen + `bakeries:fermentation` 配方类型）
6. 盐田架（Baysalt Frame，需用 NeoForge 流体能力重写）
7. 木托盘方块实体（1.21.1 被简化成无 BE 的静态方块）
8. 杂项：吊灯、烤饼托盘、云腿月饼托盘、双层玻璃柜门、甜莓果酱、纸杯方块、南瓜派线、蒜香法棍、粗盐、刮盐耙、音乐唱片 + 苦力怕事件

另外缺失：2 个配置项、`ore_salt` 世界生成、Jade 集成、Patchouli 5 个条目、JEI 1 个类别、以及缺失内容配套的模型/方块状态/战利品表/语言键/配方 json。

---

## 1. 缺失内容清单（1.20.1 有 / 1.21.1 无）

### 1.1 功能系统（含 BE / 菜单 / 网络 / 渲染）

| # | 系统 | 1.20.1 类/资源 | 1.21.1 现状 | 依赖 |
|---|---|---|---|---|
| 1 | 石窑炉 | `StoneKilnBlock`、`StoneKilnBlockEntity`（`ItemStackHandler` 1 槽、`cooking_time[]` 多阶段、`progress`、`turnOver` 翻面、`AnimationStatus`）、`StoneKilnBlockEntityRender`、`StoneKilnRecipe`、`StoneKilnShovelItem`、`StoneKilnOverlay`、JEI `StoneKilnCategory` | 全部缺失（无 id、无类、无配方类型、无渲染） | 配方类型注册、`ItemStackHandler`、DataComponent（铲子库存） |
| 2 | 披萨面饼 | `PizzaFlatbreadBlock`（`SAUCE` 布尔状态）+ `PizzaFlatbreadBlockEntity`（`PizzaRecipe` 合成）+ `PizzaFlatbreadBlockEntityRender` | 全无 | `PizzaRecipe`、`c:cheese`/`c:crops/tomato` 标签 |
| 3 | 生/自定义/固定披萨 | `RawPizzaBlock`（铲子拾取）、`CustomPizzaBlock`+BE、`CustomPizzaItem`（NBT `Inventory`/`Nutrition`/`SaturationMod`/效果）、`PizzaBlock`（`SLICE` 0..3，固定营养/饱和/效果） | 全无（`pizza`、`sausage_pizza`、`meat_paste_pizza`、`custom_pizza`、`raw_pizza`、`raw_custom_pizza` 均未注册） | 自定义库存需改用 DataComponent |
| 4 | 蛋糕盒 | `CakeBoxBlock`+BE+`CakeBoxBlockEntityRender`+`CakeBoxItem`（NBT 库存、方块替换、掉落返还） | 全无 | 库存改 DataComponent |
| 5 | 蛋糕卷加工 | `CakeRollProcessingBlock`（`ROLL` 状态）+BE+BE 渲染+`CakeRollItem`（NBT 库存/效果/命名/Tooltip） | 方块、BE、物品全无（仅 `BakeriesFoodProperties.CAKE_ROLL` 遗留常量） | 库存改 DataComponent |
| 6 | 发酵桶 | `FermentationBarrelBlock`+BE（`MenuProvider`、`NetworkHooks.openScreen`）+`FermentationBarrelMenu`+`FermentationBarrelScreen`+`FermentationRecipe`（无序匹配 + 可选 `container`）+ `FluidSyncS2CPacket` 等同步包 | 无方块/无 BE/无菜单/无该配方类型；`bakeries:fermentation` 的 3 个配方（`bottle_yeast`、`cheese_cube`、`fresh_cheese_cube`）也缺失 → 1.21.1 的 `bottle_yeast` 目前**无任何获取途径** | 菜单注册、`IMenuTypeExtension`、payload 注册 |
| 7 | 盐田架 | `BaysaltFrameBlock`+BE（`FluidTank(2000)`、`salts/max_salts=100`、`maxProgress=200`、天空+白天+降雨判定、`Lit` 0..2、`getFluidTank`、`FluidSyncS2CPacket`） | 无 | NeoForge 1.21.1 **无 `FluidTank` 类**，需自实现 `IFluidHandler` |
| 8 | 木托盘 BE | `WoodenTrayBlock`（`RENDER_BLOCK` 状态 + 2 槽 + Shift 切换渲染）+`WoodenTrayBlockEntity`+`WoodTrayBlockEntityRender` | 1.21.1 的 `WoodenTrayBlock` 是简化的无 BE 方块 | 需恢复 BE 与渲染，保持已放置方块兼容 |

### 1.2 方块与物品（纯展示/装饰/杂项）

| 1.20.1 注册 id | 类型 | 1.21.1 | 备注 |
|---|---|---|---|
| `chandelier` | 方块+物品 | 缺 | 吊灯装饰 |
| `tray_scone` | 方块+物品 | 缺 | 司康托盘 |
| `tray_yuntui_mooncake` | 方块+物品 | 缺 | 云腿月饼托盘 |
| `glass_cabinet_door_two` | 方块+物品 | 缺（仅有单门 `glass_cabinet_door`） | `OPEN` 状态开关门 |
| `sweet_berries_jam` | 物品 + blender 配方 | 缺 | 贴图已在 `textures/item` |
| `paper_cup`（方块形态） | 方块（`PaperCupBlock`，`FILL` 状态） | 仅有物品 | 需恢复方块或明确只保留物品形态 |
| `cream_pumpkin_pie` | 方块+物品（`bites` 4、`ENJOY` 600） | 缺 | |
| `raw_pumpkin_pie`、`raw_tare_crust`、`cream_pumpkin_pie_dough` | 物品 | 缺 | |
| `garlic_flavored_baguette` | 方块+物品（`GarlicFlavoredBaguetteItem`） | 缺 | 贴图/配方（compat）在 |
| `coarse_salt` | 物品 | 缺 | |
| `salt_scraper_rake` | 物品 | 缺 | 贴图在 |
| `music_disc_baking_in_progress` | 物品 | 缺（音效 `BakeriesSounds.MUSIC_DISC_BAKING_IN_PROGRESS` 已注册） | 需配合 `onUseCreeper` 事件（用法棍喂苦力怕掉落） |

以上 id 在 1.21.1 均**未被占用**（已 grep 注册表确认无冲突）。

### 1.3 配方类型与配方数据

| 项 | 1.20.1 | 1.21.1 | 处置 |
|---|---|---|---|
| `bakeries:stone_kiln`（`StoneKilnRecipe`：`ingredients[]`、`output`、`cooking_time` 可单值或数组） | 有，6 个配方：`baguette`、`ciabatta`、`country_bread`、`focaccia`、`pizza`、`custom_pizza` | 无 | 移植类型 + 6 配方 |
| `bakeries:pizza`（`PizzaRecipe`：`ingredients[]`、`output`） | 有（供披萨面饼 BE 合成） | 无 | 移植 |
| `bakeries:fermentation`（`FermentationRecipe`：`ingredients[]`、`container?`、`output`） | 有，3 个：`bottle_yeast`、`cheese_cube`、`fresh_cheese_cube` | 无 | 移植 |
| `bakeries:toaster`（`ToasterRecipe` / `AbstractToasterRecipe`） | 仅注册，**无任何使用点**（1.20.1 吐司机 BE 亦用 `RecipeType.CAMPFIRE_COOKING`） | 无 | **不移植**（见 §4.1） |
| `bakeries:coffee`（`CoffeeRecipe`） | 7 个配方，供 `GlassDrinkCupBlockEntity` / JEI `DrinkRecipeCategory` | 已被 `bakeries:drink`（`DrinkRecipe`）+ 8 个生成配方替代 | **不移植** |
| 缺失的手写配方 | `stone_kiln.json`、`stone_kiln/*.json`(6)、`stone_kiln_shovel.json`、`cake_box.json`、`tray_scone.json`、`tray_yuntui_mooncake.json`、`yuntui_mooncake.json`、`glass_cabinet_door_two.json`+`glass_cabinrt_door_2.json`、`compat/garlic_flavored_baguette.json`、`dough_crafting_table/pizza_flatbread.json` + 其 `fermentation_gameplay` 变体、`cream_pumpkin_pie_dough.json` + `oven/cream_pumpkin_pie.json`、`blender/sweet_berries_jam.json`、`integration/anvilcraft/stamping/flat_croissant.json`、`integration/farmersdelight/luncheon_meat_sandwich.json` | 缺 | 按 1.21.1 规范补写（标签由 `forge:` 改 `c:`） |
| 不移植的配方 | `bread_knife/cut_cake_base.json`（`CUT_CAKE_BASE` 已改为物品）、`menu_blcok.json`（已重命名 `menu.json`）、`salt*.json`（已重命名 `salt_ore*.json`）、`scone*.json`（已改为 `scone_dough` + datagen `oven/scone`）、`iced_*/matcha/…`（已由 datagen `drink/*` 覆盖）、`baking_guide.json`（`patchouli` 目录已有） | — | 见 §4 |

### 1.4 事件 / 交互

| 1.20.1 | 1.21.1 | 处置 |
|---|---|---|
| `BakeriesEvents.onUseCreeper`（法棍喂苦力怕 → 掉音乐唱片） | 无 | 移植 + `MUSIC_DISC_BAKING_IN_PROGRESS` |
| `BakeriesEvents.onRightClickBlock`（辅助键 + `PileItem.pileUseOn` 堆叠放置） | 无（改为 `onUseKnifeBlock`）；辅助键机制已改为 `BakeriesAttributes.DOWN` + `KeyDownMessage` | 用属性判断重写 |
| 1.20.1 `PlayerKeyAuxiliary` capability + `KeyAuxiliaryMessage` | 已被 `BakeriesAttributes.DOWN` 替代 | 不移植 |

### 1.5 客户端

| 项 | 1.20.1 | 1.21.1 |
|---|---|---|
| BE 渲染器注册 | `StoneKilnBlockEntityRender`、`CakeBoxBlockEntityRender`、`CakeRollProcessingBlockEntityRender`、`PizzaFlatbreadBlockEntityRender`、`WoodTrayBlockEntityRender` | 无（`BakeriesClientHandler.onRenders` 未注册这 5 个） |
| 覆盖层 | `StoneKilnOverlay`（GUI 进度条 + 物品/阶段提示，旧 `GuiGraphics.blit` 写法） | 无（已有 `ToasterOverlay`、`GlassDrinkCupOverlay`、`ILookOverlay`） |
| GUI | `FermentationBarrelScreen` + `FermentationBarrelMenu` | 无 |

### 1.6 数据与资源

- **语言**：`en_us` 侧缺 53 个键（`block.bakeries.stone_kiln/pizza_flatbread/raw_pizza/custom_pizza/chandelier`、`container.stone_kiln`、`item.bakeries.stone_kiln_shovel(+tips)`、`item.bakeries.sweet_berries_jam`、`tip.bakeries.pizza_*`/`stone_kiln_*`/`toaster_1/2`、`gui.bakeries.rolling/suggested_time/today_temperature`、`guide.bakeries.descr.{heat_source,toaster,sequence_assembly_5}`、`block.generic.{pastry_place,steel_pipe,toaster_in,toaster_out}`、若干 1.21.1 已用 `@ItemData` 生成却漏键的条目）；`zh_cn` 侧对应键同样缺（此前统计全量差异约 197 条，含 `lzh` 未覆盖项）。
- **模型/方块状态/战利品表**：以上缺失方块与物品的 `blockstates/*.json`、`models/block|item/*.json`、`loot_table/blocks/*.json`。贴图**基本已在** 1.21.1 的 `textures/block|item` 中（`stone_kiln`、`baysalt_frame`、`fermentation_barrel_*`、`cake_box*`、`cake_roll*`、`pizza*`、`meat_paste_pizza`、`sausage_pizza`、`cream_pumpkin_pie*`、`stone_kiln_shovel`、`chandelier`、`sweet_berries_jam`、`salt_scraper_rake`、`garlic_flavored_baguette`、`music_disc_baking_in_progress` 等），无需重新画。
- **标签**：1.20.1 的 `not_cake_box_ingredients`、`not_cake_roll_ingredients`、`not_pizza_ingredients`、`upright_on_oven`、`coffee_grounds` 等；1.21.1 `Tags.java` 未生成这几项（`upright_on_oven.json` 在 `src/main/resources/data/bakeries/tags/` 留有草稿）。
- **Patchouli**：1.20.1 有而 1.21.1 缺 5 个条目：`baking_utensil/{heat_source,moka_pot,stone_kiln,toaster}`、`cake_making_process/cake_roll`、`cake_making_process/sequence_assembly`（1.21.1 只有 `prepare_the_paste`、`star_baking` 等）。
- **JEI**：缺 `StoneKilnCategory`（1.21.1 有 `Blender/BreadKnife/DoughCrafting/Drink/FermentationBox/FlourSieve/Oven/Disengage` 8 个类别 + `JEIPlugin`）。
- **Jade**：1.21.1 `build.gradle` 已引入 `jade_version` 依赖，但 `src` 下**无任何 Jade 代码**；1.20.1 有 `BakeriesWailaPlugin`、`OvenComponentProvider`、`BaysaltFrameComponentProvider`。
- **世界生成**：`data/bakeries/worldgen/configured_feature/ore_salt.json`、`placed_feature/ore_salt.json`、`forge/biome_modifier/ore_salt.json`（`forge:add_features`，生物群系 `#minecraft:is_overworld`，step `underground_ores`）。1.21.1 只有 `well` 结构，无矿脉生成；1.21.1 已有 `SALT_ORE`/`DEEPSLATE_SALT_ORE` 方块与掉落（`salt_ore.json` 战利品/配方）。
- **配置**：`cocoaManinDamageEffect`、`toasterDoubleSpeed` 缺失 → 1.21.1 `CocoaManiaMobEffect` 硬编码 `invulnerableTime = 0`；`ToasterBlockEntity` 硬编码 `time / 3 /*BakeriesConfig.toasterDoubleSpeed*/`。
- **标注**：1.20.1 `worldgen` 里的 `BakeryBiomeModifiers/BakeryConfiguredFeatures/BakeryOrePlacement/BakeryPlacedFeatures` 四个 Java 类为**死代码**（无引用，实际由 JSON 驱动），不移植。

### 1.7 1.20.1 有但**已被 1.21.1 重写替代**的类（同名/异名映射，供写代码时对照）

| 1.20.1 | 1.21.1 对应 | 说明 |
|---|---|---|
| `PileBlock` / `PileItem` | `BreadBlock`/`DrinkBlock`/`TanPieBlock` + `api/items/PileItem` | 堆叠方块体系拆分为面包/饮品/派三类，1.21.1 无 `PileBlock` |
| `ColdDrinkBlock`/`ColdDrinkItem`、`PaperCupItem`、`HoneyFoodItem`、`CupCakeItem`、`EffectTooltipItem/BlockItem`、`DrawingItem`、`AKnifeCutBlock`、`BCakeBlock`、`CakeProcessingBlock`/`CakeProcessingInitialBlock`/`InstanceCakeBlock`/`RedVelvetCakeBaseBlock`、`BACakeBlock` | `CakeBaseBlock`/`CreamCakeBlock`/`MultiLayerCreamCakeBlock`/`CustomCakeBlock` + `AbstractBCakeBlock`/`IKnifeCutBlock` + `@ItemData` 数据驱动 | 蛋糕/切片体系已重构，`CUT_CAKE_BASE`、`SOAK_COFFEE_CUT_CAKE_BASE` 由方块降级为物品 |
| `CoffeeRecipe`、`bakeries:coffee` | `DrinkRecipe`、`bakeries:drink` | 咖啡→饮品统一重命名（JEI `DrinkRecipeCategory` 已存在） |
| `ToasterRecipe`/`AbstractToasterRecipe`/`bakeries:toaster` | 无（用 `CampfireCookingRecipe`） | 死代码，不移植 |
| `PlayerKeyAuxiliary` capability、`KeyAuxiliaryMessage`、`BakeriesCapabilities`(玩家能力) | `BakeriesAttributes.DOWN`（`BooleanAttribute`）+ `KeyDownMessage` + `EntityAttributeModificationEvent` | 辅助键机制改为属性同步 |
| `FluidUtil`、`FluidSyncS2CPacket`、`ItemStackSyncS2CPacket`、`WrappedHandler` | `common/capabilities/FluidCapability`、`IFluidHandler` 能力注册；库存同步用 `ItemStackHandler` + `ContainerData` 或自定义 payload | NeoForge 1.21 无 `FluidTank` |
| `Identifiers`、`RandomText`、`WorldUtil`、`TextUtils` | `ResourceLocation.fromNamespaceAndPath`、`common/utils/{WorldUtils,TextUtils,ItemUtils}` | 命名 `Util`→`Utils` |
| `MenuBlockEntityRender`、`MixBlockEntityRender`、`ToasterBlockEntityRender` | `MenuRender`、`MixBlockRender`、`ToasterRender` | 仅重命名 |
| `BakeriesParticleTypes`/`TomatoSauceParticle` | 1.21.1 另有粒子实现（`tomato_sauce` 粒子资源在） | 需确认是否已有 `ParticleType` 注册 |
| `ConfigCondition`/`AbstractConfigCondition` | `BakeriesCondition`（`bakeries:config`） | 1.21.1 已实现，配方条件写法 `"type":"bakeries:config"` 一致 |
| `ForgeConfigSpec` + `AttachCapabilitiesEvent` + `DeferredRegister`(Forge) | `ModConfigSpec`、`RegisterCapabilitiesEvent`、`DeferredRegister.create(Registries.X)` | 见 §3 |
| `SimpleChannel`/`NetworkHooks.openScreen` | `RegisterPayloadHandlersEvent` + `IMenuTypeExtension.create(...)` | 见 §3 |

---

## 2. 与 1.21.1 既有系统的冲突/协调点

| 冲突点 | 1.21.1 现状 | 移植时必须遵守 |
|---|---|---|
| 注册方式 | `BakeriesBlocks.REGISTER = DeferredRegister.createBlocks(MODID)`；BE 用内部类 `Entities`（`DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, MODID)`）；物品用 `DeferredRegister.Items` | 新方块/BE 用 `REGISTER.register(name, func)` / `Entities.BLOCK_ENTITY.register(name, ...)`；物品用 `REGISTER.registerItem(name, ...)` + `@ItemData` 注解 |
| 创造模式标签页 | `BakeriesCreativeModeTabs` 三个页签（`0_bakeries_main`、`1_bakeries_sfp`、`2_bakeries_compat`），由 `@ItemData(tab=...)` 注解扫描归类 | 新物品必须在 `@ItemData` 上写 `tab`，否则不会出现在创造页签 |
| 语言/模型生成 | DataGen：`Languages.java`（含 `@ItemData` 注解解析）、`BlockStates.java`、`ItemModel.java`、`BlockLootTables.java`、`Tags.java`、`RegistryDataGenerator.java`、`data/builder/*`、`data/recipes/*` → 输出到 `src/generated` | 新条目需在生成器里登记并跑 `runData`；不要手写 `src/generated` 下的 json |
| 标签体系 | 已全面改用 `c:`（`CommonTags`/`BakeriesTags`），部分 `neoforge:` | 新配方/新代码不得再用 `forge:` 标签 |
| 配方格式 | `Recipe<RecipeInput>` + `MapCodec`/`RecordCodecBuilder` + `StreamCodec` + `RecipeSerializer.codec()/streamCodec()`；`getResultItem(HolderLookup.Provider)`；`matches(X, Level)` 泛型输入 | 新配方类必须照 `FlourSieveRecipe`/`DrinkRecipe` 的写法；`SingleRecipeInput`/自定义 `RecipeInput` |
| 药物效果/食物 | `FoodProperties.Builder.effect(Supplier<MobEffectInstance>, float)`；`BakeriesMobEffects` | 披萨/南瓜派等食物用此写法 |
| NBT 库存 | `BakeriesDataComponents` 已有一组自定义组件（`PERFECT`、`EAT_COUNT`、`CUSTOM_CAKE_*` 等）；1.21.1 无 `ItemStack.getOrCreateTag` | 铲子/披萨/蛋糕卷/蛋糕盒的物品库存必须走 DataComponent（推荐原版 `DataComponents.CONTAINER` → `ItemContainerContents`，或新增自定义组件） |
| 方块实体 NBT | `saveAdditional(CompoundTag, HolderLookup.Provider)` / `loadAdditional` / `getUpdateTag(HolderLookup.Provider)` / `getUpdatePacket` | 照 `OvenBlockEntity`/`BlenderBlockEntity` 的现有实现 |
| 木托盘 | 1.21.1 `WoodenTrayBlock` 无 BE，无 `RENDER_BLOCK` 状态 | 恢复 BE 后需给已放置方块补状态默认值；`wood_tray` 已存在于存档的方块状态不带新属性时由默认值补齐，风险低但需 `BlockState` 默认值定义好 |
| Toaster 速度 | 硬编码 `/3` | 恢复 `toasterDoubleSpeed` 配置后改回读取配置（默认 3，范围 1..30，与 1.20.1 一致） |
| Cocoa Mania | 硬编码清无敌帧 | 恢复 `cocoaManinDamageEffect` 开关（默认 true） |
| `fermentationGameplay` 配方组 | 1.21.1 放在 `recipe/fermentation_box/*` | 保持不变；不要按 1.20.1 的 `fermentation_gameplay/*` 目录复制 |
| 1.21.1 已有 `MooncakeRecipe`/`MultiOutputSingleItemRecipe` | `MultiOutputSingleItemRecipe` 是 1.21.1 自有的多产物基类 | 新增配方可复用该基类减少重复代码 |
| `BakeriesEvents` | 1.21.1 已用 `@EventBusSubscriber` 分总线；`onUseVillager`/`onRightClickEgg`/`onLookBlock`/`onAnvilLanding`/`onUseKnifeBlock`/`onPlayerLoggedIn`/`addPackFinders`/`onDropSeed`/`onMaceHurt`/`onServerStarted`/`registerCapabilities`/`onUseBlazeBurner` | 新增 `onUseCreeper`、堆叠放置右键，注册到同一个类；`EntityInteract` 事件签名 1.21.1 为 `PlayerInteractEvent.EntityInteract`（已存在用法可照抄） |
| 渲染器注册 | `EntityRenderersEvent.RegisterRenderers#registerBlockEntityRenderer` | 新 BE 渲染器注册进 `BakeriesClientHandler.onRenders` |
| 覆盖层 | 1.21.1 用 `RegisterGuiOverlaysEvent`（`BakeriesClientEvents`） | `StoneKilnOverlay` 需按 `ToasterOverlay` 改写（`IGuiOverlay` + `LayeredDraw`/`GuiGraphics.blit(RenderType...)`） |

---

## 3. API 差异对照（Forge 1.20.1 → NeoForge 1.21.1，移植时会碰到的全部写法差异）

### 3.1 注册表
| 1.20.1 Forge | 1.21.1 NeoForge |
|---|---|
| `DeferredRegister<Block> BLOCK_REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID)` | `DeferredRegister.Blocks REGISTER = DeferredRegister.createBlocks(MODID)`；`DeferredBlock<Block>`、`REGISTER.register(name, func)`；方块物品 `REGISTER.registerSimpleBlockItem(...)` / 在 `DeferredRegister.Items` 里 `registerBlock(...)` |
| `RegistryObject<T>` | `DeferredHolder<T, T>` / `DeferredBlock` / `DeferredItem` / `DeferredItem<BlockItem>` |
| `BLOCK_ENTITY_REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MODID)`；`BlockEntityType.Builder.of(...).build(null)` | `DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, MODID)`；`BlockEntityType.Builder.of(...).build(null)` 仍可用 |
| `Items`/`Blocks` 属性 `Properties.copy(...)` | `BlockBehaviour.Properties.ofFullCopy(...)`；`Item.Properties` 用 `new Item.Properties().food(...)`/`.component(...)`/`.craftRemainder(...)` |
| `RecipeSerializer` 通过 `ForgeRegistries.RECIPE_SERIALIZERS` 注册 | `DeferredRegister.create(Registries.RECIPE_SERIALIZER, MODID)` + `REGISTER.register(id, () -> new Serializer())`；`RecipeType` 用 `Registries.RECIPE_TYPE` |
| `ForgeRegistries.ITEMS.getKey(...)` | `BuiltInRegistries.ITEM.getKey(...)` |

### 3.2 配方（变化最大，必须重写）
| 1.20.1 | 1.21.1 |
|---|---|
| `implements Recipe<Container>`（`net.minecraft.world.Container`） | `implements Recipe<RecipeInput>`（或 `Recipe<SingleRecipeInput>` / 自定义 `RecipeInput` 实现；1.21.1 现成参考：`OvenRecipeInput`、`DrinkRecipe` 用 `RecipeWrapper`） |
| `matches(Container, Level)`、`assemble(Container, RegistryAccess)`、`getResultItem(RegistryAccess)` | `matches(T, Level)`、`assemble(T, HolderLookup.Provider)`、`getResultItem(HolderLookup.Provider)`、`getIngredients()`、`getResultItem`、`isSpecial()` |
| `fromJson(ResourceLocation, JsonObject)` / `fromNetwork(ResourceLocation, FriendlyByteBuf)` / `toNetwork` | `MapCodec<R> codec()`（`RecordCodecBuilder.mapCodec` + `Ingredient.CODEC_NONEMPTY.listOf()`、`ItemStack.CODEC`、`Codec.INT`/`Codec.INT.listOf()`）与 `StreamCodec<RegistryFriendlyByteBuf, R> streamCodec()` |
| `ShapedRecipe.itemStackFromJson`、`Ingredient.fromJson`、`GsonHelper`、`CraftingHelper.getItemStack` | 全部删除，改用 codec（`ItemStack.STRING_NON_AIR` / `ItemStack.CODEC`） |
| `getRecipeFor(type, container, level)` → `Optional<R>` | → `Optional<RecipeHolder<R>>`（`.value()` 取配方，`.id()` 取 id）；`RecipeManager.CachedCheck<I, R>` 签名变为 `CachedCheck<RecipeInput, R>` |
| `recipe.getId()` 存字段 | 1.21 配方不再持有 id；需要 id 时用 `RecipeHolder.id()` |
| `RecipeType` 用 `enum Type implements RecipeType<R> { INSTANCE }` + 静态 `String ID` | 同样可用 `enum`（1.21.1 `DrinkRecipe` 即如此），也可用 `DeferredRegister`；配方 JSON 的 `type` 由序列化器注册 id 决定 |
| 配方条件 `forge:mod_loaded` / `forge:not` / `forge:tag_empty` | `neoforge:mod_loaded` / `neoforge:not` / `neoforge:tag_empty`；`bakeries:config` 保留（`BakeriesCondition`） |
| 1.21.1 物品 component 条件 `neoforge:components` | 新配方无需涉及，但注意不要照抄 1.20.1 的 `"conditions"` 顶层数组 → 1.21.1 用统一 `neoforge:conditions`（参考现有 `src/main/resources/data/bakeries/recipe/*.json` 模板） |

### 3.3 方块实体 / NBT
| 1.20.1 | 1.21.1 |
|---|---|
| `saveAdditional(CompoundTag tag)` | `saveAdditional(CompoundTag tag, HolderLookup.Provider registries)`；`loadAdditional(CompoundTag, HolderLookup.Provider)` |
| `getUpdateTag()` | `getUpdateTag(HolderLookup.Provider)` |
| `ItemStackHandler` 存 `CompoundTag`（`handler.serializeNBT()`） | `handler.serializeNBT(registries)` / `handler.deserializeNBT(registries, tag)` |
| `ItemStack.getOrCreateTag()`/`setTag`/`getTag()` | 不可用；物品数据一律 DataComponent（`stack.get(component)` / `stack.set(component, value)` / `stack.getComponents()`），原版容器用 `stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(list))` |
| `BlockEntity#getRenderBoundingBox`、`triggerEvent` | 仍在，可直接用 |
| `BlockState` 属性用 `EnumProperty`/`IntegerProperty` | 仍在；`BooleanProperty.create(name)` 同理（`BlockStateProperties` 已有常用项） |

### 3.4 方块行为 / 交互
| 1.20.1 | 1.21.1 |
|---|---|
| `use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)` → `InteractionResult` | `useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)` → `ItemInteractionResult`；`useWithoutItem(...)` → `InteractionResult` |
| `getShape`/`getCollisionShape` 签名不变 | 不变 |
| `Item.use(Level, Player, InteractionHand)` → `InteractionResultHolder<ItemStack>` | 仍为 `InteractionResultHolder<ItemStack>`；但用 `ItemInteractionResult` 的场景在方块 |
| `ItemStack.hurtAndBreak(n, player, consumer)` | `hurtAndBreak(int, ServerLevel, @Nullable ServerPlayer, Consumer<Item>)` 或 `hurtAndBreak(int, LivingEntity, EquipmentSlot)` |
| `Player.displayClientMessage(Component, boolean)` | 相同 |
| `Item.appendHoverText(ItemStack, Level, List<Component>, TooltipFlag)` | 相同（1.21.1 有 `Item.TooltipContext` 版本的 `appendHoverText(ItemStack, TooltipContext, TooltipFlag, List<Component>)`，按编译器要求选） |
| `getCraftingRemainingItem`/`hasCraftingRemainingItem` 覆盖 | 仍在（1.21.1 用 `Item.Properties().craftRemainder(item)` 即可，参考 `BOTTLE_YEAST` 的写法） |
| `isFoil` | `isFoil(ItemStack)` 仍在；或组件驱动 |
| `FoodProperties.Builder.saturationMod(float)` | `.saturationModifier(float)`；效果 `.effect(Supplier<MobEffectInstance>, float)`（`BakeriesFoodProperties` 已在用） |
| `MobEffectInstance(effect, duration, amplifier)` | 相同，但 1.21 常写成 `new MobEffectInstance(holder, duration, amplifier)`（`BakeriesMobEffects.SOFT` 为 `Holder<MobEffect>`） |
| `BlockEntity` 的 `getCapability`/`LazyOptional` | 删除；改用 `RegisterCapabilitiesEvent`（见 3.6） |

### 3.5 菜单 / 网络
| 1.20.1 | 1.21.1 |
|---|---|
| `NetworkHooks.openScreen(player, menuProvider, bufWriter)` | `player.openMenu(menuProvider)`（`ServerPlayer#openMenu(MenuProvider, Consumer<RegistryFriendlyByteBuf>)`）；`MenuProvider#createMenu(int, Inventory, Player)` |
| `SimpleChannel` + `NetworkDirection.PLAY_TO_SERVER` + `PacketDistributor` | `RegisterPayloadHandlersEvent` → `event.registrar(MODID).playBidirectional(TYPE, STREAM_CODEC, handler)`（1.21.1 `Messages.java` 已用此写法） |
| `CustomPacketPayload` 手写 `FriendlyByteBuf` 编码 | `record XPayload(...) implements CustomPacketPayload` + `StreamCodec<RegistryFriendlyByteBuf, XPayload>` + `TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(...))` |
| `IMenuTypeExtension` 无 | `IMenuTypeExtension.create(Menu::new)`；`RegisterMenuScreensEvent` 注册 Screen（`BakeriesMenuType` 已如此） |
| `ContainerData`/`Slot` | 相同；`ContainerLevelAccess` 仍可用 |

### 3.6 Capability（尤其流体）
| 1.20.1 | 1.21.1 |
|---|---|
| `AttachCapabilitiesEvent<BlockEntity>` + `ICapabilityProvider` + `LazyOptional` | 删除；BE 只暴露字段/方法，注册在 `RegisterCapabilitiesEvent` 里用 lambda：`event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BE_TYPE, (be, side) -> be.getFluidHandler())` |
| `ForgeCapabilities.FLUID_HANDLER` / `ITEM_HANDLER` | `Capabilities.FluidHandler.BLOCK` / `Capabilities.ItemHandler.BLOCK` |
| `FluidTank`（`net.minecraftforge.fluids.capability.templates.FluidTank`） | **1.21.1 NeoForge 已移除**，两种做法：① 自写轻量 `IFluidHandler`（存 `FluidStack fluid` + `int capacity`，实现 `getTanks/getFluidInTank/getTankCapacity/isFluidValid/fill/drain`，参考 `TankBlock`/`FermentationTankBlock` 现有实现，1.21.1 仓库里已有可复用范式）；② 用 `SimpleFluidContent` 组件（仅物品）。**本项目采用 ①**，并在 BE 上暴露 `IFluidHandler` 给 `fill/drain` |
| `FluidUtil.getFluidHandler`/`interactWithFluidHandler`（Forge 提供） | 1.21.1 用 `Capabilities.FluidHandler.BLOCK.getCapability(level, pos, null, null, side)` + `FluidUtil`(NeoForge 版 `net.neoforged.neoforge.fluids.FluidUtil`) 的 `interactWithFluidHandler` 仍存在可用，但需传 `@Nullable Direction` |
| `FluidStack` | 相同；`FluidStack.getFluid()` 返回 `Fluid` |
| `FluidSyncS2CPacket`（手写同步包） | 用 `playBidirectional` payload 或 BE 的 `getUpdateTag` + `level.sendBlockUpdated`；**推荐**用一个 `FluidSyncPayload(BlockPos, FluidStack)`（`StreamCodec` 用 `BlockPos.STREAM_CODEC` + `FluidStack.STREAM_CODEC`，注意需 `RegistryFriendlyByteBuf`） |
| 玩家能力 (`PlayerKeyAuxiliary`) | `BakeriesAttributes.DOWN`（`BooleanAttribute`，`EntityAttributeModificationEvent` 加到 `Player`），客户端 `KeyDownMessage` 同步 |

### 3.7 事件
| 1.20.1 | 1.21.1 |
|---|---|
| `@Mod.EventBusSubscriber(modid=..., bus=FORGE)` / `MinecraftForge.EVENT_BUS` | `@EventBusSubscriber(modid = MODID)`（自动选总线；MOD 总线写 `bus = EventBusSubscriber.Bus.MOD`） |
| `PlayerInteractEvent.EntityInteract` | 同名保留（1.21.1 已在使用 `onUseVillager`） |
| `TickEvent`/`BlockEvent`/`AnvilLandingEvent` | `AnvilLandingEvent` 为 NeoForge 事件（已移植）；`BlockEvent` 类已移除，改用 `BlockEntity` 自身 tick |
| `ClientTickEvent`/`RenderGuiEvent` | `ClientTickEvent.Post`、`RegisterGuiOverlaysEvent`、`RenderGuiEvent.Post`（1.21.1 `BakeriesClientEvents` 已有用法） |
| 模型/渲染注册 `ModelRegistryEvent`/`BakedModelLoadEvent` | `ModelEvent.ModifyBakingResult`/`ModelEvent.RegisterAdditional`（已使用） |
| `Item.Properties.tab(...)` | 删除；由 `@ItemData(tab=...)` + `BakeriesCreativeModeTabs` 处理 |

### 3.8 其它小差异
- `new ResourceLocation(ns, path)` → `ResourceLocation.fromNamespaceAndPath(ns, path)`。
- `AttributeModifier(uuid, name, amount, operation)` → `new AttributeModifier(ResourceLocation id, double amount, AttributeModifier.Operation.ADD_VALUE / ADD_MULTIPLIED_TOTAL)`。
- `getShareTag`/`handleUpdateTag` 删除 → 用 `DataComponents`（`networkSynchronized` 的组件自动同步）。
- `ItemStack.isSameItemSameTags` → `ItemStack.isSameItemSameComponents`。
- `ItemCost`/村民交易：1.21.1 已用 `ItemCost`（`BakeryEvent` 已移植）。
- `BuiltInRegistries.MOB_EFFECT`/`Holder<MobEffect>`：效果注册已用 `Holder` 写法（`BakeriesMobEffects`）。
- `Level#getRecipeManager().getRecipeFor(type, input, level)`：`input` 必须是 `RecipeInput`，`CachedCheck` 创建方式 `RecipeManager.createCheck(RecipeType.create(...))`（1.21.1 `ToasterBlockEntity`/`OvenBlockEntity` 可照抄）。
- `#forge:` 标签 → `#c:`（`c:cheese`、`c:flour/wheat`、`c:crops/tomato`、`c:doughs`、`c:tools/knife`、`c:coffee_grounds`、`c:water` 等；1.21.1 `CommonTags`/`BakeriesTags` 已有现成常量）。
- `Block.Properties.of().sound(SoundType.X)`：1.21.1 可用 `BakeriesSoundType.PASTRY`（自定义 SoundType），照 1.21.1 已注册的同类方块写法。
- `CreativeModeTab` 注册：三个页签已由 `StackingCreativeModeTab` + `TabEntry` 扫描，新物品只加注解。

---

## 4. 已确定的决策（不需要再问）

**D1. `ToasterRecipe`/`bakeries:toaster` 不移植**：1.20.1 吐司机 BE 用的是 `CampfireCookingRecipe`（`getRecipeFor(CAMPFIRE_COOKING, ...)`），`ToasterRecipe` 仅被注册、无使用点、也无配方 json 使用它。移植只会留一个死类型。
**D2. `CoffeeRecipe`/`bakeries:coffee` 不移植**：已由 1.21.1 `DrinkRecipe`/`bakeries:drink` 完整替代（含 8 个生成配方）；`GlassDrinkCupBlockEntity` 已用 `DrinkRecipe`。
**D3. `fermentation_gameplay` 目录不合入**：1.21.1 已用 `recipe/fermentation_box/*` 覆盖同一批 3 个配方，只是目录名与 CONFIG 条件写法不同。
**D4. 堆叠放置（辅助键）不只是"移植旧包"**：1.21.1 的辅助键是 `BakeriesAttributes.DOWN`，且 `PileItem` 已重构。做法：在 `BakeriesEvents` 中新增右键处理器，判断 `player.getAttributeValue(BakeriesAttributes.DOWN) > 0` 且手持 `PileItem`/堆叠方块时调用其放置逻辑，**不重建 `PlayerKeyAuxiliary` capability**。
**D5. 物品内库存统一用原版 `DataComponents.CONTAINER`（`ItemContainerContents`）**，不自造 4 个组件：
- `StoneKilnShovelItem`：铲子内部物品 → `stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(list))`；`getOrCreateTag` 中 `Inventory` 列表整体映射为该组件（读旧 NBT 兼容层可选，因 1.21.1 从无该物品，旧 NBT 无用）。
- `CustomPizzaItem`：库存同上；`nutrition`/`saturation`/`effects` 继续用已有自定义组件风格（`BakeriesDataComponents` 新增 `PIZZA_NUTRITION`/`PIZZA_SATURATION`/`PIZZA_EFFECTS` 或用 `CUSTOM_CAKE_*` 同款模式；推荐新增 3 个 `DataComponentType`，因 `CakePartData` 已体现代码风格）。
- `CakeRollItem`：库存用 `CONTAINER`，显示名用 `DataComponents.CUSTOM_NAME`，效果/食物属性用组件或按内容动态计算。
- `CakeBoxItem`：库存用 `CONTAINER`。
**D6. 盐田架流体**：BE 自持 `FluidStack fluid`（容量 2000mB，等价 1.20.1 的 `FluidTank(2000)`），实现 `IFluidHandler`，经 `RegisterCapabilitiesEvent` 注册到 `Capabilities.FluidHandler.BLOCK`；进度/盐数用 `ContainerData` 或 `BlockEntity` 字段 + `sendBlockUpdated`；客户端渲染（`Lit` 0..2 + 流体液位）通过 `getUpdateTag` 内同步 fluid 与状态。不使用（1.21.1 已不存在的）`FluidTank`。
**D7. 石窑炉保持 1.20.1 玩法不变**：多阶段 `cooking_time[]`、`turnOver` 翻面、铲子取放、打火石点燃、水桶/铲熄火；`StoneKilnBlockEntity` 内部的 `ItemStackHandler` 仍用 NeoForge `ItemStackHandler`（BE 内库存不需要 DataComponent，只需 `serializeNBT(registries)`）。
**D8. 木托盘恢复完整 BE**（2 槽 + `RENDER_BLOCK` 状态 + Shift 切换渲染），沿用 1.20.1 实现思路但用 1.21.1 注解/注册写法；`WoodenTrayBlock` 保留现有 `Block` 构造签名以免影响其他调用。
**D9. 恢复两个配置项**：`cocoaManinDamageEffect`（默认 true，`CocoaManiaMobEffect` 改为条件判断）与 `toasterDoubleSpeed`（默认 3d，范围 1..30，`ToasterBlockEntity` 去掉 `/3` 硬编码并注册进 `ConfigMapping.init()`）。两者都是 1.20.1 已有、纯属 1.21.1 漏掉的功能，恢复风险低。
**D10. 世界生成 `ore_salt` 移植**：新建 `data/bakeries/worldgen/configured_feature/ore_salt.json`、`placed_feature/ore_salt.json`，以及 `data/bakeries/neoforge/biome_modifier/ore_salt.json`（`{"type":"neoforge:add_features","biomes":"#minecraft:is_overworld","features":"bakeries:ore_salt","step":"underground_ores"}`）。参数照 1.20.1（size=9、count=8、高度 -63..70、`replaceables`）。1.20.1 的 4 个 `Bakery*` worldgen Java 类为死代码，不移植。
**D11. Jade 集成移植**：1.21.1 `build.gradle` 已有 jade 依赖但无代码 → 新增 `integration/jade/BakeryJadePlugin` + `StoneKilnProvider` + `BaysaltFrameProvider`（1.21.1 Jade API 用 `IWailaPlugin` 的 neo 对应类 `IWailaClientRegistration`/`IWailaServerRegistration`，1.20.1 用的是旧 `WailaPlugin`；只移植"显示内容"信息，减少 API 面）。
**D12. JEI 只补 `StoneKilnCategory`**：照 1.21.1 `OvenRecipeCategory`/`BlenderRecipeCategory` 的 1.21.1 JEI API 写法（1.20.1 的 `StoneKilnCategory` 使用旧 `GuiGraphics`/`IRecipeCategory`，必须按 1.21.1 已有类别重写）；`bakeries:stone_kiln` 配方类型需提供 `RecipeHolder` 列表并注册进 `JEIPlugin` 的 `RecipeTypes`。其余 8 个类别已存在。
**D13. Patchouli 5 个条目直接复制**（`en_us`/`zh_cn` 对应条目 + 可能缺失的语言键），并把 1.20.1 里引用的 `forge:` 物品/标签改到 1.21.1 现有 id（例如 `bakeries:stone_kiln` 新 id 一致，标签 `forge:crops/tomato` → `c:crops/tomato`，配方引用 `minecraft:crafting` 改成 1.21.1 的 `bakeries:*`）。
**D14. 南瓜派线（`cream_pumpkin_pie` 方块/物品/`raw_pumpkin_pie`/`raw_tare_crust`/`cream_pumpkin_pie_dough`）全部移植**：它们不与其他 1.21.1 重写系统冲突，只是缺失。
**D15. `garlic_flavored_baguette` 移植**（方块+物品+`GarlicFlavoredBaguetteItem` 语义 + `compat/garlic_flavored_baguette.json`），1.21.1 只是漏了。
**D16. `paper_cup` 恢复为方块**（`PaperCupBlock` 需改为继承 1.21.1 `BreadBlock`/`AbstractPileBlock` 而非已删除的 `PileBlock`；若判定方块的 `FILL` 状态在 1.21.1 已被 `PileItem` 组件模型取代，则保持"仅物品"，但 1.20.1 有方块 → **选择移植方块**，物品的 `PAPER_CUP` 已存在，需确认 id 冲突（1.20.1 方块与物品同名 `paper_cup`，1.21.1 物品已占 `paper_cup` → 方块需用 `registerBlock` + 手动 BlockItem，避免重复注册；如冲突则方块新 id 用 `paper_cup_block`，并在文档记录））。
  ⚠️ 这是一处需要代码阶段实测的冲突点：1.21.1 `BakeriesItems` 已注册 `paper_cup` 物品。**方案**：把已有 `paper_cup` 物品改为 `BlockItem`（保留 id 不变），方块 id 用 `paper_cup`。这是唯一保持 1.20.1 id 一致的方案。
**D17. 语言/模型/战利品表全部走 DataGen**：`Languages.java`（补缺失键 + 新条目 `@ItemData(zhCn, enUs)`）、`BlockStates.java`/`ItemModel.java`（新方块/物品的 model 与 blockstate）、`BlockLootTables.java`（新方块掉落）、`Tags.java`（`not_*_ingredients`、`upright_on_oven`、`coffee_grounds` 等）；然后运行 `runData` 重生成 `src/generated`。`src/main/resources` 下手写 json 仅限配方、patchouli、advancement（新条目）、世界生成、`sounds.json`、`assets/.../textures`。
**D18. 缺失配方按 1.21.1 规范重写**（`neoforge:conditions` + `c:` 标签 + `bakeries:*` 类型），不直接拷贝 1.20.1 json：
- `stone_kiln/*` 6 个（`cooking_time` 保持数组，`ingredients` 单元素；`output` 用 `item`+`count`）
- `pizza` 类型配方（面饼 BE 内部合成用，按 1.20.1 `PizzaRecipe` 结构）
- `fermentation` 类型 3 个（`container` 字段必须实现；`bottle_yeast` 配方标签 `forge:flour/wheat` → `c:flour/wheat`）
- 其它手写配方（见 §1.3 表）
**D19. 1.20.1 的 `BakeriesWailaPlugin` 等不引入旧 `waila`/`forge` 兼容代码**；`EffectTooltipItem`/`HoneyFoodItem`/`DrawingItem` 等已被 1.21.1 的数据驱动/组件方式替代 → 不再单独建类。
**D20. 音效**：`BakeriesSounds` 已有 `music_disc_baking_in_progress`，只需物品 + `sounds.json`（1.21.1 是否缺该 sound entry 需加）。`stone_kiln` 无专属音效（1.20.1 也无），无需新增 ogg。

---

## 5. 实施阶段与验收点

> 每阶段结束都应 `./gradlew compileJava` 通过；阶段 6 之后要跑一次 `./gradlew runData` 并检查 `src/generated` diff。

### 阶段 0 — 建账（0 代码）
- 在仓库内建移植分支（如 `port/1.20.1-missing`），按本文件 §1 建 checklist。
- 确认 1.21.1 现有 `TankBlock`/`FermentationTankBlock` 是否已有可复用的 `IFluidHandler` 实现（决定 §D6 是否直接复用）；确认 `BakeriesParticleTypes` 是否已有 `tomato_sauce` 粒子（决定是否需要）。
- 验收：checklist 文件 + 分支创建。

### 阶段 1 — 注册骨架（只注册，不写逻辑）
1. `BakeriesBlocks`：新增 `STONE_KILN`、`PIZZA_FLATBREAD`、`RAW_PIZZA`、`CUSTOM_PIZZA`、`PIZZA`、`SAUSAGE_PIZZA`、`MEAT_PASTE_PIZZA`、`CAKE_BOX`、`CAKE_ROLL_PROCESSING`、`FERMENTATION_BARREL`、`BAYSALT_FRAME`、`CHANDELIER`、`TRAY_SCONE`、`TRAY_YUNTUI_MOONCAKE`、`GLASS_CABINET_DOOR_TWO`、`CREAM_PUMPKIN_PIE`、`SWEET_BERRIES_JAM`（若为方块）、`PAPER_CUP`（见 D16）、`GARLIC_FLAVORED_BAGUETTE`；BE 类型加入 `Entities`。
2. `BakeriesItems`：新增 `STONE_KILN_SHOVEL`、`CAKE_BOX`、`CAKE_ROLL`、`RAW_CUSTOM_PIZZA`、`CUSTOM_PIZZA`、`RAW_PIZZA`、`PIZZA`、`SAUSAGE_PIZZA`、`MEAT_PASTE_PIZZA`、`TRAY_SCONE`、`TRAY_YUNTUI_MOONCAKE`、`CHANDELIER`、`SWEET_BERRIES_JAM`、`GLASS_CABINET_DOOR_TWO`、`COARSE_SALT`、`SALT_SCRAPER_RAKE`、`MUSIC_DISC_BAKING_IN_PROGRESS`、`GARLIC_FLAVORED_BAGUETTE`、`CREAM_PUMPKIN_PIE`、`RAW_PUMPKIN_PIE`、`RAW_TARE_CRUST`、`CREAM_PUMPKIN_PIE_DOUGH`、`FERMENTATION_BARREL`、`BAYSALT_FRAME`、`CAKE_ROLL`；全部加 `@ItemData`（含 `tab`、`model`）。
3. `BakeriesFoodProperties`：补齐缺失食物的营养/饱和/效果（1.20.1 有明确数值的按原值：`CREAM_PUMPKIN_PIE` 等）。
4. 空壳类：各 Block/BE/Item 先建类（`extends Block`/`BlockEntity`/`Item`），构造器签名对齐 1.21.1 的 `BlockBehaviour.Properties`。
- 验收：`compileJava` 通过；启动游戏能 `/give` 全部新物品且不崩（无模型/无逻辑）。

### 阶段 2 — 配方类型与序列化
1. 新建 `StoneKilnRecipe`（`Recipe<StoneKilnRecipeInput>` 或 `Recipe<SingleRecipeInput>`）、`PizzaRecipe`、`FermentationRecipe`，照 1.21.1 `FlourSieveRecipe`/`DrinkRecipe` 写 `MapCodec` + `StreamCodec`。
2. 在 `BakeriesRecipeTypes` 注册类型与序列化器（`bakeries:stone_kiln`、`bakeries:pizza`、`bakeries:fermentation`）。
3. 写 6 + N + 3 个配方 json；补其它缺失配方。
- 验收：`runData` 不报错；`/reload` 后 `/recipe give` 可取；日志无 "Couldn't parse recipe"。

### 阶段 3 — 方块实体逻辑
1. `StoneKilnBlock` + BE：`ItemStackHandler`、`cooking_time[]`、`turnOver`、`progress`、`AnimationStatus`、`cookingTick`（优先 `StoneKilnRecipe`，回退 `SmokingRecipe`；与 1.20.1 一致）、铲子/打火石/水桶交互。
2. `PizzaFlatbreadBlock` + BE：`SAUCE` 状态、番茄酱/奶酪交互、`PizzaRecipe` 合成、石窑铲取放。
3. `CustomPizzaBlock` + BE + `CustomPizzaItem`（`DataComponents.CONTAINER` + 营养/饱和/效果组件）、`PizzaBlock`（`SLICE` 0..3 + 固定数值）、`RawPizzaBlock`（铲子拾取）。
4. `CakeBoxBlock` + BE + `CakeBoxItem`（含"放回/替换方块"语义）。
5. `CakeRollProcessingBlock` + BE + `CakeRollItem`。
6. `FermentationBarrelBlock` + BE + `FermentationRecipe` 匹配 + `container` 返还。
7. `BaysaltFrameBlock` + BE：`IFluidHandler`、盐进度、天空/白天/雨天判定、`Lit` 0..2。
8. `WoodenTrayBlockEntity` 恢复 + 2 槽 + `RENDER_BLOCK`。
9. 杂项方块复刻（`TraySconeBlock`、`GlassCabinetDoorTwoBlock`、`CreamPumpkinPieBlock`、`PaperCupBlock` 等）。
- 验收：单人创造逐项手测：石窑炉 6 配方 + 翻面/取放、披萨全链路、蛋糕盒存档重进、蛋糕卷、发酵桶产酵母/奶酪、盐田架换水/蓄盐/雨停、木托盘放两件物品 + Shift 切换、其余方块开合/食用/破坏返还。

### 阶段 4 — 菜单 / 网络
1. `FermentationBarrelMenu`/`Screen`：`IMenuTypeExtension.create` + `RegisterMenuScreensEvent`。
2. 流体同步 payload（或 `getUpdateTag`）——`Messages.java` 新增 `playBidirectional`。
3. `ItemStackHandler` 同步（如用 `ItemStackSyncPayload`）→ 用 `ContainerData` 或 payload。
- 验收：服务端/客户端分离环境下 GUI 数值正确刷新；断线重连无数据错乱。

### 阶段 5 — 客户端渲染
1. 5 个 BE 渲染器（石窑炉、披萨面饼、蛋糕盒、蛋糕卷加工、木托盘）+ `BakeriesClientHandler.onRenders` 注册。
2. `StoneKilnOverlay` 按 1.21.1 `IGuiOverlay` 重写并注册进 `BakeriesClientEvents`。
3. 新方块的 JSON 模型/blockstate（先临时手放，阶段 6 改由 DataGen 生成）；`Chandelier`/`Tray*` 等静态模型。
- 验收：`runClient` 目视无紫黑块；石窑炉进度条/阶段提示显示正确；CakeBox/CakeRoll/Tray 自定义模型正确。

### 阶段 6 — 事件与交互
1. `onUseCreeper`（法棍喂苦力怕掉唱片；注意 1.21.1 `EntityInteract` 事件 + 物品消耗）。
2. `onRightClickBlock` 堆叠放置（用 `BakeriesAttributes.DOWN`）。
3. 辅助键相关：确认 `KeyDownMessage` 已覆盖。
- 验收：事件均可在服务端触发并客户端表现一致。

### 阶段 7 — 数据 / 资源 / 配置 / 联动
1. DataGen：`Languages`、`BlockStates`、`ItemModel`、`BlockLootTables`、`Tags`；跑 `runData`。
2. 配置两项恢复。
3. `ore_salt` worldgen（`neoforge/biome_modifier`）。
4. JEI `StoneKilnCategory` + `JEIPlugin` 注册。
5. Jade 集成（plugin + 2 个 provider）。
6. Patchouli 5 个条目 + 语言键。
7. `sounds.json` 补唱片音效条目。
- 验收：`runData` 生成 diff 仅包含预期文件；`runClient` 下 JEI 显示石窑炉配方、Jade 显示信息、Patchouli 书打开无缺页、新世界能生成盐矿。

### 阶段 8 — 回归
- 完整构建 `./gradlew build`；进服 `runClient`/`runServer`。
- 1.21.1 已有功能回归清单：烤箱/搅拌机/吐司机/摩卡壶/醒发箱/面包架/醒发盒/面团台/自制蛋糕/月饼/磁力盘/沙发/菜单牌/发光牌（不改其逻辑，仅确认注册与 datagen 未被破坏）。
- 旧存档兼容：新方块 id 均为 1.20.1 旧 id 且 1.21.1 未使用；1.21.1 旧存档无需迁移；`wood_tray` 方块状态新增属性靠默认值补齐。

---

## 6. 风险与注意

1. **`paper_cup` 方块/物品 id 冲突（唯一硬冲突）**：1.21.1 已注册物品 `paper_cup`。方案见 D16 —— 方块也用 `paper_cup` 并把物品改成该方块的 `BlockItem`（保留 id 不变，存档/命令兼容最好）。必须在阶段 1 就落地，否则后续数据全部返工。
2. **`DataComponents` 选型**：`StoneKilnShovelItem`/`CustomPizzaItem`/`CakeRollItem`/`CakeBoxItem` 一旦选定组件类型，后续配方/战利品/命令生成都要稳定，不宜反复改。本计划统一 `ItemContainerContents` + 少量自定义组件。
3. **`IFluidHandler` 实现需与 `TankBlock`/`FermentationTankBlock` 现有风格一致**，避免两套流体管线并存；盐田架还需要"雨天/白天/天空可见"判定（`level.canSeeSky(pos)`、`level.isDay()`、`level.isRainingAt(pos)`，1.21.1 均可用）。
4. **`RecipeInput` 类型**：`StoneKilnRecipe`/`PizzaRecipe`/`FermentationRecipe` 的输入若只 1 槽可用 `SingleRecipeInput`，但 `PizzaFlatbreadBlockEntity` 内部 inventory 多槽（番茄酱/奶酪/面团），建议为披萨定义 `PizzaRecipeInput`；`FermentationRecipe` 需不定数量槽 → 自定义 `FermentationInput`（实现 `RecipeInput#size/getItem`），否则 `matches` 只能绑定固定槽数。
5. **1.21.1 `Recipe#getIngredients()` 要求非空**，且 `Ingredient.CODEC_NONEMPTY` 会拒绝空数组，写 codec 时注意 `ingredients` 至少要 1 项。
6. **`StoneKiln` 的 `cooking_time` 兼容单值与数组**：1.20.1 代码里 `cooking_time` 可以是单个 int 或 int[]（`GsonHelper.getAsInt` 分支为单值）。1.21.1 用 `Codec.xor(...)`/`Codec.either(Codec.INT, Codec.INT.listOf())` 保留兼容，或统一成数组并在迁移说明里标注（推荐保留兼容，因为 1.20.1 数据包可能只有单值）。
7. **`onUseCreeper`** 属交互事件，在 1.21.1 需用 `PlayerInteractEvent.EntityInteract` + 判断 `event.getTarget() instanceof Creeper` + 手持法棍；掉落物生成 API 1.21.1 为 `level.addFreshEntity(new ItemEntity(...))` 或 `Creeper.spawnAtLocation`，与 1.20.1 一致但需用 `ServerLevel`。
8. **`StoneKilnOverlay`** 依赖 1.20.1 的 `GuiGraphics.blit(ResourceLocation, int, int, int, int, int, int)`（旧签名）；1.21.1 改为 `blit(RenderType..., ...)` / `guiGraphics.blit(ResourceLocation, x, y, u, v, w, h)` 或 `blitSprite`，必须按 1.21.1 重写，不能直接拷。
9. **`runData` 未生成已存在文件时可能删除/覆盖**：先 commit 一次 `src/generated` 作为基线，再跑 DataGen，用 `git diff` 审查。
10. **`Jade` 依赖版本**：`gradle.properties` 的 `jade_version` 已配，1.21.1 的 jade API 类名与 1.20.1 不同（`WailaPlugin` → `IWailaPlugin` 等），实现时按仓库里 jade 的实际类名/版本适配，不要照抄 1.20.1 import。
11. **1.20.1 的 `worldgen` java 死代码不要移植**（`BakeryBiomeModifiers` 等 4 个类），只移植 JSON。
12. **`forge:` 标签**：1.21.1 部分旧标签可能仍靠 NeoForge 兼容层可用，但本项目已统一 `c:`；新配方一律用 `c:`，避免依赖兼容层。

---

## 7. 附：缺失项 → 依赖文件清单（实施时的"文件地质图"）

| 缺失系统 | 需要新建的 Java 文件（包：`common/blocks/...` 等） | 需要补的 init 注册 | 需要补的 data/资源 |
|---|---|---|---|
| 石窑炉 | `blocks/stone_kiln/{StoneKilnBlock,StoneKilnBlockEntity}`、`client/render/block/StoneKilnBlockEntityRender`、`common/recipe/StoneKilnRecipe`（+`StoneKilnRecipeInput`）、`common/items/StoneKilnShovelItem`、`common/overlay/StoneKilnOverlay`、`integration/jei/category/StoneKilnCategory` | `BakeriesBlocks`(block+BE)、`BakeriesItems`(block item + shovel)、`BakeriesRecipeTypes`、`BakeriesClientHandler.onRenders`、`BakeriesClientEvents`(overlay)、`JEIPlugin` | `stone_kiln.json` 等 6 配方、模型/blockstate/贴图(已有)、loot、lang、patchouli `baking_utensil/stone_kiln`、`sounds` 无 |
| 披萨 | `pizza/{PizzaFlatbreadBlock,PizzaFlatbreadBlockEntity,PizzaFlatbreadBlockEntityRender,RawPizzaBlock,CustomPizzaBlock,CustomPizzaBlockEntity,PizzaBlock}`（注意：`CustomPizzaBlockEntity` **无**渲染器，1.20.1 也未注册，仅存数据）、`common/items/CustomPizzaItem`、`common/recipe/PizzaRecipe`(+`PizzaRecipeInput`) | `BakeriesBlocks`(5 方块+2 BE)、`BakeriesItems`、`BakeriesRecipeTypes`、`BakeriesClientHandler` | 模型/blockstate/loot、`dough_crafting_table/pizza_flatbread*`、pizza 配方、lang、patchouli、`not_pizza_ingredients` 标签 |
| 蛋糕盒 | `cake_box/{CakeBoxBlock,CakeBoxBlockEntity,CakeBoxBlockEntityRender}`、`common/items/CakeBoxItem` | blocks+BE+items+toolless | 模型/blockstate、`cake_box.json`、loot、lang、`not_cake_box_ingredients` 标签 |
| 蛋糕卷 | `cake/{CakeRollProcessingBlock,CakeRollProcessingBlockEntity,CakeRollProcessingBlockEntityRender}`、`common/items/CakeRollItem` | blocks+BE+item | 模型/blockstate、loot、lang、patchouli `cake_making_process/cake_roll`、`not_cake_roll_ingredients` 标签、`CAKE_ROLL` food 已有 |
| 发酵桶 | `fermentation_barrel/{FermentationBarrelBlock,FermentationBarrelBlockEntity,FermentationBarrelMenu,FermentationBarrelScreen}`、`common/recipe/FermentationRecipe`(+input) | blocks+BE+menu、`BakeriesMenuType`、`Messages`(payload) | 3 配方（`bottle_yeast`/`cheese_cube`/`fresh_cheese_cube`）、模型/blockstate/loot、lang(`container.fermentation_barrel`?)、贴图已有 |
| 盐田架 | `baysalt_frame/{BaysaltFrameBlock,BaysaltFrameBlockEntity}` | blocks+BE、`RegisterCapabilitiesEvent`(FluidHandler)、`Messages`(sync) | 模型/blockstate、贴图已有、lang、Jade provider |
| 木托盘 | 恢复 `WoodenTrayBlockEntity`、`WoodTrayBlockEntityRender`（1.21.1 重写） | `Entities.WOOD_TRAY_ENTITY` 重新加入、`BakeriesClientHandler` | 模型（1.20.1 blockstate 有 `render_block` 变体） |
| 装饰/杂项 | `TraySconeBlock`、`GlassCabinetDoorTwoBlock`、`CreamPumpkinPieBlock`、`PaperCupBlock`（改写为非 `PileBlock`）、`GarlicFlavoredBaguetteItem`（若需要行为）、`MusicDiscBakingInProgress`（或直接 `Item` + `jukebox_playable` 组件） | blocks+items、`BakeriesSounds` 已有 | 模型/blockstate/loot、`sweet_berries_jam` blender 配方、3+2+1 配方、lang |
| 杂项物品 | `COARSE_SALT`、`SALT_SCRAPER_RAKE`（可能需交互逻辑，1.20.1 `SaltScraperRakeItem` 未见 → 若 1.21.1 也没有对应实现，则按 `Item`+右键盐矿/盐田架逻辑），`RAW_PUMPKIN_PIE` 等 | items | lang、模型、配方 |

> 说明：`SaltScraperRakeItem` 在 1.20.1 类名集合中**不存在**（`salt_scraper_rake` 在 1.20.1 `BakeriesItems` 里是普通 `Item` 或由 `tool` 帮助方法注册），所以 1.21.1 按普通 `Item` 注册即可（贴图已有）。

---

## 8. 一句话总结

1.21.1 缺的不是零碎条目，而是 **8 个系统**（石窑炉、披萨线、蛋糕盒、蛋糕卷、发酵桶、盐田架、木托盘 BE）+ **一批装饰/杂项方块物品** + **3 个配方类型/16 个配方** + **2 个配置项** + **ore_salt 世界生成** + **JEI/Jade/Patchouli 集成与语言/模型数据**。移植时所有 NBT 库存改 DataComponent（`ItemContainerContents` + 少数组件）、所有配方改 `MapCodec/StreamCodec` + `RecipeInput`、所有流体改 `IFluidHandler` + `RegisterCapabilitiesEvent`、所有数据改 DataGen、所有 `forge:` 标签改 `c:`；`ToasterRecipe`/`CoffeeRecipe`/`PlayerKeyAuxiliary`/`FluidTank`/`PileBlock` 不移植（已被 1.21.1 重写替代）。唯一硬冲突是 `paper_cup` 方块与物品同名，需在阶段 1 一并改造为 BlockItem。
