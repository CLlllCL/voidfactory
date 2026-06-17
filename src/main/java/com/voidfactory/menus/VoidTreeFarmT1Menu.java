package com.voidfactory.menus;

import com.voidfactory.blocks.entity.VoidTreeFarmT1BlockEntity;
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
 * 虚空树场（一级）的容器菜单。
 *
 * <p>布局与基础虚空矿井完全一致：右侧 27 槽为机器内部存储，左侧通过数据槽同步运行状态。</p>
 */
public class VoidTreeFarmT1Menu extends AbstractContainerMenu {

    private final VoidTreeFarmT1BlockEntity blockEntity;
    private final ContainerData data;

    /** 服务端构造：直接持有方块实体。 */
    public VoidTreeFarmT1Menu(int id, Inventory playerInventory, VoidTreeFarmT1BlockEntity blockEntity) {
        this(id, playerInventory, blockEntity, blockEntity.getData());
    }

    /** 客户端构造：由 {@link ModMenus#VOID_TREE_FARM_T1} 的 IMenuFactory 调用。 */
    public VoidTreeFarmT1Menu(int id, Inventory playerInventory, RegistryFriendlyByteBuf extraData) {
        this(id, playerInventory, getBlockEntity(playerInventory, extraData.readBlockPos()), new SimpleContainerData(1));
    }

    private VoidTreeFarmT1Menu(int id, Inventory playerInventory, VoidTreeFarmT1BlockEntity blockEntity, ContainerData data) {
        super(ModMenus.VOID_TREE_FARM_T1.get(), id);
        this.blockEntity = blockEntity;
        this.data = data;
        addDataSlots(data);

        // 机器内部 27 槽（右侧，3 行 x 9 列）
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new SlotItemHandler(blockEntity.getItemHandler(), col + row * 9, 62 + col * 18, 18 + row * 18));
            }
        }

        // 玩家背包（中间 3 行）
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 17 + col * 18, 114 + row * 18));
            }
        }

        // 玩家快捷栏
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 17 + col * 18, 172));
        }
    }

    private static VoidTreeFarmT1BlockEntity getBlockEntity(Inventory playerInventory, BlockPos pos) {
        BlockEntity be = playerInventory.player.level().getBlockEntity(pos);
        return (VoidTreeFarmT1BlockEntity) be;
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
        return stillValid(ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos()), player, ModBlocks.VOID_TREE_FARM_T1.get());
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
