package com.voidfactory.blocks.entity;

import com.voidfactory.config.VoidFactoryConfig;
import com.voidfactory.menus.DimensionVoidMinerMenu;
import com.voidfactory.registration.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 维度虚空矿井的方块实体。
 *
 * <p>持有 27 槽内部存储、运行状态与生产进度，每 2 秒产出一次，每次 1–5 个。
 * 产物池由 {@code c:raw_materials}（粗矿）、{@code c:dusts}（矿粉）以及一组固定的
 * 原矿直接掉落物组成，每次产出时动态从当前世界的注册表解析标签，保证整合包矿物
 * 变动即时反映。</p>
 */
public class DimensionVoidMinerBlockEntity extends BlockEntity implements MenuProvider {

    /** {@code c:raw_materials} 标签 —— 对应绝大多数模组的粗矿。 */
    public static final TagKey<Item> RAW_MATERIALS_TAG =
            TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "raw_materials"));

    /** {@code c:dusts} 标签 —— 对应绝大多数模组的矿粉。 */
    public static final TagKey<Item> DUSTS_TAG =
            TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "dusts"));

    /** 内部存储空间：27 槽，与原版箱子一致。 */
    private final ItemStackHandler itemHandler = new ItemStackHandler(27) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    /** 当前是否处于工作状态。 */
    private boolean running = false;

    /** 生产进度（tick），达到阈值后产出一次。 */
    private int progress = 0;

    /** 基础生产间隔：2 秒 = 40 tick。 */
    private static final int BASE_INTERVAL = 40;

    /** 每次产出数量上限（实际产出 1..MAX_COUNT）。 */
    private static final int MAX_COUNT = 5;

    /** 挖掘原矿时直接掉落的常见产物（不受粗矿/矿粉标签覆盖的物品）。 */
    private static final List<Item> DIRECT_DROPS = List.of(
            Items.REDSTONE,
            Items.LAPIS_LAZULI,
            Items.COAL,
            Items.DIAMOND,
            Items.EMERALD,
            Items.QUARTZ,
            Items.GLOWSTONE_DUST,
            Items.ANCIENT_DEBRIS
    );

    /** 标签解析失败时回退使用的产物池：原版粗矿 + 固定直接掉落物。 */
    private static final List<Item> FALLBACK_OUTPUTS = List.of(
            Items.RAW_IRON,
            Items.RAW_COPPER,
            Items.RAW_GOLD,
            Items.REDSTONE,
            Items.LAPIS_LAZULI,
            Items.COAL,
            Items.DIAMOND,
            Items.EMERALD,
            Items.QUARTZ,
            Items.GLOWSTONE_DUST,
            Items.ANCIENT_DEBRIS
    );

    /**
     * 解析当前 {@code c:raw_materials} 与 {@code c:dusts} 标签，并合并固定直接掉落物。
     *
     * <p>用于客户端提示展示等场景。若标签为空（极端情况）则回退到固定产物池。</p>
     */
    public static List<Item> getPossibleOutputs() {
        Set<Item> result = new LinkedHashSet<>();
        BuiltInRegistries.ITEM.getTag(RAW_MATERIALS_TAG).ifPresent(holders ->
                holders.forEach(holder -> result.add(holder.value())));
        BuiltInRegistries.ITEM.getTag(DUSTS_TAG).ifPresent(holders ->
                holders.forEach(holder -> result.add(holder.value())));
        result.addAll(DIRECT_DROPS);
        return result.isEmpty() ? FALLBACK_OUTPUTS : List.copyOf(result);
    }

    /** @return 基础生产间隔，单位 tick（默认 40 tick = 2 秒）。 */
    public static int getBaseIntervalTicks() {
        return BASE_INTERVAL;
    }

    /** 用于在菜单与服务端/客户端之间同步运行状态。 */
    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return index == 0 ? (running ? 1 : 0) : 0;
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) {
                running = value != 0;
                setChanged();
            }
        }

        @Override
        public int getCount() {
            return 1;
        }
    };

    public DimensionVoidMinerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DIMENSION_VOID_MINER.get(), pos, state);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.voidfactory.dimension_void_miner");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player player) {
        return new DimensionVoidMinerMenu(id, playerInventory, this);
    }

    /** 外部获取内部物品处理器（漏斗、管道等通过能力系统访问）。 */
    public ItemStackHandler getItemHandler() {
        return itemHandler;
    }

    /** 外部获取数据同步器。 */
    public ContainerData getData() {
        return data;
    }

    public boolean isRunning() {
        return running;
    }

    public void toggleRunning() {
        data.set(0, running ? 0 : 1);
    }

    /**
     * 方块实体每 tick 逻辑（仅服务端运行）。
     */
    public static void tick(Level level, BlockPos pos, BlockState state, DimensionVoidMinerBlockEntity blockEntity) {
        blockEntity.serverTick();
    }

    private void serverTick() {
        if (!running) {
            return;
        }

        progress++;
        int interval = BASE_INTERVAL * VoidFactoryConfig.PRODUCTION_RATE.get();
        if (interval <= 0) {
            interval = BASE_INTERVAL;
        }

        if (progress >= interval) {
            progress = 0;
            produceItem();
        }
    }

    private void produceItem() {
        List<Item> pool = resolveOrePool();
        Item output = pool.get(level.random.nextInt(pool.size()));
        int count = 1 + level.random.nextInt(MAX_COUNT);
        ItemStack stack = new ItemStack(output, count);
        for (int slot = 0; slot < itemHandler.getSlots(); slot++) {
            stack = itemHandler.insertItem(slot, stack, false);
            if (stack.isEmpty()) {
                setChanged();
                return;
            }
        }
    }

    /** 从当前世界注册表解析 {@code c:raw_materials}、{@code c:dusts} 与固定直接掉落物（空则回退）。 */
    private List<Item> resolveOrePool() {
        HolderLookup.RegistryLookup<Item> registry = level.registryAccess().lookupOrThrow(Registries.ITEM);
        Set<Item> result = new LinkedHashSet<>();
        registry.get(RAW_MATERIALS_TAG).ifPresent(holders ->
                holders.stream().map(Holder::value).forEach(result::add));
        registry.get(DUSTS_TAG).ifPresent(holders ->
                holders.stream().map(Holder::value).forEach(result::add));
        result.addAll(DIRECT_DROPS);
        return result.isEmpty() ? FALLBACK_OUTPUTS : new ArrayList<>(result);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", itemHandler.serializeNBT(registries));
        tag.putBoolean("Running", running);
        tag.putInt("Progress", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        itemHandler.deserializeNBT(registries, tag.getCompound("Inventory"));
        running = tag.getBoolean("Running");
        progress = tag.getInt("Progress");
    }
}
