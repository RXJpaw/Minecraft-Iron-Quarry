package pw.rxj.iron_quarry.util;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ItemUtil {
    public static ItemLike getBlockOrItem(ItemStack stack) {
        if(stack.getItem() instanceof BlockItem blockItem) {
            return blockItem.getBlock();
        }

        return stack.getItem();
    }

    public static boolean matchesWithoutComponents(ItemStack stack1, ItemStack stack2, DataComponentType<?>... components) {
        return ItemStack.matches(copyWithoutComponents(stack1, components), copyWithoutComponents(stack2, components));
    }
    public static ItemStack copyWithoutComponents(ItemStack stack, DataComponentType<?>... components) {
        ItemStack copy = stack.copy();
        for (DataComponentType<?> component : components) {
            copy.remove(component);
        }

        return copy;
    }

    public static int getEnchantmentLevel(ItemStack stack, ResourceKey<Enchantment> enchantment) {
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : stack.getEnchantments().entrySet()) {
            if(entry.getKey().is(enchantment)) return entry.getIntValue();
        }

        return 0;
    }

    public static List<Item> getItemsIn(TagKey<Item> tag) {
        List<Item> items = new ArrayList<>();
        BuiltInRegistries.ITEM.getTagOrEmpty(tag).forEach(entry -> items.add(entry.value()));

        return items;
    }

    public static List<TagKey<Item>> getSortedTags(Holder<Item> item) {
        return item.tags()
                .sorted(Comparator.comparing((TagKey<Item> tag) -> !tag.location().getNamespace().equals("c")).thenComparing(tag -> tag.location().toString()))
                .toList();
    }
}
