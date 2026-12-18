package pw.rxj.iron_quarry.mining;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.IntPredicate;

public class SpiralMiningIterator implements IMiningIterator {
    private static final int EAST = 0;
    private static final int SOUTH = 1;
    private static final int WEST = 2;
    private static final int NORTH = 3;
    private static final int[] STEP_X = {1, 0, -1, 0};
    private static final int[] STEP_Z = {0, 1, 0, -1};

    private static final int NORTH_WEST = 0;
    private static final int NORTH_EAST = 1;
    private static final int SOUTH_EAST = 2;
    private static final int SOUTH_WEST = 3;
    private static final int[] CLOCKWISE_START = {EAST, SOUTH, WEST, NORTH};
    private static final int[] COUNTERCLOCKWISE_START = {SOUTH, WEST, NORTH, EAST};

    private static final boolean INWARDS_CLOCKWISE = true;
    private static final boolean OUTWARDS_CLOCKWISE = false;

    private final int minX;
    private final int minZ;
    private final int[][] layers;
    private final int minY;
    private final int maxY;
    private int y;
    private int step = 0;

    private SpiralMiningIterator(int minX, int minZ, int[][] layers, int minY, int maxY) {
        this.minX = minX;
        this.minZ = minZ;
        this.layers = layers;
        this.minY = minY;
        this.maxY = maxY;

        this.y = maxY;
    }
    public static SpiralMiningIterator of(BoundingBox box) {
        return new SpiralMiningIterator(box.minX(), box.minZ(), generate(box.getXSpan(), box.getZSpan()), box.minY(), box.maxY());
    }

    private static int[][] generate(int width, int depth) {
        int[][] inwards = new int[4][];
        int[][] outwards = new int[4][];

        for (int corner = NORTH_WEST; corner <= SOUTH_WEST; corner++) {
            inwards[corner] = spiralInwards(width, depth, corner, INWARDS_CLOCKWISE);
            outwards[corner] = spiralOutwards(width, depth, corner, OUTWARDS_CLOCKWISE);
        }

        List<int[]> layers = new ArrayList<>();
        int[] firstLayer = {-1, -1, -1, -1};
        int corner = NORTH_WEST;

        while(firstLayer[corner] < 0) {
            firstLayer[corner] = layers.size();
            int[] path = inwards[corner];
            layers.add(path);
            corner = closestStart(outwards, path[path.length - 1]);
            layers.add(outwards[corner]);
        }

        return layers.subList(firstLayer[corner], layers.size()).toArray(int[][]::new);
    }

    private static int[] spiralInwards(int width, int depth, int corner, boolean clockwise) {
        int[] cells = new int[width * depth];
        boolean[] visited = new boolean[256];
        int x = corner == NORTH_EAST || corner == SOUTH_EAST ? width - 1 : 0;
        int z = corner == SOUTH_EAST || corner == SOUTH_WEST ? depth - 1 : 0;
        int direction = clockwise ? CLOCKWISE_START[corner] : COUNTERCLOCKWISE_START[corner];
        int turn = clockwise ? 1 : 3;

        cells[0] = x << 4 | z;
        visited[cells[0]] = true;

        for (int i = 1; i < cells.length; i++) {
            while(!isFree(x + STEP_X[direction], z + STEP_Z[direction], width, depth, visited)) {
                direction = (direction + turn) % 4;
            }

            x += STEP_X[direction];
            z += STEP_Z[direction];
            cells[i] = x << 4 | z;
            visited[cells[i]] = true;
        }

        return cells;
    }

    private static int[] spiralOutwards(int width, int depth, int corner, boolean clockwise) {
        return reversed(spiralInwards(width, depth, corner, !clockwise));
    }

    private static boolean isFree(int x, int z, int width, int depth, boolean[] visited) {
        return x >= 0 && x < width && z >= 0 && z < depth && !visited[x << 4 | z];
    }

    private static int closestStart(int[][] paths, int cell) {
        int closest = 0;
        int closestDistance = Integer.MAX_VALUE;

        for (int corner = 0; corner < paths.length; corner++) {
            int start = paths[corner][0];
            int distance = Math.abs((start >> 4) - (cell >> 4)) + Math.abs((start & 15) - (cell & 15));

            if(distance < closestDistance) {
                closest = corner;
                closestDistance = distance;
            }
        }

        return closest;
    }

    private static int[] reversed(int[] cells) {
        int[] reversed = new int[cells.length];

        for (int i = 0; i < cells.length; i++) {
            reversed[i] = cells[cells.length - 1 - i];
        }

        return reversed;
    }

    @Override
    public boolean hasNext() {
        return this.y >= this.minY;
    }
    @Override
    public BlockPos next() {
        if(!this.hasNext()) throw new NoSuchElementException();

        int[] cells = this.layers[(this.maxY - this.y) % this.layers.length];
        int cell = cells[this.step];
        BlockPos blockPos = new BlockPos(this.minX + (cell >> 4), this.y, this.minZ + (cell & 15));

        if(++this.step >= cells.length) {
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
