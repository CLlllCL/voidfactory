# 虚空工厂（Void Factory）Mod 开发记录

> 本文档由 ZCode 助手整理，记录从空白 Mod 框架到第一台机器（基础虚空矿井）的完整流程、工作清单、踩坑与注意事项。
> 项目根目录：`C:\A_Python\mc虚空工厂`
> 目标版本：NeoForge 1.21.1（NeoForge 21.1.233）
> 构建工具：Gradle 9.2.1 + ModDevGradle 2.0.141

---

## 一、项目概述

`虚空工厂` 是一个科技/自动化向的 Minecraft NeoForge 1.21.1 Mod。当前阶段已交付：

1. 可正常加载的空白 Mod 框架。
2. 第一台机器：**基础虚空矿井（Basic Void Miner）**。
3. 可正常产出的生产逻辑与 GUI。
4. 支持漏斗/管道交互的物品处理能力。
5. 生产 JAR：`build/libs/voidfactory-1.0.0.jar`。

---

## 二、阶段 A：空白 Mod 框架搭建（已完成）

### 2.1 已创建的核心文件

| 文件 | 作用 |
|------|------|
| `build.gradle` | ModDevGradle 配置、依赖、资源处理（ReplaceTokens）、仓库镜像 |
| `settings.gradle` | pluginManagement，配置 Aliyun 等镜像 |
| `gradle.properties` | 版本号与 Mod 元数据（mod_id=voidfactory，mod_version=1.0.0 等） |
| `src/main/java/com/voidfactory/VoidFactory.java` | @Mod 主类，注册所有 DeferredRegister |
| `src/main/java/com/voidfactory/client/VoidFactoryClient.java` | 客户端事件订阅（菜单屏幕注册等） |
| `src/main/java/com/voidfactory/config/VoidFactoryConfig.java` | ModConfigSpec 配置 |
| `src/main/java/com/voidfactory/data/DataGenerators.java` | 数据生成入口 |
| `src/main/java/com/voidfactory/registration/*.java` | 各类 DeferredRegister：Blocks/Items/BlockEntities/Menus/CreativeTabs/RecipeTypes/RecipeSerializers/DataComponents |
| `src/main/templates/META-INF/neoforge.mods.toml` | 带 `@...@` 令牌的 Mod 元数据模板 |
| `src/main/resources/assets/voidfactory/lang/zh_cn.json` | 中文本地化 |

### 2.2 关键配置

- **Mod ID**: `voidfactory`
- **Mod Version**: `1.0.0`
- **Minecraft Version**: `1.21.1`
- **NeoForge Version**: `21.1.233`
- **Parchment Mappings**: 用于命名映射
- **Aliyun Mirror**: 用于加速 Gradle 依赖下载
- **BMCLAPI Mirror**: 曾用于预缓存 NeoForge  universal JAR，解决 maven.neoforged.net 超时问题

### 2.3 踩坑与修复

| 问题 | 原因 | 修复方式 |
|------|------|----------|
| Gradle 无法下载 `neoforge-21.1.233-universal.jar`（maven.neoforged.net 超时） | 国际源网络不稳定 | 使用 BMCLAPI 镜像（`bmclapi2.bangbang93.com`）预缓存 |
| Groovy `expand()` 无法解析 `neoforge.mods.toml` 模板 | 模板内容含特殊字符/中文 | 改用 Ant `ReplaceTokens` filter |
| 中文描述乱码 | ReplaceTokens 编码处理不当 | `neoforge.mods.toml` 中保留英文描述；中文显示放到 `zh_cn.json` |
| `@EventBusSubscriber(bus=...)` 弃用警告 | NeoForge 1.21 默认 MOD bus | 移除 `bus` 参数 |

### 2.4 构建产物

- 初始 JAR：`C:\A_Python\mc虚空工厂\build\libs\voidfactory-1.0.0.jar`
- 该 JAR 已成功加载进游戏，无功能内容，仅注册创造模式标签页。

---

## 三、阶段 B：第一台机器——基础虚空矿井（已完成）

### 3.1 需求清单

1. 单方块机器，名称：**基础虚空矿井**。
2. 方块材质复用原版工作台（crafting_table）。
3. 合成配方：中间 1 个粗铁块，周围 8 个粗铜块。
4. 右键打开 GUI：
   - 右侧：27 槽储物空间（原版箱子大小）。
   - 左侧：开始/停止按钮，点击切换工作状态。
5. 工作状态下每 10 秒随机产出：粗铁、粗铜、粗金、红石、青金石，概率平分，存入自身存储空间。
6. 可被漏斗从下方输送物品；可被各大模组物品管道抽取物品。

### 3.2 新增/修改的 Java 文件

#### 3.2.1 `src/main/java/com/voidfactory/blocks/BasicVoidMinerBlock.java`

- 继承 `Block` 并实现 `EntityBlock`。
- 构造器接收 `BlockBehaviour.Properties`。
- 注册时使用 `BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE)` 复用工作台属性。
- 重写 `useWithoutItem`：服务端打开菜单，客户端返回 `sidedSuccess`。
- 重写 `newBlockEntity` 返回 `BasicVoidMinerBlockEntity`。
- 提供 `BlockEntityTicker`，仅服务端 tick。

#### 3.2.2 `src/main/java/com/voidfactory/blocks/entity/BasicVoidMinerBlockEntity.java`

- 继承 `BlockEntity` 并实现 `MenuProvider`。
- 持有 `ItemStackHandler(27)` 作为内部存储。
- 持有 `ContainerData` 用于同步运行状态。
- `running` 布尔值表示工作状态；`progress` tick 计数器。
- `serverTick()`：工作状态下每 200 tick（10 秒）产出一次随机物品。
- `produceItem()`：从 5 种产物中等概率选择，尝试插入空槽或已有同类型槽位。
- `saveAdditional` / `loadAdditional`：持久化存储、运行状态、进度。

#### 3.2.3 `src/main/java/com/voidfactory/menus/BasicVoidMinerMenu.java`

