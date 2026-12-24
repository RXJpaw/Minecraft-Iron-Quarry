package pw.rxj.iron_quarry.effect;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import pw.rxj.iron_quarry.level.PositionedBlock;

public class QuarryBreakParticle extends TerrainParticle {
    private static final double GROUND_OFFSET = 0.001;

    private boolean landed = false;

    private QuarryBreakParticle(ClientLevel level, Vec3 position, Vec3 velocity, PositionedBlock positionedBlock) {
        super(level, position.x, position.y, position.z, velocity.x, velocity.y, velocity.z, positionedBlock.state, positionedBlock.pos);

        this.hasPhysics = false;
    }
    public static QuarryBreakParticle of(ClientLevel level, Vec3 position, Vec3 velocity, PositionedBlock positionedBlock) {
        return new QuarryBreakParticle(level, position, velocity, positionedBlock);
    }

    @Override
    public void move(double xa, double ya, double za) {
        if(this.landed) return;

        if(this.isEnteringFullBlock(this.x, this.y + ya, this.z)) {
            if(ya < 0) {
                double groundY = Mth.floor(this.y + ya) + 1;

                this.landed = true;
                ya = groundY + GROUND_OFFSET - this.y;
            } else {
                ya = 0;
            }
            this.yd = 0;
        }
        if(this.isEnteringFullBlock(this.x + xa, this.y + ya, this.z + za)) {
            xa = 0;
            za = 0;
            this.xd = 0;
            this.zd = 0;
        }

        super.move(xa, ya, za);
    }

    private boolean isEnteringFullBlock(double x, double y, double z) {
        BlockPos blockPos = BlockPos.containing(x, y, z);
        if(blockPos.equals(BlockPos.containing(this.x, this.y, this.z))) return false;

        return this.level.getBlockState(blockPos).isCollisionShapeFullBlock(this.level, blockPos);
    }
}
