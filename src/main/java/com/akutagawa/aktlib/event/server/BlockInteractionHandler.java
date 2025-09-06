package com.akutagawa.aktlib.event.server;

import com.akutagawa.aktlib.Aktlib;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = Aktlib.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class BlockInteractionHandler {
    //去皮映射表
    private static final Map<Block, Block> STRIPPING_MAP = new ConcurrentHashMap<>();

    /**
     * 注册去皮关系
     *
     * @param original 原方块
     * @param stripped 去皮后的方块
     */
    public static void registerStripping(Block original, Block stripped) {
        if (original != null && stripped != null) {
            STRIPPING_MAP.put(original, stripped);
        }
    }

    /**
     * 获取去皮后的方块
     */
    public static Optional<Block> getStrippedBlock(Block original) {
        return Optional.ofNullable(STRIPPING_MAP.get(original));
    }

    /**
     * 处理方块右键点击事件
     */
    @SubscribeEvent
    public static void onBlockRightClick(PlayerInteractEvent.RightClickBlock event) {
        //ch
        handleStripping(event);
    }

    /**
     * 处理去皮逻辑
     */
    private static void handleStripping(PlayerInteractEvent.RightClickBlock event) {
        // 检查玩家是否拿着斧头
        if (!event.getItemStack().getItem().canPerformAction(
                event.getItemStack(), ToolActions.AXE_STRIP)) {
            return;
        }

        BlockState state = event.getLevel().getBlockState(event.getPos());
        Optional<Block> strippedBlock = getStrippedBlock(state.getBlock());

        if (strippedBlock.isPresent()) {
            // 保留原方块的朝向属性
            BlockState newState = strippedBlock.get().defaultBlockState();
            if (state.hasProperty(RotatedPillarBlock.AXIS)) {
                newState = newState.setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS));
            }

            // 替换方块
            event.getLevel().setBlock(event.getPos(), newState, 3);

            // 播放音效
            if (!event.getLevel().isClientSide) {
                event.getLevel().playSound(null, event.getPos(), SoundEvents.AXE_STRIP,
                        SoundSource.BLOCKS, 1.0F, 1.0F);
            }

            // 消耗耐久
            if (event.getEntity() != null && !event.getLevel().isClientSide) {
                event.getItemStack().hurtAndBreak(1, event.getEntity(),
                        (player) -> player.broadcastBreakEvent(event.getHand()));
            }

            event.setCanceled(true);
        }
    }

    /**
     * 清空所有注册的映射
     */
    public static void clearAllMappings() {
        STRIPPING_MAP.clear();
    }
}

