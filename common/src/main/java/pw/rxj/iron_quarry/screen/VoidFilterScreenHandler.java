package pw.rxj.iron_quarry.screen;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Util;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import pw.rxj.iron_quarry.Main;
import pw.rxj.iron_quarry.data.VoidFilterComponent;
import pw.rxj.iron_quarry.data.ZComponents;
import pw.rxj.iron_quarry.types.VoidFilterMode;
import pw.rxj.iron_quarry.util.SingleByteMap;
import pw.rxj.iron_quarry.util.ZUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VoidFilterScreenHandler extends AbstractContainerMenu {
    public static final int MODE_BUTTON = 0;
    public static final int CYCLE_TAG_BUTTON = 1;
    public static final int CONFIRM_TAGS_BUTTON = 2;
    public static final SingleByteMap Buttons = new SingleByteMap().with(1, 1).with(VoidFilterComponent.SIZE, 2).with(1, 1);

    private final SimpleContainer FilterInventory = new SimpleContainer(VoidFilterComponent.SIZE);
    private final Map<Integer, TagKey<Item>> staleTags = new HashMap<>();
    private final DataSlot mode;

    private final Player player;
    private final InteractionHand hand;
    private final ItemStack cardStack;
    private final int heldCardSwapButton;

    public VoidFilterScreenHandler(int syncId, Inventory playerInventory, InteractionHand hand) {
        super(Main.VOID_FILTER_SCREEN_HANDLER, syncId);

        this.player = playerInventory.player;
        this.hand = hand;
        this.cardStack = this.player.getItemInHand(hand);
        this.heldCardSwapButton = hand == InteractionHand.MAIN_HAND ? playerInventory.getSelectedSlot() : Inventory.SLOT_OFFHAND;

        VoidFilterComponent voidFilter = VoidFilterComponent.from(this.cardStack);

        for (int slot = 0; slot < VoidFilterComponent.SIZE; slot++) {
            VoidFilterComponent.Entry entry = voidFilter.getEntry(slot);
            if(entry == null) continue;

            this.FilterInventory.setItem(slot, entry.getStack());
            if(entry.isTagStale()) this.staleTags.put(slot, entry.getTag());
        }

        this.mode = this.addDataSlot(DataSlot.standalone());
        this.mode.set(voidFilter.getMode().getId());

        final int SLOT_SIZE = 18;
        final int INVENTORY_Y = 18 + VoidFilterComponent.ROWS * SLOT_SIZE + 13;

        //Filter Inventory
        for (var row = 0; row < VoidFilterComponent.ROWS; ++row) {
            for (var slot = 0; slot < VoidFilterComponent.COLUMNS; ++slot) {
                this.addFilterSlot((row * VoidFilterComponent.COLUMNS) + slot, 8 + slot * SLOT_SIZE, 18 + row * SLOT_SIZE);
            }
        }

        //Player Inventory
        for (var row = 0; row < 3; ++row) {
            for (var slot = 0; slot < 9; ++slot) {
                this.addPlayerSlot(playerInventory, (row * 9) + slot + 9, 8 + slot * SLOT_SIZE, INVENTORY_Y + row * SLOT_SIZE);
            }
        }

        //Player Hotbar
        for (var slot = 0; slot < 9; ++slot) {
            this.addPlayerSlot(playerInventory, slot, 8 + slot * SLOT_SIZE, INVENTORY_Y + 58);
        }
    }

    private void addFilterSlot(int filterSlot, int x, int y) {
        if(this.isClientSide()) {
            this.addSlot(new GhostSlot(this.FilterInventory, filterSlot, x, y));
        } else {
            this.addSlot(new LockedSlot(this.FilterInventory, filterSlot, x, y));
        }
    }
    private void addPlayerSlot(Inventory playerInventory, int inventorySlot, int x, int y) {
        if(inventorySlot == this.heldCardSwapButton) {
            this.addSlot(new LockedSlot(playerInventory, inventorySlot, x, y));
        } else {
            this.addSlot(new Slot(playerInventory, inventorySlot, x, y));
        }
    }

    private boolean isClientSide() {
        return this.player.level().isClientSide();
    }
    public boolean isFilterSlot(int slotIndex) {
        return slotIndex >= 0 && slotIndex < VoidFilterComponent.SIZE;
    }
    public boolean hasEntry(int slot) {
        return !this.FilterInventory.getItem(slot).isEmpty();
    }
    public VoidFilterMode getMode() {
        return VoidFilterMode.ID_TO_VALUE.apply(this.mode.get());
    }
    private VoidFilterComponent getVoidFilter() {
        return VoidFilterComponent.from(this.isClientSide() ? this.player.getItemInHand(this.hand) : this.cardStack);
    }
    public boolean hasChangedTags() {
        return this.getVoidFilter().hasChangedTags();
    }
    public @Nullable VoidFilterComponent.Entry getEntry(int slot) {
        ItemStack stack = this.FilterInventory.getItem(slot);
        if(stack.isEmpty()) return null;

        VoidFilterComponent.Entry storedEntry = this.getVoidFilter().getEntry(slot);
        if(storedEntry != null && ItemStack.isSameItem(stack, storedEntry.getStack())) return storedEntry;

        return VoidFilterComponent.Entry.of(stack.typeHolder(), null);
    }
    public List<TagKey<Item>> getTagOptions(int slot) {
        VoidFilterComponent.Entry entry = this.getEntry(slot);
        if(entry == null) return List.of();
        if(entry.isMissingItem()) return entry.hasTag() ? List.of(entry.getTag()) : List.of();

        List<TagKey<Item>> tags = new ArrayList<>(ZUtil.getSortedTags(entry.getItem()));
        TagKey<Item> staleTag = this.staleTags.get(slot);

        if(staleTag != null && !tags.contains(staleTag)) tags.add(staleTag);
        if(entry.hasTag() && !tags.contains(entry.getTag())) tags.add(entry.getTag());

        return tags;
    }
    private void saveEntry(int slot, @Nullable VoidFilterComponent.Entry entry) {
        this.saveFilter(this.getVoidFilter().withEntry(slot, entry));
    }
    private void saveMode() {
        this.saveFilter(this.getVoidFilter().withMode(this.getMode()));
    }
    private void saveConfirmedTags() {
        this.saveFilter(this.getVoidFilter().withConfirmedTags());
    }
    private void saveFilter(VoidFilterComponent voidFilter) {
        if(!(this.player instanceof ServerPlayer serverPlayer)) return;

        this.cardStack.set(ZComponents.VOID_FILTER, voidFilter);

        if(this.hand == InteractionHand.OFF_HAND) {
            serverPlayer.connection.send(serverPlayer.getInventory().createInventoryUpdatePacket(Inventory.SLOT_OFFHAND));
        }
    }

    private void setEntry(int slot, ItemStack stack) {
        this.FilterInventory.setItem(slot, stack.getItem().getDefaultInstance());
        this.staleTags.remove(slot);
        this.saveEntry(slot, VoidFilterComponent.Entry.of(stack.typeHolder(), null));
    }
    private void clearEntry(int slot) {
        this.FilterInventory.setItem(slot, ItemStack.EMPTY);
        this.staleTags.remove(slot);
        this.saveEntry(slot, null);
    }
    private boolean cycleTag(int slot, boolean backwards) {
        VoidFilterComponent.Entry entry = this.getEntry(slot);
        if(entry == null || entry.isMissingItem()) return false;

        List<TagKey<Item>> tags = this.getTagOptions(slot);
        if(tags.isEmpty()) return false;

        int selected = entry.hasTag() ? tags.indexOf(entry.getTag()) + 1 : 0;
        int option = Math.floorMod(selected + (backwards ? -1 : 1), tags.size() + 1);
        this.saveEntry(slot, VoidFilterComponent.Entry.of(entry.getItem(), option == 0 ? null : tags.get(option - 1)));

        return true;
    }
    private boolean containsItem(ItemStack stack) {
        for (int slot = 0; slot < VoidFilterComponent.SIZE; slot++) {
            VoidFilterComponent.Entry entry = this.getEntry(slot);
            if(entry != null && stack.is(entry.getItem())) return true;
        }

        return false;
    }
    private int getFirstEmptyFilterSlot() {
        for (int slot = 0; slot < VoidFilterComponent.SIZE; slot++) {
            if(this.FilterInventory.getItem(slot).isEmpty()) return slot;
        }

        return -1;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.getItemInHand(InteractionHand.MAIN_HAND) == this.cardStack || player.getItemInHand(InteractionHand.OFF_HAND) == this.cardStack;
    }

    @Override
    public void clicked(int slotIndex, int buttonNum, ContainerInput containerInput, Player player) {
        if(this.isFilterSlot(slotIndex)) {
            this.clickFilterSlot(slotIndex, containerInput); return;
        }
        if(containerInput == ContainerInput.SWAP && buttonNum == this.heldCardSwapButton) return;

        super.clicked(slotIndex, buttonNum, containerInput, player);
    }
    private void clickFilterSlot(int slot, ContainerInput containerInput) {
        if(containerInput == ContainerInput.PICKUP) {
            ItemStack carried = this.getCarried();

            if(carried.isEmpty()) {
                this.clearEntry(slot);
            } else {
                this.setEntry(slot, carried);
            }
        } else if(containerInput == ContainerInput.QUICK_MOVE) {
            this.clearEntry(slot);
        }
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        SingleByteMap.ByteMapItem item = Buttons.get(id);
        if(item == null) {
            Util.logAndPauseIfInIde(player.getPlainTextName() + " pressed invalid button id: " + id);
            return false;
        }

        if(item.id == MODE_BUTTON) {
            this.mode.set(this.getMode().toggled().getId());
            this.saveMode();

            return true;
        } else if(item.id == CYCLE_TAG_BUTTON) {
            int slot = item.first;
            boolean backwards = item.second == 1;

            return this.cycleTag(slot, backwards);
        } else if(item.id == CONFIRM_TAGS_BUTTON) {
            if(!this.hasChangedTags()) return false;

            this.saveConfirmedTags();

            return true;
        }

        return false;
    }

    //Shift + Player Inv Slot
    @Override
    public ItemStack quickMoveStack(Player player, int invSlot) {
        if(this.isFilterSlot(invSlot)) return ItemStack.EMPTY;

        Slot slot = this.slots.get(invSlot);
        if(!slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;

        ItemStack stack = slot.getItem();
        if(this.containsItem(stack)) return ItemStack.EMPTY;

        int filterSlot = this.getFirstEmptyFilterSlot();
        if(filterSlot >= 0) this.setEntry(filterSlot, stack);

        return ItemStack.EMPTY;
    }

    private static class LockedSlot extends Slot {
        private LockedSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }
        @Override
        public boolean mayPickup(Player player) {
            return false;
        }
    }
    private static class GhostSlot extends LockedSlot {
        private GhostSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public ItemStack getItem() {
            return ItemStack.EMPTY;
        }
    }
}
