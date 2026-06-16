package com.voidfactory.registration;

import com.voidfactory.VoidFactory;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 1.21 数据组件（DataComponent）注册表。
 *
 * <p>1.20.5+ 用 {@link DataComponentType} 取代了旧的 NBT tag —— 科技向 mod 经常需要在物品/方块实体上
 * 挂"能量"、"等级"、"模式"等持久化字段，统一推荐通过 DataComponent 实现。</p>
 *
 * <p>添加新组件的模板：
 * <pre>{@code
 * public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> ENERGY =
 *         DATA_COMPONENTS.registerComponentType("energy")
 *                 .persistent(Codec.INT)
 *                 .networkSynchronized(ByteBufCodecs.INT)
 *                 .build();
 * }</pre>
 * （{@code registerComponentType(...)} 是 1.21.x 新提供的 builder 风格注册方法。）</p>
 */
public class ModDataComponents {

    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, VoidFactory.MODID);

    // 在此声明数据组件：
    // public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> ENERGY = ...

    /** 由主类在构造时调用。 */
    public static void register(IEventBus modEventBus) {
        DATA_COMPONENTS.register(modEventBus);
    }

    private ModDataComponents() {
    }
}
