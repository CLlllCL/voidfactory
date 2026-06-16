package com.voidfactory.registration;

import com.voidfactory.VoidFactory;
import com.voidfactory.blocks.BasicVoidMinerBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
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

    /** 由主类在构造时调用，把方块注册表挂到 mod 加载事件总线上。 */
    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }

    private ModBlocks() {
    }
}
