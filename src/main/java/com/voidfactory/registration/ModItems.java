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

    /** 由主类在构造时调用。 */
    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }

    private ModItems() {
    }
}
