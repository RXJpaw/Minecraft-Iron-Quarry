package pw.rxj.iron_quarry.interfaces;

import net.minecraft.world.item.ItemStack;

import java.util.List;

public interface IBlockWithContainerItem {
    default boolean canItemFitInsideContainerItems() {
        return false;
    }
    List<ItemStack> removeItemContents(ItemStack stack);
}
