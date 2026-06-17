package com.voidfactory.registration;

import com.voidfactory.VoidFactory;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 创造物品栏（CreativeModeTab）注册表。
 *
 * <p>1.21 推荐写法：
 * <ul>
 *   <li>用 {@code DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID)} 注册一个 mod 专属标签</li>
 *   <li>图标暂时使用原版 {@link Items#CRAFTING_TABLE}（等真正有了机器物品后再换）</li>
 *   <li>通过 {@link BuildCreativeModeTabContentsEvent} 把物品加进标签（也可在 register 时直接用 builder）</li>
 * </ul>
 * 玩家进游戏后会看到一个名为 "Void Factory" 的物品栏（中文环境显示"虚空工厂"）。</p>
 */
public class ModCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, VoidFactory.MODID);

    /** 主物品栏 —— 当前是空框架，未来所有 mod 物品默认会出现在这里。 */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB =
            CREATIVE_MODE_TABS.register("main_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.voidfactory.main"))
                    .icon(() -> new ItemStack(Items.CRAFTING_TABLE))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.BASIC_VOID_MINER.get());
                        output.accept(ModItems.VOID_MINER_T1.get());
                        output.accept(ModItems.VOID_MINER_T2.get());
                        output.accept(ModItems.VOID_MINER_T3.get());
                        output.accept(ModItems.DIMENSION_VOID_MINER.get());

                        // 新机器：树场 / 果园 / 采石场（一级）
                        output.accept(ModItems.VOID_TREE_FARM_T1.get());
                        output.accept(ModItems.VOID_ORCHARD_T1.get());
                        output.accept(ModItems.VOID_QUARRY_T1.get());

                        // 压缩块（合成中间材料）
                        output.accept(ModItems.COMPRESSED_IRON_BLOCK.get());
                        output.accept(ModItems.COMPRESSED_COAL_BLOCK.get());
                        output.accept(ModItems.COMPRESSED_COPPER_BLOCK.get());
                        output.accept(ModItems.COMPRESSED_GOLD_BLOCK.get());
                        output.accept(ModItems.COMPRESSED_DIAMOND_BLOCK.get());
                        output.accept(ModItems.COMPRESSED_REDSTONE_BLOCK.get());
                        output.accept(ModItems.COMPRESSED_LAPIS_BLOCK.get());
                        output.accept(ModItems.COMPRESSED_EMERALD_BLOCK.get());
                        output.accept(ModItems.COMPRESSED_QUARTZ_BLOCK.get());
                        output.accept(ModItems.COMPRESSED_NETHERITE_BLOCK.get());
                        output.accept(ModItems.COMPRESSED_GLOWSTONE_BLOCK.get());
                    })
                    .build());

    /** 由主类在构造时调用。 */
    public static void register(IEventBus modEventBus) {
        CREATIVE_MODE_TABS.register(modEventBus);
    }

    /**
     * 在 NeoForge 全局事件总线上：把 mod 物品追加到原版物品栏的备用钩子。
     * 本框架不使用，但保留作为示例（如需把物品放进 Ingredients 标签时取消注释启用）。
     */
    public static void addToVanillaTabs(BuildCreativeModeTabContentsEvent event) {
        // 例如：
        // if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
        //     event.accept(ModBlocks.EXAMPLE_MACHINE_ITEM);
        // }
    }

    private ModCreativeTabs() {
    }
}