- 继承 `AbstractContainerMenu`。
- 三个构造器：
  - 服务端：`BasicVoidMinerMenu(int, Inventory, BasicVoidMinerBlockEntity)`
  - 私有核心：`BasicVoidMinerMenu(int, Inventory, BasicVoidMinerBlockEntity, ContainerData)`
  - 客户端（NeoForge IContainerFactory）：`BasicVoidMinerMenu(int, Inventory, RegistryFriendlyByteBuf)`，从缓冲区读取 BlockPos。
- 槽位布局：
  - 机器槽位：x=62, y=18 开始，9 列 3 行。
  - 玩家背包：x=17, y=114 开始，9 列 3 行。
  - 玩家快捷栏：x=17, y=172。
- `clickMenuButton(0)`：调用 `blockEntity.toggleRunning()` 切换状态。
- `quickMoveStack`：支持 Shift 点击在机器与玩家背包之间移动物品。

#### 3.2.4 `src/main/java/com/voidfactory/client/screens/BasicVoidMinerScreen.java`

- 继承 `AbstractContainerScreen<BasicVoidMinerMenu>`。
- 面板尺寸：`imageWidth=230`，`imageHeight=214`。
- 标题位置：`(8, 6)`。
- 背包标签位置：`(17, 104)`。
- 按钮：`bounds(leftPos+8, topPos+20, 44, 18)`，显示“开始/停止”。
- `renderBg`：
  - 绘制原版风格浅灰面板与深浅边框。
  - 使用原版精灵图 `container/slot` 为所有槽位绘制背景（1.21 不再自动绘制槽位底框）。
- `render`：每帧更新按钮文本。

### 3.3 注册类修改

#### `ModBlocks.java`

```java
public static final DeferredBlock<Block> BASIC_VOID_MINER =
        BLOCKS.registerBlock("basic_void_miner",
                BasicVoidMinerBlock::new,
                BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE));
```

#### `ModBlockEntities.java`

```java
public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BasicVoidMinerBlockEntity>> BASIC_VOID_MINER =
        BLOCK_ENTITIES.register("basic_void_miner",
                () -> BlockEntityType.Builder.of(BasicVoidMinerBlockEntity::new, ModBlocks.BASIC_VOID_MINER.get()).build(null));

@SubscribeEvent
public static void registerCapabilities(RegisterCapabilitiesEvent event) {
    event.registerBlockEntity(
            Capabilities.ItemHandler.BLOCK,
            BASIC_VOID_MINER.get(),
            (blockEntity, side) -> blockEntity.getItemHandler());
}
```

注意：类上需要加 `@EventBusSubscriber(modid = VoidFactory.MODID)`。

#### `ModItems.java`

```java
public static final DeferredItem<BlockItem> BASIC_VOID_MINER =
        ITEMS.registerSimpleBlockItem("basic_void_miner", ModBlocks.BASIC_VOID_MINER);
```

#### `ModMenus.java`

```java
public static final DeferredHolder<MenuType<?>, MenuType<BasicVoidMinerMenu>> BASIC_VOID_MINER =
        MENUS.register("basic_void_miner", () -> IMenuTypeExtension.create(BasicVoidMinerMenu::new));
```

说明：NeoForge 1.21 中 `DeferredRegister<MenuType<?>>` **没有** `registerMenuType` 方法，需要用 `IMenuTypeExtension.create(IContainerFactory)`。

#### `ModCreativeTabs.java`

在创造标签页 displayItems 中加入：

```java
output.accept(ModItems.BASIC_VOID_MINER.get());
```

#### `VoidFactoryClient.java`

```java
@SubscribeEvent
public static void registerMenuScreens(RegisterMenuScreensEvent event) {
    event.register(ModMenus.BASIC_VOID_MINER.get(), BasicVoidMinerScreen::new);
}
```

### 3.4 新增资源文件

| 文件 | 作用 |
|------|------|
| `assets/voidfactory/blockstates/basic_void_miner.json` | 方块状态，指向自定义模型 |
| `assets/voidfactory/models/block/basic_void_miner.json` | 模型，最初继承 `minecraft:block/crafting_table`；后续改为 `minecraft:block/cube_all` 并使用自定义 32×32 贴图 |
| `assets/voidfactory/models/item/basic_void_miner.json` | 物品模型，继承方块模型 |
| `data/voidfactory/recipe/basic_void_miner.json` | 合成配方：粗铁块中心 + 8 粗铜块围边 |
| `data/voidfactory/loot_table/blocks/basic_void_miner.json` | 方块破坏掉落自身 |
| `assets/voidfactory/lang/zh_cn.json` | 中文本地化 |
| `assets/voidfactory/lang/en_us.json` | 英文本地化 |

### 3.5 关键 NeoForge 1.21.1 API 注意点

1. **方块实体注册**：`DeferredRegister<BlockEntityType<?>>` 没有 `registerBlockEntityType`，需用 `register(name, () -> BlockEntityType.Builder.of(...).build(null))`。
2. **菜单类型注册**：`DeferredRegister<MenuType<?>>` 没有 `registerMenuType`，需用 `IMenuTypeExtension.create(IContainerFactory)`。
3. **客户端菜单工厂**：构造器签名应为 `(int, Inventory, RegistryFriendlyByteBuf)`，而不是旧的 `FriendlyByteBuf`。
4. **打开带额外数据的菜单**：`ServerPlayer#openMenu(MenuProvider, BlockPos)` 是 NeoForge 扩展，会自动写入 BlockPos。
5. **物品能力**：使用 `RegisterCapabilitiesEvent` + `Capabilities.ItemHandler.BLOCK` 注册，而不是在 Block/BlockEntity 中重写 `getCapability`。
6. **槽位背景**：1.21 的 `AbstractContainerScreen.renderSlot` 不再绘制槽位底框，必须在 `renderBg` 中手动用 `container/slot` 精灵图绘制。
7. **按钮点击同步**：在 Screen 中使用 `minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0)`，服务端会回调 `AbstractContainerMenu.clickMenuButton`。

### 3.6 开发中踩坑与修复

