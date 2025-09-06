package com.akutagawa.aktlib.gui.slots;

import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;

@ParametersAreNonnullByDefault
public class RestrictedSlot extends SlotItemHandler {
    // 槽位类型枚举
    public enum SlotType {
        INPUT_ONLY,   // 只能输入
        OUTPUT_ONLY,  // 只能输出
        BOTH          // 可输入输出
    }

    private TagKey<Item> allowedTag = null;
    private Set<Item> allowedItems = new HashSet<>();
    private Set<Item> excludedItems = new HashSet<>();

    public RestrictedSlot setAllowedTag(TagKey<Item> tag) {
        this.allowedTag = tag;
        return this;
    }

    public RestrictedSlot setAllowedItems(Item... items) {
        this.allowedItems = new HashSet<>(Arrays.asList(items));
        return this;
    }

    public RestrictedSlot setExcludedItems(Item... items) {
        this.excludedItems = new HashSet<>(Arrays.asList(items));
        return this;
    }

    private final Predicate<ItemStack> itemValidator;

    private final SlotType slotType;

    public RestrictedSlot(IItemHandler itemHandler, int index, int xPosition, int yPosition,
                          SlotType slotType, Predicate<ItemStack> itemValidator) {
        super(itemHandler, index, xPosition, yPosition);
        this.slotType = slotType;
        this.itemValidator = itemValidator;
    }

    public RestrictedSlot(IItemHandler itemHandler, int index, int xPosition, int yPosition,
                          SlotType slotType) {
        this(itemHandler, index, xPosition, yPosition, slotType, stack -> true);
    }


    @Override
    public boolean mayPlace(@Nonnull ItemStack stack) {
        Item item = stack.getItem();

        // 1. 首先检查排除列表
        if (!excludedItems.isEmpty() && excludedItems.contains(item)) {
            return false;
        }

        boolean isAllowed = false;  // 默认不允许放置

        // 2. 检查是否有明确的允许条件
        if (!allowedItems.isEmpty() || allowedTag != null) {
            // 2.1 检查允许的物品列表
            if (!allowedItems.isEmpty() && allowedItems.contains(item)) {
                isAllowed = true;
            }
            // 2.2 检查允许的标签（只有当不允许物品列表未匹配时才检查）
            else if (allowedTag != null && stack.is(allowedTag)) {
                isAllowed = true;
            }
        }
        // 3. 如果没有设置任何允许条件，默认允许（但还要检查其他条件）
        else {
            isAllowed = true;
        }

        // 4. 检查槽位类型和自定义验证器
        return isAllowed &&
                (slotType != SlotType.OUTPUT_ONLY) &&
                itemValidator.test(stack);
    }

    @Override
    public boolean mayPickup(Player player) {
        // 控制是否能取出物品
        return slotType == SlotType.OUTPUT_ONLY || slotType == SlotType.BOTH;
    }
}
