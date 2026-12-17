package pw.rxj.iron_quarry.machine;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import pw.rxj.iron_quarry.Main;
import pw.rxj.iron_quarry.block.QuarryBlock;
import pw.rxj.iron_quarry.blockentity.QuarryBlockEntity;
import pw.rxj.iron_quarry.data.QuarryBlockedDataComponent;
import pw.rxj.iron_quarry.data.QuarryOwnerComponent;
import pw.rxj.iron_quarry.expansion.ZExpansions;
import pw.rxj.iron_quarry.item.BlueprintItem;
import pw.rxj.iron_quarry.item.DrillItem;
import pw.rxj.iron_quarry.item.QuarryMonitorItem;
import pw.rxj.iron_quarry.screen.QuarryBlockScreenHandler;
import pw.rxj.iron_quarry.storage.ComplexInventory;
import pw.rxj.iron_quarry.types.QuarryStatus;
import pw.rxj.iron_quarry.util.ItemUtil;
import pw.rxj.iron_quarry.util.ReadableString;

import java.util.List;
import java.util.function.Consumer;

public class MachineWarningsUtil {
    public static final float ENERGY_WARNING_PCT = 0.3F;
    public static final float INV_WARNING_PCT = 0.7F;

    public static final int WARNING_QUARRY_UNKNOWN = 0;
    public static final int WARNING_QUARRY_OUT_OF_RANGE = 1;
    public static final int WARNING_OWNER_MISSING = 2;
    public static final int WARNING_MINING_DENIED = 3;
    public static final int WARNING_BLUEPRINT_EMPTY = 4;
    public static final int WARNING_BLUEPRINT_UNSEALED = 5;
    public static final int WARNING_DIMENSION_DISABLED = 6;
    public static final int WARNING_INTERDIMENSIONAL_EXPANSION_MISSING = 7;
    public static final int WARNING_DRILL_EMPTY = 8;
    public static final int WARNING_ENERGY_DEPLETED = 9;
    public static final int WARNING_INV_NO_ROOM = 10;
    public static final int WARNING_ENERGY_30 = 11;
    public static final int WARNING_INV_70 = 12;

    public static final List<Integer> CRITICAL_FLAG_LIST = List.of(
            WARNING_QUARRY_UNKNOWN,
            WARNING_OWNER_MISSING,
            WARNING_MINING_DENIED,
            WARNING_BLUEPRINT_EMPTY,
            WARNING_BLUEPRINT_UNSEALED,
            WARNING_DIMENSION_DISABLED,
            WARNING_INTERDIMENSIONAL_EXPANSION_MISSING,
            WARNING_DRILL_EMPTY,
            WARNING_ENERGY_DEPLETED,
            WARNING_INV_NO_ROOM
    );
    public static final int CRITICAL_FLAG = toFlag(CRITICAL_FLAG_LIST);

    private static final MachineWarningsUtil UNKNOWN = new MachineWarningsUtil(1 << WARNING_QUARRY_UNKNOWN, null, null, MachineUpgradesUtil.empty(), MachineExpansionsUtil.empty());
    private static final MachineWarningsUtil OUT_OF_RANGE = new MachineWarningsUtil(1 << WARNING_QUARRY_OUT_OF_RANGE, null, null, MachineUpgradesUtil.empty(), MachineExpansionsUtil.empty());

    private final int flag;
    private final @Nullable QuarryStatus status;
    private final @Nullable QuarryBlockedDataComponent blocked;
    private final MachineUpgradesUtil upgradesUtil;
    private final MachineExpansionsUtil expansionsUtil;