| 问题 | 原因 | 修复 |
|------|------|------|
| `ContainerLevelAccess` 找不到 | 包名错误 | 正确包：`net.minecraft.world.inventory.ContainerLevelAccess` |
| `ModBlocks` 缺少 `Block` 导入 | 未 import | 添加 `import net.minecraft.world.level.block.Block` |
| `registerBlock` 参数不匹配 | 构造器无参，但 API 要求 `Function<Properties, Block>` | 让 `BasicVoidMinerBlock` 构造器接收 `BlockBehaviour.Properties` |
| `createTickerHelper` 不存在 | NeoForge 1.21 中 Block 类无此方法 | 直接返回强转后的 `BlockEntityTicker` lambda |
| `ItemStackHandler.insertItem` 参数错误 | 旧版无 slot 参数 | 使用 `insertItem(slot, stack, false)` 并循环寻找空位 |
| `registerMenuType` / `registerBlockEntityType` 不存在 | DeferredRegister 子类 API 与本版本不符 | 改用 `register` + `IMenuTypeExtension.create` / `BlockEntityType.Builder` |
| 槽位背景不显示 | 1.21 渲染逻辑变更 | 在 `renderBg` 中手动绘制 `container/slot` 精灵图 |
| 停止按钮与机器槽位重叠 | 按钮太宽太靠右 | 按钮改为 `(8, 20, 44, 18)` |
| 玩家背包位置偏高 | 槽位 y 坐标设置偏高 | 背包槽 `y=114`，快捷栏 `y=172` |

---

## 阶段 C：为基础虚空矿井应用自定义 32×32 贴图（已完成）

### C.1 需求

用户希望为已交付的 `基础虚空矿井` 方块应用一张 AI 绘制的 1:1 贴图，要求：

1. 不裁切，等比缩放。
2. 最终尺寸为 **32×32**（比标准 16×16 保留更多细节）。
3. 机器 **六面全部使用同一张贴图**。
4. 源图文件名为 `下载.png`，放在项目根目录，由助手自动改名并移动到正确资源目录。

### C.2 处理步骤

1. **定位源图**：`C:\A_Python\mc虚空工厂\下载.png`（尺寸 1254×1254，RGB PNG）。
2. **缩放算法**：使用 Python `Pillow` 的 `Image.NEAREST`（最近邻插值），避免像素 art 风格被模糊。
3. **保存目标路径**：
   ```
   src/main/resources/assets/voidfactory/textures/block/basic_void_miner.png
   ```
4. **更新方块模型**：将 `models/block/basic_void_miner.json` 从继承工作台改为 `cube_all`：
   ```json
   {
     "parent": "minecraft:block/cube_all",
     "textures": {
       "all": "voidfactory:block/basic_void_miner"
     }
   }
   ```
5. **物品模型无需修改**：`models/item/basic_void_miner.json` 继续继承方块模型，自动同步新贴图。
6. **清理临时文件**：删除项目根目录的 `下载.png` 与临时 Python 脚本 `resize_texture.py`。
7. **重新构建验证**：执行 `gradlew build` 成功，新贴图被打包进 JAR。

### C.3 注意事项

- **像素 art 缩放务必用 `NEAREST`**，若用默认双线性/双三次插值，方块边缘会发糊。
- **32×32 属于高清资源包尺寸**，在标准 16×16 纹理包环境下依然能被 Minecraft 正确读取；若后续想回归 16×16，只需把 `resize((32, 32))` 改成 `resize((16, 16))`。
- **原模型继承 `crafting_table`** 时，方块会复用工作台的破坏粒子与部分属性；改为 `cube_all` 后，破坏粒子也会自动使用新贴图。
- 如果未来想做成不同面不同贴图（例如正面带屏幕、侧面金属），应改用 `minecraft:block/orientable` 或 `minecraft:block/cube` 模型，并分别定义 `front`、`side`、`top` 等纹理键。

---

## 阶段 D：为基础虚空矿井添加物品生产信息提示（已完成）

### D.1 需求

为 `基础虚空矿井` 的方块物品添加鼠标悬停提示（tooltip）：当方块物品放在背包或容器中，鼠标移上去时，在方块名称下方用带颜色的规整文字显示：

- **产物**：列出全部可产出物品。
- **生产时间**：默认 10 秒。

### D.2 实现方案

1. **暴露数据**：在 `BasicVoidMinerBlockEntity` 中新增两个静态 getter：
   - `getPossibleOutputs()`：返回 5 种产物物品池。
   - `getBaseIntervalTicks()`：返回基础生产间隔（200 tick）。
2. **监听 tooltip 事件**：在 `VoidFactoryClient` 中订阅 `ItemTooltipEvent`（NeoForge 1.21 位于 `net.neoforged.neoforge.event.entity.player.ItemTooltipEvent`）。
   - 判断物品是否为基础虚空矿井方块物品 `ModItems.BASIC_VOID_MINER`。
   - 在 tooltip 列表的名称行下方插入一个空行与两行生产信息。
3. **颜色与格式**：
   - 标签（`产物：`、`生产时间：`）使用 `GOLD`（金色）。
   - 产物名称使用 `GREEN`（绿色），以 `、` 分隔。
   - 时间数值使用 `AQUA`（青色），单位使用 `GRAY`（灰色）。
4. **本地化**：在 `zh_cn.json` / `en_us.json` 中新增 tooltip 键：
   - `tooltip.voidfactory.basic_void_miner.produces`
   - `tooltip.voidfactory.basic_void_miner.time`
   - `tooltip.voidfactory.basic_void_miner.time.unit`

### D.3 相关代码片段

`BasicVoidMinerBlockEntity.java`：

```java
public static List<Item> getPossibleOutputs() {
    return OUTPUTS;
}

public static int getBaseIntervalTicks() {
    return BASE_INTERVAL;
}
```

`VoidFactoryClient.java`：

```java
@SubscribeEvent
public static void onItemTooltip(ItemTooltipEvent event) {
    ItemStack stack = event.getItemStack();
    if (!stack.is(ModItems.BASIC_VOID_MINER.get())) {
        return;
    }

    List<Component> tooltip = event.getToolTip();
    if (tooltip.isEmpty()) {
        return;
    }

    tooltip.add(1, Component.empty());
    tooltip.add(2, buildProducesLine());
    tooltip.add(3, buildIntervalLine());
}
```

### D.4 注意事项

