package pw.rxj.iron_quarry.util;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ItemTagHashes {
    private static final Map<TagKey<Item>, Integer> HASHES = new ConcurrentHashMap<>();

    private ItemTagHashes() {

    }

    public static int get(TagKey<Item> tag) {
        return HASHES.computeIfAbsent(tag, ItemTagHashes::compute);
    }
    public static void clear() {
        HASHES.clear();
    }

    private static int compute(TagKey<Item> tag) {
        List<String> itemIds = new ArrayList<>();
        for (Holder<Item> item : BuiltInRegistries.ITEM.getTagOrEmpty(tag)) {
            itemIds.add(item.getRegisteredName());
        }
        itemIds.sort(Comparator.naturalOrder());

        return String.join(",", itemIds).hashCode();
    }
}
