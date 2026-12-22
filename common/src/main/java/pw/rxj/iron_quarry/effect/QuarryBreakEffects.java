package pw.rxj.iron_quarry.effect;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import pw.rxj.iron_quarry.Main;
import pw.rxj.iron_quarry.event.ClientTickCallback;
import pw.rxj.iron_quarry.level.BlockActress;
import pw.rxj.iron_quarry.level.BlockPosState;
import pw.rxj.iron_quarry.resource.config.client.QuarryEffectsConfig;

import java.util.ArrayList;
import java.util.List;

public class QuarryBreakEffects {
    private static final QuarryEffectsConfig.Handler QUARRY_EFFECTS_CONFIG = Main.CONFIG.getQuarryEffectsConfig();

    private static final List<BlockPosState> collectedBlocks = new ArrayList<>();
    private static @Nullable ClientLevel collectedLevel;

    public static void register() {
        ClientTickCallback.START.register(QuarryBreakEffects::playCollected);
    }

    public static void collect(ClientLevel level, List<BlockPosState> blockPosStates) {
        if(level != collectedLevel) collectedBlocks.clear();

        collectedLevel = level;
        collectedBlocks.addAll(blockPosStates);
    }

    private static void playCollected(Minecraft client) {
        if(collectedLevel == null) return;
        if(collectedLevel == client.level && client.player != null) play(client, collectedLevel, client.player);

        collectedLevel = null;
        collectedBlocks.clear();
    }
    private static void play(Minecraft client, ClientLevel level, LocalPlayer player) {
        List<BlockPosState> visibleBlocks = collectedBlocks.stream()
                .filter(blockPosState -> isVisible(blockPosState, player))
                .toList();

        QuarryBreakParticleSpawner.spawn(client, level, visibleBlocks);
    }

    private static boolean isVisible(BlockPosState blockPosState, LocalPlayer player) {
        if(blockPosState.blockState.isAir() || BlockActress.isLiquid(blockPosState.blockState)) return false;

        return player.position().distanceTo(Vec3.atCenterOf(blockPosState.blockPos)) <= QUARRY_EFFECTS_CONFIG.getDistance();
    }
}
