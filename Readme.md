# LqDFx's Extras
Personal Mod filling in the gaps for my Minecraft Mod Pack.

This includes features that are inspired by or recreations of other mods. Sometimes it was because of the update availibility when moving to new minecraft versions. Sometimes it was because I wanted thing to work differently.

This Mod was written with the help of Claude. The base was coded by hand. There are features that are 100% coded by Claude. This includes textures and models.

## Features:

## Backpack

- **Right-click** while holding it opens it. **Sneak + right-click** a block places it, and right-click opens the placed one.
- **Wear it** in the chest slot (drag or shift-click it there). It shows on your back in its colour, and hides your cape. Armor stands and mobs can wear one too, and dispensers put it on like armor.
- **With Curios or Trinkets Updated** it also fits a back slot, so you can wear it together with a chestplate or elytra. That slot's hide and cosmetic options work too. In Trinkets, the slot pops out when you hover over the chest slot.
- **B** opens the one you're wearing. The back slot goes before the chest slot. In an inventory screen it opens the backpack under the mouse, and closes an open one. Rebind it in Controls.
- Breaking it with anything, or sneak + right-click with an empty main hand, picks it up with everything inside.
- Any wool works in the recipe. Dye it like leather armor: one or more dyes in the crafting grid, and the contents stay. A water cauldron washes the colour off.
- Automation when placed: items go in through the top and sides, and come out of the bottom. Comparators read how full it is.
- **In loot chests:** 5% of dungeon, mineshaft and village chests hold an empty one in a random colour. The list of chests is in `FoundBackpacks`.
- **On mobs:** 1% of zombies, skeletons, piglins and their variants spawn wearing one, and a third of those have a little loot in it. It drops when a player kills the mob. The mobs are in the tag `lqdfxsextras:wears_backpacks`, the loot is in the loot table `lqdfxsextras:backpacks/mob`.
- **Upgraded:** the upgrade keeps the contents, colour and name. The 4 shulker slots only take shulker boxes. The 5 tool slots take tools, weapons and shields, but no armor (tag `lqdfxsextras:backpack_tools`). Shift-click fills those slots first. Everything else works like the basic one. The rules are in `BackpackType`.
- **Ender Pack:** opens your own ender chest from the hand, worn (B) or placed, and takes anything an ender chest takes. It holds nothing itself, so hoppers ignore it, and it can go inside backpacks and shulker boxes. Not dyeable, and not found in loot or on mobs. Placed, it glows like an ender chest and breaks with any tool. The recipe is in `ModRecipeProvider`, the look is only the texture `block/ender_pack.png` on the backpack model.
- Backpacks and shulker boxes can't go inside the general slots, and it can't go inside shulker boxes or bundles.
- While it is open from your hand, its own slot is locked so it can't be moved or dropped.

## Dusts

Made in the Stone Crusher. Each dust also smelts or blasts back into 1 ingot or gem. All costs are in `DustType.java`.

| Dust | Infuse (anvil) | Repairs (anvil) | Coating (crafting grid) |
|---|---|---|---|
| **Iron** | Protection, then Unbreaking | Iron gear, Trowel, Chisel | Half the wear |
| **Gold** | Fortune, then Looting | Gold gear | +50% XP from blocks and mobs |
| **Diamond** | Sharpness, then Efficiency | Diamond gear | +2 melee damage |
| **Quartz** | Power, then Punch | - | +25% mining speed |
| **Copper** | Riptide, or adds Channeling | Copper gear | - |
| **Emerald** | Adds Mending | - | - |
| **Lapis** | Next infusion costs half the levels | - | - |

### Dust Infusing

Item on the left, dust on the right. It raises an enchantment the item **already has** by one level, up to the vanilla maximum.
If the item has both enchantments, the first one listed goes up until it is maxed.

| New level | XP levels | Iron, gold or quartz dust | Diamond dust | Copper dust (Riptide) |
|---|---|---|---|---|
| II | 4 | 8 | 4 | 16 |
| III | 6 | 12 | 6 | 24 |
| IV | 8 | 16 | 8 | - |
| V | 10 | 20 | 10 | - |

