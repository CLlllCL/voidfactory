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
│       │           │   └── entity
│       │           │       └── BasicVoidMinerBlockEntity.java
│       │           ├── client
│       │           │   ├── VoidFactoryClient.java
│       │           │   └── screens
│       │           │       └── BasicVoidMinerScreen.java
│       │           ├── config
│       │           │   └── VoidFactoryConfig.java
│       │           ├── data
│       │           │   └── DataGenerators.java
│       │           ├── menus
│       │           │   └── BasicVoidMinerMenu.java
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
│       │   │       │   └── basic_void_miner.json
│       │   │       ├── lang
│       │   │       │   ├── en_us.json
│       │   │       │   └── zh_cn.json
│       │   │       ├── models
│       │   │       │   ├── block
│       │   │       │   │   └── basic_void_miner.json
│       │   │       │   └── item
│       │   │       │       └── basic_void_miner.json
│       │   │       └── textures
│       │   │           └── block
│       │   │               └── basic_void_miner.png
│       │   └── data
│       │       └── voidfactory
│       │           ├── loot_table
│       │           │   └── blocks
│       │           │       └── basic_void_miner.json
│       │           └── recipe
│       │               └── basic_void_miner.json
│       └── templates
│           └── META-INF
│               └── neoforge.mods.toml
└── agent.md                                 <-- 本文档
```

---

## 九、最后更新时间

2026-06-16
