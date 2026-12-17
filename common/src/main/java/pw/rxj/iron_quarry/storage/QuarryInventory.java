package pw.rxj.iron_quarry.storage;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import org.jetbrains.annotations.Nullable;
import pw.rxj.iron_quarry.blockentity.QuarryBlockEntity;
import pw.rxj.iron_quarry.data.ZComponents;
import pw.rxj.iron_quarry.item.AugmentItem;
import pw.rxj.iron_quarry.item.BlueprintItem;
import pw.rxj.iron_quarry.item.DrillItem;
import pw.rxj.iron_quarry.item.ExpansionCardItem;
import pw.rxj.iron_quarry.platform.Platform;

public class QuarryInventory {
    private static class ReferencedQuarryInventory extends ComplexInventory {
        private final @Nullable QuarryBlockEntity ref;

        private ReferencedQuarryInventory(int size, @Nullable QuarryBlockEntity ref) {
            super(size);

            this.ref = ref;
        }

        public @Nullable QuarryBlockEntity ref() {
            return this.ref;
        }

        @Override
        public boolean stillValid(Player player) {
            QuarryBlockEntity quarryBlockEntity = this.ref();

            return quarryBlockEntity != null && quarryBlockEntity.canPlayerUse(player);
        }

        @Override
        public void setChanged() {
            if(ref == null) return;

            this.ref.setChanged();
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return stack.getItem().canFitInsideContainerItems();
        }

        protected static DataComponentType<ItemContainerContents> registerComponent(String id) {
            return ZComponents.register(id, (builder) -> builder
                    .persistent(ItemContainerContents.CODEC)
                    .networkSynchronized(ItemContainerContents.STREAM_CODEC)
                    .cacheEncoding());
        }
    }


    public static class Output extends ReferencedQuarryInventory {
        public static DataComponentType<ItemContainerContents> COMPONENT = registerComponent("quarry_inventory_output");

        private Output(@Nullable QuarryBlockEntity ref) {
            super(18, ref);
        }
        public static Output noRef() {
            return new Output(null);
        }
        public static Output ofRef(@Nullable QuarryBlockEntity ref) {
            return new Output(ref);
        }

        @Override
        public void setChanged() {
            super.setChanged();

            QuarryBlockEntity quarryBlockEntity = this.ref();
            if(quarryBlockEntity != null) quarryBlockEntity.onOutputChanged();
        }
    }
    public static class BatteryInput extends ReferencedQuarryInventory {
        public static DataComponentType<ItemContainerContents> COMPONENT = registerComponent("quarry_inventory_battery_input");

        private BatteryInput(@Nullable QuarryBlockEntity ref) {
            super(1, ref);
        }
        public static BatteryInput noRef() {
            return new BatteryInput(null);
        }
        public static BatteryInput ofRef(@Nullable QuarryBlockEntity ref) {
            return new BatteryInput(ref);
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return super.canPlaceItem(slot, stack) && Platform.ENERGY.canExtractEnergy(stack);
        }
    }
    public static class MachineUpgrades extends ReferencedQuarryInventory {
        public static DataComponentType<ItemContainerContents> COMPONENT = registerComponent("quarry_inventory_machine_upgrades");

        private MachineUpgrades(@Nullable QuarryBlockEntity ref) {
            super(6, ref);
        }
        public static MachineUpgrades noRef() {
            return new MachineUpgrades(null);
        }
        public static MachineUpgrades ofRef(@Nullable QuarryBlockEntity ref) {
            return new MachineUpgrades(ref);
        }


        @Override
        public int getMaxStackSize() {
            return 1;
        }
        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return stack.getItem() instanceof AugmentItem;
        }
    }
    public static class Expansions extends ReferencedQuarryInventory {
        public static DataComponentType<ItemContainerContents> COMPONENT = registerComponent("quarry_inventory_expansions");

        private Expansions(@Nullable QuarryBlockEntity ref) {
            super(6, ref);
        }
        public static Expansions noRef() {
            return new Expansions(null);
        }
        public static Expansions ofRef(@Nullable QuarryBlockEntity ref) {
            return new Expansions(ref);
        }


        @Override
        public int getMaxStackSize() {
            return 1;
        }
        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return stack.getItem() instanceof ExpansionCardItem;
        }
    }
    public static class Blueprint extends ReferencedQuarryInventory {
        public static DataComponentType<ItemContainerContents> COMPONENT = registerComponent("quarry_inventory_blueprint");

        private Blueprint(@Nullable QuarryBlockEntity ref) {
            super(1, ref);
        }
        public static Blueprint noRef() {
            return new Blueprint(null);
        }
        public static Blueprint ofRef(@Nullable QuarryBlockEntity ref) {
            return new Blueprint(ref);
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return stack.getItem() instanceof BlueprintItem;
        }
    }
    public static class Drill extends ReferencedQuarryInventory {
        public static DataComponentType<ItemContainerContents> COMPONENT = registerComponent("quarry_inventory_drill");

        private Drill(@Nullable QuarryBlockEntity ref) {
            super(1, ref);
        }
        public static Drill noRef() {
            return new Drill(null);
        }
        public static Drill ofRef(@Nullable QuarryBlockEntity ref) {
            return new Drill(ref);
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return stack.getItem() instanceof DrillItem;
        }
    }
}
