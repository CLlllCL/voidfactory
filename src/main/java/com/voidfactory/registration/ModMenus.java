package com.voidfactory.registration;

import com.voidfactory.VoidFactory;
import com.voidfactory.menus.BasicVoidMinerMenu;
import com.voidfactory.menus.DimensionVoidMinerMenu;
import com.voidfactory.menus.VoidMinerT1Menu;
import com.voidfactory.menus.VoidMinerT2Menu;
import com.voidfactory.menus.VoidMinerT3Menu;
import com.voidfactory.menus.VoidOrchardT1Menu;
import com.voidfactory.menus.VoidQuarryT1Menu;
import com.voidfactory.menus.VoidTreeFarmT1Menu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 菜单（Menu / MenuType）注册表 —— GUI 容器服务端侧的"协议"。
 *
 * <p>玩家右键机器 → 服务端构造 {@link net.minecraft.world.inventory.AbstractContainerMenu} 子类
 * → 客户端拿到同样的 menuTypeId 后构造对应的 {@link net.minecraft.client.gui.screens.Screen}
 * 子类（通过 {@code RegisterMenuScreensEvent} 注册映射）。</p>
 *
 * <p>添加新机器菜单的模板：
 * <pre>{@code
 * public static final DeferredHolder<MenuType<?>, MenuType<ExampleMachineMenu>> EXAMPLE_MACHINE =
 *         MENUS.registerMenuType("example_machine",
 *                 id -> new ExampleMachineMenu(id, playerInventory));
 * }</pre></p>
 */
public class ModMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, VoidFactory.MODID);

    /** 基础虚空矿井的菜单类型。 */
    public static final DeferredHolder<MenuType<?>, MenuType<BasicVoidMinerMenu>> BASIC_VOID_MINER =
            MENUS.register("basic_void_miner", () -> IMenuTypeExtension.create(BasicVoidMinerMenu::new));

    /** 虚空矿井（一级）的菜单类型。 */
    public static final DeferredHolder<MenuType<?>, MenuType<VoidMinerT1Menu>> VOID_MINER_T1 =
            MENUS.register("void_miner_t1", () -> IMenuTypeExtension.create(VoidMinerT1Menu::new));

    /** 虚空矿井（二级）的菜单类型。 */
    public static final DeferredHolder<MenuType<?>, MenuType<VoidMinerT2Menu>> VOID_MINER_T2 =
            MENUS.register("void_miner_t2", () -> IMenuTypeExtension.create(VoidMinerT2Menu::new));

    /** 虚空矿井（三级）的菜单类型。 */
    public static final DeferredHolder<MenuType<?>, MenuType<VoidMinerT3Menu>> VOID_MINER_T3 =
            MENUS.register("void_miner_t3", () -> IMenuTypeExtension.create(VoidMinerT3Menu::new));

    /** 维度虚空矿井的菜单类型。 */
    public static final DeferredHolder<MenuType<?>, MenuType<DimensionVoidMinerMenu>> DIMENSION_VOID_MINER =
            MENUS.register("dimension_void_miner", () -> IMenuTypeExtension.create(DimensionVoidMinerMenu::new));

    /** 虚空树场（一级）的菜单类型。 */
    public static final DeferredHolder<MenuType<?>, MenuType<VoidTreeFarmT1Menu>> VOID_TREE_FARM_T1 =
            MENUS.register("void_tree_farm_t1", () -> IMenuTypeExtension.create(VoidTreeFarmT1Menu::new));

    /** 虚空果园（一级）的菜单类型。 */
    public static final DeferredHolder<MenuType<?>, MenuType<VoidOrchardT1Menu>> VOID_ORCHARD_T1 =
            MENUS.register("void_orchard_t1", () -> IMenuTypeExtension.create(VoidOrchardT1Menu::new));

    /** 虚空采石场（一级）的菜单类型。 */
    public static final DeferredHolder<MenuType<?>, MenuType<VoidQuarryT1Menu>> VOID_QUARRY_T1 =
            MENUS.register("void_quarry_t1", () -> IMenuTypeExtension.create(VoidQuarryT1Menu::new));

    /** 由主类在构造时调用。 */
    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }

    private ModMenus() {
    }
}
