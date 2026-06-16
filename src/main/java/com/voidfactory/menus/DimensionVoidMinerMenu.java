package com.voidfactory.menus;

import com.voidfactory.blocks.entity.DimensionVoidMinerBlockEntity;
import com.voidfactory.registration.ModBlocks;
import com.voidfactory.registration.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.SlotItemHandler;

/**
 * 维度虚空矿井的容器菜单。
 *
 * <p>布局与基础虚空矿井完全一致：右侧 27 槽为机器内部存储，左侧通过数据槽同步运行状态。</p>
 */
public class DimensionVoidMinerMenu extends AbstractContainerMenu {

    private final DimensionVoidMinerBlockEntity blockEntity;
    private final ContainerData data;

    public DimensionVoidMinerMenu(int id, Inventory playerInventory, DimensionVoidMinerBlockEntity blockEntity) {
        this(id, playerInventory, blockEntity, blockEntity.getData());
    }

    public DimensionVoidMinerMenu(int id, Inventory playerInventory, RegistryFriendlyByteBuf extraData) {
        this(id, playerInventory, getBlockEntity(playerInventory, extraData.readBlockPos()), new SimpleContainerData(1));
    }

    private DimensionVoidMinerMenu(int id, Inventory playerInventory, DimensionVoidMinerBlockEntity blockEntity, ContainerData data) {
        super(ModMenus.DIMENSION_VOID_MINER.get(), id);
        this.blockEntity = blockEntity;
        this.data = data;
        addDataSlots(data);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new SlotItemHandler(blockEntity.getItemHandler(), col + row * 9, 62 + col * 18, 18 + row * 18));
            }
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 17 + col * 18, 114 + row * 18));
            }
        }

        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 17 + col * 18, 172));
        }
    }

    private static DimensionVoidMinerBlockEntity getBlockEntity(Inventory playerInventory, BlockPos pos) {
        BlockEntity be = playerInventory.player.level().getBlockEntity(pos);
        return (DimensionVoidMinerBlockEntity) be;
    }

    public boolean isRunning() {
        return data.get(0) == 1;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == 0) {
            blockEntity.toggleRunning();
            return true;
        }
        return super.clickMenuButton(player, id);
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos()), player, ModBlocks.DIMENSION_VOID_MINER.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack moved = slot.getItem();
            result = moved.copy();

            if (index < 27) {
                if (!this.moveItemStackTo(moved, 27, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (!this.moveItemStackTo(moved, 0, 27, false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (moved.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (moved.getCount() == result.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, moved);
        }
        return result;
    }
}
