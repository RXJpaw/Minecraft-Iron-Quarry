package pw.rxj.iron_quarry.screen;

import net.minecraft.client.ScrollWheelHandler;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector2i;
import pw.rxj.iron_quarry.Global;
import pw.rxj.iron_quarry.Main;
import pw.rxj.iron_quarry.data.VoidFilterComponent;
import pw.rxj.iron_quarry.gui.TrackableZone;
import pw.rxj.iron_quarry.render.RenderUtil;
import pw.rxj.iron_quarry.types.VoidFilterMode;
import pw.rxj.iron_quarry.util.ReadableString;
import pw.rxj.iron_quarry.util.ZUtil;

import java.util.Optional;

public class VoidFilterScreen extends AbstractTappableContainerScreen<VoidFilterScreenHandler> {
    private static final Identifier INVENTORY_LOCATION = Identifier.fromNamespaceAndPath(Main.MOD_ID, "textures/gui/void_filter_interface.png");
    private static final Identifier TAG_SPRITE = Identifier.fromNamespaceAndPath(Main.MOD_ID, "void_filter/tag");
    private static final Identifier SWITCH_DESTROY_LISTED_SPRITE = Identifier.fromNamespaceAndPath(Main.MOD_ID, "void_filter/switch_destroy_listed");
    private static final Identifier SWITCH_KEEP_LISTED_SPRITE = Identifier.fromNamespaceAndPath(Main.MOD_ID, "void_filter/switch_keep_listed");
    private static final Identifier CONFIRM_TAGS_SPRITE = Identifier.fromNamespaceAndPath(Main.MOD_ID, "void_filter/confirm_tags");

    private static final int CHANGED_TAG_COLOR = ARGB.color(0x60, Global.RGB_WARNING);

    private final TrackableZone ModeButton = TrackableZone.empty();
    private final TrackableZone ConfirmTagsButton = TrackableZone.empty();

    private final ScrollWheelHandler scrollWheelHandler = new ScrollWheelHandler();
    private final VoidFilterEntryTooltip entryTooltip;

    public VoidFilterScreen(VoidFilterScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title, 176, 114 + VoidFilterComponent.ROWS * 18);

        this.inventoryLabelY = this.imageHeight - 94;
        this.entryTooltip = VoidFilterEntryTooltip.of(this.menu, this.minecraft, this.font);
    }

    @Override
    protected boolean isTappable(Slot slot) {
        return this.menu.isFilterSlot(slot.index);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractBackground(context, mouseX, mouseY, delta);

        int backgroundX = this.leftPos;
        int backgroundY = this.topPos;

        RenderUtil.drawTexture(context, INVENTORY_LOCATION, backgroundX, backgroundY, 0, 0, this.imageWidth, this.imageHeight);

        //Mode Button
        ModeButton.consume(TrackableZone.Zone.from(backgroundX + this.imageWidth - 8 - 12, backgroundY + 4, 12, 12), mouseX, mouseY);
        drawButton(context, ModeButton, this.menu.getMode() == VoidFilterMode.KEEP_LISTED ? SWITCH_KEEP_LISTED_SPRITE : SWITCH_DESTROY_LISTED_SPRITE);

        //Confirm Tags Button
        if(!this.menu.hasChangedTags()) {
            ConfirmTagsButton.consume(TrackableZone.Zone.empty(), mouseX, mouseY); return;
        }

        ConfirmTagsButton.consume(TrackableZone.Zone.from(ModeButton.zone.x - 2 - 12, ModeButton.zone.y, 12, 12), mouseX, mouseY);
        drawButton(context, ConfirmTagsButton, CONFIRM_TAGS_SPRITE);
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
        if(!this.isHoveringFilterSlot()) this.entryTooltip.resetTagItemsRow();
        if(!this.menu.getCarried().isEmpty()) return;

        if(ModeButton.isMouseOver(mouseX, mouseY)) {
            context.setTooltipForNextFrame(this.font, ReadableString.translatable("screen.iron_quarry.void_filter.tooltip.switch_to_" + this.menu.getMode().toggled().getName()), mouseX, mouseY);
        } else if(ConfirmTagsButton.isMouseOver(mouseX, mouseY)) {
            context.setTooltipForNextFrame(this.font, ReadableString.translatable("screen.iron_quarry.void_filter.tooltip.confirm_tags"), mouseX, mouseY);
        } else if(this.isHoveringFilterSlot()) {
            this.entryTooltip.extract(context, this.hoveredSlot.getContainerSlot(), mouseX, mouseY);
        } else {
            super.extractTooltip(context, mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        if(click.button() == 0 && ModeButton.isMouseOver((int) click.x(), (int) click.y())) {
            this.pressButton(VoidFilterScreenHandler.MODE_BUTTON);

            return true;
        }
        if(click.button() == 0 && ConfirmTagsButton.isMouseOver((int) click.x(), (int) click.y())) {
            this.pressButton(VoidFilterScreenHandler.CONFIRM_TAGS_BUTTON);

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
            this.entryTooltip.scrollTagItems(this.hoveredSlot.getContainerSlot(), backwards);
        } else {
            this.pressCycleTagButton(this.hoveredSlot.getContainerSlot(), backwards);
        }

        return true;
    }

    private boolean isHoveringFilterSlot() {
        return this.hoveredSlot != null && this.menu.isFilterSlot(this.hoveredSlot.index);
    }
    private void pressButton(int type) {
        if(this.minecraft.gameMode == null || this.minecraft.getCameraEntity() == null) return;

        this.minecraft.getCameraEntity().playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.2F, 1.0F);

        Optional<Byte> buttonId = VoidFilterScreenHandler.Buttons.toByte(type, 0, 0);
        buttonId.ifPresent(id -> this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id));
    }
    private void pressCycleTagButton(int slot, boolean backwards) {
        if(this.minecraft.gameMode == null) return;

        Optional<Byte> buttonId = VoidFilterScreenHandler.Buttons.toByte(VoidFilterScreenHandler.CYCLE_TAG_BUTTON, slot, backwards ? 1 : 0);
        buttonId.ifPresent(id -> this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id));
    }

    private static void drawButton(GuiGraphicsExtractor context, TrackableZone button, Identifier iconSprite) {
        TrackableZone.Zone zone = button.zone;

        RenderUtil.drawSprite(context, button.isMouseOver() ? QuarryBlockScreen.BUTTON_HIGHLIGHTED_SPRITE : QuarryBlockScreen.BUTTON_SPRITE, zone.x, zone.y, zone.width, zone.height);
        RenderUtil.drawSprite(context, iconSprite, zone.x + 1, zone.y + 1, 9, 8);
    }
    public static void drawTagMarker(GuiGraphicsExtractor context, VoidFilterComponent.Entry entry, int itemX, int itemY) {
        if(entry.hasTag()) RenderUtil.drawSprite(context, TAG_SPRITE, itemX + 9, itemY, 7, 7);
    }
}
