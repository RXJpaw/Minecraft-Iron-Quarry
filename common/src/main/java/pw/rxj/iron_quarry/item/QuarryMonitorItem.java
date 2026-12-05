package pw.rxj.iron_quarry.item;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import pw.rxj.iron_quarry.block.QuarryBlock;
import pw.rxj.iron_quarry.blockentity.QuarryBlockEntity;
import pw.rxj.iron_quarry.blockentity.ZBlockEntities;
import pw.rxj.iron_quarry.data.QuarryBlockedDataComponent;
import pw.rxj.iron_quarry.data.QuarryOwnerComponent;
import pw.rxj.iron_quarry.data.ZComponents;
import pw.rxj.iron_quarry.gui.ITooltipDataProvider;
import pw.rxj.iron_quarry.interfaces.ISilentComponentUpdate;
import pw.rxj.iron_quarry.interfaces.ITickingInventoryItem;
import pw.rxj.iron_quarry.platform.Platform;
import pw.rxj.iron_quarry.resource.config.server.QuarryMonitorConfig;
import pw.rxj.iron_quarry.types.QuarryStatus;
import pw.rxj.iron_quarry.util.ComplexInventory;
import pw.rxj.iron_quarry.util.MachineConfiguration;
import pw.rxj.iron_quarry.util.MachineWarningsUtil;
import pw.rxj.iron_quarry.util.QuarryInventory;
import pw.rxj.iron_quarry.util.ReadableString;
import pw.rxj.iron_quarry.util.ZUtil;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class QuarryMonitorItem extends Item implements ITickingInventoryItem, ITooltipDataProvider, ISilentComponentUpdate {
    private static final long INVENTORY_UPDATE_INTERVAL = 1000L;
    private static final long HELD_UPDATE_INTERVAL = 200L;

    private final Supplier<QuarryMonitorConfig.Entry> config;

    public QuarryMonitorItem(Properties settings, Supplier<QuarryMonitorConfig.Entry> config) {
        super(settings);

        this.config = config;
    }

    public int getRange() {
        return this.config.get().range;
    }
    public boolean isInterdimensional() {
        return this.config.get().interdimensional;
    }

    //Display
    @Override
    public Component getName(ItemStack stack) {
        if(this.shouldDisplayAsQuarry(stack)) {
            ItemStack quarryBlockStack = this.getCachedQuarryStack(stack);

            if(!quarryBlockStack.isEmpty()) {
                return quarryBlockStack.getHoverName();
            } else {
                return ReadableString.translatable("item.iron_quarry.quarry_monitor.name.unknown_quarry_type");
            }
        }

        return super.getName(stack);
    }
    public boolean shouldDisplayAsQuarry(ItemStack stack) {
        if(Platform.LOADER.isDedicatedServer()) return false;

        Minecraft client = Minecraft.getInstance();

        return client.isSameThread() && client.screen != null && client.hasShiftDown() && this.hasEverCachedQuarry(stack);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        ItemStack blueprintStack = this.getCachedBlueprintStack(stack);
        if(blueprintStack.isEmpty()) return super.isBarVisible(stack);

        return blueprintStack.isBarVisible();
    }
    @Override
    public int getBarColor(ItemStack stack) {
        ItemStack blueprintStack = this.getCachedBlueprintStack(stack);
        if(blueprintStack.isEmpty()) return super.getBarColor(stack);

        return blueprintStack.getBarColor();
    }
    @Override
    public int getBarWidth(ItemStack stack) {
        ItemStack blueprintStack = this.getCachedBlueprintStack(stack);
        if(blueprintStack.isEmpty()) return super.getBarWidth(stack);

        return blueprintStack.getBarWidth();
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        ItemStack quarryBlockStack = this.getCachedQuarryStack(stack);

        if(ZUtil.getBlockOrItem(quarryBlockStack) instanceof QuarryBlock quarryBlock) {
            return quarryBlock.getTooltipImage(quarryBlockStack);
        }

        return Optional.empty();
    }
    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay displayComponent, Consumer<Component> textConsumer, TooltipFlag options) {
        ItemStack quarryBlockStack = this.getCachedQuarryStack(stack);

        if(this.shouldDisplayAsQuarry(stack)) {
            if(ZUtil.getBlockOrItem(quarryBlockStack) instanceof QuarryBlock quarryBlock) {
                quarryBlock.appendTooltip(quarryBlockStack, context, textConsumer, options);
            } else if(this.isOutOfRange(stack)) {
                textConsumer.accept(ReadableString.translatable("item.iron_quarry.quarry_monitor.lore.status.out_of_range"));
            } else {
                textConsumer.accept(ReadableString.translatable("item.iron_quarry.quarry_monitor.lore.status.unknown"));
            }

        } else {
            textConsumer.accept(ReadableString.translatable("item.iron_quarry.quarry_monitor.lore.range", ReadableString.intFrom(this.getRange())));

            if(this.hasEverCachedQuarry(stack)) {
                textConsumer.accept(ReadableString.translatable("item.iron_quarry.quarry_monitor.lore.last_updated", ReadableString.toTimeAgo(this.getCachedTimestamp(stack))));
                if(this.isInterdimensional()) textConsumer.accept(ReadableString.translatable("item.iron_quarry.quarry_monitor.lore.interdimensional"));

                textConsumer.accept(ReadableString.space());
                MachineWarningsUtil.from(stack).appendTooltip(textConsumer);

                textConsumer.accept(ReadableString.space());
                textConsumer.accept(ReadableString.translatable("item.iron_quarry.quarry_monitor.lore.details"));
            } else {
                textConsumer.accept(ReadableString.translatable("item.iron_quarry.quarry_monitor.lore.never_updated"));
                if(this.isInterdimensional()) textConsumer.accept(ReadableString.translatable("item.iron_quarry.quarry_monitor.lore.interdimensional"));
            }
        }
    }

    //Interaction
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if(player == null) return InteractionResult.FAIL;

        if(!context.getHand().equals(InteractionHand.MAIN_HAND)) return InteractionResult.PASS;

        Level world = context.getLevel();
        BlockPos targetedPos = context.getClickedPos();
        if(world.getBlockState(targetedPos).getBlock() instanceof QuarryBlock) {
            ItemStack stack = context.getItemInHand();
            this.setPosition(stack, world, targetedPos);
            Component positionText = ReadableString.textFrom(targetedPos).orElse(ReadableString.ERROR);

            player.sendOverlayMessage(ReadableString.translatable("item.iron_quarry.quarry_monitor.overlay.pos_set", positionText));

            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }
    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        return InteractionResult.CONSUME;
    }

    //Inventory Ticking
    @Override
    public void tick(ServerPlayer playerEntity, ServerLevel world, ItemStack stack) {
        MinecraftServer minecraftServer = world.getServer();

        if(ZUtil.getBlockOrItem(stack) instanceof QuarryMonitorItem quarryMonitorItem) {
            boolean held = playerEntity.getMainHandItem() == stack || playerEntity.getOffhandItem() == stack;
            long updateInterval = held ? HELD_UPDATE_INTERVAL : INVENTORY_UPDATE_INTERVAL;
            long elapsed = System.currentTimeMillis() - quarryMonitorItem.getCachedTimestamp(stack);
            if(elapsed >= 0 && elapsed < updateInterval) return;

            boolean inRange = quarryMonitorItem.isInRange(minecraftServer, stack, world, playerEntity.position());
            quarryMonitorItem.setOutOfRange(stack, !inRange);

            QuarryBlockEntity quarryBlockEntity = inRange ? quarryMonitorItem.fetchQuarryBlockEntity(minecraftServer, stack) : null;

            if(quarryBlockEntity == null || quarryBlockEntity.getLastTickTimestamp() == -1) {
                quarryMonitorItem.clearCachedQuarry(stack);
            } else {
                quarryMonitorItem.setCachedQuarry(stack, quarryBlockEntity);
            }
        }
    }

    //Silent Updates
    @Override
    public boolean isSilentHeldItemUpdate(ItemStack oldStack, ItemStack newStack) {
        return this.matchesWithoutCache(oldStack, newStack);
    }
    @Override
    public boolean isSilentBystanderUpdate(ItemStack oldStack, ItemStack newStack) {
        return this.matchesWithoutCache(oldStack, newStack);
    }
    private boolean matchesWithoutCache(ItemStack oldStack, ItemStack newStack) {
        return ItemStack.matches(this.withoutCache(oldStack), this.withoutCache(newStack));
    }
    private ItemStack withoutCache(ItemStack stack) {
        ItemStack stackWithoutCache = stack.copy();

        stackWithoutCache.remove(ZComponents.QUARRY_MONITOR_CACHED_QUARRY);
        stackWithoutCache.remove(ZComponents.QUARRY_MONITOR_CACHED_TIMESTAMP);
        stackWithoutCache.remove(ZComponents.QUARRY_MONITOR_CACHED_OWNER);
        stackWithoutCache.remove(ZComponents.QUARRY_MONITOR_CACHED_BLOCKED_DATA);
        stackWithoutCache.remove(ZComponents.QUARRY_MONITOR_CACHED_MINING_POS);
        stackWithoutCache.remove(ZComponents.QUARRY_MONITOR_CACHED_OUTPUT_FULL);
        stackWithoutCache.remove(ZComponents.QUARRY_MONITOR_CACHED_STATUS);
        stackWithoutCache.remove(ZComponents.QUARRY_MONITOR_OUT_OF_RANGE);

        return stackWithoutCache;
    }

    //Linking
    private void setWorld(ItemStack stack, Level world) {
        this.setWorld(stack, world.dimension());
    }
    private void setWorld(ItemStack stack, ResourceKey<Level> newWorldKey) {
        ResourceKey<Level> oldWorldKey = this.getWorldRegistryKey(stack).orElse(null);
        if(ZUtil.equals(oldWorldKey, newWorldKey)) return;

        this.resetPosition(stack);

        stack.set(ZComponents.QUARRY_MONITOR_WORLD, newWorldKey);
    }
    public Optional<ResourceKey<Level>> getWorldRegistryKey(ItemStack stack) {
        return Optional.ofNullable(stack.get(ZComponents.QUARRY_MONITOR_WORLD));
    }
    private void setPosition(ItemStack stack, @Nullable Level world, BlockPos blockPos) {
        if(world != null) {
            this.setWorld(stack, world);
            blockPos = ZUtil.limitInsideWorldBounds(blockPos, world);
        } else if(this.getWorldRegistryKey(stack).isEmpty()) {
            throw new IllegalStateException("QuarryItemMonitor#setWorld has to be called first if no world is supplied.");
        }

        stack.set(ZComponents.QUARRY_MONITOR_POSITION, blockPos);
    }
    private void resetPosition(ItemStack stack) {
        stack.remove(ZComponents.QUARRY_MONITOR_POSITION);
    }
    public @Nullable BlockPos getPosition(ItemStack stack) {
        return stack.get(ZComponents.QUARRY_MONITOR_POSITION);
    }

    //Discovery
    private boolean isInRange(MinecraftServer minecraftServer, ItemStack stack, Level world, Vec3 pos) {
        ResourceKey<Level> worldRegistryKey = this.getWorldRegistryKey(stack).orElse(null);
        ServerLevel quarryWorld = minecraftServer.getLevel(worldRegistryKey);
        BlockPos quarryPos = this.getPosition(stack);
        if(quarryWorld == null || quarryPos == null) return true;

        double scale = 1.0D;
        if(!quarryWorld.dimension().equals(world.dimension())) {
            if(!this.isInterdimensional()) return false;

            scale = DimensionType.getTeleportationScale(world.dimensionType(), quarryWorld.dimensionType());
        }

        Vec3 quarryCenter = quarryPos.getCenter();
        double distanceX = pos.x * scale - quarryCenter.x;
        double distanceZ = pos.z * scale - quarryCenter.z;

        return distanceX * distanceX + distanceZ * distanceZ <= (double) this.getRange() * this.getRange();
    }
    public boolean isOutOfRange(ItemStack stack) {
        return stack.getOrDefault(ZComponents.QUARRY_MONITOR_OUT_OF_RANGE, false);
    }
    private void setOutOfRange(ItemStack stack, boolean outOfRange) {
        if(this.isOutOfRange(stack) == outOfRange) return;

        if(outOfRange) {
            stack.set(ZComponents.QUARRY_MONITOR_OUT_OF_RANGE, true);
        } else {
            stack.remove(ZComponents.QUARRY_MONITOR_OUT_OF_RANGE);
        }
    }
    private @Nullable QuarryBlockEntity fetchQuarryBlockEntity(MinecraftServer minecraftServer, ItemStack stack) {
        ResourceKey<Level> worldRegistryKey = this.getWorldRegistryKey(stack).orElse(null);
        ServerLevel serverWorld = minecraftServer.getLevel(worldRegistryKey);
        if(serverWorld == null) return null;

        BlockPos quarryPos = this.getPosition(stack);
        if(quarryPos == null) return null;

        ChunkPos chunkPos = new ChunkPos(quarryPos.getX() >> 4, quarryPos.getZ() >> 4);

        LevelChunk worldChunk = serverWorld.getChunkSource().getChunkNow(chunkPos.x(), chunkPos.z());
        if(worldChunk == null) return null;

        Optional<QuarryBlockEntity> quarryBlockEntity = worldChunk.getBlockEntity(quarryPos, ZBlockEntities.QUARRY_BLOCK_ENTITY);
        return quarryBlockEntity.orElse(null);
    }

    //Cache Writing
    private void setCachedQuarry(ItemStack stack, QuarryBlockEntity blockEntity) {
        QuarryBlock quarryBlock = blockEntity.getQuarryBlock();
        if(quarryBlock == null) return;

        long lastTickTimestamp = blockEntity.getLastTickTimestamp();
        if(this.hasCachedQuarry(stack) && this.getCachedTimestamp(stack) == lastTickTimestamp) return;

        DataComponentMap components = blockEntity.collectComponents();

        ItemStack itemStack = new ItemStack(quarryBlock);
        itemStack.copyFrom(DataComponents.CUSTOM_NAME, components);
        itemStack.copyFrom(Platform.ENERGY.getEnergyComponent(), components);
        itemStack.copyFrom(MachineConfiguration.COMPONENT, components);
        itemStack.copyFrom(QuarryInventory.Blueprint.COMPONENT, components);
        itemStack.copyFrom(QuarryInventory.Drill.COMPONENT, components);
        itemStack.copyFrom(QuarryInventory.MachineUpgrades.COMPONENT, components);
        itemStack.copyFrom(QuarryInventory.Expansions.COMPONENT, components);
        itemStack.set(QuarryInventory.Output.COMPONENT, blockEntity.OutputInventory.toOccupancyContents());
        itemStack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(QuarryBlock.FACING, blockEntity.getBlockState()));

        stack.set(ZComponents.QUARRY_MONITOR_CACHED_QUARRY, ItemStackTemplate.fromNonEmptyStack(itemStack));
        stack.set(ZComponents.QUARRY_MONITOR_CACHED_TIMESTAMP, lastTickTimestamp);

        QuarryOwnerComponent owner = blockEntity.getOwner();
        if(owner != null) {
            stack.set(ZComponents.QUARRY_MONITOR_CACHED_OWNER, owner);
        } else {
            stack.remove(ZComponents.QUARRY_MONITOR_CACHED_OWNER);
        }

        QuarryBlockedDataComponent blockedData = blockEntity.getBlocked();
        if(blockedData != null) {
            stack.set(ZComponents.QUARRY_MONITOR_CACHED_BLOCKED_DATA, blockedData);
        } else {
            stack.remove(ZComponents.QUARRY_MONITOR_CACHED_BLOCKED_DATA);
        }

        BlockPos miningPos = blockEntity.Miner.getMiningPos();
        if(miningPos != null) {
            stack.set(ZComponents.QUARRY_MONITOR_CACHED_MINING_POS, miningPos);
        } else {
            stack.remove(ZComponents.QUARRY_MONITOR_CACHED_MINING_POS);
        }

        if(blockEntity.isOutputFull()) {
            stack.set(ZComponents.QUARRY_MONITOR_CACHED_OUTPUT_FULL, true);
        } else {
            stack.remove(ZComponents.QUARRY_MONITOR_CACHED_OUTPUT_FULL);
        }

        stack.set(ZComponents.QUARRY_MONITOR_CACHED_STATUS, blockEntity.Miner.getStatus());
    }
    private void clearCachedQuarry(ItemStack stack) {
        ItemStack quarryStack = this.getCachedQuarryStack(stack);
        if(quarryStack.isEmpty()) return;

        stack.remove(ZComponents.QUARRY_MONITOR_CACHED_QUARRY);
        stack.remove(ZComponents.QUARRY_MONITOR_CACHED_OWNER);
        stack.remove(ZComponents.QUARRY_MONITOR_CACHED_BLOCKED_DATA);
        stack.remove(ZComponents.QUARRY_MONITOR_CACHED_MINING_POS);
        stack.remove(ZComponents.QUARRY_MONITOR_CACHED_OUTPUT_FULL);
        stack.remove(ZComponents.QUARRY_MONITOR_CACHED_STATUS);
        stack.set(ZComponents.QUARRY_MONITOR_CACHED_TIMESTAMP, System.currentTimeMillis());
    }

    //Cached Components
    public long getCachedTimestamp(ItemStack stack) {
        return stack.getOrDefault(ZComponents.QUARRY_MONITOR_CACHED_TIMESTAMP, 0L);
    }
    public boolean hasEverCachedQuarry(ItemStack stack) {
        return this.getCachedTimestamp(stack) > 0;
    }
    public @Nullable QuarryOwnerComponent getCachedOwner(ItemStack stack) {
        return stack.get(ZComponents.QUARRY_MONITOR_CACHED_OWNER);
    }
    public @Nullable QuarryBlockedDataComponent getCachedBlockedData(ItemStack stack) {
        return stack.get(ZComponents.QUARRY_MONITOR_CACHED_BLOCKED_DATA);
    }
    public @Nullable BlockPos getCachedMiningPos(ItemStack stack) {
        return stack.get(ZComponents.QUARRY_MONITOR_CACHED_MINING_POS);
    }
    public boolean isCachedOutputFull(ItemStack stack) {
        return stack.getOrDefault(ZComponents.QUARRY_MONITOR_CACHED_OUTPUT_FULL, false);
    }
    public @Nullable QuarryStatus getCachedStatus(ItemStack stack) {
        return stack.get(ZComponents.QUARRY_MONITOR_CACHED_STATUS);
    }

    //Cached Quarry
    public boolean hasCachedQuarry(ItemStack stack) {
        ItemStack quarryStack = this.getCachedQuarryStack(stack);

        return !quarryStack.isEmpty();
    }
    public @NotNull ItemStack getCachedQuarryStack(ItemStack stack) {
        ItemStackTemplate quarryTemplate = stack.get(ZComponents.QUARRY_MONITOR_CACHED_QUARRY);

        return quarryTemplate == null ? ItemStack.EMPTY : quarryTemplate.create();
    }
    private @Nullable QuarryBlock getCachedQuarryBlock(ItemStack quarryStack) {
        if(quarryStack.isEmpty()) return null;

        Block block = Block.byItem(quarryStack.getItem());

        if(block instanceof QuarryBlock quarryBlock) {
            return quarryBlock;
        }

        return null;
    }
    public Direction getCachedFacing(ItemStack stack) {
        BlockItemStateProperties properties = this.getCachedQuarryStack(stack).getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY);
        Direction facing = properties.get(QuarryBlock.FACING);

        return facing == null ? Direction.NORTH : facing;
    }
    public float getCachedEnergyPct(ItemStack stack) {
        ItemStack quarryStack = this.getCachedQuarryStack(stack);
        if(quarryStack.isEmpty()) return 0.0F;

        QuarryBlock quarryBlock = this.getCachedQuarryBlock(quarryStack);
        if(quarryBlock == null) return 0.0F;

        return (float) quarryBlock.getEnergyStored(quarryStack) / quarryBlock.getEnergyCapacity();
    }
    public float getCachedOutputInvPct(ItemStack stack) {
        ItemStack quarryStack = this.getCachedQuarryStack(stack);
        if(quarryStack.isEmpty()) return 0.0F;

        QuarryBlock quarryBlock = this.getCachedQuarryBlock(quarryStack);
        if(quarryBlock == null) return 0.0F;

        ComplexInventory outputInventory = quarryBlock.getOutputInventory(quarryStack);

        return (float) outputInventory.occupiedSlots() / outputInventory.getContainerSize();
    }
    public ItemStack getCachedBlueprintStack(ItemStack stack) {
        ItemStack quarryStack = this.getCachedQuarryStack(stack);
        if(quarryStack.isEmpty()) return ItemStack.EMPTY;

        QuarryBlock quarryBlock = this.getCachedQuarryBlock(quarryStack);
        if(quarryBlock == null) return ItemStack.EMPTY;

        return quarryBlock.getBlueprintStack(quarryStack);
    }
    public ItemStack getCachedDrillStack(ItemStack stack) {
        ItemStack quarryStack = this.getCachedQuarryStack(stack);
        if(quarryStack.isEmpty()) return ItemStack.EMPTY;

        QuarryBlock quarryBlock = this.getCachedQuarryBlock(quarryStack);
        if(quarryBlock == null) return ItemStack.EMPTY;

        return quarryBlock.getDrillStack(quarryStack);
    }
}
