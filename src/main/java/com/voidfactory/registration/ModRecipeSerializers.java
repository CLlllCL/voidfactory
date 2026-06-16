package com.voidfactory.registration;

import com.voidfactory.VoidFactory;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 自定义配方序列化器（RecipeSerializer）注册表。
 *
 * <p>每个自定义 {@link net.minecraft.world.item.crafting.Recipe} 子类必须配套一个
 * {@link RecipeSerializer}，负责从 JSON / 网络包 / 数据包读取和写入配方数据。
 * 通常与 {@link ModRecipeTypes} 中声明的类型配对使用。</p>
 *
 * <p>添加新序列化器的模板（如果用 {@code register} 工厂方法注册一个实现了
 * {@code MapCodec} + {@code StreamCodec} 的自定义 Serializer）：
 * <pre>{@code
 * public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<VoidProcessingRecipe>> VOID_PROCESSING_SERIALIZER =
 *         RECIPE_SERIALIZERS.register("void_processing", () -> new VoidProcessingRecipe.Serializer());
 * }</pre></p>
 */
public class ModRecipeSerializers {

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, VoidFactory.MODID);

    // 在此声明配方序列化器：
    // public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<...>> VOID_PROCESSING_SERIALIZER = ...

    /** 由主类在构造时调用。 */
    public static void register(IEventBus modEventBus) {
        RECIPE_SERIALIZERS.register(modEventBus);
    }

    private ModRecipeSerializers() {
    }
}
