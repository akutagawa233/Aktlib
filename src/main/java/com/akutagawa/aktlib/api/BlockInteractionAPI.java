package com.akutagawa.aktlib.api;

import com.akutagawa.aktlib.event.server.BlockInteractionHandler;
import com.akutagawa.aktlib.init.ModInitializationHandler;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.fml.util.thread.EffectiveSide;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.function.Supplier;

public class BlockInteractionAPI {
    /**
     * 注册去皮关系（使用Supplier延迟获取）
     */
    public static void registerStripping(Supplier<Block> original, Supplier<Block> stripped) {
        // 如果已经在主线程，直接注册
        if (EffectiveSide.get().isServer() && ServerLifecycleHooks.getCurrentServer() != null) {
            BlockInteractionHandler.registerStripping(original.get(), stripped.get());
        } else {
            // 否则通过初始化管理器注册
            ModInitializationHandler.registerMainThreadTask(() -> {
                BlockInteractionHandler.registerStripping(original.get(), stripped.get());
            });
        }
    }
}