- `ItemTooltipEvent` 在 NeoForge 1.21 中属于玩家事件，包路径为 `net.neoforged.neoforge.event.entity.player.ItemTooltipEvent`，不再是旧的 `net.neoforged.neoforge.client.event.ItemTooltipEvent`。
- `@EventBusSubscriber` 在 NeoForge 1.21 默认会同时注册到 **mod bus** 与 **game bus**，因此客户端注册事件与 tooltip 事件可以放在同一个类中。
- 物品名称翻译通过 `item.getDescriptionId()` 获取并复用 Minecraft 自带本地化，产物列表会自动随游戏语言变化。

---

## 阶段 E：添加压缩方块（合成中间材料）（已完成）

### E.1 需求

为未来高级机器准备一批中间合成材料——**压缩块**。要求：

1. 一次性新增 11 个压缩块：压缩铁块、压缩煤块、压缩铜块、压缩金块、压缩钻石块、压缩红石块、压缩青金石块、压缩绿宝石块、压缩石英块、压缩下界合金块、压缩萤石块。
2. 每个压缩块均由 **3×3 = 9 个对应的原版方块**合成得到 1 个压缩块。
3. 压缩块的材质**先复用原版对应方块的材质**（不创建新 PNG）。
4. 压缩块的属性（硬度/抗爆/声音/工具要求）继承原版对应方块。

### E.2 实现方案

1. **方块属性继承**：所有压缩块使用 `BlockBehaviour.Properties.ofFullCopy(Blocks.<源方块>)`，这样硬度、挖掘等级、是否需要正确工具才会掉落等属性完全继承原版（例如压缩钻石块会自动要求铁镐才会掉落、压缩下界合金块需要钻石镐才会掉落）。
2. **简单方块注册**：使用 `DeferredRegister.Blocks#registerSimpleBlock`，返回 `DeferredBlock<Block>`，不创建自定义 Block 子类。
3. **物品注册**：在 `ModItems` 中使用 `registerSimpleBlockItem` 配套注册 `BlockItem`。
4. **创造栏**：在 `ModCreativeTabs.MAIN_TAB` 的 `displayItems` 中追加所有压缩块。
5. **模型**：每个方块的 block model 继承 `minecraft:block/cube_all`，纹理 `all` 直接引用 `minecraft:block/<原版纹理>`，无需新 PNG。

### E.3 压缩块清单

| 中文名 | Registry ID | 源原版方块 | 合成（3×3） |
|---|---|---|---|
| 压缩铁块 | `compressed_iron_block` | `iron_block` | 9× 铁块 |
| 压缩煤块 | `compressed_coal_block` | `coal_block` | 9× 煤块 |
| 压缩铜块 | `compressed_copper_block` | `copper_block` | 9× 铜块 |
| 压缩金块 | `compressed_gold_block` | `gold_block` | 9× 金块 |
| 压缩钻石块 | `compressed_diamond_block` | `diamond_block` | 9× 钻石块 |
| 压缩红石块 | `compressed_redstone_block` | `redstone_block` | 9× 红石块 |
| 压缩青金石块 | `compressed_lapis_block` | `lapis_block` | 9× 青金石块 |
| 压缩绿宝石块 | `compressed_emerald_block` | `emerald_block` | 9× 绿宝石块 |
| 压缩石英块 | `compressed_quartz_block` | `quartz_block` | 9× 石英块 |
| 压缩下界合金块 | `compressed_netherite_block` | `netherite_block` | 9× 下界合金块 |
| 压缩萤石块 | `compressed_glowstone_block` | `glowstone` | 9× 萤石 |

### E.4 资源/数据文件（每个压缩块一套）

对每个压缩块 `<id>`（共 11 个），均创建：

- `assets/voidfactory/blockstates/<id>.json` — 单 variant 指向 block 模型。
- `assets/voidfactory/models/block/<id>.json` — `parent: minecraft:block/cube_all`，`textures.all = minecraft:block/<源纹理>`。
- `assets/voidfactory/models/item/<id>.json` — `parent: voidfactory:block/<id>`。
- `data/voidfactory/recipe/<id>.json` — shaped 3×3，单一 key 指向原版方块，result count=1。
- `data/voidfactory/loot_table/blocks/<id>.json` — 破坏掉落自身。

语言文件 `zh_cn.json` / `en_us.json` 各新增 11 条 `block.voidfactory.<id>` 翻译。

### E.5 注意事项

- **1.21.1 数据包目录为单数**：`data/<modid>/recipe/`（非 `recipes/`）、`data/<modid>/loot_table/`（非 `loot_tables/`），与现有 `basic_void_miner` 保持一致。
- **`ofFullCopy` 会完整继承原版属性**，包括 `requiresCorrectToolForDrops()`，因此高级矿物压缩块（钻石、下界合金）天然要求对应等级镐子才会掉落。
- **纹理复用而非复制**：block model 直接引用 `minecraft:block/xxx` 路径，不向 `assets/voidfactory/textures/` 添加任何新文件。
- **仅做压缩方向（9→1）合成**，未添加解压（1→9）配方；后续如需解压可补充 shapeless 配方。
- 未来若需将压缩块用于高级机器合成，只需在对应机器的 recipe JSON 中引用 `voidfactory:compressed_xxx` 即可。

---


## 阶段 F：添加分级虚空矿井（已完成）

### F.1 需求

1. 为基础虚空矿井产物添加煤炭。
2. 新增 4 台虚空矿井机器，全部复用基础虚空矿井贴图，UI / 格式 / 功能与基础虚空矿井保持一致：
   - **虚空矿井（一级）**：`void_miner_t1`
   - **虚空矿井（二级）**：`void_miner_t2`
   - **虚空矿井（三级）**：`void_miner_t3`
   - **维度虚空矿井**：`dimension_void_miner`
3. 采用**逐层拷贝架构**：每台机器拥有独立的 Block / BlockEntity / Menu / Screen 类，不抽象为泛型。

### F.2 参数设计

| Registry ID | 中文名 | 基础间隔 | 单次产出数量 | 产物池 |
|---|---|---|---|---|
| `basic_void_miner` | 基础虚空矿井 | 10 秒（200 tick） | 1 | 粗铁、粗铜、粗金、红石、青金石、煤炭 |
| `void_miner_t1` | 虚空矿井（一级） | 8 秒（160 tick） | 1–2 | 基础 + 钻石、绿宝石 |
| `void_miner_t2` | 虚空矿井（二级） | 6 秒（120 tick） | 1–3 | 一级 + 下界石英、萤石粉 |
| `void_miner_t3` | 虚空矿井（三级） | 4 秒（80 tick） | 1–4 | 二级 + 远古残骸 |
| `dimension_void_miner` | 维度虚空矿井 | 2 秒（40 tick） | 1–5 | 动态 `c:raw_materials` 粗矿 + `c:dusts` 矿粉 + 固定直接掉落物（空则回退到原版粗矿+直接掉落物） |

