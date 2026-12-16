<div align="center">

<!-- Replace src with the uploaded CurseForge image URL before publishing -->
<p align="center">
  <img src="https://raw.githubusercontent.com/LeThaiToan2k4/Quality-Tools-Vanilla-Plus/main/docs/banner.png" alt="Quality Tools Vanilla+ Banner" width="100%" />
</p>

# Quality Tools Vanilla+

**Give every tool, weapon, and armor piece a story with five balanced quality tiers, custom themed tooltips, a Reforging Station, and a 3-piece Legendary set bonus.**

<br />

[![More Mods](https://img.shields.io/badge/CurseForge-More%20Mods-D97706?style=for-the-badge&labelColor=0F172A)](https://www.curseforge.com/members/lethaitoan2k4/projects)
[![Support on Ko-fi](https://img.shields.io/badge/Ko--fi-Support%20Author-7C3AED?style=for-the-badge&labelColor=0F172A)](https://ko-fi.com/thaistoanf)
[![Download Java](https://img.shields.io/badge/Download-Java-1E293B?style=for-the-badge&labelColor=0F172A)](https://adoptium.net/)
[![Download Fabric Loader](https://img.shields.io/badge/Download-Fabric%20Loader-1E293B?style=for-the-badge&labelColor=0F172A)](https://fabricmc.net/use/installer/)
[![Download Fabric API](https://img.shields.io/badge/Download-Fabric%20API-7C3AED?style=for-the-badge&labelColor=0F172A)](https://www.curseforge.com/minecraft/mc-mods/fabric-api)

</div>

---

## About the Mod

**Quality Tools Vanilla+** introduces a clean, balanced equipment quality system designed to feel right at home in Vanilla Minecraft. Whenever you craft gear or loot dungeon chests, your equipment can roll one of five distinct quality tiers with modest, meaningful stat differences - never overpowered RPG bloat, and never cluttered with messy config menus or extra lines on your screen.

### Why Players Love It

- **True Vanilla+ Balance:** Bonuses stay carefully tuned so vanilla progression, enchantments, and Netherite upgrades remain rewarding.
- **Zero Setup Required:** Install and play immediately with no config files to tweak.
- **5 Custom Tooltip Themes:** Every supported gear tier renders with its own themed tooltip frame and colored item name, while blocks, food, and regular materials keep the classic vanilla look.
- **Broad Mod Compatibility:** Automatically recognizes both vanilla equipment and compatible weapons, tools, bows, crossbows, fishing rods, and armor from other mods.
- **Fair Reforging Progression:** Unlucky streaks quietly build toward a guaranteed Legendary outcome over time without cluttering the interface with meters or counters.

---

## Five Quality Tiers

| Tier          | Color  | Modifiers                   | Look & Naming                                                      |
| ------------- | ------ | --------------------------- | ------------------------------------------------------------------ |
| **Poor**      | Gray   | `2` penalties               | Cracked, weathered iron frame with cobwebs (`Poor <Item>`)         |
| **Common**    | White  | Standard Vanilla stats      | Ancient beveled slate frame with corner rivets (regular item name) |
| **Uncommon**  | Green  | `1` random bonus            | Mossy emerald rune frame (`Uncommon <Item>`)                       |
| **Epic**      | Purple | `2` distinct random bonuses | Glowing amethyst crystal frame (`Epic <Item>`)                     |
| **Legendary** | Gold   | `3` fixed optimal bonuses   | Embossed ancient gold filigree frame (`Legendary <Item>`)          |

### Supported Equipment

- **Melee Weapons:** Swords, Maces, Tridents
- **Tools:** Pickaxes, Axes, Shovels, Hoes, Shears
- **Ranged Weapons:** Bows, Crossbows
- **Defense & Mobility:** Helmets, Chestplates, Leggings, Boots, Shields, Elytra
- **Fishing & Utility:** Fishing Rods, Flint and Steel, Brushes
- **Modded Equipment:** Supported automatically when items use standard tool, weapon, ranged, fishing, or wearable armor behavior

---

## How to Use

### 1. Craft the Reforging Station

Place the following ingredients on a Crafting Table (`1x Anvil`, `2x Stone Slab`, `1x Crafting Table`, `2x Obsidian`):

| Left       | Center         | Right      |
| ---------- | -------------- | ---------- |
| _(empty)_  | Anvil          | _(empty)_  |
| Stone Slab | Crafting Table | Stone Slab |
| Obsidian   | _(empty)_      | Obsidian   |

### 2. Reforge Your Gear

1. Open the **Reforging Station** and place your gear in the **left slot**.
2. Place **1x matching repair material** in the **middle slot**:
   - **Netherite gear:** Netherite Scrap
   - **Wood tools/swords & Shields:** Any Wooden Planks
   - **Stone tools/swords:** Cobblestone / Stone tool materials
   - **Leather armor:** Leather
   - **Chainmail/Iron gear, Shears, Flint & Steel:** Iron Ingot
   - **Gold gear:** Gold Ingot
   - **Diamond gear:** Diamond
   - **Turtle Shell:** Turtle Scute
   - **Elytra:** Phantom Membrane
   - **Mace:** Breeze Rod
   - **Trident:** Prismarine Shard
   - **Bow, Crossbow, Fishing Rod:** String
   - **Brush:** Copper Ingot
   - **Modded gear:** Uses that item's own repair material
3. Place **1x Amethyst Shard** in the **right slot**.
4. **Left-Click** the Reforge button or press **`Enter`** to reforge!

### Reforging Rules & Handy Controls

- **No Experience Cost:** Reforging costs `0 XP`.
- **Full Durability Required:** Damaged gear must be repaired to 100% durability before reforging.
- **Legendary Protection:** Items that reach `Legendary` quality cannot be accidentally rolled away.
- **Live Roll Preview:** Hover over the Reforge button to inspect the exact material cost, your gear's current tier name, and its current quality bonuses - or see why the button is currently locked.
- **Light & Dark Themes:** Click the theme button in the top-right corner of the Reforging Station to toggle between **Light Mode** and **Dark Mode** anytime.

### Crafting, Chest Loot & Workstations

- **Crafting & Crafting Repair:** Newly crafted gear and 2-item crafting repairs mostly roll `Poor` or `Common` with rare chances for `Uncommon` or `Epic` and never `Legendary` (2-item crafting repairs have lower odds than crafting new gear, and automated Crafter blocks always produce `Common` gear).
- **Dungeon & Structure Chests:** Standard loot chests can contain gear up to `Epic`, while **End City Treasure** (all gear) and **Ancient City** chests (pickaxes) remain rare sources of `Legendary` gear right out of the chest alongside the **Reforging Station** as your primary path to high-tier and `Legendary` equipment.
- **Villager Trades, Mob Drops & Fishing:** Always start at `Common` quality.
- **Anvil:** Preserves your item's quality across repairs, enchanting, and renaming. Custom-named items keep their custom name without adding a tier prefix and automatically update their text color to match their quality tier.
- **Smithing Table:** Upgrading Diamond gear to Netherite preserves its exact quality tier and scales its bonuses onto Netherite's stronger base stats.
- **Grindstone:** Disenchanting a single item keeps its quality untouched. Combining two items in a Grindstone resets the result to `Common`.

---

## Effects & Benefits

Every equipment class has its own focused pool of Vanilla+ modifiers:

| Equipment Type                                      | Possible Modifiers (Uncommon / Epic / Legendary)                                                                                                          | Poor Penalties                                            |
| --------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------- |
| **Swords**                                          | Attack Damage (`+5%` to `+10%`), Attack Speed (`+5%` to `+8%`), Attack Reach (`+0.25` to `+0.5`), Sweeping Damage (`+10%` to `+15%`), Durability (`+10%`) | Lower Attack Damage, Attack Speed, Reach, or Durability   |
| **Maces**                                           | Attack Damage (`+5%` to `+10%`), Attack Speed (`+5%` to `+8%`), Attack Reach (`+0.25` to `+0.5`), Durability (`+15%` to `+30%`)                           | Lower Attack Damage, Attack Speed, Reach, or Durability   |
| **Tridents**                                        | Melee Damage (`+5%` to `+10%`), Thrown Damage (`+5%` to `+10%`), Attack Reach (`+0.25` to `+0.35`), Durability (`+15%` to `+30%`)                         | Lower Melee/Thrown Damage, Reach, or Durability           |
| **Tools** _(Pickaxes, Axes, Shovels, Hoes, Shears)_ | Mining Speed (`+7%` to `+15%`), Block Reach (`+0.25` to `+0.5`), Durability (`+15%` to `+30%`)                                                            | Slower Mining, Shorter Reach, or Lower Durability         |
| **Bows & Crossbows**                                | Arrow Damage (`+5%` to `+10%`), Draw/Load Speed (`+5%` to `+10%`), Durability (`+15%` to `+30%`)                                                          | Lower Arrow Damage, Slower Draw, or Lower Durability      |
| **Shields**                                         | Armor Toughness (`+0.5` to `+1.0`), Faster Recovery from Axe Disables (`-10%` to `-20%`), Durability (`+15%` to `+30%`)                                   | Lower Toughness, Longer Disable Time, or Lower Durability |
| **Armor** _(Helmet, Chestplate, Leggings, Boots)_   | Armor (`+0.5` to `+1.0`), Armor Toughness (`+0.25` to `+0.5`), Durability (`+15%` to `+30%`)                                                              | Lower Armor, Lower Toughness, or Lower Durability         |
| **Elytra**                                          | Armor (`+1.0` to `+2.0`), Glide Speed (`+5%` to `+10%`), Durability (`+15%` to `+30%`)                                                                    | Lower Armor, Slower Glide Speed, or Lower Durability      |
| **Fishing Rods**                                    | Fishing Luck (`+0.5` to `+1.5`), Faster Bite Time (`-7%` to `-15%`), Durability (`+15%` to `+30%`)                                                        | Lower Luck, Slower Bite Time, or Lower Durability         |
| **Utility** _(Flint & Steel, Brush)_                | Block Reach (`+0.25` to `+0.5`), Shorter Self-Burn Time (`-10%` to `-20%`), Durability (`+15%` to `+30%`)                                                 | Shorter Reach, Longer Burn Time, or Lower Durability      |

### 3-Piece Legendary Set Bonus (`[Set 3/3]`)

Wear at least **3** `Legendary` pieces across your Helmet, Chestplate/Elytra, Leggings, and Boots slots (any armor materials or Elytra can be mixed) to unlock each equipped Legendary piece's bonus:

- **Legendary Helmet:** `+1.0` Oxygen Bonus (breathe longer underwater)
- **Legendary Chestplate:** `+30%` Blast Knockback Resistance
- **Legendary Leggings:** `-25%` Burn Time
- **Legendary Boots:** `+10%` Movement Speed
- **Legendary Elytra:** `-20%` Wall-Impact Damage

---

## Installation

1. **Install Java:** Download and install **Java** from [Adoptium](https://adoptium.net/).
2. **Install Fabric Loader:** Run the **Fabric Installer** for your Minecraft version from [FabricMC](https://fabricmc.net/use/installer/).
3. **Download Fabric API:** Grab the matching **Fabric API** file from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/fabric-api).
4. **Add Mods & Play:** Place both **Fabric API** and **Quality Tools Vanilla+** into your `.minecraft/mods/` folder and launch the game.
