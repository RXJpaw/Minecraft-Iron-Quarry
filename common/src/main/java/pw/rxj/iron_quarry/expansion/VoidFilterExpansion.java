package pw.rxj.iron_quarry.expansion;

import pw.rxj.iron_quarry.resource.config.server.ExpansionsConfig;

public class VoidFilterExpansion extends AbstractExpansion {
    private final ExpansionsConfig.Handler config;

    private VoidFilterExpansion(ExpansionsConfig.Handler config) {
        this.config = config;
    }
    public static VoidFilterExpansion of(ExpansionsConfig.Handler config) {
        return new VoidFilterExpansion(config);
    }

    @Override
    public boolean isDisabled() {
        return !this.config.getVoidFilter().enabled;
    }
}