### F.3 关键实现

1. **修改基础矿井**：在 `BasicVoidMinerBlockEntity.OUTPUTS` 中追加 `Items.COAL`。
2. **新增 Block 类**：
   - `VoidMinerT1Block` / `VoidMinerT2Block` / `VoidMinerT3Block` / `DimensionVoidMinerBlock`
   - 均继承 `Block` + `EntityBlock`，代码逻辑与 `BasicVoidMinerBlock` 保持一致。
3. **新增 BlockEntity 类**：
   - `VoidMinerT1BlockEntity` / `VoidMinerT2BlockEntity` / `VoidMinerT3BlockEntity` / `DimensionVoidMinerBlockEntity`
   - 持有 27 槽 `ItemStackHandler`、运行状态与进度，使用 `BASE_INTERVAL` 与 `MAX_COUNT` 控制速度与产量。
   - 产出逻辑为 `1 + level.random.nextInt(MAX_COUNT)`，并尝试插入内部存储。
4. **新增 Menu / Screen 类**：
   - `VoidMinerT1Menu` / ... / `DimensionVoidMinerMenu`
   - `VoidMinerT1Screen` / ... / `DimensionVoidMinerScreen`
   - 布局、尺寸、按钮位置与基础矿井完全一致。
5. **注册类更新**：
   - `ModBlocks`、`ModItems`、`ModBlockEntities`、`ModMenus`、`ModCreativeTabs`、`VoidFactoryClient` 均注册 4 台新机器。
6. **资源文件**：
   - 4 台新机器的 `blockstates` / `models/block` / `models/item` 全部指向 `voidfactory:block/basic_void_miner`，复用同一张贴图。
   - 每个 ID 均配置 `data/voidfactory/recipe/<id>.json` 与 `data/voidfactory/loot_table/blocks/<id>.json`。
7. **本地化**：
   - `zh_cn.json` / `en_us.json` 新增 `block.voidfactory.<id>`、`container.voidfactory.<id>`、`tooltip.voidfactory.<id>.produces/.time/.time.unit`。
   - 维度矿井 tooltip 使用 `tooltip.voidfactory.dimension_void_miner.produces_all` 概要显示，避免在大型整合包中列出数百种矿石。

### F.4 维度矿井动态产物池

- 使用 NeoForge 通用标签组合产出池：
  - `c:raw_materials`：绝大多数模组添加的粗矿（粗铁、粗铜、粗金、粗锇等）。
  - `c:dusts`：绝大多数模组添加的矿粉（铁粉、金粉等）。
  - 固定直接掉落物：红石粉、青金石、煤炭、钻石、绿宝石、石英、萤石粉、远古残骸。
  ```java
  public static final TagKey<Item> RAW_MATERIALS_TAG =
          TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "raw_materials"));
  public static final TagKey<Item> DUSTS_TAG =
          TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "dusts"));
  ```
- 服务端每次产出时通过 `level.registryAccess().lookupOrThrow(Registries.ITEM).getTag(...)` 解析当前世界注册表，将两个标签与固定掉落物合并并去重，保证整合包矿物变动即时反映。
- 若标签为空，回退到“原版粗矿 + 固定直接掉落物”。

### F.5 注意事项

- **逐层拷贝而非泛型抽象**是应用户明确要求的实现方式；优点是便于理解、每台机器可独立调整，缺点是重复代码较多。
- 维度矿井 tooltip 不列出具体矿石，防止在大型整合包中 tooltip 过长。
- 语言文件需要为每台机器单独配置 `tooltip.<id>.produces` / `.time` / `.time.unit`。
- 贴图复用通过模型 JSON 直接指向 `voidfactory:block/basic_void_miner`，无需复制 PNG。

### F.6 新增/修改的主要文件

Java 源码：
- `src/main/java/com/voidfactory/blocks/entity/BasicVoidMinerBlockEntity.java`（修改：添加煤炭）
- `src/main/java/com/voidfactory/blocks/VoidMinerT1Block.java`
- `src/main/java/com/voidfactory/blocks/VoidMinerT2Block.java`
- `src/main/java/com/voidfactory/blocks/VoidMinerT3Block.java`
- `src/main/java/com/voidfactory/blocks/DimensionVoidMinerBlock.java`
- `src/main/java/com/voidfactory/blocks/entity/VoidMinerT1BlockEntity.java`
- `src/main/java/com/voidfactory/blocks/entity/VoidMinerT2BlockEntity.java`
- `src/main/java/com/voidfactory/blocks/entity/VoidMinerT3BlockEntity.java`
- `src/main/java/com/voidfactory/blocks/entity/DimensionVoidMinerBlockEntity.java`
- `src/main/java/com/voidfactory/menus/VoidMinerT1Menu.java`
- `src/main/java/com/voidfactory/menus/VoidMinerT2Menu.java`
- `src/main/java/com/voidfactory/menus/VoidMinerT3Menu.java`
- `src/main/java/com/voidfactory/menus/DimensionVoidMinerMenu.java`
- `src/main/java/com/voidfactory/client/screens/VoidMinerT1Screen.java`
- `src/main/java/com/voidfactory/client/screens/VoidMinerT2Screen.java`
- `src/main/java/com/voidfactory/client/screens/VoidMinerT3Screen.java`
- `src/main/java/com/voidfactory/client/screens/DimensionVoidMinerScreen.java`
- `src/main/java/com/voidfactory/registration/ModBlocks.java`（修改）
- `src/main/java/com/voidfactory/registration/ModItems.java`（修改）
- `src/main/java/com/voidfactory/registration/ModBlockEntities.java`（修改）
- `src/main/java/com/voidfactory/registration/ModMenus.java`（修改）
- `src/main/java/com/voidfactory/registration/ModCreativeTabs.java`（修改）
- `src/main/java/com/voidfactory/client/VoidFactoryClient.java`（修改）

