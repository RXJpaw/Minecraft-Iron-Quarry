package pw.rxj.iron_quarry.mining;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.NoSuchElementException;
import java.util.SplittableRandom;
import java.util.function.IntPredicate;

public class RandomMiningIterator implements IMiningIterator {
    private final SplittableRandom random;
    private final int minX;
    private final int minZ;
    private final int depth;
    private final int minY;
    private final int maxY;
    private final int[] cells;
    private int y;
    private int step = 0;

    private RandomMiningIterator(BoundingBox box, long seed) {
        this.random = new SplittableRandom(seed);
        this.minX = box.minX();
        this.minZ = box.minZ();
        this.depth = box.getZSpan();
        this.minY = box.minY();
        this.maxY = box.maxY();

        this.y = this.maxY;

        this.cells = new int[box.getXSpan() * this.depth];
        for (int i = 0; i < this.cells.length; i++) {
            this.cells[i] = i;
        }
    }
    public static RandomMiningIterator of(BoundingBox box, long seed) {
        return new RandomMiningIterator(box, seed);
    }

    private void shuffle() {
        for (int i = this.cells.length - 1; i > 0; i--) {
            int j = this.random.nextInt(i + 1);

            int swap = this.cells[i];
            this.cells[i] = this.cells[j];
            this.cells[j] = swap;
        }
    }

    @Override
    public boolean hasNext() {
        return this.y >= this.minY;
    }
    @Override
    public BlockPos next() {
        if(!this.hasNext()) throw new NoSuchElementException();

        if(this.step == 0) this.shuffle();

        int cell = this.cells[this.step];
        BlockPos blockPos = new BlockPos(this.minX + cell / this.depth, this.y, this.minZ + cell % this.depth);

        if(++this.step >= this.cells.length) {
            this.step = 0;
            this.y--;
        }

        return blockPos;
    }
    @Override
    public boolean skipAirSection(IntPredicate hasOnlyAir) {
        if(this.step != 0 || !IMiningIterator.isSectionTop(this.y, this.maxY)) return false;
        if(!hasOnlyAir.test(this.y)) return false;

        this.y = IMiningIterator.belowSection(this.y);

        return true;
    }
}
