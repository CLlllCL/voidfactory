package com.voidfactory.client;

import com.voidfactory.VoidFactory;
import com.voidfactory.blocks.entity.BasicVoidMinerBlockEntity;
import com.voidfactory.client.screens.BasicVoidMinerScreen;
import com.voidfactory.registration.ModItems;
import com.voidfactory.registration.ModMenus;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import java.util.List;

/**
 * 客户端专属初始化集中入口。
 *
 * <p>未来所有客户端注册都放这里（用 {@code @EventBusSubscriber(modid, value=Dist.CLIENT)} 隔离，
 * 服务端不会加载此类）：
 * <ul>
 *   <li>{@link RegisterMenuScreensEvent} —— 注册 GUI 容器对应的 Screen（{@code MenuScreens.register(...)})</li>
 *   <li>{@link EntityRenderersEvent.RegisterRenderers} —— 注册方块实体渲染器（方块实体模型/特殊渲染）</li>
 *   <li>{@link net.neoforged.neoforge.client.event.RegisterColorHandlersEvent} —— 物品/方块染色</li>
 *   <li>{@link net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent} —— 自定义按键绑定</li>
 * </ul>
 * 之所以用独立的 {@code value = Dist.CLIENT} 总线订阅而不是放在主类，是为了防止服务端在类加载阶段
 * 触发对客户端专有类的引用导致崩溃。</p>
 */
@EventBusSubscriber(modid = VoidFactory.MODID, value = Dist.CLIENT)
public final class VoidFactoryClient {

    @SubscribeEvent
    public static void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.BASIC_VOID_MINER.get(), BasicVoidMinerScreen::new);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // 例：event.registerBlockEntityRenderer(ModBlockEntities.EXAMPLE_MACHINE.get(), ctx -> new ExampleMachineRenderer());
    }

    /**
     * 为基础虚空矿井的方块物品添加生产信息提示。
     *
     * <p>鼠标悬停在背包/容器中的方块物品上时，在方块名称下方追加：
     * <ul>
     *   <li>可产出的全部产物列表（带颜色）</li>
     *   <li>基础生产时间（默认 10 秒）</li>
     * </ul></p>
     */
    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!stack.is(ModItems.BASIC_VOID_MINER.get())) {
            return;
        }

        List<Component> tooltip = event.getToolTip();
        if (tooltip.isEmpty()) {
            return;
        }

        tooltip.add(1, Component.empty());
        tooltip.add(2, buildProducesLine());
        tooltip.add(3, buildIntervalLine());
    }

    private static Component buildProducesLine() {
        MutableComponent line = Component.translatable("tooltip.voidfactory.basic_void_miner.produces")
                .withStyle(ChatFormatting.GOLD)
                .append(" ");

        List<Item> outputs = BasicVoidMinerBlockEntity.getPossibleOutputs();
        for (int i = 0; i < outputs.size(); i++) {
            Item item = outputs.get(i);
            line.append(Component.translatable(item.getDescriptionId()).withStyle(ChatFormatting.GREEN));
            if (i < outputs.size() - 1) {
                line.append(Component.literal("、").withStyle(ChatFormatting.GRAY));
            }
        }
        return line;
    }

    private static Component buildIntervalLine() {
        int seconds = BasicVoidMinerBlockEntity.getBaseIntervalTicks() / 20;
        return Component.translatable("tooltip.voidfactory.basic_void_miner.time")
                .withStyle(ChatFormatting.GOLD)
                .append(" ")
                .append(Component.literal(String.valueOf(seconds)).withStyle(ChatFormatting.AQUA))
                .append(Component.translatable("tooltip.voidfactory.basic_void_miner.time.unit")
                        .withStyle(ChatFormatting.GRAY));
    }

    private VoidFactoryClient() {
    }
}