资源与数据文件（每个新机器各一套）：
- `assets/voidfactory/blockstates/void_miner_t1.json` 等
- `assets/voidfactory/models/block/void_miner_t1.json` 等
- `assets/voidfactory/models/item/void_miner_t1.json` 等
- `data/voidfactory/recipe/void_miner_t1.json` 等
- `data/voidfactory/loot_table/blocks/void_miner_t1.json` 等
- `assets/voidfactory/lang/zh_cn.json`（修改）
- `assets/voidfactory/lang/en_us.json`（修改）

---

## 阶段 G：新增虚空树场 / 虚空果园 / 虚空采石场（一级）（已完成）

### G.1 需求

在矿井系列之外，扩展三类不同主题的虚空产出机器，全部为**一级**，复用 `void_miner_t1` 的代码骨架（逐层拷贝架构）：

1. **虚空树场（一级）**：`void_tree_farm_t1` —— 产出原木与树木副产品。
2. **虚空果园（一级）**：`void_orchard_t1` —— 产出各类果实。
3. **虚空采石场（一级）**：`void_quarry_t1` —— 产出基础石材类建材。

三台机器的 GUI / 布局 / 按钮位置 / 27 槽存储 / 开始-停止逻辑全部与基础虚空矿井一致。

### G.2 参数与产物池设计

| Registry ID | 中文名 | 基础间隔 | 单次产出 | 产物池 |
|---|---|---|---|---|
| `void_tree_farm_t1` | 虚空树场（一级） | 8 秒（160 tick） | 1–2 | 橡木原木、白桦原木、云杉原木、丛林原木、金合欢原木、深色橡木原木、苹果、橡树树苗 |
| `void_orchard_t1` | 虚空果园（一级） | 8 秒（160 tick） | 1–2 | 苹果、甜浆果、发光浆果、西瓜片、可可豆、紫颂果 |
| `void_quarry_t1` | 虚空采石场（一级） | 8 秒（160 tick） | 1–2 | 圆石、石头、沙子、沙砾、安山岩、花岗岩、闪长岩、砂岩 |

三台机器参数对齐 `void_miner_t1`：`BASE_INTERVAL = 160`、`MAX_COUNT = 2`、27 槽 `ItemStackHandler`、`PRODUCTION_RATE` 配置倍率生效。

### G.3 贴图处理

三台机器**物理复制** `basic_void_miner.png` 为各自命名的 PNG（而非模型 JSON 统一引用 basic_void_miner），这样将来替换贴图只需覆盖对应 PNG，无需改代码或模型：

- `assets/voidfactory/textures/block/void_tree_farm_t1.png`
- `assets/voidfactory/textures/block/void_orchard_t1.png`
- `assets/voidfactory/textures/block/void_quarry_t1.png`

每个 block model JSON 的 `textures.all` 指向各自的 `voidfactory:block/<id>`。

### G.4 合成配方

三台机器均以**基础虚空矿井**为中心，外围 ×8 为主题材料（与 void_miner_t1 升级链一致的"基础机器 + 8 主题材料"模式）：

| 机器 | 中心 | 外围 ×8 |
|---|---|---|
| 虚空树场 | `basic_void_miner` | `minecraft:oak_log` |
| 虚空果园 | `basic_void_miner` | `minecraft:wheat` |
| 虚空采石场 | `basic_void_miner` | `minecraft:cobblestone` |

### G.5 关键实现

1. **逐层拷贝 `void_miner_t1` 四件套**：每台机器独立的 Block / BlockEntity / Menu / Screen 类，仅替换类名、Registry ID、OUTPUTS 产物池与本地化键。
2. **BlockEntity**：`OUTPUTS` 改为对应主题的 `Items.XXX` 列表；`super(ModBlockEntities.VOID_TREE_FARM_T1.get(), ...)` 指向各自注册项；`getDisplayName()` 用各自 `container.voidfactory.<id>`；`serverTick` / `produceItem` / `toggleRunning` / `getPossibleOutputs` / `getBaseIntervalTicks` / NBT 存读 与 T1 完全一致。
3. **注册类更新**：`ModBlocks` / `ModItems` / `ModBlockEntities`（含 capability）/ `ModMenus` / `ModCreativeTabs` / `VoidFactoryClient`（菜单屏幕注册 + tooltip 分支）各加 3 行。
4. **资源文件**：每台各一套 `blockstates` / `models/block` / `models/item`（`cube_all` 指向各自贴图）/ `recipe` / `loot_table`。
5. **本地化**：`zh_cn.json` / `en_us.json` 各新增 15 条（每台 5 条：`block.` / `container.` / `tooltip.<id>.produces` / `.time` / `.time.unit`）。

### G.6 新增/修改的主要文件

Java 源码（新增 12 个）：
- `src/main/java/com/voidfactory/blocks/VoidTreeFarmT1Block.java`
- `src/main/java/com/voidfactory/blocks/VoidOrchardT1Block.java`
- `src/main/java/com/voidfactory/blocks/VoidQuarryT1Block.java`
- `src/main/java/com/voidfactory/blocks/entity/VoidTreeFarmT1BlockEntity.java`
- `src/main/java/com/voidfactory/blocks/entity/VoidOrchardT1BlockEntity.java`
- `src/main/java/com/voidfactory/blocks/entity/VoidQuarryT1BlockEntity.java`
- `src/main/java/com/voidfactory/menus/VoidTreeFarmT1Menu.java`
- `src/main/java/com/voidfactory/menus/VoidOrchardT1Menu.java`
- `src/main/java/com/voidfactory/menus/VoidQuarryT1Menu.java`
- `src/main/java/com/voidfactory/client/screens/VoidTreeFarmT1Screen.java`
- `src/main/java/com/voidfactory/client/screens/VoidOrchardT1Screen.java`
- `src/main/java/com/voidfactory/client/screens/VoidQuarryT1Screen.java`

注册类（修改 6 个）：
- `src/main/java/com/voidfactory/registration/ModBlocks.java`
- `src/main/java/com/voidfactory/registration/ModItems.java`
- `src/main/java/com/voidfactory/registration/ModBlockEntities.java`
- `src/main/java/com/voidfactory/registration/ModMenus.java`
- `src/main/java/com/voidfactory/registration/ModCreativeTabs.java`
- `src/main/java/com/voidfactory/client/VoidFactoryClient.java`

