package com.voidfactory.registration;

import com.voidfactory.VoidFactory;
import com.voidfactory.blocks.entity.BasicVoidMinerBlockEntity;
import com.voidfactory.blocks.entity.DimensionVoidMinerBlockEntity;
import com.voidfactory.blocks.entity.VoidMinerT1BlockEntity;
import com.voidfactory.blocks.entity.VoidMinerT2BlockEntity;
import com.voidfactory.blocks.entity.VoidMinerT3BlockEntity;
import com.voidfactory.blocks.entity.VoidOrchardT1BlockEntity;
import com.voidfactory.blocks.entity.VoidQuarryT1BlockEntity;
import com.voidfactory.blocks.entity.VoidTreeFarmT1BlockEntity;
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

    /** 虚空矿井（一级）的方块实体。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VoidMinerT1BlockEntity>> VOID_MINER_T1 =
            BLOCK_ENTITIES.register("void_miner_t1",
                    () -> BlockEntityType.Builder.of(VoidMinerT1BlockEntity::new, ModBlocks.VOID_MINER_T1.get()).build(null));

    /** 虚空矿井（二级）的方块实体。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VoidMinerT2BlockEntity>> VOID_MINER_T2 =
            BLOCK_ENTITIES.register("void_miner_t2",
                    () -> BlockEntityType.Builder.of(VoidMinerT2BlockEntity::new, ModBlocks.VOID_MINER_T2.get()).build(null));

    /** 虚空矿井（三级）的方块实体。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VoidMinerT3BlockEntity>> VOID_MINER_T3 =
            BLOCK_ENTITIES.register("void_miner_t3",
                    () -> BlockEntityType.Builder.of(VoidMinerT3BlockEntity::new, ModBlocks.VOID_MINER_T3.get()).build(null));

    /** 维度虚空矿井的方块实体。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DimensionVoidMinerBlockEntity>> DIMENSION_VOID_MINER =
            BLOCK_ENTITIES.register("dimension_void_miner",
                    () -> BlockEntityType.Builder.of(DimensionVoidMinerBlockEntity::new, ModBlocks.DIMENSION_VOID_MINER.get()).build(null));

    /** 虚空树场（一级）的方块实体。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VoidTreeFarmT1BlockEntity>> VOID_TREE_FARM_T1 =
            BLOCK_ENTITIES.register("void_tree_farm_t1",
                    () -> BlockEntityType.Builder.of(VoidTreeFarmT1BlockEntity::new, ModBlocks.VOID_TREE_FARM_T1.get()).build(null));

    /** 虚空果园（一级）的方块实体。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VoidOrchardT1BlockEntity>> VOID_ORCHARD_T1 =
            BLOCK_ENTITIES.register("void_orchard_t1",
                    () -> BlockEntityType.Builder.of(VoidOrchardT1BlockEntity::new, ModBlocks.VOID_ORCHARD_T1.get()).build(null));

    /** 虚空采石场（一级）的方块实体。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VoidQuarryT1BlockEntity>> VOID_QUARRY_T1 =
            BLOCK_ENTITIES.register("void_quarry_t1",
                    () -> BlockEntityType.Builder.of(VoidQuarryT1BlockEntity::new, ModBlocks.VOID_QUARRY_T1.get()).build(null));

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
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                VOID_MINER_T1.get(),
                (blockEntity, side) -> blockEntity.getItemHandler());
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                VOID_MINER_T2.get(),
                (blockEntity, side) -> blockEntity.getItemHandler());
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                VOID_MINER_T3.get(),
                (blockEntity, side) -> blockEntity.getItemHandler());
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                DIMENSION_VOID_MINER.get(),
                (blockEntity, side) -> blockEntity.getItemHandler());
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                VOID_TREE_FARM_T1.get(),
                (blockEntity, side) -> blockEntity.getItemHandler());
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                VOID_ORCHARD_T1.get(),
                (blockEntity, side) -> blockEntity.getItemHandler());
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                VOID_QUARRY_T1.get(),
                (blockEntity, side) -> blockEntity.getItemHandler());
    }

    private ModBlockEntities() {
    }
}
