package com.akutagawa.aktlib.gui.container;


import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class BaseContainerMenu extends AbstractContainerMenu {
    private final BlockPos pos;
    private final Block targetblock;

    protected BaseContainerMenu(@Nullable MenuType<?> pMenuType, int pContainerId, BlockPos pos, Block targetblock) {
        super(pMenuType, pContainerId);
        this.pos = pos;
        this.targetblock = targetblock;
    }

    public int addSlotLine(Container container, int index, int x, int y, int amount, int dx) {
        for (int i = 0; i < amount; i++) {
            addSlot(new Slot(container, index, x, y));
            x += dx;
            index++;
        }
        return index;
    }

    public int addSlotGrid(Container container, int index, int x, int y, int xAmount, int dx, int yAmount, int yx) {
        for (int i = 0; i < yAmount; i++) {
            // 添加单行格子
            index = addSlotLine(container, index, x, y, xAmount, dx);
            y += yx;
        }
        return index;
    }

    public void addPlayerInventory(Container playerContainer, int x, int y) {
        addSlotGrid(playerContainer, 9, x, y, 9, 18, 3, 18);
        y += 58;
        addSlotLine(playerContainer, 0, x, y, 9, 18);
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return stillValid(ContainerLevelAccess.create(player.level(), pos), player, targetblock);
    }
}
