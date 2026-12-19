package pw.rxj.iron_quarry.resource.config.server;

import pw.rxj.iron_quarry.resource.config.AbstractInnerConfigHandler;
import pw.rxj.iron_quarry.resource.config.ConfigHandler;
import pw.rxj.iron_quarry.resource.config.util.Comment;

public class ExpansionsConfig {
    @Comment("Interdimensional Expansion Card: Allows quarries to mine in other dimensions.")
    public final Interdimensional interdimensional = new Interdimensional();
    @Comment("Chunk Anchor Expansion Card: Keeps the quarry's chunk loaded and ticking like /forceload, even without players nearby.")
    public final ChunkAnchor chunkAnchor = new ChunkAnchor();
    @Comment("Void Filter Expansion Card: Destroys items before they enter the quarry's output inventory, based on a list set in the card.")
    public final VoidFilter voidFilter = new VoidFilter();
    @Comment("Snake Pattern Expansion Card: Quarries mine each layer along a random winding path instead of column by column.")
    public final SnakePattern snakePattern = new SnakePattern();
    @Comment("Spiral Pattern Expansion Card: Quarries mine in a spiral to the center and back, one layer at a time, instead of column by column.")
    public final SpiralPattern spiralPattern = new SpiralPattern();
    @Comment("Gilbert Pattern Expansion Card: Quarries mine each layer along a space-filling curve instead of column by column.")
    public final GilbertPattern gilbertPattern = new GilbertPattern();
    @Comment("Random Pattern Expansion Card: Quarries mine each layer in random order instead of column by column.")
    public final RandomPattern randomPattern = new RandomPattern();

    public static class Interdimensional {
        @Comment("Turns the expansion card on: If false, it has no effect, is hidden from the creative inventory and can't be crafted.")
        public final boolean enabled;

        public Interdimensional() {
            this.enabled = true;
        }
    }
    public static class ChunkAnchor {
        @Comment("Turns the expansion card on: If false, it has no effect, is hidden from the creative inventory and can't be crafted.")
        public final boolean enabled;

        public ChunkAnchor() {
            this.enabled = true;
        }
    }
    public static class VoidFilter {
        @Comment("Turns the expansion card on: If false, it has no effect, is hidden from the creative inventory and can't be crafted.")
        public final boolean enabled;

        public VoidFilter() {
            this.enabled = true;
        }
    }
    public static class SnakePattern {
        @Comment("Lets cartographers sell the expansion card. Only checked when a villager's trades are generated, existing trades stay.\nThis only turns the default trade on or off. A data pack can change the price in the villager trade iron_quarry:snake_pattern_expansion_card, or which villagers sell it through the villager_trade tag minecraft:cartographer/level_5.")
        public final boolean tradingEnabled;

        public SnakePattern() {
            this.tradingEnabled = true;
        }
    }
    public static class SpiralPattern {
        @Comment("Loot tables that can contain the spiral pattern expansion card.")
        public final LootPoolEntry[] lootTables = new LootPoolEntry[]{
                LootPoolEntry.lowChance("minecraft:chests/trial_chambers/reward"),
                LootPoolEntry.lowChance("minecraft:chests/trial_chambers/reward_ominous")
        };
    }
    public static class GilbertPattern {
        @Comment("Loot tables that can contain the gilbert pattern expansion card.")
        public final LootPoolEntry[] lootTables = new LootPoolEntry[]{
                LootPoolEntry.lowChance("minecraft:chests/ancient_city"),
                LootPoolEntry.lowChance("minecraft:chests/end_city_treasure")
        };
    }
    public static class RandomPattern {
        @Comment("Archaeology loot tables whose finds the random pattern expansion card can replace when brushing suspicious sand or gravel.")
        public final ArchaeologyFindEntry[] lootTables = new ArchaeologyFindEntry[]{
                ArchaeologyFindEntry.lowChance("minecraft:archaeology/desert_well"),
                ArchaeologyFindEntry.lowChance("minecraft:archaeology/desert_pyramid"),
                ArchaeologyFindEntry.lowChance("minecraft:archaeology/ocean_ruin_cold"),
                ArchaeologyFindEntry.lowChance("minecraft:archaeology/ocean_ruin_warm"),
                ArchaeologyFindEntry.veryLowChance("minecraft:archaeology/trail_ruins_common"),
                ArchaeologyFindEntry.lowChance("minecraft:archaeology/trail_ruins_rare")
        };
    }

    public static class Handler extends AbstractInnerConfigHandler {
        private Handler(ConfigHandler handler) {
            super(handler);
        }
        public static Handler of(ConfigHandler handler) {
            return new Handler(handler);
        }

        public ExpansionsConfig.Interdimensional getInterdimensional() {
            return this.getServer().expansions.interdimensional;
        }
        public ExpansionsConfig.ChunkAnchor getChunkAnchor() {
            return this.getServer().expansions.chunkAnchor;
        }
        public ExpansionsConfig.VoidFilter getVoidFilter() {
            return this.getServer().expansions.voidFilter;
        }
        public ExpansionsConfig.SnakePattern getSnakePattern() {
            return this.getServer().expansions.snakePattern;
        }
        public ExpansionsConfig.SpiralPattern getSpiralPattern() {
            return this.getServer().expansions.spiralPattern;
        }
        public ExpansionsConfig.GilbertPattern getGilbertPattern() {
            return this.getServer().expansions.gilbertPattern;
        }
        public ExpansionsConfig.RandomPattern getRandomPattern() {
            return this.getServer().expansions.randomPattern;
        }
    }
}
