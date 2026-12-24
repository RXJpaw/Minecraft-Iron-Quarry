package pw.rxj.iron_quarry.level;

import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import pw.rxj.iron_quarry.block.ZBlockTags;

public class BlockStateUtil {
    public static boolean isLiquid(BlockState blockState) {
        return blockState.getBlock() instanceof LiquidBlock || blockState.getBlock() instanceof BubbleColumnBlock;
    }
    public static boolean isLiquidSource(BlockState blockState) {
        return isLiquid(blockState) && blockState.getFluidState().isSource();
    }
    public static boolean isUnbreakable(BlockState blockState) {
        return blockState.getBlock().defaultDestroyTime() < 0;
    }
    public static boolean isMinedDespiteBlockEntity(BlockState blockState) {
        return blockState.is(ZBlockTags.MINED_DESPITE_BLOCK_ENTITY);
    }
}
