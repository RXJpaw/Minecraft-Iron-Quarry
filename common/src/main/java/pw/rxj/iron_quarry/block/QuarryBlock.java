package pw.rxj.iron_quarry.block;

import com.mojang.serialization.MapCodec;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import pw.rxj.iron_quarry.Main;
import pw.rxj.iron_quarry.blockentity.QuarryBlockEntity;
import pw.rxj.iron_quarry.blockentity.ZBlockEntities;
import pw.rxj.iron_quarry.data.QuarryBlockScreenData;
import pw.rxj.iron_quarry.gui.CustomTooltipData;
import pw.rxj.iron_quarry.gui.ITooltipDataProvider;
import pw.rxj.iron_quarry.gui.TooltipQuarryInventoryData;
import pw.rxj.iron_quarry.interfaces.IBlockTooltipAppender;
import pw.rxj.iron_quarry.interfaces.IBlockWithContainerItem;
import pw.rxj.iron_quarry.interfaces.IEnergyContainer;
import pw.rxj.iron_quarry.interfaces.IHandledBlockUse;
import pw.rxj.iron_quarry.item.QuarryMonitorItem;
import pw.rxj.iron_quarry.item.ZItemTags;
import pw.rxj.iron_quarry.level.BlockActress;
import pw.rxj.iron_quarry.machine.MachineConfiguration;
import pw.rxj.iron_quarry.machine.MachineUpgradesUtil;
import pw.rxj.iron_quarry.platform.Platform;
import pw.rxj.iron_quarry.render.TexturePosition;
import pw.rxj.iron_quarry.resource.ResourceReloadListener;
import pw.rxj.iron_quarry.resource.config.server.QuarryStatsConfig;
import pw.rxj.iron_quarry.storage.ComplexInventory;
import pw.rxj.iron_quarry.storage.QuarryInventory;
import pw.rxj.iron_quarry.types.Face;
import pw.rxj.iron_quarry.util.ItemUtil;
import pw.rxj.iron_quarry.util.ReadableString;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Stream;

public class QuarryBlock extends BaseEntityBlock implements IEnergyContainer, ITooltipDataProvider, IHandledBlockUse, IBlockTooltipAppender, IBlockWithContainerItem {
    private final String textureReference;
    private final Supplier<QuarryStatsConfig.Entry> config;

    public QuarryBlock(Properties settings, String texRef, Supplier<QuarryStatsConfig.Entry> config) {
        super(settings);
        this.textureReference = texRef;

        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
        );

