package pw.rxj.iron_quarry.types;

import net.minecraft.world.level.levelgen.structure.BoundingBox;
import pw.rxj.iron_quarry.mining.ColumnMiningIterator;
import pw.rxj.iron_quarry.mining.GilbertMiningIterator;
import pw.rxj.iron_quarry.mining.IMiningIterator;
import pw.rxj.iron_quarry.mining.RandomMiningIterator;
import pw.rxj.iron_quarry.mining.SnakeMiningIterator;
import pw.rxj.iron_quarry.mining.SpiralMiningIterator;

public enum MiningPattern {
    COLUMN("column", (box, seed) -> ColumnMiningIterator.of(box)),
    SNAKE("snake", (box, seed) -> SnakeMiningIterator.of(box, seed)),
    SPIRAL("spiral", (box, seed) -> SpiralMiningIterator.of(box)),
    GILBERT("gilbert", (box, seed) -> GilbertMiningIterator.of(box)),
    RANDOM("random", (box, seed) -> RandomMiningIterator.of(box, seed));

    private final String name;
    private final IMiningIterator.Factory factory;

    private MiningPattern(String name, IMiningIterator.Factory factory) {
        this.name = name;
        this.factory = factory;
    }

    public String getName() {
        return this.name;
    }

    public IMiningIterator create(BoundingBox box, long seed) {
        return this.factory.create(box, seed);
    }
}