    private MachineWarningsUtil(int flag, @Nullable QuarryStatus status, @Nullable QuarryBlockedDataComponent blocked, MachineUpgradesUtil upgradesUtil, MachineExpansionsUtil expansionsUtil) {
        this.flag = flag;
        this.status = status;
        this.blocked = blocked;
        this.upgradesUtil = upgradesUtil;
        this.expansionsUtil = expansionsUtil;
    }
    private MachineWarningsUtil(QuarryBlock quarryBlock, @Nullable QuarryStatus status, long energyStored, ComplexInventory outputInventory, boolean outputFull, ItemStack blueprintStack, ItemStack drillStack,
                                MachineUpgradesUtil upgradesUtil, MachineExpansionsUtil expansionsUtil, @Nullable QuarryOwnerComponent owner, @Nullable QuarryBlockedDataComponent blocked) {
        long energyRequired = quarryBlock.getMaxEnergyConsumption(upgradesUtil);
        int occupiedSlots = outputInventory.occupiedSlots();
        int slots = outputInventory.getContainerSize();
        int flag = 0;

        if(owner == null) flag += 1 << WARNING_OWNER_MISSING;
        if(blocked != null) flag += 1 << WARNING_MINING_DENIED;

        if(!(blueprintStack.getItem() instanceof BlueprintItem blueprintItem)) {
            flag += 1 << WARNING_BLUEPRINT_EMPTY;
        } else if(!blueprintItem.isSealed(blueprintStack)) {
            flag += 1 << WARNING_BLUEPRINT_UNSEALED;
        } else if(!blueprintItem.getWorldRegistryKey(blueprintStack).map(Main.CONFIG.getDimensionsConfig()::canMineIn).orElse(true)) {
            flag += 1 << WARNING_DIMENSION_DISABLED;
        } else if(!blueprintItem.getWorldRegistryKey(blueprintStack).map(expansionsUtil::canMineIn).orElse(true)) {
            flag += 1 << WARNING_INTERDIMENSIONAL_EXPANSION_MISSING;
        }

        if(!(drillStack.getItem() instanceof DrillItem)) flag += 1 << WARNING_DRILL_EMPTY;

        if(energyStored < energyRequired) {
            flag += 1 << WARNING_ENERGY_DEPLETED;
        } else if(energyStored <= quarryBlock.getEnergyCapacity() * ENERGY_WARNING_PCT) {
            flag += 1 << WARNING_ENERGY_30;
        }

        if(outputFull) {
            flag += 1 << WARNING_INV_NO_ROOM;
        } else if(occupiedSlots >= slots * INV_WARNING_PCT) {
            flag += 1 << WARNING_INV_70;
        }

        this.flag = flag;
        this.status = status;
        this.blocked = blocked;
        this.upgradesUtil = upgradesUtil;
        this.expansionsUtil = expansionsUtil;
    }

    public static MachineWarningsUtil from(QuarryBlockScreenHandler screenHandler) {
        QuarryBlockEntity blockEntity = screenHandler.getQuarryBlockEntity();
        if(blockEntity == null) return UNKNOWN;
        QuarryBlock quarryBlock = blockEntity.getQuarryBlock();
        if(quarryBlock == null) return UNKNOWN;

        return new MachineWarningsUtil(quarryBlock, screenHandler.getStatus(), screenHandler.getEnergyContainer().getStored(), screenHandler.getOutputInventory(), screenHandler.isOutputFull(), screenHandler.getBlueprintInventory().getItem(0), screenHandler.getDrillInventory().getItem(0),
                MachineUpgradesUtil.from(screenHandler), MachineExpansionsUtil.from(screenHandler), blockEntity.getOwner(), blockEntity.getBlocked());
    }
    public static MachineWarningsUtil from(ItemStack quarryMonitorStack) {
        if(!(quarryMonitorStack.getItem() instanceof QuarryMonitorItem quarryMonitorItem)) return UNKNOWN;

        if(quarryMonitorItem.isOutOfRange(quarryMonitorStack)) return OUT_OF_RANGE;

        ItemStack quarryStack = quarryMonitorItem.getCachedQuarryStack(quarryMonitorStack);
        if(!(ItemUtil.getBlockOrItem(quarryStack) instanceof QuarryBlock quarryBlock)) return UNKNOWN;

        return new MachineWarningsUtil(quarryBlock, quarryMonitorItem.getCachedStatus(quarryMonitorStack), quarryBlock.getEnergyStored(quarryStack), quarryBlock.getOutputInventory(quarryStack), quarryMonitorItem.isCachedOutputFull(quarryMonitorStack), quarryBlock.getBlueprintStack(quarryStack), quarryBlock.getDrillStack(quarryStack),
                MachineUpgradesUtil.from(quarryStack), MachineExpansionsUtil.from(quarryMonitorStack), quarryMonitorItem.getCachedOwner(quarryMonitorStack), quarryMonitorItem.getCachedBlockedData(quarryMonitorStack));
    }

