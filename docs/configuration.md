# Configuration

Iron Quarry has two config files in the `config/iron_quarry/` folder of the game or server. `server.jsonc` holds the gameplay settings: quarry stats, dimensions, chunk generation, augments, expansion cards, monitors and drills. It is used by the server, and in single player by your game for all your worlds. `client.jsonc` holds each player's own settings for sounds, particles and other visuals.

Both files are created with the default values when the game starts for the first time. Each option has a comment in the file that explains it and shows its default value and its allowed range or values.

## How the files are read

`server.jsonc` is read when the server or single player world starts, and again on `/reload`, so changes work without a restart. It is sent to every player who joins and again after each `/reload`. Players on a server always see the server's values in tooltips, whatever their own file says.

`client.jsonc` is read when the game starts. Its options can also be changed in-game, see [Client config](#client-config).

Mistakes in a file don't break the game:

- A missing option is added back with its default value.
- A value that is out of range is moved into the range, with a warning in the log.
- A wrong value is replaced by the default, with a warning in the log.
- Upper and lower case don't matter in options with fixed values like `"whitelist"`.
- An unknown option is reported in the log, with a suggestion if it looks like a typo.

To reset an option, delete it from the file. It comes back with its default value.

## For modpack makers: what players can see

The player pages of this documentation show the default values and point players to the places where the game shows the real ones: tooltips, the locks in the quarry screen, warnings and recipe viewers. The [list on the overview page](README.md#playing-a-modpack-or-on-a-server) shows where each value appears. So most of your changes reach players without any extra work.

These changes are not visible in the game until a player runs into them, so you may want to mention them in your modpack's notes:

- the `dimensions` list (players only see a warning once a quarry stops),
- the `worldgen` limit (players only see the status `Worldgen cooldown`, not how long it lasts),
- the loot tables in the `lootTables` options, which decide where items can be found,
- villager trades that you turned off, moved or repriced,
- blocks you added to the `iron_quarry:ignored_by_quarry` tag ([Data Packs and Tags](data-packs.md#blocks)).

## Server config

### `quarries`

One entry per quarry tier: `copper`, `iron`, `gold`, `diamond`, `netherite`, `netherStar`.

| Option | Meaning |
|---|---|
| `augmentLimit` | Usable augment slots, 0 to 6. |
| `expansionLimit` | Usable expansion slots, 0 to 6. |
| `ticksPerOperation` | Ticks needed to mine one block, before augments. 20 ticks = 1 second. |
| `energyCapacity` | Energy storage in RF. |
| `baseConsumption` | RF per tick while mining, before augments. One block costs `baseConsumption × ticksPerOperation`. |

Defaults:

| Tier | `augmentLimit` | `expansionLimit` | `ticksPerOperation` | `energyCapacity` | `baseConsumption` |
|---|---|---|---|---|---|
| `copper` | 0 | 1 | 40 | 20,000 | 20 |
| `iron` | 1 | 2 | 30 | 100,000 | 40 |
| `gold` | 2 | 3 | 20 | 500,000 | 90 |
| `diamond` | 3 | 4 | 10 | 2,500,000 | 270 |
| `netherite` | 4 | 5 | 5 | 10,000,000 | 810 |
| `netherStar` | 6 | 6 | 2 | 50,000,000 | 3,040 |

If you lower `augmentLimit` or `expansionLimit`, items in slots that become locked stop working (see [The quarry screen](quarries.md#the-quarry-screen)).

### `dimensions`

Decides in which dimensions quarries may mine. This applies to the area of the Blueprint, not to where the quarry stands.

| Option | Meaning |
|---|---|
| `mode` | `"blacklist"`: quarries mine everywhere except in the listed dimensions. `"whitelist"`: quarries only mine in the listed dimensions. Default: `"blacklist"`. |
| `list` | Dimension IDs like `"minecraft:the_end"`, or `"somemod:*"` for every dimension of a mod. Default: empty. |

No mining in the End and in any dimension of a mod called `somemod`:

```jsonc
"dimensions": {
  "mode": "blacklist",
  "list": ["minecraft:the_end", "somemod:*"]
}
```

Mining only in a special mining dimension:

```jsonc
"dimensions": {
  "mode": "whitelist",
  "list": ["somemod:mining_world"]
}
```

A quarry with a Blueprint from a forbidden dimension stops with the red warning `⚠ Mining disabled in blueprint's dimension`. Any other `mode` is replaced by `"blacklist"`, and invalid entries are reported in the log.

### `worldgen`

Limits how fast quarries generate new terrain, see [Chunk loading](quarries.md#chunk-loading).

| Option | Default | Meaning |
|---|---|---|
| `quarryCooldownTicks` | `100` | Ticks before a quarry may start generating another new chunk. 20 ticks = 1 second. `0` turns the limit off. Lower values let quarries over open air finish sooner, but put more load on the server. |

### `augments`

#### `augments.speed`

| Option | Default | Meaning |
|---|---|---|
| `enabled` | `true` | Turns the augment on: if `false`, it has no effect, is hidden from the creative inventory and can't be filled at the Smithing Table. |
| `baseAmount` | `1000` | Points an augment holds without capacity upgrades. Capacity upgrades raise it, see [Capacity upgrades](augments.md#capacity-upgrades). |
| `maxSpeedBonus` | `15.0` | Speed factor of a completely filled augment with all capacity upgrades. |
| `maxEnergyBonus` | `45.0` | Speed energy factor of a completely filled augment with all capacity upgrades. |
| `energyRatioExponent` | `1.5` | Shape of the energy cost curve. Above 0, partly filled augments cost less energy per speed than full ones, and the higher the value, the bigger the saving. |
| `speedFactorLimit` | `93.7` | Highest total speed factor of a quarry. The default is 1 + 6 full augments + 2.7 for a drill with Efficiency V. Each Efficiency level of the drill above V adds 0.8, see [Enchantments](drills.md#enchantments). |

#### `augments.fortune`

| Option | Default | Meaning |
|---|---|---|
| `enabled` | `true` | Turns the augment on: if `false`, it has no effect, is hidden from the creative inventory and can't be filled at the Smithing Table. |
| `baseAmount` | `1500` | Points an augment holds without capacity upgrades. |
| `maxLevel` | `4.7` | Fortune level of a completely filled augment with all capacity upgrades. Fractions give a chance for one more level. |
| `maxEnergyBonus` | `2.0` | Fortune energy factor of a completely filled augment with all capacity upgrades. |
| `levelLimit` | `4.7` | Highest total fortune level of a quarry. |

#### `augments.silkTouch`

| Option | Default | Meaning |
|---|---|---|
| `enabled` | `true` | Turns the augment on: if `false`, it has no effect, is hidden from the creative inventory and isn't sold by villagers. |
| `slowness` | `2.0` | The quarry's speed is divided by this value. |
| `tradingEnabled` | `true` | Lets Toolsmiths and Wandering Traders sell the augment. Only checked when a villager's trades are created; existing trades stay. |

#### `augments.chestLooting`

| Option | Default | Meaning |
|---|---|---|
| `enabled` | `true` | Turns the augment on: if `false`, it has no effect, is hidden from the creative inventory and no longer appears in chest loot. |
| `lootTables` | see [Augments](augments.md#chest-looting-augment) | Loot tables that can contain the augment, see [Loot tables](#loot-tables). |

### `augmentingTemplate`

| Option | Default | Meaning |
|---|---|---|
| `durability` | `18300` | Augment points an Augmenting Template can add before it breaks. Minimum 1. |
| `capacityUpgradeCost` | `1` | Durability one capacity upgrade uses. |

The Celestial Augmenting Template never breaks, no matter what you set here.

### `expansions`

| Option | Default | Meaning |
|---|---|---|
| `interdimensional.enabled` | `true` | Turns the Interdimensional Expansion Card on: if `false`, it has no effect, is hidden from the creative inventory and can't be crafted. Quarries then only mine in their own dimension. |
| `chunkAnchor.enabled` | `true` | Turns the Chunk Anchor Expansion Card on: if `false`, it has no effect, is hidden from the creative inventory and can't be crafted. Quarries then only work while players or other mods keep their chunk loaded. |
| `voidFilter.enabled` | `true` | Turns the Void Filter Expansion Card on: if `false`, it has no effect, is hidden from the creative inventory and can't be crafted. Its list can no longer be edited, but stays on the card. |
| `snakePattern.tradingEnabled` | `true` | Lets Cartographers sell the Snake Pattern Expansion Card. Only checked when a villager's trades are created. |
| `spiralPattern.lootTables` | Vaults and Ominous Vaults in Trial Chambers, 5% each | Loot tables that can contain the Spiral Pattern Expansion Card, see [Loot tables](#loot-tables). An empty list removes it from all loot. |
| `gilbertPattern.lootTables` | Ancient City and End City treasure, 5% each | Loot tables that can contain the Gilbert Pattern Expansion Card, see [Loot tables](#loot-tables). An empty list removes it from all loot. |
| `randomPattern.lootTables` | Desert Wells, Desert Pyramids, Ocean Ruins and Trail Ruins, 5% each (most Suspicious Gravel in Trail Ruins 1%) | Archaeology loot tables in which the Random Pattern Expansion Card can replace the find, see [Loot tables](#loot-tables). An empty list removes it from all finds. |

### `monitors`

One entry per monitor: `iron`, `diamond`, `netherite`, `sculk`.

| Option | Meaning |
|---|---|
| `range` | Horizontal distance in blocks up to which the monitor reaches its quarry. In other dimensions, coordinates are scaled like portals. |
| `interdimensional` | Whether the monitor reaches quarries in other dimensions. |

| Monitor | `range` | `interdimensional` |
|---|---|---|
| `iron` | 1,024 | `false` |
| `diamond` | 4,096 | `false` |
| `netherite` | 16,384 | `true` |
| `sculk` | 65,536 | `true` |

### `drills`

One entry per drill: `copper`, `iron`, `diamond`, `netherite`, `shulker`, `netherStar`.

| Option | Meaning |
|---|---|
| `durability` | Blocks the drill can mine before it breaks. Unbreaking makes it last longer. |
| `enchantability` | Like on vanilla tools: higher gives better enchantments. |
| `toolEquivalent` | ID of the tool whose mining rules the drill copies, for example `"minecraft:iron_pickaxe"`. This decides which blocks drop items. Tools from other mods work too. |

| Drill | `durability` | `enchantability` | `toolEquivalent` |
|---|---|---|---|
| `copper` | 749 | 7 | `minecraft:copper_pickaxe` |
| `iron` | 1,346 | 15 | `minecraft:iron_pickaxe` |
| `diamond` | 8,479 | 11 | `minecraft:diamond_pickaxe` |
| `netherite` | 98,745 | 19 | `minecraft:netherite_pickaxe` |
| `shulker` | 157,992 | 27 | `minecraft:netherite_pickaxe` |
| `netherStar` | 1,283,685 | 35 | `minecraft:netherite_pickaxe` |

An unknown `toolEquivalent` falls back to the default tool and is reported in the log. An item that isn't a tool only gets drops that need no tool. For a tool from another mod, the drill's tooltip needs a name for the mining level. Add a language entry like `"mining_level.iron_quarry.somemod:void_pickaxe": "Void"` with a resource pack.

### Loot tables

`augments.chestLooting.lootTables`, `expansions.spiralPattern.lootTables` and `expansions.gilbertPattern.lootTables` are lists of entries like this:

```jsonc
{
  "lootTable": "minecraft:chests/ancient_city", // ID of the loot table
  "rollsMin": 1.0,                              // least rolls of the pool
  "rollsMax": 1.0,                              // most rolls of the pool
  "chance": 0.05                                // chance from 0 to 1 that the pool is rolled at all
}
```

Each entry adds one pool to that loot table. Loot tables from other mods work as well.

`expansions.randomPattern.lootTables` uses shorter entries:

```jsonc
{
  "lootTable": "minecraft:archaeology/trail_ruins_rare", // ID of the archaeology loot table
  "chance": 0.05                                         // chance from 0 to 1 that brushing replaces the find
}
```

These entries don't add a pool. When a player brushes Suspicious Sand or Suspicious Gravel that uses the loot table, the chance decides whether the card replaces the find. Loot tables from other mods work as well.

## Client config

These options can be changed in-game. On Fabric, this needs [Mod Menu](https://modrinth.com/mod/modmenu): open Mods, select Iron Quarry and click the settings button. On NeoForge, open Mods, select Iron Quarry and click Config.

| Option | Default | Meaning |
|---|---|---|
| `quarryEffects.miningVolume` | `1.0` | Volume of the block breaking sounds of quarries, 0 to 1. |
| `quarryEffects.distance` | `64.0` | Up to this distance in blocks you see particles and hear sounds of quarries, 0 to 64. |
| `monitorOverlay.alignment` | `"bottom_left"` | Screen corner of the [monitor display](quarry-monitor.md#monitor-display): `top_left`, `top_right`, `bottom_left` or `bottom_right`. |
| `monitorOverlay.x` | `8` | Horizontal distance from the screen edge, 0 to 128 pixels. |
| `monitorOverlay.y` | `8` | Vertical distance from the screen edge, 0 to 128 pixels. |
| `blueprintPreview.hiddenLines` | `"auto"` | How the parts of the Blueprint outline that are hidden behind blocks are drawn: `transparent` (fainter than the rest), `dashed` (as dashed lines) or `auto` (`dashed` while a shader pack is in use). See [Shaders](compatibility.md#shaders). |
| `monitorPreview.depthOffset` | `"auto"` | How far in front of the placed quarry a held Quarry Monitor draws its preview when you stand near it: `precise` (exactly on the placed quarry), `stable` (a tiny bit closer to you) or `auto` (`stable` while a shader pack is in use). See [Shaders](compatibility.md#shaders). |

> [!IMPORTANT]
> Edit `client.jsonc` by hand only while the game is closed, because the in-game settings screen overwrites the file.

---

[← Crafting Recipes](crafting.md) · [Overview](README.md) · [Data Packs and Tags →](data-packs.md)
