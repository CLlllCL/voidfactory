package com.voidfactory.registration;

import com.voidfactory.VoidFactory;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 自定义配方类型（RecipeType）注册表。
 *
 * <p>科技向机器通常需要一个独立的 {@link RecipeType}（例如 {@code "void_factory_processing"}），
 * 配合自定义的 {@link net.minecraft.world.item.crafting.Recipe} / RecipeSerializer，
 * 让玩家用 JSON（{@code data/voidfactory/recipes/}）或代码定义"输入什么 → 产出什么"。</p>
 *
 * <p>添加新配方类型的模板：
 * <pre>{@code
 * public static final DeferredHolder<RecipeType<?>, RecipeType<VoidProcessingRecipe>> VOID_PROCESSING =
 *         RECIPE_TYPES.register("void_processing",
 *                 name -> new RecipeType<>() {
 *                     @Override
 *                     public String toString() { return name; }
 *                 });
 * }</pre></p>
 */
public class ModRecipeTypes {

    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, VoidFactory.MODID);

    // 在此声明配方类型：
    // public static final DeferredHolder<RecipeType<?>, RecipeType<...>> VOID_PROCESSING = ...

    /** 由主类在构造时调用。 */
    public static void register(IEventBus modEventBus) {
        RECIPE_TYPES.register(modEventBus);
    }

    private ModRecipeTypes() {
    }
}