| Added from scratch | Cost | Rules |
|---|---|---|
| Mending | 16 emerald dust, 20 levels | Anything with durability. Not together with Infinity. |
| Channeling | 16 copper dust, 10 levels | Tridents without Riptide |
| Lapis priming | 4 lapis dust, 1 level | Only on an item that can be infused. Halves the levels, not the dust. |

- Damaged item + dust of its own material = a repair first. Infuse once it is at full durability.
- Doesn't work on books. None of this makes later anvil work more expensive.
- Renaming in the same step costs 1 extra level.

### Dust Repairs

Each dust gives back 25% durability. Always 1 level in total.

### Dust Coatings

One tool + 1 to 8 of the same dust in the crafting grid.

- Each dust adds **50 uses**, up to 8 dust (400 uses). The same coating adds up, a different one replaces it.
- A use is spent each time the tool would take wear, even if Unbreaking saves it.
- Quartz: pickaxes, axes, shovels, hoes. Diamond: melee weapons and tools, direct hits only. Iron and gold: all of those plus bows, crossbows and tridents.
- The quartz bonus doesn't stack with the faster mining tweak.

**JEI** shows Stone Crushing, Sawing, the dust anvil recipes, the tool coatings, and the normal crafting, smelting and smithing recipes. The dust tooltips list the dust uses too.

## Filtered Hopper / Item Duct
### Filtered Hopper

- Moves only the item set as its filter, 1 every 8 ticks.
- No filter = moves nothing.
- Ignores wear on tools.
- Mimics hopper placement. Outputs down or sideways.
- Can be waterlogged.
- The Filtered Hopper pulls from the block above if it is a hopper, barrel, dropper, dispenser, chest, Backpack or Item Duct (tag lqdfxsextras:filter_pull_sources).

### Item Duct

- Pushes 1 item every 8 ticks into the block it points at, in any of 6 directions.
- Never pulls.
- Holds 1 stack.
- Can be waterlogged.

## Grass Carpet

- Decoration block. Works like other "carpets".

## Sawmill

Stone Cutter for wood. All 13 wood types. "Log" also means wood, stripped log and stripped wood.

| Result | From 1 planks | From 1 log | From 1 bamboo block |
|---|---|---|---|
| Planks | - | 6 (crafting gives 4) | 3 (crafting gives 2) |
| Slabs | 2 | 12 | 6 |
| Stairs, fence, fence gate, door, trapdoor, button, pressure plate, sign | 1 | 6 | 3 |

- Log to stripped log and wood to stripped wood: 1 for 1.
- 1 **stripped** log or stripped bamboo block = 2 shelves.

## Sleeping Bag

- Sleep at night
- Never sets your spawn
- Goes back into your inventory when you wake up
- Hands itself back where you can't sleep (Nether, End)
- Can be dyed all 16 colors

## Stone Crusher

- Burns any furnace fuel. 10 seconds per item, or 5 seconds for gravel.
- **Lava bucket = 2x speed**. One bucket processes 200 normal items.
- Automation: ingredient in the top, fuel in the sides, results out of the bottom.
- It stops when the results might not fit in its 12 output slots.
- Output based on Minecraft Fortune code


| Input | Output |
|---|---|
| Cobblestone, mossy cobblestone | 1 gravel, plus 15% flint and 2% each of iron, copper and gold nugget |
| Gravel | 1 sand, plus 10% flint |
| Coal, iron, gold, diamond, emerald ore (stone or deepslate) | 1 of the usual drop x Fortune, 1 gravel, 10% flint |
| Copper ore (stone or deepslate) | 2-5 raw copper x Fortune, 1 gravel, 10% flint |
| Lapis ore (stone or deepslate) | 4-9 lapis x Fortune, 1 gravel, 10% flint |
| Redstone ore (stone or deepslate) | 4-5 redstone + Fortune bonus, 1 gravel, 10% flint |
| Nether quartz ore | 1 quartz x Fortune, 1 netherrack |
| Nether gold ore | 2-6 gold nuggets x Fortune, 1 netherrack |
| Granite Quartz Ore | 1 quartz x Fortune, 1 diorite |
| Deepslate Quartz Ore | 1 quartz x Fortune, 1 cobbled deepslate |
| Raw iron, raw gold, raw copper, diamond, emerald, lapis, quartz | exactly 1 dust |

**Fortune depends on the dimension:**

