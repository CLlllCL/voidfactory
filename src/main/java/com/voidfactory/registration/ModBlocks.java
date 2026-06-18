package com.voidfactory.registration;

import com.voidfactory.VoidFactory;
import com.voidfactory.blocks.BasicVoidMinerBlock;
import com.voidfactory.blocks.DimensionVoidMinerBlock;
import com.voidfactory.blocks.VoidMinerT1Block;
import com.voidfactory.blocks.VoidMinerT2Block;
import com.voidfactory.blocks.VoidMinerT3Block;
import com.voidfactory.blocks.VoidOrchardT1Block;
import com.voidfactory.blocks.VoidQuarryT1Block;
import com.voidfactory.blocks.VoidTreeFarmT1Block;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 方块注册表（科技向 mod 的核心：机器方块都在这里登记）。
 *
 * <p>1.21.x 推荐使用强类型 {@link DeferredRegister.Blocks}，
 * 其 {@code registerSimpleBlock / registerBlock} 方法返回 {@link DeferredBlock}。</p>
 *
 * <p>添加新机器方块的模板：
 * <pre>{@code
 * public static final DeferredBlock<Block> EXAMPLE_MACHINE =
 *         BLOCKS.registerBlock("example_machine",
 *                 properties -> new ExampleMachineBlock(properties),
 *                 BlockBehaviour.Properties.of()
 *                         .strength(3.5f)
 *                         .sound(SoundType.METAL)
 *                         .noOcclusion());
 * }</pre>
 * 配套的 {@link BlockItem} 通常在 {@link ModItems} 中通过
 * {@code registerSimpleBlockItem("example_machine", EXAMPLE_MACHINE)} 注册。</p>
 */
public class ModBlocks {

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(VoidFactory.MODID);

