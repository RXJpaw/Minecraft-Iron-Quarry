package pw.rxj.iron_quarry.util;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

public class HeldItem<T extends ItemLike> {
    public final ItemStack stack;
    public final T item;

    private HeldItem(ItemStack stack, T item) {
        this.stack = stack;
        this.item = item;
    }

    public static <T extends ItemLike> @Nullable HeldItem<T> ofAnyHand(Player player, Class<T> clazz) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            ItemLike item = ItemUtil.getBlockOrItem(stack);
            if(clazz.isInstance(item)) return new HeldItem<>(stack, clazz.cast(item));
        }

        return null;
    }
}
