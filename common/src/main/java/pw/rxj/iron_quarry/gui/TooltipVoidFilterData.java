package pw.rxj.iron_quarry.gui;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import pw.rxj.iron_quarry.data.VoidFilterComponent;
import pw.rxj.iron_quarry.util.ItemUtil;

import java.util.List;

public class TooltipVoidFilterData implements CustomTooltipData {
    public static final int COLUMNS = VoidFilterComponent.COLUMNS;
    public static final int TAG_PREVIEW_ROWS = 3;
    public static final int TAG_PREVIEW_SIZE = COLUMNS * TAG_PREVIEW_ROWS;

    private final List<VoidFilterComponent.Entry> entries;
    private final int minWidth;

    private TooltipVoidFilterData(List<VoidFilterComponent.Entry> entries, int minWidth) {
        this.entries = entries;
        this.minWidth = minWidth;
    }

    public static TooltipVoidFilterData from(VoidFilterComponent voidFilter) {
        return new TooltipVoidFilterData(voidFilter.getSortedEntries(), 0);
    }
    public static TooltipVoidFilterData from(TagKey<Item> tag, int firstRow, int minWidth) {
        return new TooltipVoidFilterData(ItemUtil.getItemsIn(tag).stream()
                .skip((long) firstRow * COLUMNS)
                .limit(TAG_PREVIEW_SIZE)
                .map(item -> VoidFilterComponent.Entry.of(BuiltInRegistries.ITEM.wrapAsHolder(item), null))
                .toList(), minWidth);
    }
    public static TooltipVoidFilterData spacer(int minWidth) {
        return new TooltipVoidFilterData(List.of(), minWidth);
    }

    public static int getRows(int entries) {
        return (entries + COLUMNS - 1) / COLUMNS;
    }

    public List<VoidFilterComponent.Entry> getEntries() {
        return this.entries;
    }
    public int getMinWidth() {
        return this.minWidth;
    }

    @Override
    public Boolean renderAtMarker() {
        return true;
    }
}
