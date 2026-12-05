package com.huziyang520.studybound.menu;

import com.huziyang520.studybound.GeographyNodes;
import com.huziyang520.studybound.StudyboundRegistry;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

/**
 * Ten filtered knowledge slots on the solar board plus the vanilla player inventory.
 * The same slot order is used on both sides so the menu synchronises normally.
 */
public class HandbookMenu extends AbstractContainerMenu {

    public static final int BOARD_SLOTS = GeographyNodes.ALL.size();

    private final ItemStackHandler handler;

    public HandbookMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new ItemStackHandler(BOARD_SLOTS));
    }

    public HandbookMenu(int containerId, Inventory playerInventory, ItemStackHandler handler) {
        super(StudyboundMenus.HANDBOOK.get(), containerId);
        this.handler = handler;

        for (int i = 0; i < BOARD_SLOTS; i++) {
            addSlot(new BoardSlot(handler, i, HandbookLayout.boardSlotX(i), HandbookLayout.boardSlotY(i),
                    GeographyNodes.ALL.get(i).id()));
        }
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(playerInventory, column + row * 9 + 9,
                        HandbookLayout.playerSlotX(column), HandbookLayout.playerSlotY(row)));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(playerInventory, column,
                    HandbookLayout.playerSlotX(column), HandbookLayout.hotbarSlotY()));
        }
    }

    public ItemStackHandler handler() {
        return handler;
    }

    public int unlockedCount() {
        int count = 0;
        for (int i = 0; i < BOARD_SLOTS; i++) {
            if (!slots.get(i).getItem().isEmpty()) {
                count++;
            }
        }
        return count;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) {
            return ItemStack.EMPTY;
        }
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        if (index < BOARD_SLOTS) {
            if (!moveItemStackTo(stack, BOARD_SLOTS, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, 0, BOARD_SLOTS, false)) {
            int mainStart = BOARD_SLOTS;
            int mainEnd = BOARD_SLOTS + 27;
            if (index < mainEnd) {
                if (!moveItemStackTo(stack, mainEnd, slots.size(), false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!moveItemStackTo(stack, mainStart, mainEnd, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == copy.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.isAlive();
    }

    @SuppressWarnings("removal")
    private static final class BoardSlot extends SlotItemHandler {
        private final String node;

        private BoardSlot(ItemStackHandler handler, int index, int x, int y, String node) {
            super(handler, index, x, y);
            this.node = node;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            Item fragment = StudyboundRegistry.fragmentItem(node);
            return fragment != null && stack.is(fragment) && super.mayPlace(stack);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }
}