资源与数据文件（每台各一套，共 15 JSON + 3 PNG）：
- `assets/voidfactory/blockstates/void_tree_farm_t1.json` 等
- `assets/voidfactory/models/block/void_tree_farm_t1.json` 等
- `assets/voidfactory/models/item/void_tree_farm_t1.json` 等
- `assets/voidfactory/textures/block/void_tree_farm_t1.png` 等（复制自 basic_void_miner.png）
- `data/voidfactory/recipe/void_tree_farm_t1.json` 等
- `data/voidfactory/loot_table/blocks/void_tree_farm_t1.json` 等
- `assets/voidfactory/lang/zh_cn.json`（修改）
- `assets/voidfactory/lang/en_us.json`（修改）

### G.7 注意事项

- 与阶段 F 保持一致的「逐层拷贝而非泛型抽象」实现方式，每台机器可独立调整产物池与速度。
- 贴图采用**物理复制**而非模型引用复用，方便后续单独换皮。
- 三台机器仍复用 `basic_void_miner` 的 GUI 面板与按钮（灰色面板 + 开始/停止），未做主题化美术。
- tooltip 通过 `buildProducesLine` / `buildIntervalLine` 自动列出全部产物与 8 秒生产时间。

---

## 四、构建与验证

### 4.1 构建命令

在项目根目录执行：

```cmd
cd /d C:\A_Python\mc虚空工厂
gradlew build --no-daemon --console=plain
```

### 4.2 最终产物

- **生产 JAR**: `C:\A_Python\mc虚空工厂\build\libs\voidfactory-1.0.0.jar`
- 该 JAR 可直接放入 Minecraft 客户端/服务端的 `mods` 文件夹。

### 4.3 JAR 内容验证

使用 `jar tf build/libs/voidfactory-1.0.0.jar` 可确认包含：

- `com/voidfactory/blocks/BasicVoidMinerBlock.class`
- `com/voidfactory/blocks/entity/BasicVoidMinerBlockEntity.class`
- `com/voidfactory/menus/BasicVoidMinerMenu.class`
- `com/voidfactory/client/screens/BasicVoidMinerScreen.class`
- `assets/voidfactory/blockstates/basic_void_miner.json`
- `assets/voidfactory/models/block/basic_void_miner.json`
- `assets/voidfactory/models/item/basic_void_miner.json`
- `assets/voidfactory/textures/block/basic_void_miner.png`
- `data/voidfactory/recipe/basic_void_miner.json`
- `data/voidfactory/loot_table/blocks/basic_void_miner.json`
- `assets/voidfactory/lang/zh_cn.json`
- `assets/voidfactory/lang/en_us.json`

---

## 五、当前功能验证结果

- [x] Mod 可正常加载。
- [x] 基础虚空矿井出现在创造模式标签页“虚空工厂”。
- [x] 合成配方可用（粗铁块中心 + 8 粗铜块）。
- [x] 右键打开 GUI。
- [x] GUI 显示 27 槽机器储物空间和开始/停止按钮。
- [x] 点击按钮可切换工作状态。
- [x] 工作状态下每 10 秒随机产出 5 种物品之一。
- [x] 产物自动存入机器存储空间。
- [x] 槽位背景正常显示。
- [x] 玩家背包/快捷栏正常显示且位置合理。
- [x] 漏斗可从下方输入物品。
- [x] 外部物品管道可抽取物品（通过 `Capabilities.ItemHandler.BLOCK`）。
- [x] 基础虚空矿井使用自定义 32×32 贴图，六面一致显示。
- [x] 方块物品悬停提示显示全部产物与生产时间。
- [x] 11 个压缩块（铁/煤/铜/金/钻石/红石/青金石/绿宝石/石英/下界合金/萤石）均可通过 9 个原版方块合成。
- [x] 基础虚空矿井产物包含煤炭。
- [x] 虚空矿井（一级/二级/三级）与维度虚空矿井出现在创造模式标签页。
- [x] 新矿井合成配方可用。
- [x] 新矿井 GUI 正常打开、开始/停止按钮可控。
- [x] 新矿井按各自间隔产出，数量符合设计。
- [x] 维度矿井动态读取 `c:ores` 标签（空则回退到三级池）。
- [x] 新矿井 tooltip 显示产物/时间；维度矿井显示概要。
- [x] 压缩块出现在创造模式标签页“虚空工厂”。
- [x] 压缩块复用原版对应方块的材质与属性。

---

## 六、未来扩展建议（待办）

以下为可选后续方向，尚未实施：

1. **添加机器工作粒子效果或音效**。
2. **为机器添加不同工作状态的光效/模型变化**。
3. **实现更复杂的机器**：如虚空粉碎机、虚空熔炉、虚空合成台等。
4. **添加自定义配方类型与数据生成（Datagen）**，替代静态 JSON。
5. **添加能量系统（FE/RF）**，使机器需要能量才能工作。
6. **实现升级模块**：提升产出速度、增加产物种类、扩大存储。
7. **添加 JEI/REI 兼容**显示合成配方。
8. **优化 GUI 美术**：绘制专用纹理而非纯灰色面板（方块贴图已完成，GUI 面板仍可进一步美化）。
9. **添加配置文件**：允许调整生产间隔、产物概率等。
10. **添加进度/成就系统**。

---

## 七、注意事项

1. **不要直接覆盖 `build/libs/voidfactory-1.0.0.jar` 除非已备份**，该文件是最终交付物。
2. **修改注册类或方块/物品 ID 后**，旧的存档中已放置的方块/物品可能会丢失或变成紫黑错误块。
3. **NeoForge 1.21 API 与 1.20.x 差异较大**：菜单、能力、方块实体注册方式均不同，复制旧代码时需对照本文档修正。
4. **中文源代码文件使用 UTF-8 编码**，已在 `build.gradle` 中配置 `compileJava.options.encoding = 'UTF-8'`。
5. **网络问题**：若 Gradle 下载依赖超时，可检查 `gradle.properties` 和 `settings.gradle` 中的镜像配置，或手动使用 BMCLAPI 等国内镜像预缓存。
6. **调试用命令**：
   - `gradlew build`：完整构建。
   - `gradlew runClient`：启动客户端调试（如配置）。
   - `jar tf build/libs/voidfactory-1.0.0.jar`：查看 JAR 内容。

