package pw.rxj.iron_quarry.item;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import pw.rxj.iron_quarry.data.VoidFilterComponent;
import pw.rxj.iron_quarry.data.ZComponents;
import pw.rxj.iron_quarry.gui.CustomTooltipData;
import pw.rxj.iron_quarry.gui.ITooltipDataProvider;
import pw.rxj.iron_quarry.gui.TooltipVoidFilterData;
import pw.rxj.iron_quarry.interfaces.ISilentComponentUpdate;
import pw.rxj.iron_quarry.platform.Platform;
import pw.rxj.iron_quarry.screen.VoidFilterScreenHandler;
import pw.rxj.iron_quarry.types.ExpansionType;
import pw.rxj.iron_quarry.util.ReadableString;

import java.util.Optional;
import java.util.function.Consumer;

public class VoidFilterExpansionCardItem extends ExpansionCardItem implements ITooltipDataProvider, ISilentComponentUpdate {
    private VoidFilterExpansionCardItem(Item.Properties settings) {
        super(settings, ExpansionType.VOID_FILTER, null);
    }
    public static VoidFilterExpansionCardItem of(Item.Properties settings) {
        return new VoidFilterExpansionCardItem(settings);
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        if(this.isDisabled()) return InteractionResult.PASS;

        if(user instanceof ServerPlayer serverPlayer) {
            SimpleMenuProvider menuProvider = new SimpleMenuProvider((syncId, playerInventory, player) -> new VoidFilterScreenHandler(syncId, playerInventory, hand),
                    ReadableString.translatable("screen.iron_quarry.void_filter.title"));

            serverPlayer.openMenu(Platform.MENU.createMenuProvider(menuProvider, hand, InteractionHand.STREAM_CODEC));
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    protected void appendTypeTooltip(ItemStack stack, Consumer<Component> textConsumer) {
        VoidFilterComponent voidFilter = VoidFilterComponent.from(stack);
        MutableComponent LORE_COMBINE = ReadableString.translatable("item.iron_quarry.expansion.lore.void_filter.combine");

        textConsumer.accept(LORE_COMBINE);

        if(voidFilter.hasChangedTags() && !this.isDisabled()) {
            MutableComponent LORE_INACTIVE = ReadableString.translatable("item.iron_quarry.expansion.lore.void_filter.inactive");

            textConsumer.accept(LORE_INACTIVE);
        }

        if(!voidFilter.isEmpty()) {
            MutableComponent LORE_LISTED = ReadableString.translatable("item.iron_quarry.expansion.lore.void_filter." + voidFilter.getMode().getName());

            textConsumer.accept(ReadableString.space());
            textConsumer.accept(LORE_LISTED);
            textConsumer.accept(CustomTooltipData.MARKER);
        } else if(!this.isDisabled()) {
            MutableComponent LORE_EMPTY = ReadableString.translatable("item.iron_quarry.expansion.lore.void_filter.empty");

            textConsumer.accept(ReadableString.space());
            textConsumer.accept(LORE_EMPTY);
        }
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        VoidFilterComponent voidFilter = VoidFilterComponent.from(stack);
        if(voidFilter.isEmpty()) return Optional.empty();

        return Optional.of(TooltipVoidFilterData.from(voidFilter));
    }

    @Override
    public boolean isSilentHeldItemUpdate(ItemStack oldStack, ItemStack newStack) {
        return this.matchesWithoutVoidFilter(oldStack, newStack);
    }
    @Override
    public boolean isSilentBystanderUpdate(ItemStack oldStack, ItemStack newStack) {
        return this.matchesWithoutVoidFilter(oldStack, newStack);
    }
    private boolean matchesWithoutVoidFilter(ItemStack oldStack, ItemStack newStack) {
        return ItemStack.matches(this.withoutVoidFilter(oldStack), this.withoutVoidFilter(newStack));
    }
    private ItemStack withoutVoidFilter(ItemStack stack) {
        ItemStack stackWithoutVoidFilter = stack.copy();
        stackWithoutVoidFilter.remove(ZComponents.VOID_FILTER);

        return stackWithoutVoidFilter;
    }
}
