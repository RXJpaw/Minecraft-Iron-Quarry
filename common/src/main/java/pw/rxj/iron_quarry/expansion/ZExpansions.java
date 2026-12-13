package pw.rxj.iron_quarry.expansion;

import pw.rxj.iron_quarry.Main;

public class ZExpansions {
    public static final InterdimensionalExpansion INTERDIMENSIONAL = InterdimensionalExpansion.of(Main.CONFIG.getExpansionsConfig());
    public static final ChunkAnchorExpansion CHUNK_ANCHOR = ChunkAnchorExpansion.of(Main.CONFIG.getExpansionsConfig());
    public static final MiningPatternExpansion MINING_PATTERN = MiningPatternExpansion.of();
    public static final VoidFilterExpansion VOID_FILTER = VoidFilterExpansion.of(Main.CONFIG.getExpansionsConfig());
}