| Where | Default | With `higherOreRates` Config on |
|---|---|---|
| Overworld, End, modded | Fortune I (average x1.33, up to x2) | Fortune III (average x2.2, up to x4) |
| Nether | Fortune II (average x1.75, up to x3) | Fortune IV (average x2.67, up to x5) |

Redstone works differently: it adds 0 up to the Fortune level instead of multiplying.

## Tools

### Sledge Hammers and Excavators

Sledge Hammer = 3x3 pickaxe. Excavator = 3x3 shovel. Both mine one block deep on the face you hit.

| Tier | Durability | Speed | Damage | Sledge Hammer | Excavator |
|---|---|---|---|---|---|
| Iron | 900 | 5 | 5 | `ingot, block, ingot` / stick / stick | block / stick / stick |
| Diamond | 3122 | 7 | 6 | `diamond, block, diamond` / stick / stick | block / stick / stick |
| Netherite | 4062 | 8 | 7 | Smith the diamond one | Smith the diamond one |

- Attack speed is 1.33 for all of them. Netherite ones survive lava.
- **Sneak** to mine a single block.
- 3x3 mining runs at **half speed**, and the hardest block sets the pace. A single block mines at normal speed.
- 1 durability per block. Enchantments and coatings count per block too.
- Skips chests, furnaces and other blocks with an inventory or data, and blocks the tool can't mine.
- Excavators make paths only if `excavatorPaths` is on (3x3, or 1 block while sneaking).
- They don't get the Haste mining tweak unless you add them to its tool list.

### Iron Trowel

Right-click a block to place a random block from your hotbar. 256 durability. Recipe: `stick, ., .` / `., iron, iron`

- Sneak + right-click **in the air** changes the mode: Random, Hotbar Order (left is likelier), Stack Size (bigger is likelier), or both.
- Never places seeds, crops, candles, torches, lanterns, rails, redstone or string (tag `lqdfxsextras:trowel_blacklist`).

### Iron Chisel

Right-click a block to replace it with the block in your **offhand**. The old block drops. 256 durability. Recipe: iron at the top right, stick at the bottom left.

- Harder blocks wear it more:

| Block hardness | Durability | Examples |
|---|---|---|
| Under 2 | 1 | Stone, dirt, glass |
| 2 to under 3 | 2 | Cobblestone, planks |
| 3 to 4 | 3 | Deepslate, end stone, gold block |
| Over 4 | Doesn't work | Iron, diamond, emerald, redstone and coal blocks, raw metal blocks, iron and copper bars and chains, iron doors, anvils |

- Never works on blocks with an inventory or data (chests, furnaces, composters, modded containers), or bedrock.
- Also blocked by tag: ores, obsidian, crying obsidian, respawn anchor, netherite block, heavy core, reinforced deepslate.
- Creative ignores the hardness limit and the tag.
- To block more, add them to the tag `lqdfxsextras:chisel_blacklist`.

## Magnets

| Tier | Reach sideways | Reach up and down | Picks up | Recipe |
|---|---|---|---|---|
| 1 | 3 | 1.5 | Items | `iron, iron, redstone` / `iron, ., .` / `iron, iron, lapis dust` |
| 2 | 6 | 3 | Items and XP | Tier 1 in the middle, gold dust in the corners, lapis dust on the sides |
| 3 | 9 | 4.5 | Items and XP, with a filter | Tier 2 in the middle, diamond dust in the corners, emerald dust on the sides |

- Works anywhere in your inventory, or worn in a charm slot (Curios or Trinkets Updated).
- Right-click turns it on or off. It glints while on.
- **M** does the same from anywhere (rebind it in Controls). If any magnet is on, all go off. Otherwise, the strongest goes on.
- Magnets don't add up. The strongest one that is on does the work.
- Tier 3: sneak + right-click opens the filter. 9 items, as a whitelist or a blacklist. It doesn't stop items you walk over.

## Waxed Worstations
 Foldered in features of my other mod

## World Generation

### Overworld Quartz Ore

| Block | What it does | Found at |
|---|---|---|
| **Granite Quartz Ore** | Overworld quartz, replaces granite only | Y 0 to 128, 20 tries per chunk, veins up to 12 |
| **Deepslate Quartz Ore** | Overworld quartz, in deepslate | Y -64 to 0, 6 tries per chunk, veins up to 6 |