    private static int toFlag(List<Integer> warningList) {
        int flag = 0;

        for (int warning : warningList) {
            flag += 1 << warning;
        }

        return flag;
    }

    public static boolean hasWarnings(int flag) {
        return flag != 0;
    }
    public static boolean hasWarning(int flag, int warning) {
        warning = 1 << warning;

        return (flag & warning) == warning;
    }
    public static boolean hasCriticalWarnings(int flag) {
        return (flag & CRITICAL_FLAG) != 0;
    }

    public int getWarningFlag() {
        return this.flag;
    }
    public boolean hasWarnings() {
        return hasWarnings(this.flag) || this.upgradesUtil.hasConflicts() || this.expansionsUtil.hasConflicts();
    }
    public boolean hasCriticalWarnings() {
        return hasCriticalWarnings(this.flag);
    }

    public void appendTooltip(Consumer<Component> textConsumer) {
        if(this.status != null) {
            textConsumer.accept(ReadableString.translatable("item.iron_quarry.quarry_status", Component.translatable(this.status.getTranslationKey())));
        }
        if(hasWarning(this.flag, WARNING_QUARRY_UNKNOWN)) {
            textConsumer.accept(ReadableString.translatable("item.iron_quarry.warning.quarry_status_unknown"));
        }
        if(hasWarning(this.flag, WARNING_QUARRY_OUT_OF_RANGE)) {
            textConsumer.accept(ReadableString.translatable("item.iron_quarry.warning.quarry_out_of_range"));
        }
        if(hasWarning(this.flag, WARNING_OWNER_MISSING)) {
            textConsumer.accept(ReadableString.translatable("item.iron_quarry.warning.quarry_owner_missing"));
            if(Minecraft.getInstance().hasShiftDown()) textConsumer.accept(ReadableString.translatable("item.iron_quarry.warning.quarry_owner_missing.hint"));
        }
        if(hasWarning(this.flag, WARNING_MINING_DENIED) && this.blocked != null) {
            this.blocked.appendTooltip(textConsumer);
        }
        if(hasWarning(this.flag, WARNING_BLUEPRINT_EMPTY)) {
            textConsumer.accept(ReadableString.translatable("item.iron_quarry.warning.quarry_blueprint_empty"));
        }
        if(hasWarning(this.flag, WARNING_BLUEPRINT_UNSEALED)) {
            textConsumer.accept(ReadableString.translatable("item.iron_quarry.warning.quarry_blueprint_unsealed"));
        }
        if(hasWarning(this.flag, WARNING_DIMENSION_DISABLED)) {
            textConsumer.accept(ReadableString.translatable("item.iron_quarry.warning.quarry_dimension_disabled"));
        }
        if(hasWarning(this.flag, WARNING_INTERDIMENSIONAL_EXPANSION_MISSING)) {
            ZExpansions.INTERDIMENSIONAL.appendOtherDimensionDeniedTooltip(textConsumer);
        }
        if(hasWarning(this.flag, WARNING_DRILL_EMPTY)) {
            textConsumer.accept(ReadableString.translatable("item.iron_quarry.warning.quarry_drill_empty"));
        }
        if(hasWarning(this.flag, WARNING_ENERGY_DEPLETED)) {
            textConsumer.accept(ReadableString.translatable("item.iron_quarry.warning.quarry_energy_depleted"));
        }
        if(hasWarning(this.flag, WARNING_INV_NO_ROOM)) {
            textConsumer.accept(ReadableString.translatable("item.iron_quarry.warning.quarry_inv_no_room"));
        }
        if(hasWarning(this.flag, WARNING_ENERGY_30)) {
            textConsumer.accept(ReadableString.translatable("item.iron_quarry.warning.quarry_energy_30"));
        }
        if(hasWarning(this.flag, WARNING_INV_70)) {
            textConsumer.accept(ReadableString.translatable("item.iron_quarry.warning.quarry_inv_70"));
        }

        this.upgradesUtil.appendConflictTooltip(textConsumer);
        this.expansionsUtil.appendConflictTooltip(textConsumer);
    }
}
