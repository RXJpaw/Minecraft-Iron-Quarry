package pw.rxj.iron_quarry.screen;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;
import pw.rxj.iron_quarry.data.VoidFilterComponent;
import pw.rxj.iron_quarry.gui.CustomTooltipData;
import pw.rxj.iron_quarry.gui.TooltipVoidFilterData;
import pw.rxj.iron_quarry.render.RenderUtil;
import pw.rxj.iron_quarry.util.ItemUtil;
import pw.rxj.iron_quarry.util.ReadableString;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VoidFilterEntryTooltip {
    private static final int MAX_MATCH_OPTION_WIDTH = 200;
    private static final int MATCH_OPTION_LINES = 7;
    private static final String STALE_TAG_MARKER = " ⚠";

    private final VoidFilterScreenHandler menu;
    private final Minecraft minecraft;
    private final Font font;

    private @Nullable TagKey<Item> tagItemsTag = null;
    private int tagItemsSlot = -1;
    private int tagItemsRow = 0;

    private @Nullable Holder<Item> tooltipWidthItem = null;
    private List<TagKey<Item>> tooltipWidthTags = List.of();
    private int tooltipWidth = 0;

    private VoidFilterEntryTooltip(VoidFilterScreenHandler menu, Minecraft minecraft, Font font) {
        this.menu = menu;
        this.minecraft = minecraft;
        this.font = font;
    }

    public static VoidFilterEntryTooltip of(VoidFilterScreenHandler menu, Minecraft minecraft, Font font) {
        return new VoidFilterEntryTooltip(menu, minecraft, font);
    }

    public void extract(GuiGraphicsExtractor context, int slot, int mouseX, int mouseY) {
        VoidFilterComponent.Entry entry = this.menu.getEntry(slot);
        if(entry == null) return;

        List<TagKey<Item>> tags = this.menu.getTagOptions(slot);
        List<Component> tooltip = new ArrayList<>();
        tooltip.add(entry.isMissingItem() ? ReadableString.translatable("screen.iron_quarry.void_filter.tooltip.missing_item") : entry.getStack().getStyledHoverName());
        if(entry.isMissingItem() || this.minecraft.options.advancedItemTooltips) tooltip.add(Component.literal(entry.getItemId().toString()).withStyle(ChatFormatting.DARK_GRAY));
        if(entry.isTagStale()) {
            tooltip.add(this.getStaleTagLine());
        } else if(entry.isTagChanged()) {
            tooltip.add(this.getChangedTagLine());
        }
        tooltip.add(ReadableString.space());

        if(tags.isEmpty()) {
            tooltip.add(ReadableString.translatable(entry.isMissingItem() ? "screen.iron_quarry.void_filter.tooltip.nothing" : "screen.iron_quarry.void_filter.tooltip.item"));
            context.setComponentTooltipForNextFrame(this.font, tooltip, mouseX, mouseY); return;
        }

        if(entry.isMissingItem()) {
            tooltip.add(this.getMatchesTagLine(entry.getTag()));
        } else {
            this.appendMatchOptions(entry, tags, tooltip);
        }

        int width = this.getTooltipWidth(entry, tags);
        TagKey<Item> tag = entry.getTag();
        TooltipVoidFilterData tooltipData = TooltipVoidFilterData.spacer(width);

        tooltip.add(ReadableString.space());

        if(tag == null) {
            tooltip.add(ReadableString.translatable("screen.iron_quarry.void_filter.tooltip.scroll"));
        } else if(this.minecraft.hasShiftDown()) {
            int firstRow = this.getTagItemsRow(slot, tag);

            tooltip.add(this.getTagItemsLine(ItemUtil.getItemsIn(tag).size(), firstRow));

            tooltipData = TooltipVoidFilterData.from(tag, firstRow, width);
        } else {
            tooltip.add(ReadableString.translatable("screen.iron_quarry.void_filter.tooltip.tag_items.hint"));
        }

        tooltip.add(CustomTooltipData.MARKER);

        context.setTooltipForNextFrame(this.font, tooltip, Optional.of(tooltipData), mouseX, mouseY);
    }
    public void scrollTagItems(int slot, boolean backwards) {
        VoidFilterComponent.Entry entry = this.menu.getEntry(slot);
        if(entry == null || !entry.hasTag()) return;

        int row = this.getTagItemsRow(slot, entry.getTag());
        this.tagItemsRow = Mth.clamp(row + (backwards ? -1 : 1), 0, getMaxTagItemsRow(entry.getTag()));
    }
    public void resetTagItemsRow() {
        this.tagItemsSlot = -1;
    }

    private void appendMatchOptions(VoidFilterComponent.Entry entry, List<TagKey<Item>> tags, List<Component> tooltip) {
        int options = tags.size() + 1;
        int selected = entry.hasTag() ? tags.indexOf(entry.getTag()) + 1 : 0;
        int first = Mth.clamp(selected - MATCH_OPTION_LINES / 2, 0, Math.max(0, options - MATCH_OPTION_LINES));
        int last = Math.min(options, first + MATCH_OPTION_LINES) - 1;

        tooltip.add(this.getMatchesLine(selected, options));

        for (int option = first; option <= last; option++) {
            if(option == first && first > 0) {
                tooltip.add(this.getMoreAboveLine(first + 1));
            } else if(option == last && last < options - 1) {
                tooltip.add(this.getMoreBelowLine(options - last));
            } else {
                tooltip.add(this.getMatchOptionLine(entry.getItem(), tags, option, option == selected));
            }
        }
    }
    private int getTagItemsRow(int slot, TagKey<Item> tag) {
        if(slot != this.tagItemsSlot || !tag.equals(this.tagItemsTag)) {
            this.tagItemsSlot = slot;
            this.tagItemsTag = tag;
            this.tagItemsRow = 0;
        }

        return this.tagItemsRow;
    }
    private static int getMaxTagItemsRow(TagKey<Item> tag) {
        return Math.max(0, TooltipVoidFilterData.getRows(ItemUtil.getItemsIn(tag).size()) - TooltipVoidFilterData.TAG_PREVIEW_ROWS);
    }
    private int getTooltipWidth(VoidFilterComponent.Entry entry, List<TagKey<Item>> tags) {
        Holder<Item> item = entry.getItem();
        if(item.equals(this.tooltipWidthItem) && tags.equals(this.tooltipWidthTags)) return this.tooltipWidth;

        int width = this.font.width(ReadableString.translatable("screen.iron_quarry.void_filter.tooltip.tag_items.hint"));
        if(!entry.isMissingItem()) width = Math.max(width, this.getMatchOptionsWidth(item, tags));
        width = Math.max(width, this.font.width(this.getChangedTagLine()));

        for (TagKey<Item> tag : tags) {
            int tagItems = ItemUtil.getItemsIn(tag).size();

            width = Math.max(width, Math.min(tagItems, TooltipVoidFilterData.COLUMNS) * 18);
            for (int row = 0; row <= getMaxTagItemsRow(tag); row++) {
                width = Math.max(width, this.font.width(this.getTagItemsLine(tagItems, row)));
            }
        }

        this.tooltipWidthItem = item;
        this.tooltipWidthTags = tags;
        this.tooltipWidth = width;

        return width;
    }
    private int getMatchOptionsWidth(Holder<Item> item, List<TagKey<Item>> tags) {
        int options = tags.size() + 1;
        int width = this.font.width(ReadableString.translatable("screen.iron_quarry.void_filter.tooltip.scroll"));
        if(tags.stream().anyMatch(tag -> !item.is(tag))) width = Math.max(width, this.font.width(this.getStaleTagLine()));

        for (int option = 0; option < options; option++) {
            width = Math.max(width, this.font.width(this.getMatchesLine(option, options)));
            width = Math.max(width, this.font.width(this.getMatchOptionLine(item, tags, option, true)));
            width = Math.max(width, this.font.width(this.getMatchOptionLine(item, tags, option, false)));
            width = Math.max(width, Math.max(this.font.width(this.getMoreAboveLine(option + 1)), this.font.width(this.getMoreBelowLine(option + 1))));
        }

        return width;
    }
    private Component getStaleTagLine() {
        return ReadableString.translatable("screen.iron_quarry.void_filter.tooltip.tag_stale");
    }
    private Component getChangedTagLine() {
        return ReadableString.translatable("screen.iron_quarry.void_filter.tooltip.tag_changed");
    }
    private Component getMatchesTagLine(TagKey<Item> tag) {
        return ReadableString.translatable("screen.iron_quarry.void_filter.tooltip.tag", RenderUtil.truncate(this.font, "#" + tag.location(), MAX_MATCH_OPTION_WIDTH));
    }
    private Component getMatchesLine(int selected, int options) {
        return ReadableString.translatable("screen.iron_quarry.void_filter.tooltip.matches", selected + 1, options);
    }
    private Component getMatchOptionLine(Holder<Item> item, List<TagKey<Item>> tags, int option, boolean selected) {
        String name = option == 0 ? Component.translatable("screen.iron_quarry.void_filter.tooltip.matches.item").getString() : this.getTagOptionName(item, tags.get(option - 1));

        return ReadableString.translatable(selected ? "screen.iron_quarry.void_filter.tooltip.matches.option.selected" : "screen.iron_quarry.void_filter.tooltip.matches.option", name);
    }
    private String getTagOptionName(Holder<Item> item, TagKey<Item> tag) {
        String name = "#" + tag.location();
        if(item.is(tag)) return RenderUtil.truncate(this.font, name, MAX_MATCH_OPTION_WIDTH);

        return RenderUtil.truncate(this.font, name, MAX_MATCH_OPTION_WIDTH - this.font.width(STALE_TAG_MARKER)) + STALE_TAG_MARKER;
    }
    private Component getMoreAboveLine(int hiddenOptions) {
        return ReadableString.translatable("screen.iron_quarry.void_filter.tooltip.matches.more_above", hiddenOptions);
    }
    private Component getMoreBelowLine(int hiddenOptions) {
        return ReadableString.translatable("screen.iron_quarry.void_filter.tooltip.matches.more_below", hiddenOptions);
    }
    private Component getTagItemsLine(int tagItems, int firstRow) {
        if(tagItems == 0) return ReadableString.translatable("screen.iron_quarry.void_filter.tooltip.tag_items.empty");
        if(tagItems <= TooltipVoidFilterData.TAG_PREVIEW_SIZE) return ReadableString.translatable("screen.iron_quarry.void_filter.tooltip.tag_items");

        int first = firstRow * TooltipVoidFilterData.COLUMNS;
        int last = Math.min(tagItems, first + TooltipVoidFilterData.TAG_PREVIEW_SIZE);

        return ReadableString.translatable("screen.iron_quarry.void_filter.tooltip.tag_items.range", first + 1, last, tagItems);
    }
}
