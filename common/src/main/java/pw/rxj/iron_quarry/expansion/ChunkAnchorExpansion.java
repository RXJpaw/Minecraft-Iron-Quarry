package pw.rxj.iron_quarry.expansion;

import pw.rxj.iron_quarry.resource.config.server.ExpansionsConfig;

public class ChunkAnchorExpansion extends AbstractExpansion {
    private final ExpansionsConfig.Handler config;

    private ChunkAnchorExpansion(ExpansionsConfig.Handler config) {
        this.config = config;
    }
    public static ChunkAnchorExpansion of(ExpansionsConfig.Handler config) {
        return new ChunkAnchorExpansion(config);
    }

    @Override
    public boolean isDisabled() {
        return !this.config.getChunkAnchor().enabled;
    }
}
