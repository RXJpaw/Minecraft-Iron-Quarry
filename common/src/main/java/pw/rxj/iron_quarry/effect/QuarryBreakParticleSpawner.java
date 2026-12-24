package pw.rxj.iron_quarry.effect;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import pw.rxj.iron_quarry.level.PositionedBlock;

import java.util.List;

public class QuarryBreakParticleSpawner {
    private static final int MAX_VANILLA_BLOCKS_PER_TICK = 4;
    private static final int PARTICLES_PER_FULL_BLOCK = 64;
    private static final int MIN_PARTICLES_PER_AXIS = 2;
    private static final double PARTICLE_SPACING = 0.25;

    public static void spawn(Minecraft client, ClientLevel level, List<PositionedBlock> positionedBlocks) {
        if(positionedBlocks.size() <= MAX_VANILLA_BLOCKS_PER_TICK) {
            positionedBlocks.forEach(positionedBlock -> level.addDestroyBlockEffect(positionedBlock.pos, positionedBlock.state));
            return;
        }

        float density = Math.min(1.0F, (float) getParticleBudget(client) / (positionedBlocks.size() * PARTICLES_PER_FULL_BLOCK));

        for (PositionedBlock positionedBlock : positionedBlocks) {
            spawnParticles(client, level, positionedBlock, density);
        }
    }

    private static int getParticleBudget(Minecraft client) {
        return switch (client.options.particles().get()) {
            case ALL -> 1024;
            case DECREASED -> 512;
            case MINIMAL -> 256;
        };
    }

    private static void spawnParticles(Minecraft client, ClientLevel level, PositionedBlock positionedBlock, float density) {
        if(!positionedBlock.state.shouldSpawnTerrainParticles()) return;

        RandomSource random = level.getRandom();
        Vec3 blockOrigin = Vec3.atLowerCornerOf(positionedBlock.pos);

        positionedBlock.state.getShape(level, positionedBlock.pos).forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) -> {
            Vec3 boxOrigin = blockOrigin.add(minX, minY, minZ);
            Vec3 boxSize = new Vec3(maxX - minX, maxY - minY, maxZ - minZ);
            int vanillaCount = getParticlesPerAxis(boxSize.x) * getParticlesPerAxis(boxSize.y) * getParticlesPerAxis(boxSize.z);
            int particleCount = Math.max(1, rollParticleCount(random, vanillaCount * density));

            for (int i = 0; i < particleCount; i++) {
                Vec3 relativePos = new Vec3(random.nextDouble(), random.nextDouble(), random.nextDouble());
                Vec3 position = boxOrigin.add(relativePos.multiply(boxSize));
                Vec3 velocity = relativePos.subtract(0.5, 0.5, 0.5);

                client.particleEngine.add(QuarryBreakParticle.of(level, position, velocity, positionedBlock));
            }
        });
    }

    private static int getParticlesPerAxis(double axisLength) {
        return Math.max(MIN_PARTICLES_PER_AXIS, Mth.ceil(Math.min(1.0, axisLength) / PARTICLE_SPACING));
    }

    private static int rollParticleCount(RandomSource random, double averageCount) {
        int wholeCount = (int) averageCount;

        return random.nextDouble() < averageCount - wholeCount ? wholeCount + 1 : wholeCount;
    }
}
