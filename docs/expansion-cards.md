# Expansion Cards

Expansion cards give a quarry new abilities. They go into the Expansion tab of the [quarry screen](quarries.md#the-quarry-screen). Unlike augments, they cost no energy and have no downsides.

How many cards a quarry can use depends on its tier (see [The six tiers](quarries.md#the-six-tiers)).

![The Expansion tab of a quarry with three expansion cards and two locked slots](images/quarry-screen-expansion.png)

## Blank Expansion Card

The Blank Expansion Card is the base for crafting other cards and can't be used in a quarry itself. Its recipe is on the [Crafting Recipes](crafting.md#expansion-cards) page.

## Interdimensional Expansion Card

Without this card, a quarry only mines in its own dimension. With it, the quarry also mines Blueprint areas in other dimensions, for example an area in the Nether from a quarry in the Overworld.

The Blueprint decides the dimension: mark the area in the dimension you want to mine, seal the Blueprint and bring it back to the quarry. The coordinates are those of that dimension and are not converted like portal coordinates. Without the card, a quarry with a Blueprint from another dimension stops with the warning `⚠ Can't mine in other dimensions`.

The card's recipe is on the [Crafting Recipes](crafting.md#expansion-cards) page.

> [!NOTE]
> Modpacks and servers can turn the card off. Quarries then only mine in their own dimension. Servers can also forbid mining in some dimensions altogether, with or without the card (see [Configuration](configuration.md#dimensions)).

## Chunk Anchor Expansion Card

Without this card, a quarry only works while its own chunk is loaded (see [Chunk loading](quarries.md#chunk-loading)). With it, the quarry keeps its own chunk loaded, like the `/forceload` command. It keeps working when nobody is nearby, even in a dimension without players.

The card works as long as it is in a usable slot, even when the quarry is finished, stopped or out of energy.

In the quarry's chunk, plants grow, animals move and machines work, but no new mobs spawn. In the eight chunks around it, only furnaces, hoppers, redstone and machines from other mods keep running. A generator right next to the quarry keeps working, but plants and animals there stand still.

When you take the card out or break the quarry, the chunk stays loaded for about 5 more seconds.

The card's recipe is on the [Crafting Recipes](crafting.md#expansion-cards) page.

> [!NOTE]
> Modpacks and servers can turn the card off. Quarries then pause whenever nobody is nearby, unless a chunk loader from another mod keeps their chunk loaded.

## Void Filter Expansion Card

Without this card, a quarry keeps everything it mines. With it, the quarry destroys unwanted items before they reach its output. This includes items that the [Chest Looting Augment](augments.md#chest-looting-augment) takes out of containers. Batteries that the quarry moves from the battery slot into the output are never destroyed.

The quarry uses as much energy as without the card. Destroyed items need no room in the output: if the card destroys every drop of a block, the quarry mines it even when the output is full.

The card's recipe is on the [Crafting Recipes](crafting.md#expansion-cards) page.

> [!NOTE]
> Modpacks and servers can turn the card off. It then destroys nothing, and its list can't be edited.

### Editing the list

The card holds a list of up to 27 entries. To edit it, hold the card and right-click. The screen that opens shows the list at the top and your inventory below:

- Click a slot with an item on your cursor to put that item into the slot. The item stays on your cursor.
- Shift-click an item in your inventory to add it to the first free slot. Items that are already on the list are skipped.
- Click an entry with an empty cursor, or shift-click it, to remove it.

### Modes

The title of the screen says what the card does. A new card starts with `Destroys these items`: the quarry destroys every item on the list. The button in the top right corner switches to `Keeps only these items`: the quarry then destroys every item that is not on the list. A card without entries does nothing in either mode. The card's tooltip shows its mode and its list.

With two or more cards, a card in `Destroys these items` mode always wins: the items on its list are destroyed, even if another card keeps them. Cards in `Keeps only these items` mode add up: the quarry keeps everything that is on at least one of their lists.

### Items and tags

An entry matches its item no matter its enchantments, damage or other data. Scroll over an entry to make it match one of the item's tags instead, for example `#c:cobblestones` for every kind of cobblestone. Scrolling goes from the item through all of its tags and back to the item.

Hover over an entry to see the item you put in and everything the entry can match, with the current choice marked by `»`. An entry that is set to a tag shows a small tag symbol and cycles through the items of the tag. Hold Shift to see the items in the tag, and scroll while holding Shift to see more of a large tag.

> [!CAUTION]
> Destroyed items are gone for good. A tag can contain more items than its name suggests, so check its items with Shift before you put the card into a quarry.

### Changed tags and missing items

The items in a tag can change, for example after a mod update. The card then shows `⚠ Inactive | tags changed`. Until you confirm its new tags, no Void Filter card in the same quarry destroys anything. To confirm them, use the card and click the check mark button in the top right corner. Entries with a changed tag have a yellow background.

If a tag no longer contains the item you put in, the tag is marked with `⚠`. The entry still matches the tag until you switch it to something else.

Entries stay on the card even when the mod of their item is removed. They then show a Barrier and are called `Missing Item`. Those that are set to a tag still match that tag. The others match nothing until the mod is back. If only missing items without a tag are left on a card, the card does nothing, like a card without entries.

## Mining pattern cards

Without a pattern card, a quarry digs each chunk column by column: one column from top to bottom, then the next. A pattern card makes it dig layer by layer instead. Most cards follow a path through each layer, and the next layer starts right below the block where the last one ended.

- The **Snake Pattern Expansion Card** follows a random winding path, different in every layer. By default, Cartographers at level 5 (Master) sell it for 32 to 48 Emeralds plus a Blank Expansion Card.
- The **Spiral Pattern Expansion Card** follows a spiral from the edge to the center. The next layer takes the same way back to the edge. By default, Vaults and Ominous Vaults in Trial Chambers can drop it, with a 5% chance each.
- The **Gilbert Pattern Expansion Card** follows a space-filling curve that covers the layer square by square. By default, it can be found in Ancient City and End City treasure chests, with a 5% chance each.
- The **Random Pattern Expansion Card** mines the blocks of each layer in a random order, different in every layer. By default, brushing Suspicious Sand or Suspicious Gravel can give it instead of the usual find, with a 5% chance per block. In Trail Ruins, most Suspicious Gravel only has a 1% chance.

| Default | Snake | Spiral | Gilbert | Random |
|:---:|:---:|:---:|:---:|:---:|
| ![Columns of a chunk that are mined row by row](images/pattern-column.svg) | ![A random winding path through one layer of a chunk](images/pattern-snake.svg) | ![A spiral from the edge to the center of one layer of a chunk](images/pattern-spiral.svg) | ![A space-filling curve through one layer of a chunk](images/pattern-gilbert.svg) | ![The blocks of one layer of a chunk in random order](images/pattern-random.svg) |

The images show a chunk from above, with north at the top. The line runs from red (start, dot) to violet (end, square). Without a card, each point is a whole column. With a pattern card, the line is one layer. In the Random image, each small dot is a block.

Pattern cards don't change what the quarry mines, how fast it mines or how much energy it uses.

If a quarry has two or more different pattern cards, the patterns take turns from chunk to chunk. With two patterns, the chunks form a checkerboard. Each chunk always gets the same pattern, no matter where the Blueprint starts. Two copies of the same card count as one.

Pattern cards work immediately. When you insert or remove one, the quarry starts the current chunk again from the top with the new pattern. Blocks that are already mined stay mined, so no work is lost.

> [!NOTE]
> Modpacks can change the price and sellers of the Snake Pattern Expansion Card. Modpacks and servers can turn its trade off and change where the other pattern cards can be found.

## Warnings

Four warnings have to do with expansion cards. `⚠ Can't mine in other dimensions` and `⚠ Mining disabled in blueprint's dimension` stop the quarry. `⚠ Expansion Cards in locked slots are ignored` and `⚠ Void Filters inactive | tags changed` don't. See [Warnings and Troubleshooting](warnings.md).

---

[← Augments](augments.md) · [Overview](README.md) · [Quarry Monitor →](quarry-monitor.md)
