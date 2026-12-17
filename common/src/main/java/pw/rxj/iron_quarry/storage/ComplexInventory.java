package pw.rxj.iron_quarry.storage;

import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ComplexInventory extends SimpleContainer {
    public ComplexInventory(int size){
        super(size);
    }
    public static ComplexInventory ofSize(int size) {
        return new ComplexInventory(size);
    }

    public boolean canInsert(ItemStack stack) {
        return this.getInsertableCount(stack) >= stack.getCount();
    }
    public boolean canInsertAll(List<ItemStack> stacks) {
        if(stacks.size() <= 1) return stacks.stream().allMatch(this::canInsert);

        ComplexInventory clone = this.copy();

        for (ItemStack stack : stacks) {
            if(!clone.canInsert(stack)) return false;

            clone.addItem(stack);
        }

        return true;
    }
    @Override
    public boolean canAddItem(ItemStack stack) {
        return this.canPlaceItem(0, stack) && super.canAddItem(stack);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return super.canPlaceItem(slot, stack);
    }
    public boolean canPlaceAll(List<ItemStack> stacks) {
        return stacks.stream().allMatch(stack -> this.canPlaceItem(0, stack));
    }

    protected ComplexInventory copy() {
        return Copy.of(this);
    }

    public int getInsertableCount(ItemStack stack) {
        if(stack.isEmpty() || !this.canPlaceItem(0, stack)) return 0;

        int maxStackSize = this.getMaxStackSize(stack);
        int insertableCount = 0;

        for (ItemStack target : this.items) {
            if(target.isEmpty()) {
                insertableCount += maxStackSize;
            } else if(ItemStack.isSameItemSameComponents(target, stack)) {
                insertableCount += Math.max(0, maxStackSize - target.getCount());
            }
        }

        return insertableCount;
    }

    public ItemContainerContents toOccupancyContents() {
        return ItemContainerContents.fromItems(this.items.stream()
                .map(stack -> stack.isEmpty() ? ItemStack.EMPTY : new ItemStack(stack.getItem()))
                .toList());
    }
    public int occupiedSlots() {
        java.util.Iterator<ItemStack> stacks = this.items.iterator();
        int occupiedSlots = 0;

        for (int i = 0; stacks.hasNext(); i++) {
            ItemStack stack = stacks.next();

            if(!stack.isEmpty()) occupiedSlots++;
        }

        return occupiedSlots;
    }

    public void write(ValueOutput view){
        ContainerHelper.saveAllItems(view, this.items);
    }
    public void read(ValueInput view){
        this.clearContent();

        ContainerHelper.loadAllItems(view, this.items);
    }

    public void read(@Nullable ItemContainerContents contents){
        if(contents == null) return;

        contents.copyInto(this.items);
    }

    private static class Copy extends ComplexInventory {
        private final ComplexInventory original;

        private Copy(ComplexInventory original) {
            super(original.getContainerSize());

            this.original = original;

            for (int i = 0; i < this.getContainerSize(); i++) {
                this.setItem(i, original.getItem(i).copy());
            }
        }
        private static Copy of(ComplexInventory original) {
            return new Copy(original);
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return this.original.canPlaceItem(slot, stack);
        }
        @Override
        public int getMaxStackSize() {
            return this.original.getMaxStackSize();
        }
        @Override
        public int getMaxStackSize(ItemStack stack) {
            return this.original.getMaxStackSize(stack);
        }
    }
}
