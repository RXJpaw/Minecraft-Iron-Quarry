package pw.rxj.iron_quarry.level;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class PositionedBlock {
    public final BlockState state;
    public final BlockPos pos;

    private PositionedBlock(BlockState state, BlockPos pos) {
        this.state = state;
        this.pos = pos;
    }
    public static PositionedBlock of(BlockState state, BlockPos pos) {
        return new PositionedBlock(state, pos);
    }
}
