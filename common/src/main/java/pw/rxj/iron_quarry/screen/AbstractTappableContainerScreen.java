package pw.rxj.iron_quarry.screen;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.Nullable;
import pw.rxj.iron_quarry.gui.TrackableZone;

public abstract class AbstractTappableContainerScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {
    private @Nullable Slot pressedSlot = null;

    protected AbstractTappableContainerScreen(T handler, Inventory inventory, Component title, int imageWidth, int imageHeight) {
        super(handler, inventory, title, imageWidth, imageHeight);
    }

    protected abstract boolean isTappable(Slot slot);

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        this.pressedSlot = this.getTappableSlotAt(click);

        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent click) {
        Slot slot = this.getTappableSlotAt(click);
        boolean tapped = slot != null && slot == this.pressedSlot && this.menu.getCarried().isEmpty();
        this.pressedSlot = null;

        boolean handled = super.mouseReleased(click);
        if(tapped) this.slotClicked(slot, slot.index, click.button(), ContainerInput.PICKUP);

        return handled;
    }

    private boolean isTouch(MouseButtonEvent click) {
        return this.minecraft.options.touchscreen().get() && (click.button() == 0 || click.button() == 1);
    }
    private @Nullable Slot getTappableSlotAt(MouseButtonEvent click) {
        if(!this.isTouch(click)) return null;

        for (Slot slot : this.menu.slots) {
            if(slot.isActive() && this.isTappable(slot) && TrackableZone.isMouseOver(slot, this.leftPos, this.topPos, (int) click.x(), (int) click.y())) return slot;
        }

        return null;
    }
}
