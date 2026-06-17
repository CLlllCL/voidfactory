package com.voidfactory.registration;

import com.voidfactory.VoidFactory;
import net.minecraft.world.item.BlockItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 物品注册表。
 *
 * <p>使用强类型 {@link DeferredRegister.Items}，{@code registerSimpleItem} 返回
 * {@link DeferredItem}。</p>
 *
 * <p>添加新物品的模板：
 * <pre>{@code
 * public static final DeferredItem<Item> RAW_VOID =
 *         ITEMS.registerItem("raw_void",
 *                 properties -> new Item(properties),
 *                 new Item.Properties());
 * }</pre>
 *
 * <p>为已注册的方块添加对应 BlockItem：
 * <pre>{@code
 * public static final DeferredItem<BlockItem> EXAMPLE_MACHINE_ITEM =
 *         ITEMS.registerSimpleBlockItem("example_machine", ModBlocks.EXAMPLE_MACHINE);
 * }</pre></p>
 */
public class ModItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(VoidFactory.MODID);

    /** 基础虚空矿井的方块物品。 */
    public static final DeferredItem<BlockItem> BASIC_VOID_MINER =
            ITEMS.registerSimpleBlockItem("basic_void_miner", ModBlocks.BASIC_VOID_MINER);

    /** 虚空矿井（一级）的方块物品。 */
    public static final DeferredItem<BlockItem> VOID_MINER_T1 =
            ITEMS.registerSimpleBlockItem("void_miner_t1", ModBlocks.VOID_MINER_T1);

    /** 虚空矿井（二级）的方块物品。 */
    public static final DeferredItem<BlockItem> VOID_MINER_T2 =
            ITEMS.registerSimpleBlockItem("void_miner_t2", ModBlocks.VOID_MINER_T2);

    /** 虚空矿井（三级）的方块物品。 */
    public static final DeferredItem<BlockItem> VOID_MINER_T3 =
            ITEMS.registerSimpleBlockItem("void_miner_t3", ModBlocks.VOID_MINER_T3);

    /** 维度虚空矿井的方块物品。 */
    public static final DeferredItem<BlockItem> DIMENSION_VOID_MINER =
            ITEMS.registerSimpleBlockItem("dimension_void_miner", ModBlocks.DIMENSION_VOID_MINER);

    /** 虚空树场（一级）的方块物品。 */
    public static final DeferredItem<BlockItem> VOID_TREE_FARM_T1 =
            ITEMS.registerSimpleBlockItem("void_tree_farm_t1", ModBlocks.VOID_TREE_FARM_T1);

    /** 虚空果园（一级）的方块物品。 */
    public static final DeferredItem<BlockItem> VOID_ORCHARD_T1 =
            ITEMS.registerSimpleBlockItem("void_orchard_t1", ModBlocks.VOID_ORCHARD_T1);

    /** 虚空采石场（一级）的方块物品。 */
    public static final DeferredItem<BlockItem> VOID_QUARRY_T1 =
            ITEMS.registerSimpleBlockItem("void_quarry_t1", ModBlocks.VOID_QUARRY_T1);

    // ===== 压缩块的对应物品（BlockItem） =====

    public static final DeferredItem<BlockItem> COMPRESSED_IRON_BLOCK =
            ITEMS.registerSimpleBlockItem("compressed_iron_block", ModBlocks.COMPRESSED_IRON_BLOCK);

    public static final DeferredItem<BlockItem> COMPRESSED_COAL_BLOCK =
            ITEMS.registerSimpleBlockItem("compressed_coal_block", ModBlocks.COMPRESSED_COAL_BLOCK);

    public static final DeferredItem<BlockItem> COMPRESSED_COPPER_BLOCK =
            ITEMS.registerSimpleBlockItem("compressed_copper_block", ModBlocks.COMPRESSED_COPPER_BLOCK);

    public static final DeferredItem<BlockItem> COMPRESSED_GOLD_BLOCK =
            ITEMS.registerSimpleBlockItem("compressed_gold_block", ModBlocks.COMPRESSED_GOLD_BLOCK);

    public static final DeferredItem<BlockItem> COMPRESSED_DIAMOND_BLOCK =
            ITEMS.registerSimpleBlockItem("compressed_diamond_block", ModBlocks.COMPRESSED_DIAMOND_BLOCK);

    public static final DeferredItem<BlockItem> COMPRESSED_REDSTONE_BLOCK =
            ITEMS.registerSimpleBlockItem("compressed_redstone_block", ModBlocks.COMPRESSED_REDSTONE_BLOCK);

    public static final DeferredItem<BlockItem> COMPRESSED_LAPIS_BLOCK =
            ITEMS.registerSimpleBlockItem("compressed_lapis_block", ModBlocks.COMPRESSED_LAPIS_BLOCK);

    public static final DeferredItem<BlockItem> COMPRESSED_EMERALD_BLOCK =
            ITEMS.registerSimpleBlockItem("compressed_emerald_block", ModBlocks.COMPRESSED_EMERALD_BLOCK);

    public static final DeferredItem<BlockItem> COMPRESSED_QUARTZ_BLOCK =
            ITEMS.registerSimpleBlockItem("compressed_quartz_block", ModBlocks.COMPRESSED_QUARTZ_BLOCK);

    public static final DeferredItem<BlockItem> COMPRESSED_NETHERITE_BLOCK =
            ITEMS.registerSimpleBlockItem("compressed_netherite_block", ModBlocks.COMPRESSED_NETHERITE_BLOCK);

    public static final DeferredItem<BlockItem> COMPRESSED_GLOWSTONE_BLOCK =
            ITEMS.registerSimpleBlockItem("compressed_glowstone_block", ModBlocks.COMPRESSED_GLOWSTONE_BLOCK);

    /** 由主类在构造时调用。 */
    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }

    private ModItems() {
    }
}
