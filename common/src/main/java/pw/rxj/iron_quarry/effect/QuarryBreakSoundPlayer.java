package pw.rxj.iron_quarry.effect;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import pw.rxj.iron_quarry.Main;
import pw.rxj.iron_quarry.level.BlockActress;
import pw.rxj.iron_quarry.level.BlockPosState;
import pw.rxj.iron_quarry.resource.config.client.QuarryEffectsConfig;
import pw.rxj.iron_quarry.util.ZUtil;

import java.util.ArrayList;
import java.util.List;

public class QuarryBreakSoundPlayer {
    private static final QuarryEffectsConfig.Handler QUARRY_EFFECTS_CONFIG = Main.CONFIG.getQuarryEffectsConfig();
    private static final int MAX_SOUNDS_PER_TICK = 6;
    private static final int MAX_SOUNDS_PER_QUARRY = 3;

    public static void play(ClientLevel level, LocalPlayer player, List<List<BlockPosState>> blocksPerQuarry) {
        List<List<BlockPosState>> audibleBlocksPerQuarry = new ArrayList<>();

        for (List<BlockPosState> blocks : blocksPerQuarry) {
            List<BlockPosState> audibleBlocks = blocks.stream().filter(blockPosState -> isAudible(blockPosState, player)).toList();
            if(!audibleBlocks.isEmpty()) audibleBlocksPerQuarry.add(audibleBlocks);
        }

        Util.shuffle(audibleBlocksPerQuarry, level.getRandom());
        playSounds(level, audibleBlocksPerQuarry);
    }

    private static void playSounds(ClientLevel level, List<List<BlockPosState>> audibleBlocksPerQuarry) {
        int remainingSounds = MAX_SOUNDS_PER_TICK;
        int remainingQuarries = audibleBlocksPerQuarry.size();

        for (List<BlockPosState> audibleBlocks : audibleBlocksPerQuarry) {
            int fairShare = Math.min(MAX_SOUNDS_PER_QUARRY, Mth.positiveCeilDiv(remainingSounds, remainingQuarries));
            int soundCount = Math.min(fairShare, audibleBlocks.size());

            for (int index : ZUtil.getNSpacedIndexes(audibleBlocks.size(), soundCount)) {
                playBreakSound(level, audibleBlocks.get(index));
            }

            remainingSounds -= soundCount;
            remainingQuarries--;
        }
    }

    private static boolean isAudible(BlockPosState blockPosState, LocalPlayer player) {
        float volume = getBreakVolume(blockPosState.blockState);
        double distance = player.position().distanceTo(Vec3.atCenterOf(blockPosState.blockPos));

        return volume > 0 && distance <= getBreakSound(blockPosState.blockState).getRange(volume);
    }

    private static SoundEvent getBreakSound(BlockState blockState) {
        if(BlockActress.isLiquid(blockState)) return blockState.getFluidState().getType().getPickupSound().orElse(SoundEvents.BUCKET_FILL);

        return blockState.getSoundType().getBreakSound();
    }

    private static float getBreakVolume(BlockState blockState) {
        if(BlockActress.isLiquid(blockState)) return QUARRY_EFFECTS_CONFIG.getMiningVolume();

        SoundType soundType = blockState.getSoundType();
        return ((soundType.getVolume() + 1.0F) / 2.0F) * QUARRY_EFFECTS_CONFIG.getMiningVolume();
    }

    private static float getBreakPitch(BlockState blockState) {
        if(BlockActress.isLiquid(blockState)) return 1.0F;

        return blockState.getSoundType().getPitch() * 0.8F;
    }

    private static void playBreakSound(ClientLevel level, BlockPosState blockPosState) {
        BlockState blockState = blockPosState.blockState;
        BlockPos blockPos = blockPosState.blockPos;

        level.playLocalSound(blockPos.getX(), blockPos.getY(), blockPos.getZ(), getBreakSound(blockState), SoundSource.BLOCKS, getBreakVolume(blockState), getBreakPitch(blockState), false);
    }
}
