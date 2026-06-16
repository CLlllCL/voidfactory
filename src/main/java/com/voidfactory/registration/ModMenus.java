package com.voidfactory.registration;

import com.voidfactory.VoidFactory;
import com.voidfactory.menus.BasicVoidMinerMenu;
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

    /** 由主类在构造时调用。 */
    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }

    private ModMenus() {
    }
}