    /** 基础虚空矿井 —— 第一台可自动化产出原矿的机器。 */
    public static final DeferredBlock<Block> BASIC_VOID_MINER =
            BLOCKS.registerBlock("basic_void_miner",
                    BasicVoidMinerBlock::new,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE));

    /** 虚空矿井（一级）—— 8 秒产 1–2 个，含钻石/绿宝石。 */
    public static final DeferredBlock<Block> VOID_MINER_T1 =
            BLOCKS.registerBlock("void_miner_t1",
                    VoidMinerT1Block::new,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE));

    /** 虚空矿井（二级）—— 6 秒产 1–3 个，含下界石英/萤石粉。 */
    public static final DeferredBlock<Block> VOID_MINER_T2 =
            BLOCKS.registerBlock("void_miner_t2",
                    VoidMinerT2Block::new,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE));

    /** 虚空矿井（三级）—— 4 秒产 1–4 个，含远古残骸。 */
    public static final DeferredBlock<Block> VOID_MINER_T3 =
            BLOCKS.registerBlock("void_miner_t3",
                    VoidMinerT3Block::new,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE));

    /** 维度虚空矿井 —— 2 秒产 1–5 个，产物含全部 c:ores 矿物。 */
    public static final DeferredBlock<Block> DIMENSION_VOID_MINER =
            BLOCKS.registerBlock("dimension_void_miner",
                    DimensionVoidMinerBlock::new,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE));

    /** 虚空树场（一级）—— 8 秒产 1–2 个，产出六种原木 + 苹果 + 橡树树苗。 */
    public static final DeferredBlock<Block> VOID_TREE_FARM_T1 =
            BLOCKS.registerBlock("void_tree_farm_t1",
                    VoidTreeFarmT1Block::new,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE));

    /** 虚空果园（一级）—— 8 秒产 1–2 个，产出苹果/甜浆果/发光浆果/西瓜片/可可豆/紫颂果。 */
    public static final DeferredBlock<Block> VOID_ORCHARD_T1 =
            BLOCKS.registerBlock("void_orchard_t1",
                    VoidOrchardT1Block::new,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE));

    /** 虚空采石场（一级）—— 8 秒产 1–2 个，产出圆石/石头/沙子等基础石材。 */
    public static final DeferredBlock<Block> VOID_QUARRY_T1 =
            BLOCKS.registerBlock("void_quarry_t1",
                    VoidQuarryT1Block::new,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE));

    // ===== 压缩块：未来高级机器的中间合成材料（属性继承自原版对应方块） =====

    /** 压缩铁块 —— 9 个铁块压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_IRON_BLOCK =
            BLOCKS.registerSimpleBlock("compressed_iron_block",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK));

    /** 压缩煤块 —— 9 个煤块压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_COAL_BLOCK =
            BLOCKS.registerSimpleBlock("compressed_coal_block",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.COAL_BLOCK));

    /** 压缩铜块 —— 9 个铜块压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_COPPER_BLOCK =
            BLOCKS.registerSimpleBlock("compressed_copper_block",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK));

    /** 压缩金块 —— 9 个金块压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_GOLD_BLOCK =
            BLOCKS.registerSimpleBlock("compressed_gold_block",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.GOLD_BLOCK));

    /** 压缩钻石块 —— 9 个钻石块压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_DIAMOND_BLOCK =
            BLOCKS.registerSimpleBlock("compressed_diamond_block",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DIAMOND_BLOCK));

    /** 压缩红石块 —— 9 个红石块压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_REDSTONE_BLOCK =
            BLOCKS.registerSimpleBlock("compressed_redstone_block",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.REDSTONE_BLOCK));

    /** 压缩青金石块 —— 9 个青金石块压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_LAPIS_BLOCK =
            BLOCKS.registerSimpleBlock("compressed_lapis_block",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.LAPIS_BLOCK));

    /** 压缩绿宝石块 —— 9 个绿宝石块压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_EMERALD_BLOCK =
            BLOCKS.registerSimpleBlock("compressed_emerald_block",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.EMERALD_BLOCK));

    /** 压缩石英块 —— 9 个石英块压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_QUARTZ_BLOCK =
            BLOCKS.registerSimpleBlock("compressed_quartz_block",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.QUARTZ_BLOCK));

    /** 压缩下界合金块 —— 9 个下界合金块压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_NETHERITE_BLOCK =
            BLOCKS.registerSimpleBlock("compressed_netherite_block",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.NETHERITE_BLOCK));

    /** 压缩萤石块 —— 9 个萤石压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_GLOWSTONE_BLOCK =
            BLOCKS.registerSimpleBlock("compressed_glowstone_block",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.GLOWSTONE));

    // ===== 普通高频合成原料压缩块（9 个原版方块 → 1 个压缩块） =====

    /** 压缩橡木原木 —— 9 个橡木原木压缩而成。原木为柱状方块，需用 RotatedPillarBlock 保留 axis 朝向属性。 */
    public static final DeferredBlock<Block> COMPRESSED_OAK_LOG =
            BLOCKS.registerBlock("compressed_oak_log",
                    RotatedPillarBlock::new,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG));

    /** 压缩云杉原木 —— 9 个云杉原木压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_SPRUCE_LOG =
            BLOCKS.registerBlock("compressed_spruce_log",
                    RotatedPillarBlock::new,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_LOG));

    /** 压缩白桦原木 —— 9 个白桦原木压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_BIRCH_LOG =
            BLOCKS.registerBlock("compressed_birch_log",
                    RotatedPillarBlock::new,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.BIRCH_LOG));

    /** 压缩圆石 —— 9 个圆石压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_COBBLESTONE =
            BLOCKS.registerSimpleBlock("compressed_cobblestone",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.COBBLESTONE));

    /** 压缩石头 —— 9 个石头压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_STONE =
            BLOCKS.registerSimpleBlock("compressed_stone",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.STONE));

    /** 压缩花岗岩 —— 9 个花岗岩压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_GRANITE =
            BLOCKS.registerSimpleBlock("compressed_granite",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.GRANITE));

    /** 压缩闪长岩 —— 9 个闪长岩压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_DIORITE =
            BLOCKS.registerSimpleBlock("compressed_diorite",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DIORITE));

    /** 压缩安山岩 —— 9 个安山岩压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_ANDESITE =
            BLOCKS.registerSimpleBlock("compressed_andesite",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.ANDESITE));

    /** 压缩沙子 —— 9 个沙子压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_SAND =
            BLOCKS.registerSimpleBlock("compressed_sand",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.SAND));

    /** 压缩红沙 —— 9 个红沙压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_RED_SAND =
            BLOCKS.registerSimpleBlock("compressed_red_sand",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.RED_SAND));

    /** 压缩沙砾 —— 9 个沙砾压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_GRAVEL =
            BLOCKS.registerSimpleBlock("compressed_gravel",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.GRAVEL));

    /** 压缩黏土块 —— 9 个黏土块压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_CLAY =
            BLOCKS.registerSimpleBlock("compressed_clay",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.CLAY));

    /** 压缩泥土 —— 9 个泥土压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_DIRT =
            BLOCKS.registerSimpleBlock("compressed_dirt",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT));

    /** 压缩下界岩 —— 9 个下界岩压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_NETHERRACK =
            BLOCKS.registerSimpleBlock("compressed_netherrack",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.NETHERRACK));

    /** 压缩黑曜石 —— 9 个黑曜石压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_OBSIDIAN =
            BLOCKS.registerSimpleBlock("compressed_obsidian",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OBSIDIAN));

    /** 压缩玻璃 —— 9 个玻璃压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_GLASS =
            BLOCKS.registerSimpleBlock("compressed_glass",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS));

    /** 压缩砖块 —— 9 个砖块压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_BRICK_BLOCK =
            BLOCKS.registerSimpleBlock("compressed_brick_block",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS));

    /** 压缩下界砖 —— 9 个下界砖块压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_NETHER_BRICK =
            BLOCKS.registerSimpleBlock("compressed_nether_brick",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.NETHER_BRICKS));

    /** 压缩砂岩 —— 9 个砂岩压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_SANDSTONE =
            BLOCKS.registerSimpleBlock("compressed_sandstone",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.SANDSTONE));

    /** 压缩小麦块 —— 9 个小麦压缩而成。干草块为柱状方块，需用 RotatedPillarBlock 保留 axis 朝向属性。 */
    public static final DeferredBlock<Block> COMPRESSED_WHEAT_BLOCK =
            BLOCKS.registerBlock("compressed_wheat_block",
                    RotatedPillarBlock::new,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.HAY_BLOCK));

    // ===== 稀有原版方块压缩块（9 个原版方块 → 1 个压缩块，需推进进度获取原料） =====

    /** 压缩末地石 —— 9 个末地石压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_END_STONE =
            BLOCKS.registerSimpleBlock("compressed_end_stone",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.END_STONE));

    /** 压缩紫珀块 —— 9 个紫珀块压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_PURPUR_BLOCK =
            BLOCKS.registerSimpleBlock("compressed_purpur_block",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.PURPUR_BLOCK));

    /** 压缩海晶石 —— 9 个海晶石压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_PRISMARINE =
            BLOCKS.registerSimpleBlock("compressed_prismarine",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.PRISMARINE));

    /** 压缩蓝冰 —— 9 个蓝冰压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_BLUE_ICE =
            BLOCKS.registerSimpleBlock("compressed_blue_ice",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.BLUE_ICE));

    /** 压缩深板岩 —— 9 个深板岩压缩而成。 */
    public static final DeferredBlock<Block> COMPRESSED_DEEPSLATE =
            BLOCKS.registerSimpleBlock("compressed_deepslate",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE));

    /** 压缩骨头块 —— 9 个骨头块压缩而成。骨头块为柱状方块，需用 RotatedPillarBlock 保留 axis 朝向属性。 */
    public static final DeferredBlock<Block> COMPRESSED_BONE_BLOCK =
            BLOCKS.registerBlock("compressed_bone_block",
                    RotatedPillarBlock::new,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.BONE_BLOCK));

    // ===== 双重压缩块（9 个一级压缩块 → 1 个双重压缩块，高级合成材料） =====

    /** 双重压缩铁块 —— 9 个压缩铁块二次压缩而成。 */
    public static final DeferredBlock<Block> DOUBLE_COMPRESSED_IRON_BLOCK =
            BLOCKS.registerSimpleBlock("double_compressed_iron_block",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK));

    /** 双重压缩金块 —— 9 个压缩金块二次压缩而成。 */
    public static final DeferredBlock<Block> DOUBLE_COMPRESSED_GOLD_BLOCK =
            BLOCKS.registerSimpleBlock("double_compressed_gold_block",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.GOLD_BLOCK));

    /** 双重压缩钻石块 —— 9 个压缩钻石块二次压缩而成。 */
    public static final DeferredBlock<Block> DOUBLE_COMPRESSED_DIAMOND_BLOCK =
            BLOCKS.registerSimpleBlock("double_compressed_diamond_block",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DIAMOND_BLOCK));

    /** 双重压缩下界合金块 —— 9 个压缩下界合金块二次压缩而成。 */
    public static final DeferredBlock<Block> DOUBLE_COMPRESSED_NETHERITE_BLOCK =
            BLOCKS.registerSimpleBlock("double_compressed_netherite_block",
                    BlockBehaviour.Properties.ofFullCopy(Blocks.NETHERITE_BLOCK));

    /** 由主类在构造时调用，把方块注册表挂到 mod 加载事件总线上。 */
    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }

    private ModBlocks() {
    }
}
