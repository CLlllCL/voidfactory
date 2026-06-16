package com.voidfactory.blocks;

import com.voidfactory.blocks.entity.BasicVoidMinerBlockEntity;
import com.voidfactory.registration.ModBlockEntities;
import com.voidfactory.registration.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * 基础虚空矿井（Basic Void Miner）—— 玩家拥有的第一台机器。
 *
 * <p>特性：
 * <ul>
 *   <li>单方块机器，材质暂时复用原版工作台</li>
 *   <li>右键打开 GUI，内部 27 槽储物空间</li>
 *   <li>通过 GUI 按钮切换工作/停止状态</li>
 *   <li>工作时每 10 秒随机产出粗铁/粗铜/粗金/红石/青金石</li>
 *   <li>提供物品处理器能力，支持漏斗与管道交互</li>
 * </ul></p>
 */
public class BasicVoidMinerBlock extends Block implements EntityBlock {

    public BasicVoidMinerBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof BasicVoidMinerBlockEntity miner) {
                serverPlayer.openMenu(miner, pos);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BasicVoidMinerBlockEntity(pos, state);
    }

    @SuppressWarnings("unchecked")
    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return (BlockEntityTicker<T>) (BlockEntityTicker<BasicVoidMinerBlockEntity>) BasicVoidMinerBlockEntity::tick;
    }
}
