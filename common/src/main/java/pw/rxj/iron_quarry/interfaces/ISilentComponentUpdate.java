package pw.rxj.iron_quarry.interfaces;

import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import pw.rxj.iron_quarry.util.ItemUtil;

public interface ISilentComponentUpdate {
    boolean isSilentHeldItemUpdate(ItemStack oldStack, ItemStack newStack);
    boolean isSilentBystanderUpdate(ItemStack oldStack, ItemStack newStack);

    static boolean isSilentForHolder(ItemStack oldStack, ItemStack newStack) {
        ISilentComponentUpdate silentComponentUpdate = from(oldStack, newStack);

        return silentComponentUpdate != null && silentComponentUpdate.isSilentHeldItemUpdate(oldStack, newStack);
    }
    static boolean isSilentForBystanders(ItemStack oldStack, ItemStack newStack) {
        ISilentComponentUpdate silentComponentUpdate = from(oldStack, newStack);

        return silentComponentUpdate != null && silentComponentUpdate.isSilentBystanderUpdate(oldStack, newStack);
    }

    private static @Nullable ISilentComponentUpdate from(ItemStack oldStack, ItemStack newStack) {
        if(oldStack == newStack || !oldStack.is(newStack.getItem())) return null;

        return ItemUtil.getBlockOrItem(oldStack) instanceof ISilentComponentUpdate silentComponentUpdate ? silentComponentUpdate : null;
    }
}
