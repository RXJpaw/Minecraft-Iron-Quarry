package pw.rxj.iron_quarry.effect;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import pw.rxj.iron_quarry.Main;
import pw.rxj.iron_quarry.event.ClientTickCallback;
import pw.rxj.iron_quarry.level.BlockStateUtil;
import pw.rxj.iron_quarry.level.PositionedBlock;
import pw.rxj.iron_quarry.resource.config.client.QuarryEffectsConfig;

import java.util.ArrayList;
import java.util.List;

public class QuarryBreakEffects {
    private static final QuarryEffectsConfig.Handler QUARRY_EFFECTS_CONFIG = Main.CONFIG.getQuarryEffectsConfig();

    private static final List<List<PositionedBlock>> collectedBlocksPerQuarry = new ArrayList<>();
    private static @Nullable ClientLevel collectedLevel;

    public static void register() {
        ClientTickCallback.START.register(QuarryBreakEffects::playCollected);
    }

    public static void collect(ClientLevel level, LocalPlayer player, List<PositionedBlock> blocks) {
        if(level != collectedLevel) collectedBlocksPerQuarry.clear();

        collectedLevel = level;
        collectedBlocksPerQuarry.add(blocks.stream()
                .filter(positionedBlock -> !positionedBlock.state.isAir())
                .filter(positionedBlock -> isNearby(positionedBlock, player))
                .toList());
    }

    private static void playCollected(Minecraft client) {
        if(collectedLevel == null) return;
        if(collectedLevel == client.level && client.player != null) play(client, collectedLevel, client.player);

        collectedLevel = null;
        collectedBlocksPerQuarry.clear();
    }
    private static void play(Minecraft client, ClientLevel level, LocalPlayer player) {
        List<PositionedBlock> particleBlocks = collectedBlocksPerQuarry.stream()
                .flatMap(List::stream)
                .filter(positionedBlock -> !BlockStateUtil.isLiquid(positionedBlock.state))
                .toList();

        QuarryBreakParticleSpawner.spawn(client, level, particleBlocks);
        QuarryBreakSoundPlayer.play(level, player, collectedBlocksPerQuarry);
    }

    private static boolean isNearby(PositionedBlock positionedBlock, LocalPlayer player) {
        return player.getEyePosition().distanceTo(Vec3.atCenterOf(positionedBlock.pos)) <= QUARRY_EFFECTS_CONFIG.getDistance();
    }
}
