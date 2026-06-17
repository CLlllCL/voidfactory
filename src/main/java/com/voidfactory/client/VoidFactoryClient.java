package com.voidfactory.client;

import com.voidfactory.VoidFactory;
import com.voidfactory.blocks.entity.BasicVoidMinerBlockEntity;
import com.voidfactory.blocks.entity.DimensionVoidMinerBlockEntity;
import com.voidfactory.blocks.entity.VoidMinerT1BlockEntity;
import com.voidfactory.blocks.entity.VoidMinerT2BlockEntity;
import com.voidfactory.blocks.entity.VoidMinerT3BlockEntity;
import com.voidfactory.blocks.entity.VoidOrchardT1BlockEntity;
import com.voidfactory.blocks.entity.VoidQuarryT1BlockEntity;
import com.voidfactory.blocks.entity.VoidTreeFarmT1BlockEntity;
import com.voidfactory.client.screens.BasicVoidMinerScreen;
import com.voidfactory.client.screens.DimensionVoidMinerScreen;
import com.voidfactory.client.screens.VoidMinerT1Screen;
import com.voidfactory.client.screens.VoidMinerT2Screen;
import com.voidfactory.client.screens.VoidMinerT3Screen;
import com.voidfactory.client.screens.VoidOrchardT1Screen;
import com.voidfactory.client.screens.VoidQuarryT1Screen;
import com.voidfactory.client.screens.VoidTreeFarmT1Screen;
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
        event.register(ModMenus.VOID_MINER_T1.get(), VoidMinerT1Screen::new);
        event.register(ModMenus.VOID_MINER_T2.get(), VoidMinerT2Screen::new);
        event.register(ModMenus.VOID_MINER_T3.get(), VoidMinerT3Screen::new);
        event.register(ModMenus.DIMENSION_VOID_MINER.get(), DimensionVoidMinerScreen::new);
        event.register(ModMenus.VOID_TREE_FARM_T1.get(), VoidTreeFarmT1Screen::new);
        event.register(ModMenus.VOID_ORCHARD_T1.get(), VoidOrchardT1Screen::new);
        event.register(ModMenus.VOID_QUARRY_T1.get(), VoidQuarryT1Screen::new);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // 例：event.registerBlockEntityRenderer(ModBlockEntities.EXAMPLE_MACHINE.get(), ctx -> new ExampleMachineRenderer());
    }

    /**
     * 为虚空矿井系列方块物品添加生产信息提示。
     *
     * <p>鼠标悬停在背包/容器中的方块物品上时，在方块名称下方追加：
     * <ul>
     *   <li>可产出的全部产物列表（带颜色；维度矿井显示概要）</li>
     *   <li>基础生产时间</li>
     * </ul></p>
     */
    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        List<Component> tooltip = event.getToolTip();
        if (tooltip.isEmpty()) {
            return;
        }

        if (stack.is(ModItems.BASIC_VOID_MINER.get())) {
            tooltip.add(1, Component.empty());
            tooltip.add(2, buildProducesLine("basic_void_miner", BasicVoidMinerBlockEntity.getPossibleOutputs()));
            tooltip.add(3, buildIntervalLine("basic_void_miner", BasicVoidMinerBlockEntity.getBaseIntervalTicks()));
        } else if (stack.is(ModItems.VOID_MINER_T1.get())) {
            tooltip.add(1, Component.empty());
            tooltip.add(2, buildProducesLine("void_miner_t1", VoidMinerT1BlockEntity.getPossibleOutputs()));
            tooltip.add(3, buildIntervalLine("void_miner_t1", VoidMinerT1BlockEntity.getBaseIntervalTicks()));
        } else if (stack.is(ModItems.VOID_MINER_T2.get())) {
            tooltip.add(1, Component.empty());
            tooltip.add(2, buildProducesLine("void_miner_t2", VoidMinerT2BlockEntity.getPossibleOutputs()));
            tooltip.add(3, buildIntervalLine("void_miner_t2", VoidMinerT2BlockEntity.getBaseIntervalTicks()));
        } else if (stack.is(ModItems.VOID_MINER_T3.get())) {
            tooltip.add(1, Component.empty());
            tooltip.add(2, buildProducesLine("void_miner_t3", VoidMinerT3BlockEntity.getPossibleOutputs()));
            tooltip.add(3, buildIntervalLine("void_miner_t3", VoidMinerT3BlockEntity.getBaseIntervalTicks()));
        } else if (stack.is(ModItems.DIMENSION_VOID_MINER.get())) {
            tooltip.add(1, Component.empty());
            tooltip.add(2, Component.translatable("tooltip.voidfactory.dimension_void_miner.produces_all").withStyle(ChatFormatting.GOLD));
            tooltip.add(3, buildIntervalLine("dimension_void_miner", DimensionVoidMinerBlockEntity.getBaseIntervalTicks()));
        } else if (stack.is(ModItems.VOID_TREE_FARM_T1.get())) {
            tooltip.add(1, Component.empty());
            tooltip.add(2, buildProducesLine("void_tree_farm_t1", VoidTreeFarmT1BlockEntity.getPossibleOutputs()));
            tooltip.add(3, buildIntervalLine("void_tree_farm_t1", VoidTreeFarmT1BlockEntity.getBaseIntervalTicks()));
        } else if (stack.is(ModItems.VOID_ORCHARD_T1.get())) {
            tooltip.add(1, Component.empty());
            tooltip.add(2, buildProducesLine("void_orchard_t1", VoidOrchardT1BlockEntity.getPossibleOutputs()));
            tooltip.add(3, buildIntervalLine("void_orchard_t1", VoidOrchardT1BlockEntity.getBaseIntervalTicks()));
        } else if (stack.is(ModItems.VOID_QUARRY_T1.get())) {
            tooltip.add(1, Component.empty());
            tooltip.add(2, buildProducesLine("void_quarry_t1", VoidQuarryT1BlockEntity.getPossibleOutputs()));
            tooltip.add(3, buildIntervalLine("void_quarry_t1", VoidQuarryT1BlockEntity.getBaseIntervalTicks()));
        }
    }

    private static Component buildProducesLine(String prefix, List<Item> outputs) {
        MutableComponent line = Component.translatable("tooltip.voidfactory." + prefix + ".produces")
                .withStyle(ChatFormatting.GOLD)
                .append(" ");

        for (int i = 0; i < outputs.size(); i++) {
            Item item = outputs.get(i);
            line.append(Component.translatable(item.getDescriptionId()).withStyle(ChatFormatting.GREEN));
            if (i < outputs.size() - 1) {
                line.append(Component.literal("、").withStyle(ChatFormatting.GRAY));
            }
        }
        return line;
    }

    private static Component buildIntervalLine(String prefix, int intervalTicks) {
        int seconds = intervalTicks / 20;
        return Component.translatable("tooltip.voidfactory." + prefix + ".time")
                .withStyle(ChatFormatting.GOLD)
                .append(" ")
                .append(Component.literal(String.valueOf(seconds)).withStyle(ChatFormatting.AQUA))
                .append(Component.translatable("tooltip.voidfactory." + prefix + ".time.unit")
                        .withStyle(ChatFormatting.GRAY));
    }

    private VoidFactoryClient() {
    }
}
