package com.voidfactory.registration;

import com.voidfactory.VoidFactory;
import com.voidfactory.blocks.entity.BasicVoidMinerBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 方块实体（BlockEntity）注册表。
 *
 * <p>科技向 mod 的"机器"通常 = 一个机器方块 + 一个对应的方块实体（持有库存、能量、进度等数据）。
 * 方块实体必须与其所属方块通过 {@code BlockEntityType.Builder.of(...)} 关联。</p>
 *
 * <p>添加新机器方块实体的模板：
 * <pre>{@code
 * public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ExampleMachineBlockEntity>> EXAMPLE_MACHINE =
 *         BLOCK_ENTITIES.registerBlockEntityType(
 *                 "example_machine",
 *                 ExampleMachineBlockEntity::new,
 *                 ModBlocks.EXAMPLE_MACHINE);
 * }</pre>
 * （{@code registerBlockEntityType} 是 {@link DeferredRegister} 的辅助方法，返回强类型 holder。）</p>
 */
@EventBusSubscriber(modid = VoidFactory.MODID)
public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, VoidFactory.MODID);

    /** 基础虚空矿井的方块实体。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BasicVoidMinerBlockEntity>> BASIC_VOID_MINER =
            BLOCK_ENTITIES.register("basic_void_miner",
                    () -> BlockEntityType.Builder.of(BasicVoidMinerBlockEntity::new, ModBlocks.BASIC_VOID_MINER.get()).build(null));

    /** 由主类在构造时调用。 */
    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITIES.register(modEventBus);
    }

    /** 注册方块实体的能力提供器：物品处理器（支持漏斗、管道）。 */
    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                BASIC_VOID_MINER.get(),
                (blockEntity, side) -> blockEntity.getItemHandler());
    }

    private ModBlockEntities() {
    }
}
