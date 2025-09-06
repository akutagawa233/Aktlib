package com.akutagawa.aktlib.gui.container;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class ContainerMenuNormalSlot extends BaseContainerMenu {
    private final int slotCount, slotNormal, slotNormalCount;

    protected ContainerMenuNormalSlot(@Nullable MenuType<?> pMenuType, int pContainerId, BlockPos pos, Block targetblock, int slotCount, int slotNormal, int slotNormalCount) {
        super(pMenuType, pContainerId, pos, targetblock);
        this.slotCount = slotCount;
        this.slotNormal = slotNormal;
        this.slotNormalCount = slotNormalCount;
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player pPlayer, int pIndex) {
        var itemstack = ItemStack.EMPTY;
        var slot = this.slots.get(pIndex);
        if (slot.hasItem()) {
            var stack = slot.getItem();
            itemstack = stack.copy();
            if (pIndex < slotCount) {
                //判断是否可移动
                if (!this.moveItemStackTo(stack, slotCount, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                } else if (!this.moveItemStackTo(stack, slotNormal, slotNormalCount, true)) {
                    return ItemStack.EMPTY;
                }
                //事件触发相关
                if (itemstack.getCount() == 0) {
                    slot.set(ItemStack.EMPTY);
                } else {
                    slot.setChanged();
                }
                slot.onTake(pPlayer, stack);
            }
        }
        return itemstack;
    }

}