        this.config = config;
    }

    public static final EnumProperty<Direction> FACING = EnumProperty.create("facing", Direction.class);

    public static boolean isOf(ItemStack stack){
        return ItemUtil.getBlockOrItem(stack) instanceof QuarryBlock;
    }
    public static boolean isNotOf(ItemStack stack){
        return !isOf(stack);
    }

    public int getAugmentLimit(){
        return this.config.get().augmentLimit;
    }
    public int getExpansionLimit(){
        return this.config.get().expansionLimit;
    }

    public @NotNull MachineConfiguration getMachineConfiguration(ItemStack stack) {
        return stack.getOrDefault(MachineConfiguration.COMPONENT, MachineConfiguration.empty().snapshot());
    }
    public @NotNull ComplexInventory getAugmentInventory(ItemStack stack) {
        ComplexInventory augmentInventory = QuarryInventory.MachineUpgrades.noRef();
        augmentInventory.read(stack.get(QuarryInventory.MachineUpgrades.COMPONENT));

        return augmentInventory;
    }
    public @NotNull ComplexInventory getExpansionInventory(ItemStack stack) {
        ComplexInventory expansionInventory = QuarryInventory.Expansions.noRef();
        expansionInventory.read(stack.get(QuarryInventory.Expansions.COMPONENT));

        return expansionInventory;
    }
    public @NotNull ComplexInventory getOutputInventory(ItemStack stack) {
        ComplexInventory outputInventory = QuarryInventory.Output.noRef();
        outputInventory.read(stack.get(QuarryInventory.Output.COMPONENT));

        return outputInventory;
    }
    public @NotNull ItemStack getDrillStack(ItemStack stack) {
        return stack.getOrDefault(QuarryInventory.Drill.COMPONENT, ItemContainerContents.EMPTY).copyOne();
    }
    public @NotNull ItemStack getBlueprintStack(ItemStack stack) {
        return stack.getOrDefault(QuarryInventory.Blueprint.COMPONENT, ItemContainerContents.EMPTY).copyOne();
    }

    @Override
    public List<ItemStack> removeItemContents(ItemStack stack) {
        return Stream.of(QuarryInventory.Output.COMPONENT, QuarryInventory.BatteryInput.COMPONENT, QuarryInventory.Blueprint.COMPONENT, QuarryInventory.Drill.COMPONENT, QuarryInventory.MachineUpgrades.COMPONENT, QuarryInventory.Expansions.COMPONENT)
                .map(stack::remove)
                .filter(Objects::nonNull)
                .flatMap(ItemContainerContents::nonEmptyItemCopyStream)
                .toList();
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        return Minecraft.getInstance().hasShiftDown() ? Optional.of(TooltipQuarryInventoryData.from(this, stack)) : Optional.empty();
    }
    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext context, Consumer<Component> textConsumer, TooltipFlag options) {
        MachineUpgradesUtil upgradesUtil = MachineUpgradesUtil.from(stack);

        upgradesUtil.appendStatsTooltip(this, textConsumer);

        if(upgradesUtil.hasConflicts()) {
            textConsumer.accept(ReadableString.space());
            upgradesUtil.appendConflictTooltip(textConsumer);
        }

        if(Minecraft.getInstance().hasShiftDown()) {
            long capacity = this.getEnergyCapacity();
            long stored = this.getEnergyStored(stack);

            MutableComponent LORE_STORED_DETAIL = ReadableString.translatable("item.iron_quarry.lore.energy.unit", ReadableString.intFrom(stored));
            MutableComponent LORE_STORED = ReadableString.translatable("item.iron_quarry.quarry_block.lore.stored", LORE_STORED_DETAIL);

            MutableComponent LORE_CAPACITY_DETAIL = ReadableString.translatable("item.iron_quarry.lore.energy.unit", ReadableString.intFrom(capacity));
            MutableComponent LORE_CAPACITY = ReadableString.translatable("item.iron_quarry.quarry_block.lore.capacity", LORE_CAPACITY_DETAIL);

            textConsumer.accept(ReadableString.space());
            textConsumer.accept(LORE_STORED);
            textConsumer.accept(LORE_CAPACITY);

            textConsumer.accept(CustomTooltipData.MARKER);
        } else {
            MutableComponent LORE_DETAILS = ReadableString.translatable("item.iron_quarry.lore.details");

            textConsumer.accept(ReadableString.space());
            textConsumer.accept(LORE_DETAILS);
        }
    }

    private float getEnergyPerOperation(MachineUpgradesUtil upgradesUtil) {
        float speedPenalty = upgradesUtil.getSpeedEnergyMultiplier();
        float operations = (20.0F / this.getTicksPerOperation()) * upgradesUtil.getSpeedMultiplier();

        return this.getBaseConsumption() * speedPenalty * 20 / operations;
    }
    public long getMinEnergyConsumption(MachineUpgradesUtil upgradesUtil) {
        return (long) this.getEnergyPerOperation(upgradesUtil);
    }
    public long getMaxEnergyConsumption(MachineUpgradesUtil upgradesUtil) {
        float fortunePenalty = upgradesUtil.getFortuneEnergyMultiplier();

        return (long) (this.getEnergyPerOperation(upgradesUtil) * fortunePenalty);
    }
    public long getEnergyConsumption(MachineUpgradesUtil upgradesUtil, BlockState blockState) {
        if(BlockActress.isLiquid(blockState)) {
            return blockState.getFluidState().isSource() ? this.getMinEnergyConsumption(upgradesUtil) : 0;
        }

        return this.getMaxEnergyConsumption(upgradesUtil);
    }

    /**
     * @see net.minecraft.server.level.ServerPlayerGameMode#destroyBlock(BlockPos)
     */
    @Override
    public InteractionResult handleBlockUse(Player player, Level world, InteractionHand hand, BlockHitResult hitResult) {
        BlockPos blockPos = hitResult.getBlockPos();

        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        BlockState blockState = world.getBlockState(blockPos);
        ItemStack stack = player.getItemInHand(hand);

        if (blockEntity instanceof QuarryBlockEntity && stack.is(ZItemTags.C_WRENCHES) && player.isSecondaryUseActive()) {
            if(!world.isClientSide()) this.dismantle(world, blockPos, blockState, player, stack);

            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if(stack.getItem() instanceof QuarryMonitorItem) return InteractionResult.PASS;

        if(stack.is(ZItemTags.C_WRENCHES) && player.getAbilities().mayBuild) {
            if(!world.isClientSide() && world.getBlockEntity(pos) instanceof QuarryBlockEntity quarryBlockEntity) {
                MachineConfiguration Configuration = quarryBlockEntity.Configuration;
                Face face = Face.from(hitResult.getDirection(), state.getValue(FACING));

                Configuration.setIoState(face, Configuration.getNextIoState(face));
            }

            return InteractionResult.SUCCESS;
        }

        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hitResult) {
        if(!world.isClientSide()) {
            MenuProvider menuProvider = state.getMenuProvider(world, pos);
            if(menuProvider != null) player.openMenu(menuProvider);
        }

        return InteractionResult.SUCCESS;
    }

    private void dismantle(Level world, BlockPos blockPos, BlockState blockState, Player player, ItemStack stack) {
        if(player.blockActionRestricted(world, blockPos, player.gameMode())) return;

        BlockEntity blockEntity = world.getBlockEntity(blockPos);

        if(!Platform.BLOCK_BREAK.beforeBreak(world, player, blockPos, blockState, blockEntity)) {
            Platform.BLOCK_BREAK.onBreakCanceled(world, player, blockPos, blockState, blockEntity);
            return;
        }

        if(!world.destroyBlock(blockPos, false, player)) return;
        this.destroy(world, blockPos, blockState);

        if(!player.isCreative()) stack.mineBlock(world, blockState, blockPos, player);
        this.playerDestroy(world, player, blockPos, blockState, blockEntity, stack.copy());

        Platform.BLOCK_BREAK.afterBreak(world, player, blockPos, blockState, blockEntity);
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
        super.setPlacedBy(world, pos, state, placer, itemStack);
        if(world.isClientSide()) return;

        if(placer instanceof Player player && world.getBlockEntity(pos) instanceof QuarryBlockEntity quarryBlockEntity) {
            quarryBlockEntity.setOwner(player);
        }
    }

    @Override
    public BlockState playerWillDestroy(Level world, BlockPos pos, BlockState state, Player player) {
        if(!world.isClientSide() && world.getBlockEntity(pos) instanceof QuarryBlockEntity quarryBlockEntity) {
            if(player.isCreative()) {
                dropResources(state, world, pos, quarryBlockEntity, player, player.getMainHandItem());
            } else if(!Platform.BLOCK_BREAK.dropsLootWhenBrokenBy(world, player, pos, state)) {
                quarryBlockEntity.dropContents();
            }
        }

        return super.playerWillDestroy(world, pos, state, player);
    }

    public int getTicksPerOperation(){
        return this.config.get().ticksPerOperation;
    }
    @Override
    public int getBaseConsumption() { return this.config.get().baseConsumption; }
    @Override
    public int getEnergyCapacity() { return this.config.get().energyCapacity; }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> stateManager) {
        stateManager.add(FACING);
    }

    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    public Identifier getTextureId(){
        return Identifier.fromNamespaceAndPath(Main.MOD_ID, "textures/" + this.textureReference + ".png");
    }
    public Identifier getParticleTextureId(){
        return Identifier.fromNamespaceAndPath(Main.MOD_ID, "textures/" + this.textureReference + "_particles.png");
    }

    public SpriteId getSpriteId(){
        return new SpriteId(TextureAtlas.LOCATION_BLOCKS, Identifier.fromNamespaceAndPath(Main.MOD_ID, this.textureReference));
    }
    public SpriteId getParticleSpriteId(){
        return new SpriteId(TextureAtlas.LOCATION_BLOCKS, Identifier.fromNamespaceAndPath(Main.MOD_ID, this.textureReference + "_particles"));
    }
    @Environment(EnvType.CLIENT)
    public void initClient() {
        ResourceReloadListener.include(this.getTextureId());
        ResourceReloadListener.include(this.getParticleTextureId());
    }

    public static TexturePosition getTexturePosition(Face face, boolean open) {
        return switch (face) {
            case TOP -> getCell(1, 0, open);
            case LEFT -> getCell(0, 1, open);
            case FRONT -> getCell(1, 1, open);
            case RIGHT -> getCell(2, 1, open);
            case BOTTOM -> getCell(1, 2, open);
            case BACK -> getCell(2, 2, open);
        };
    }
    private static TexturePosition getCell(int column, int row, boolean open) {
        return TexturePosition.of((open ? column : column + 3) * 16, row * 16, 16, 16);
    }

    @Override
    protected @Nullable MenuProvider getMenuProvider(BlockState state, Level world, BlockPos pos) {
        if(!(world.getBlockEntity(pos) instanceof QuarryBlockEntity quarryBlockEntity)) return null;

        return Platform.MENU.createMenuProvider(quarryBlockEntity, quarryBlockEntity.getScreenOpeningData(), QuarryBlockScreenData.PACKET_CODEC);
    }
    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new QuarryBlockEntity(pos, state);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        throw new UnsupportedOperationException();
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, ZBlockEntities.QUARRY_BLOCK_ENTITY, QuarryBlockEntity::tick);
    }
}
