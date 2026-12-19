package pw.rxj.iron_quarry.resource.config.server;

import lombok.AllArgsConstructor;
import net.minecraft.resources.Identifier;
import pw.rxj.iron_quarry.resource.config.util.Comment;
import pw.rxj.iron_quarry.resource.config.util.Range;

@AllArgsConstructor
public class ArchaeologyFindEntry {
    @Comment("ID of the archaeology loot table.")
    public final String lootTable;
    @Comment("Chance that brushing replaces the find with the item.")
    @Range(min = 0, max = 1)
    public final float chance;

    public static ArchaeologyFindEntry veryLowChance(String lootTable) {
        return new ArchaeologyFindEntry(lootTable, 0.01F);
    }
    public static ArchaeologyFindEntry lowChance(String lootTable) {
        return new ArchaeologyFindEntry(lootTable, 0.05F);
    }

    public boolean matches(Identifier lootTableId) {
        return lootTableId.toString().equals(this.lootTable);
    }
}
