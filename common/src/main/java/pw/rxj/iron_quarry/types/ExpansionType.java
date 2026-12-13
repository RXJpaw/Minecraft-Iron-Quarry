package pw.rxj.iron_quarry.types;

import pw.rxj.iron_quarry.expansion.AbstractExpansion;
import pw.rxj.iron_quarry.expansion.ZExpansions;

public enum ExpansionType {
    INTERDIMENSIONAL("interdimensional"),
    CHUNK_ANCHOR("chunk_anchor"),
    MINING_PATTERN("mining_pattern"),
    VOID_FILTER("void_filter");

    private final String name;

    private ExpansionType(String name) {
        this.name = name;
    }

    public String getName(){
        return this.name;
    }

    public AbstractExpansion getExpansion() {
        return switch (this) {
            case INTERDIMENSIONAL -> ZExpansions.INTERDIMENSIONAL;
            case CHUNK_ANCHOR -> ZExpansions.CHUNK_ANCHOR;
            case MINING_PATTERN -> ZExpansions.MINING_PATTERN;
            case VOID_FILTER -> ZExpansions.VOID_FILTER;
        };
    }
}
