package pw.rxj.iron_quarry.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import pw.rxj.iron_quarry.Main;
import pw.rxj.iron_quarry.block.QuarryBlock;
import pw.rxj.iron_quarry.data.QuarryBlockedDataComponent;
import pw.rxj.iron_quarry.event.WorldRenderCallback;
import pw.rxj.iron_quarry.item.BlueprintItem;
import pw.rxj.iron_quarry.item.QuarryMonitorItem;
import pw.rxj.iron_quarry.resource.ResourceReloadListener;
import pw.rxj.iron_quarry.resource.config.client.BlueprintPreviewConfig;
import pw.rxj.iron_quarry.util.HeldItem;

public class BlueprintPreviewRenderer {
    private static final WorldBlueprintMarkerRenderer WORLD_MARKER_RENDERER = new WorldBlueprintMarkerRenderer();
    private static final BlueprintPreviewConfig.Handler BLUEPRINT_PREVIEW_CONFIG = Main.CONFIG.getBlueprintPreviewConfig();

    private static void renderInWorld(CameraRenderState cameraRenderState, PoseStack matrices) {
        WORLD_MARKER_RENDERER.clear();

        Minecraft minecraftClient = Minecraft.getInstance();
        if(minecraftClient.options.hideGui) return;
        if(minecraftClient.level == null) return;
        LocalPlayer player = minecraftClient.player;
        if(player == null) return;

        ItemStack blueprintStack = null;
        BlockPos miningPos = null;
        BlockPos blockedPos = null;

        HeldItem<BlueprintItem> heldBlueprint = HeldItem.ofAnyHand(player, BlueprintItem.class);
        if(heldBlueprint != null) blueprintStack = heldBlueprint.stack;

        if(blueprintStack == null) {
            HeldItem<QuarryBlock> heldQuarry = HeldItem.ofAnyHand(player, QuarryBlock.class);

            if(heldQuarry != null) {
                ItemStack stack = heldQuarry.item.getBlueprintStack(heldQuarry.stack);
                if(!stack.isEmpty()) blueprintStack = stack;
            }
        }
        if(blueprintStack == null) {
            HeldItem<QuarryMonitorItem> heldMonitor = HeldItem.ofAnyHand(player, QuarryMonitorItem.class);

            if(heldMonitor != null) {
                ItemStack stack = heldMonitor.item.getCachedBlueprintStack(heldMonitor.stack);
                if(!stack.isEmpty()) blueprintStack = stack;

                miningPos = heldMonitor.item.getCachedMiningPos(heldMonitor.stack);

                QuarryBlockedDataComponent blockedData = heldMonitor.item.getCachedBlockedData(heldMonitor.stack);
                if(blockedData != null) blockedPos = blockedData.getBlockPos();
            }
        }

        if(blueprintStack == null) return;
        final BlueprintItem blueprintItem = (BlueprintItem) blueprintStack.getItem();

        ResourceKey<Level> worldRegistryKey = blueprintItem.getWorldRegistryKey(blueprintStack).orElse(null);
        if(!minecraftClient.level.dimension().equals(worldRegistryKey)) return;

        Camera camera = minecraftClient.gameRenderer.getMainCamera();
        if(matrices == null) return;
        Matrix4f positionMatrix = cameraRenderState.viewRotationMatrix;
        Matrix4f projectionMatrix = cameraRenderState.projectionMatrix;

        BlockPos firstPos = blueprintItem.getFirstPos(blueprintStack).orElse(null);
        BlockPos secondPos = blueprintItem.getSecondPos(blueprintStack).orElse(null);
        if(firstPos != null && secondPos != null) renderCuboid(minecraftClient, player, camera, matrices, projectionMatrix, firstPos, secondPos);

        WORLD_MARKER_RENDERER.update(firstPos, secondPos, miningPos, blockedPos, camera, positionMatrix, projectionMatrix);
    }

    private static void renderCuboid(Minecraft minecraftClient, LocalPlayer player, Camera camera, PoseStack matrices, Matrix4f projectionMatrix, BlockPos firstPos, BlockPos secondPos) {
        float tickDelta = minecraftClient.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        int viewDistance = Math.min(minecraftClient.options.getEffectiveRenderDistance() * 16 * 3, RenderUtil.MAX_VIEW_DISTANCE * 16 * 3);

        Vec3 lerpedPlayerPos = player.getPosition(tickDelta);

        Cuboid originalCuboid = Cuboid.from(firstPos, secondPos).subtract(lerpedPlayerPos).fullblock();
        Cuboid viewDistanceCuboid = Cuboid.from(viewDistance, -viewDistance);
        Cuboid limitedCuboid = originalCuboid.limitInside(viewDistanceCuboid);
        if(limitedCuboid.isFlat()) return;

        matrices.pushPose();

        Vec3 playerToCameraPos = lerpedPlayerPos.subtract(camera.position());
        matrices.translate(playerToCameraPos.x, playerToCameraPos.y, playerToCameraPos.z);

        // WorldRenderEvents.END doesn't call this when the world border is rendered.
        // Resulting in color, transparency and brightness being way off.
        RenderUtil.drawZBufferedCuboid(limitedCuboid.inflate(0.02), matrices, projectionMatrix, minecraftClient.gameRenderer.fogRenderer.getBuffer(FogRenderer.FogMode.NONE), viewDistance, 0.976F, 0.718F, 0.192F, 0.667F, BLUEPRINT_PREVIEW_CONFIG.isHiddenLinesDashed());

        matrices.popPose();
    }

    public static void register() {
        ResourceReloadListener.include(BlueprintMarkerRenderer.MARKERS_TEXTURE);

        WorldRenderCallback.END_MAIN.register(BlueprintPreviewRenderer::renderInWorld);

        WorldRenderCallback.AFTER_LEVEL.register(WORLD_MARKER_RENDERER::render);
    }
}
