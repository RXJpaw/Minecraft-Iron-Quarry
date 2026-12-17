package pw.rxj.iron_quarry.data;

import com.mojang.serialization.Codec;
import pw.rxj.iron_quarry.Main;
import pw.rxj.iron_quarry.machine.MachineConfiguration;
import pw.rxj.iron_quarry.platform.Platform;
import pw.rxj.iron_quarry.storage.QuarryInventory;
import pw.rxj.iron_quarry.types.AugmentType;
import pw.rxj.iron_quarry.types.QuarryStatus;

import java.util.List;
import java.util.function.UnaryOperator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.Level;

public class ZComponents {
    public static DataComponentType<Integer> CUSTOM_DAMAGE = register("custom_damage", (builder) -> builder
            .persistent(Codec.INT)
            .networkSynchronized(ByteBufCodecs.VAR_INT));

    public static DataComponentType<AugmentType> AUGMENT_TYPE = register("augment_type", (builder) -> builder
            .persistent(AugmentType.CODEC)
            .networkSynchronized(AugmentType.PACKET_CODEC));
    public static DataComponentType<Integer> AUGMENT_AMOUNT = register("augment_amount", (builder) -> builder
            .persistent(Codec.INT)
            .networkSynchronized(ByteBufCodecs.VAR_INT));
    public static DataComponentType<AugmentCapacityUpgradesComponent> AUGMENT_CAPACITY_UPGRADES = register("augment_capacity_upgrades", (builder) -> builder
            .persistent(AugmentCapacityUpgradesComponent.CODEC)
            .networkSynchronized(AugmentCapacityUpgradesComponent.PACKET_CODEC)
            .cacheEncoding());

    public static DataComponentType<VoidFilterComponent> VOID_FILTER = register("void_filter", (builder) -> builder
            .persistent(VoidFilterComponent.CODEC)
            .networkSynchronized(VoidFilterComponent.PACKET_CODEC)
            .cacheEncoding());

    public static DataComponentType<Boolean> BLUEPRINT_SEALED = register("blueprint_sealed", (builder) -> builder
            .persistent(Codec.BOOL)
            .networkSynchronized(ByteBufCodecs.BOOL));
    public static DataComponentType<ResourceKey<Level>> BLUEPRINT_WORLD = register("blueprint_world", (builder) -> builder
            .persistent(Identifier.CODEC.xmap((id) -> ResourceKey.create(Registries.DIMENSION, id), ResourceKey::identifier))
            .networkSynchronized(Identifier.STREAM_CODEC.map((id) -> ResourceKey.create(Registries.DIMENSION, id), ResourceKey::identifier)));
    public static DataComponentType<BlueprintPositionComponent> BLUEPRINT_POSITION = register("blueprint_position", (builder) -> builder
            .persistent(BlueprintPositionComponent.CODEC)
            .networkSynchronized(BlueprintPositionComponent.PACKET_CODEC));
    public static DataComponentType<Long> BLUEPRINT_MINED_CHUNKS = register("blueprint_mined_chunks", (builder) -> builder
            .persistent(Codec.LONG)
            .networkSynchronized(ByteBufCodecs.VAR_LONG));

    public static DataComponentType<ResourceKey<Level>> QUARRY_MONITOR_WORLD = register("quarry_monitor_world", (builder) -> builder
            .persistent(Identifier.CODEC.xmap((id) -> ResourceKey.create(Registries.DIMENSION, id), ResourceKey::identifier))
            .networkSynchronized(Identifier.STREAM_CODEC.map((id) -> ResourceKey.create(Registries.DIMENSION, id), ResourceKey::identifier)));
    public static DataComponentType<BlockPos> QUARRY_MONITOR_POSITION = register("quarry_monitor_position", (builder) -> builder
            .persistent(BlockPos.CODEC)
            .networkSynchronized(BlockPos.STREAM_CODEC));
    public static DataComponentType<ItemStackTemplate> QUARRY_MONITOR_CACHED_QUARRY = register("quarry_monitor_cached_quarry", (builder) -> builder
            .persistent(ItemStackTemplate.CODEC)
            .networkSynchronized(ItemStackTemplate.STREAM_CODEC));
    public static DataComponentType<Long> QUARRY_MONITOR_CACHED_TIMESTAMP = register("quarry_monitor_cached_timestamp", (builder) -> builder
            .persistent(Codec.LONG)
            .networkSynchronized(ByteBufCodecs.VAR_LONG));
    public static DataComponentType<QuarryOwnerComponent> QUARRY_MONITOR_CACHED_OWNER = register("quarry_monitor_cached_owner", (builder) -> builder
            .persistent(QuarryOwnerComponent.CODEC)
            .networkSynchronized(QuarryOwnerComponent.PACKET_CODEC));
    public static DataComponentType<QuarryBlockedDataComponent> QUARRY_MONITOR_CACHED_BLOCKED_DATA = register("quarry_monitor_cached_blocked_data", (builder) -> builder
            .persistent(QuarryBlockedDataComponent.CODEC)
            .networkSynchronized(QuarryBlockedDataComponent.PACKET_CODEC));
    public static DataComponentType<BlockPos> QUARRY_MONITOR_CACHED_MINING_POS = register("quarry_monitor_cached_mining_pos", (builder) -> builder
            .persistent(BlockPos.CODEC)
            .networkSynchronized(BlockPos.STREAM_CODEC));
    public static DataComponentType<Boolean> QUARRY_MONITOR_CACHED_OUTPUT_FULL = register("quarry_monitor_cached_output_full", (builder) -> builder
            .persistent(Codec.BOOL)
            .networkSynchronized(ByteBufCodecs.BOOL));
    public static DataComponentType<QuarryStatus> QUARRY_MONITOR_CACHED_STATUS = register("quarry_monitor_cached_status", (builder) -> builder
            .persistent(QuarryStatus.CODEC)
            .networkSynchronized(QuarryStatus.PACKET_CODEC));
    public static DataComponentType<Boolean> QUARRY_MONITOR_OUT_OF_RANGE = register("quarry_monitor_out_of_range", (builder) -> builder
            .persistent(Codec.BOOL)
            .networkSynchronized(ByteBufCodecs.BOOL));


    /**
     * {@link net.minecraft.core.component.DataComponents}
     */
    public static <T> DataComponentType<T> register(String id, UnaryOperator<DataComponentType.Builder<T>> builderOperator) {
        DataComponentType<T> componentType = (builderOperator.apply(DataComponentType.<T>builder())).build();
        Platform.REGISTRY.register(Registries.DATA_COMPONENT_TYPE, Identifier.fromNamespaceAndPath(Main.MOD_ID, id), () -> componentType);

        return componentType;
    }

    public static void register() {
        var ignored = List.of(
                MachineConfiguration.COMPONENT,
                QuarryInventory.Output.COMPONENT,
                QuarryInventory.BatteryInput.COMPONENT,
                QuarryInventory.Blueprint.COMPONENT,
                QuarryInventory.Drill.COMPONENT,
                QuarryInventory.MachineUpgrades.COMPONENT,
                QuarryInventory.Expansions.COMPONENT
        );
    }}