---

## 八、文件目录速查

```
C:\A_Python\mc虚空工厂
├── build.gradle
├── settings.gradle
├── gradle.properties
├── build
│   └── libs
│       └── voidfactory-1.0.0.jar          <-- 最终 JAR
├── src
│   └── main
│       ├── java
│       │   └── com
│       │       └── voidfactory
│       │           ├── VoidFactory.java
│       │           ├── blocks
│       │           │   ├── BasicVoidMinerBlock.java
│       │           │   ├── VoidMinerT1Block.java
│       │           │   ├── VoidMinerT2Block.java
│       │           │   ├── VoidMinerT3Block.java
│       │           │   ├── DimensionVoidMinerBlock.java
│       │           │   ├── VoidTreeFarmT1Block.java
│       │           │   ├── VoidOrchardT1Block.java
│       │           │   ├── VoidQuarryT1Block.java
│       │           │   └── entity
│       │           │       ├── BasicVoidMinerBlockEntity.java
│       │           │       ├── VoidMinerT1BlockEntity.java
│       │           │       ├── VoidMinerT2BlockEntity.java
│       │           │       ├── VoidMinerT3BlockEntity.java
│       │           │       ├── DimensionVoidMinerBlockEntity.java
│       │           │       ├── VoidTreeFarmT1BlockEntity.java
│       │           │       ├── VoidOrchardT1BlockEntity.java
│       │           │       └── VoidQuarryT1BlockEntity.java
│       │           ├── client
│       │           │   ├── VoidFactoryClient.java
│       │           │   └── screens
│       │           │       ├── BasicVoidMinerScreen.java
│       │           │       ├── VoidMinerT1Screen.java
│       │           │       ├── VoidMinerT2Screen.java
│       │           │       ├── VoidMinerT3Screen.java
│       │           │       ├── DimensionVoidMinerScreen.java
│       │           │       ├── VoidTreeFarmT1Screen.java
│       │           │       ├── VoidOrchardT1Screen.java
│       │           │       └── VoidQuarryT1Screen.java
│       │           ├── config
│       │           │   └── VoidFactoryConfig.java
│       │           ├── data
│       │           │   └── DataGenerators.java
│       │           ├── menus
│       │           │   ├── BasicVoidMinerMenu.java
│       │           │   ├── VoidMinerT1Menu.java
│       │           │   ├── VoidMinerT2Menu.java
│       │           │   ├── VoidMinerT3Menu.java
│       │           │   ├── DimensionVoidMinerMenu.java
│       │           │   ├── VoidTreeFarmT1Menu.java
│       │           │   ├── VoidOrchardT1Menu.java
│       │           │   └── VoidQuarryT1Menu.java
│       │           └── registration
│       │               ├── ModBlocks.java
│       │               ├── ModBlockEntities.java
│       │               ├── ModCreativeTabs.java
│       │               ├── ModDataComponents.java
│       │               ├── ModItems.java
│       │               ├── ModMenus.java
│       │               ├── ModRecipeSerializers.java
│       │               └── ModRecipeTypes.java
│       ├── resources
│       │   ├── assets
│       │   │   └── voidfactory
│       │   │       ├── blockstates
│       │   │       │   ├── basic_void_miner.json
│       │   │       │   ├── void_miner_t1.json
│       │   │       │   ├── void_miner_t2.json
│       │   │       │   ├── void_miner_t3.json
│       │   │       │   ├── dimension_void_miner.json
│       │   │       │   ├── void_tree_farm_t1.json
│       │   │       │   ├── void_orchard_t1.json
│       │   │       │   └── void_quarry_t1.json
│       │   │       ├── lang
│       │   │       │   ├── en_us.json
│       │   │       │   └── zh_cn.json
│       │   │       ├── models
│       │   │       │   ├── block
│       │   │       │   │   ├── basic_void_miner.json
│       │   │       │   │   ├── void_miner_t1.json
│       │   │       │   │   ├── void_miner_t2.json
│       │   │       │   │   ├── void_miner_t3.json
│       │   │       │   │   ├── dimension_void_miner.json
│       │   │       │   │   ├── void_tree_farm_t1.json
│       │   │       │   │   ├── void_orchard_t1.json
│       │   │       │   │   └── void_quarry_t1.json
│       │   │       │   └── item
│       │   │       │       ├── basic_void_miner.json
│       │   │       │       ├── void_miner_t1.json
│       │   │       │       ├── void_miner_t2.json
│       │   │       │       ├── void_miner_t3.json
│       │   │       │       ├── dimension_void_miner.json
│       │   │       │       ├── void_tree_farm_t1.json
│       │   │       │       ├── void_orchard_t1.json
│       │   │       │       └── void_quarry_t1.json
│       │   │       └── textures
│       │   │           └── block
│       │   │               ├── basic_void_miner.png
│       │   │               ├── void_tree_farm_t1.png
│       │   │               ├── void_orchard_t1.png
│       │   │               └── void_quarry_t1.png
│       │   └── data
│       │       └── voidfactory
│       │           ├── loot_table
│       │           │   └── blocks
│       │           │       ├── basic_void_miner.json
│       │           │       ├── void_miner_t1.json
│       │           │       ├── void_miner_t2.json
│       │           │       ├── void_miner_t3.json
│       │           │       ├── dimension_void_miner.json
│       │           │       ├── void_tree_farm_t1.json
│       │           │       ├── void_orchard_t1.json
│       │           │       └── void_quarry_t1.json
│       │           └── recipe
│       │               ├── basic_void_miner.json
│       │               ├── void_miner_t1.json
│       │               ├── void_miner_t2.json
│       │               ├── void_miner_t3.json
│       │               ├── dimension_void_miner.json
│       │               ├── void_tree_farm_t1.json
│       │               ├── void_orchard_t1.json
│       │               └── void_quarry_t1.json
│       └── templates
│           └── META-INF
│               └── neoforge.mods.toml
└── agent.md                                 <-- 本文档
```

---

## 九、最后更新时间

2026-06-17
