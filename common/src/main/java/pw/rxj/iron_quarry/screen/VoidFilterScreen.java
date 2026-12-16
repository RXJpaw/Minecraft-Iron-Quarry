package pw.rxj.iron_quarry.screen;

import net.minecraft.ChatFormatting;
import net.minecraft.client.ScrollWheelHandler;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector2i;
import pw.rxj.iron_quarry.Global;
import pw.rxj.iron_quarry.Main;
import pw.rxj.iron_quarry.data.VoidFilterComponent;
import pw.rxj.iron_quarry.gui.CustomTooltipData;
import pw.rxj.iron_quarry.gui.TooltipVoidFilterData;
import pw.rxj.iron_quarry.render.RenderUtil;
import pw.rxj.iron_quarry.types.VoidFilterMode;
import pw.rxj.iron_quarry.util.ReadableString;
import pw.rxj.iron_quarry.util.TrackableZone;
import pw.rxj.iron_quarry.util.ZUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VoidFilterScreen extends AbstractContainerScreen<VoidFilterScreenHandler> {
    private static final Identifier INVENTORY_LOCATION = Identifier.fromNamespaceAndPath(Main.MOD_ID, "textures/gui/void_filter_interface.png");
    private static final Identifier TAG_SPRITE = Identifier.fromNamespaceAndPath(Main.MOD_ID, "void_filter/tag");
    private static final Identifier SWITCH_DESTROY_LISTED_SPRITE = Identifier.fromNamespaceAndPath(Main.MOD_ID, "void_filter/switch_destroy_listed");
    private static final Identifier SWITCH_KEEP_LISTED_SPRITE = Identifier.fromNamespaceAndPath(Main.MOD_ID, "void_filter/switch_keep_listed");
    private static final Identifier CONFIRM_TAGS_SPRITE = Identifier.fromNamespaceAndPath(Main.MOD_ID, "void_filter/confirm_tags");

    private static final int CHANGED_TAG_COLOR = ARGB.color(0x60, Global.RGB_WARNING);
    private static final int MAX_MATCH_OPTION_WIDTH = 200;
    private static final int MATCH_OPTION_LINES = 7;
    private static final String STALE_TAG_MARKER = " ⚠";

    private final TrackableZone ModeButton = TrackableZone.empty();
    private final TrackableZone ConfirmTagsButton = TrackableZone.empty();

    private final ScrollWheelHandler scrollWheelHandler = new ScrollWheelHandler();

    private @Nullable TagKey<Item> tagItemsTag = null;
    private int tagItemsSlot = -1;
    private int tagItemsRow = 0;

    private @Nullable Holder<Item> tooltipWidthItem = null;
    private List<TagKey<Item>> tooltipWidthTags = List.of();
    private int tooltipWidth = 0;

    public VoidFilterScreen(VoidFilterScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title, 176, 114 + VoidFilterComponent.ROWS * 18);

        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractBackground(context, mouseX, mouseY, delta);

        int backgroundX = this.leftPos;
        int backgroundY = this.topPos;

        RenderUtil.drawTexture(context, INVENTORY_LOCATION, backgroundX, backgroundY, 0, 0, this.imageWidth, this.imageHeight);

        //Mode Button
        ModeButton.consume(TrackableZone.Zone.from(backgroundX + this.imageWidth - 8 - 12, backgroundY + 4, 12, 12), mouseX, mouseY);

        TrackableZone.Zone zone = ModeButton.zone;
        RenderUtil.drawSprite(context, ModeButton.isMouseOver(mouseX, mouseY) ? QuarryBlockScreen.BUTTON_HIGHLIGHTED_SPRITE : QuarryBlockScreen.BUTTON_SPRITE, zone.x, zone.y, zone.width, zone.height);
        RenderUtil.drawSprite(context, this.menu.getMode() == VoidFilterMode.KEEP_LISTED ? SWITCH_KEEP_LISTED_SPRITE : SWITCH_DESTROY_LISTED_SPRITE, zone.x + 1, zone.y + 1, 9, 8);

        //Confirm Tags Button
        if(!this.menu.hasChangedTags()) {
            ConfirmTagsButton.consume(TrackableZone.Zone.empty(), mouseX, mouseY); return;
        }

        ConfirmTagsButton.consume(TrackableZone.Zone.from(zone.x - 2 - 12, zone.y, 12, 12), mouseX, mouseY);

        TrackableZone.Zone confirmZone = ConfirmTagsButton.zone;
        RenderUtil.drawSprite(context, ConfirmTagsButton.isMouseOver(mouseX, mouseY) ? QuarryBlockScreen.BUTTON_HIGHLIGHTED_SPRITE : QuarryBlockScreen.BUTTON_SPRITE, confirmZone.x, confirmZone.y, confirmZone.width, confirmZone.height);
        RenderUtil.drawSprite(context, CONFIRM_TAGS_SPRITE, confirmZone.x + 1, confirmZone.y + 1, 9, 8);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor context, int mouseX, int mouseY) {
        Component modeText = ReadableString.translatable("screen.iron_quarry.void_filter." + this.menu.getMode().getName());
        context.text(this.font, modeText, this.titleLabelX, this.titleLabelY, CommonColors.DARK_GRAY, false);

        context.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, CommonColors.DARK_GRAY, false);
    }

    @Override
    protected void extractSlot(GuiGraphicsExtractor context, Slot slot, int mouseX, int mouseY) {
        if(!this.menu.isFilterSlot(slot.index)) {
            super.extractSlot(context, slot, mouseX, mouseY); return;
        }

        VoidFilterComponent.Entry entry = this.menu.getEntry(slot.getContainerSlot());
        if(entry == null) return;

        ItemStack stack = slot == this.hoveredSlot ? entry.getStack() : entry.getDisplayStack();

        if(entry.isTagChanged()) RenderUtil.fill(context, slot.x, slot.y, 16, 16, CHANGED_TAG_COLOR);
        context.item(stack, slot.x, slot.y, slot.x + slot.y * this.imageWidth);
        context.itemDecorations(this.font, stack, slot.x, slot.y);
        drawTagMarker(context, entry, slot.x, slot.y);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor context, int mouseX, int mouseY) {
        if(!this.isHoveringFilterSlot()) this.tagItemsSlot = -1;
        if(!this.menu.getCarried().isEmpty()) return;

        if(ModeButton.isMouseOver(mouseX, mouseY)) {
            context.setTooltipForNextFrame(this.font, ReadableString.translatable("screen.iron_quarry.void_filter.tooltip.switch_to_" + this.menu.getMode().toggled().getName()), mouseX, mouseY);
        } else if(ConfirmTagsButton.isMouseOver(mouseX, mouseY)) {
            context.setTooltipForNextFrame(this.font, ReadableString.translatable("screen.iron_quarry.void_filter.tooltip.confirm_tags"), mouseX, mouseY);
        } else if(this.isHoveringFilterSlot()) {
            VoidFilterComponent.Entry entry = this.menu.getEntry(this.hoveredSlot.getContainerSlot());
            if(entry == null) return;

            List<TagKey<Item>> tags = this.menu.getTagOptions(this.hoveredSlot.getContainerSlot());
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
                int firstRow = this.getTagItemsRow(this.hoveredSlot.getContainerSlot(), tag);

                tooltip.add(this.getTagItemsLine(ZUtil.getItemsIn(tag).size(), firstRow));

                tooltipData = TooltipVoidFilterData.from(tag, firstRow, width);
            } else {
                tooltip.add(ReadableString.translatable("screen.iron_quarry.void_filter.tooltip.tag_items.hint"));
            }

            tooltip.add(CustomTooltipData.MARKER);

            context.setTooltipForNextFrame(this.font, tooltip, Optional.of(tooltipData), mouseX, mouseY);
        } else {
            super.extractTooltip(context, mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        if(click.button() == 0 && ModeButton.isMouseOver((int) click.x(), (int) click.y())) {
            this.pressModeButton();

            return true;
        }
        if(click.button() == 0 && ConfirmTagsButton.isMouseOver((int) click.x(), (int) click.y())) {
            this.pressConfirmTagsButton();

            return true;
        }

        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if(!this.isHoveringFilterSlot() || !this.menu.hasEntry(this.hoveredSlot.getContainerSlot())) {
            return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        }

        Vector2i scroll = this.scrollWheelHandler.onMouseScroll(scrollX, scrollY);
        double amount = ZUtil.getScrollAmount(scroll.x, scroll.y);
        if(amount == 0) return true;

        boolean backwards = amount > 0;
        if(this.minecraft.hasShiftDown()) {
            this.scrollTagItems(backwards);
        } else {
            this.pressCycleTagButton(this.hoveredSlot.getContainerSlot(), backwards);
        }

        return true;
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
    private void scrollTagItems(boolean backwards) {
        VoidFilterComponent.Entry entry = this.menu.getEntry(this.hoveredSlot.getContainerSlot());
        if(entry == null || !entry.hasTag()) return;

        int row = this.getTagItemsRow(this.hoveredSlot.getContainerSlot(), entry.getTag());
        this.tagItemsRow = Mth.clamp(row + (backwards ? -1 : 1), 0, getMaxTagItemsRow(entry.getTag()));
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
        return Math.max(0, TooltipVoidFilterData.getRows(ZUtil.getItemsIn(tag).size()) - TooltipVoidFilterData.TAG_PREVIEW_ROWS);
    }
    private int getTooltipWidth(VoidFilterComponent.Entry entry, List<TagKey<Item>> tags) {
        Holder<Item> item = entry.getItem();
        if(item.equals(this.tooltipWidthItem) && tags.equals(this.tooltipWidthTags)) return this.tooltipWidth;

        int width = this.font.width(ReadableString.translatable("screen.iron_quarry.void_filter.tooltip.tag_items.hint"));
        if(entry.isTagChanged()) width = Math.max(width, this.font.width(this.getChangedTagLine()));
        if(!entry.isMissingItem()) width = Math.max(width, this.getMatchOptionsWidth(item, tags));

        for (TagKey<Item> tag : tags) {
            int tagItems = ZUtil.getItemsIn(tag).size();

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
    private boolean isHoveringFilterSlot() {
        return this.hoveredSlot != null && this.menu.isFilterSlot(this.hoveredSlot.index);
    }
    private void pressModeButton() {
        if(this.minecraft.gameMode == null || this.minecraft.getCameraEntity() == null) return;

        this.minecraft.getCameraEntity().playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.2F, 1.0F);

        Optional<Byte> buttonId = VoidFilterScreenHandler.Buttons.toByte(VoidFilterScreenHandler.MODE_BUTTON, 0, 0);
        buttonId.ifPresent(id -> this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id));
    }
    private void pressConfirmTagsButton() {
        if(this.minecraft.gameMode == null || this.minecraft.getCameraEntity() == null) return;

        this.minecraft.getCameraEntity().playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.2F, 1.0F);

        Optional<Byte> buttonId = VoidFilterScreenHandler.Buttons.toByte(VoidFilterScreenHandler.CONFIRM_TAGS_BUTTON, 0, 0);
        buttonId.ifPresent(id -> this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id));
    }
    private void pressCycleTagButton(int slot, boolean backwards) {
        if(this.minecraft.gameMode == null) return;

        Optional<Byte> buttonId = VoidFilterScreenHandler.Buttons.toByte(VoidFilterScreenHandler.CYCLE_TAG_BUTTON, slot, backwards ? 1 : 0);
        buttonId.ifPresent(id -> this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id));
    }

    public static void drawTagMarker(GuiGraphicsExtractor context, VoidFilterComponent.Entry entry, int itemX, int itemY) {
        if(entry.hasTag()) RenderUtil.drawSprite(context, TAG_SPRITE, itemX + 9, itemY, 7, 7);
    }
}
