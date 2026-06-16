package com.voidfactory;

import com.mojang.logging.LogUtils;
import com.voidfactory.config.VoidFactoryConfig;
import com.voidfactory.registration.ModBlockEntities;
import com.voidfactory.registration.ModBlocks;
import com.voidfactory.registration.ModCreativeTabs;
import com.voidfactory.registration.ModDataComponents;
import com.voidfactory.registration.ModItems;
import com.voidfactory.registration.ModMenus;
import com.voidfactory.registration.ModRecipeSerializers;
import com.voidfactory.registration.ModRecipeTypes;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLDedicatedServerSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import org.slf4j.Logger;

/**
 * 虚空工厂 / Void Factory 主入口类。
 *
 * <p>{@code @Mod(MODID)} 注解的字符串必须与 neoforge.mods.toml 中的 modId、资源命名空间三者完全一致。
 * 由 FML 在游戏启动时通过构造函数注入 {@link IEventBus}（模组加载事件总线）和
 * {@link ModContainer}（当前 mod 的元数据/配置容器）。</p>
 *
 * <p>所有注册表均位于 {@code registration} 子包，统一通过 {@code DeferredRegister} 延迟注册，
 * 在此构造函数中调用 {@code .register(modEventBus)}。</p>
 */
@Mod(VoidFactory.MODID)
public class VoidFactory {

    /** modid —— 必须与 gradle.properties / neoforge.mods.toml 保持一致 */
    public static final String MODID = "voidfactory";

    public static final Logger LOGGER = LogUtils.getLogger();

    public VoidFactory(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::clientSetup);
        modEventBus.addListener(this::dedicatedServerSetup);

        // 注册所有延迟注册表（顺序：方块→方块实体→物品→创造栏→菜单→配方→数据组件）
        ModDataComponents.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModItems.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModMenus.register(modEventBus);
        ModRecipeTypes.register(modEventBus);
        ModRecipeSerializers.register(modEventBus);

        // 注册配置（运行时由 modContainer 统一管理）
        modContainer.registerConfig(ModConfig.Type.COMMON, VoidFactoryConfig.SPEC);

        // 在 NeoForge 全局事件总线上注册本类（仅当本类内部有 @SubscribeEvent 的 FORGE 事件方法时才需要）
        NeoForge.EVENT_BUS.register(this);

        LOGGER.info("Void Factory mod constructing. modid={}", MODID);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        // 通用初始化钩子（客户端+服务端均执行）
        // 注意：需要访问世界/注册表内容的逻辑请在此处用 event.enqueueWork(...) 提交，
        // 以确保在主线程安全执行。
        event.enqueueWork(() -> {
            LOGGER.info("Void Factory common setup complete.");
        });
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        // 客户端专属初始化（Screen 注册、按键绑定等也可放在 VoidFactoryClient）
    }

    private void dedicatedServerSetup(final FMLDedicatedServerSetupEvent event) {
        // 独立服务端专属初始化
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("Void Factory: server starting.");
    }

    /**
     * 客户端事件总线订阅者。
     *
     * <p>用 {@code @EventBusSubscriber(modid, bus=MOD, dist=CLIENT)} 把客户端专属的
     * mod-loading 事件（如 {@link net.neoforged.fml.event.lifecycle.FMLClientSetupEvent}、
     * {@link net.neoforged.neoforge.client.event.RegisterColorHandlersEvent}、
     * {@link net.neoforged.neoforge.client.event.RegisterMenuScreensEvent}）静态方法挂到
     * 总线上，避免服务端加载客户端类导致崩溃。</p>
     */
    @EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            LOGGER.info("Void Factory: client mod setup.");
        }
    }
}
