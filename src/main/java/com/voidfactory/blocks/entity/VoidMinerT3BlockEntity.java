package com.voidfactory.blocks.entity;

import com.voidfactory.config.VoidFactoryConfig;
import com.voidfactory.menus.VoidMinerT3Menu;
import com.voidfactory.registration.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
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

import java.util.List;

/**
 * 虚空矿井（三级）的方块实体。
 *
 * <p>持有 27 槽内部存储、运行状态与生产进度，每 4 秒产出一次，每次 1–4 个。
 * 产物池为二级十种 + 远古残骸（下界合金矿石）。</p>
 */
public class VoidMinerT3BlockEntity extends BlockEntity implements MenuProvider {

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

    /** 基础生产间隔：4 秒 = 80 tick。 */
    private static final int BASE_INTERVAL = 80;

    /** 每次产出数量上限（实际产出 1..MAX_COUNT）。 */
    private static final int MAX_COUNT = 4;

    /** 可产出的物品池，十一种产物概率平分。 */
    private static final List<Item> OUTPUTS = List.of(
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

    /** @return 当前产物池（用于工具提示）。 */
    public static List<Item> getPossibleOutputs() {
        return OUTPUTS;
    }

    /** @return 基础生产间隔，单位 tick（默认 80 tick = 4 秒）。 */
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

    public VoidMinerT3BlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.VOID_MINER_T3.get(), pos, state);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.voidfactory.void_miner_t3");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player player) {
        return new VoidMinerT3Menu(id, playerInventory, this);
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
    public static void tick(Level level, BlockPos pos, BlockState state, VoidMinerT3BlockEntity blockEntity) {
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
        Item output = OUTPUTS.get(level.random.nextInt(OUTPUTS.size()));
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
