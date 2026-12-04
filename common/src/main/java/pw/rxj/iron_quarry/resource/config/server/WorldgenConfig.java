package pw.rxj.iron_quarry.resource.config.server;

import pw.rxj.iron_quarry.resource.config.AbstractInnerConfigHandler;
import pw.rxj.iron_quarry.resource.config.ConfigHandler;
import pw.rxj.iron_quarry.resource.config.util.Comment;
import pw.rxj.iron_quarry.resource.config.util.Range;

public class WorldgenConfig {
    @Comment("Ticks before a quarry may start generating another new chunk. Chunks that already exist aren't limited. 0 turns the limit off.")
    @Range(min = 0)
    public final int quarryCooldownTicks;

    public WorldgenConfig() {
        this.quarryCooldownTicks = 100;
    }

    public static class Handler extends AbstractInnerConfigHandler {
        private Handler(ConfigHandler handler) {
            super(handler);
        }
        public static Handler of(ConfigHandler handler) {
            return new Handler(handler);
        }

        public int getQuarryCooldownTicks() {
            return this.getServer().worldgen.quarryCooldownTicks;
        }
    }
}
