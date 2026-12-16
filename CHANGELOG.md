# Changelog

All notable changes to **Quality Tools Vanilla+** are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - Minecraft 1.21.1 (Fabric)

**Release Artifact:** `QTVP-fabric-1.21.1-1.0.0.jar`
**Target Platform:** Minecraft `1.21.1` | Fabric Loader `>=0.18.4` | Fabric API `0.116.7+1.21.1` | Java `21`
**Author Projects:** [CurseForge](https://www.curseforge.com/members/lethaitoan2k4/projects) | **Support:** [Ko-fi](https://ko-fi.com/thaistoanf)

### Added
- **5-Tier Equipment Quality System:** Introduced `Poor` (`#9E9E9E`, 2 negative stats), `Common` (`#FFFFFF`, neutral vanilla baseline), `Uncommon` (`#55FF55`, 1 positive stat), `Epic` (`#C084FC`, 2 distinct positive stats), and `Legendary` (`#FFAA00`, 3 fixed optimal stats) tiers across 13 equipment categories (`SWORD`, `MACE`, `TRIDENT`, `TOOL`, `RANGED`, `SHIELD`, `ARMOR_HELMET`, `ARMOR_CHESTPLATE`, `ARMOR_LEGGINGS`, `ARMOR_BOOTS`, `ELYTRA`, `FISHING_ROD`, `UTILITY`) plus modded gear fallback classification.
- **Reforging Station Block & Model:** Added `quality_tools_vanilla_plus:reforging_station` with custom 3D block/item models, horizontal directional placement, pickaxe-mineable block tag, self-drop loot table, Creative Functional Blocks tab entry, and shaped crafting recipe (`Anvil` + `Crafting Table` + `2x Stone Slab` + `2x Obsidian`).
- **Dual-Theme Reforging GUI & Controls:** Added `ReforgingScreen` with switchable Light (`reforging_station_light.png`) and Dark (`reforging_station_dark.png`) themes persisted to client preferences, ghost slot icons, empty-slot hints, golden Legendary slot highlight frame, Left-Click and `Enter` / Numpad `Enter` reforging (with 200 ms hold/repeat protection), contextual disabled-state tooltips, live roll preview tooltip on the Reforge button, and server-side sound/particle effects.
- **Reforging Economy & Hidden Pity:** Implemented in-place reforging costing `1x matching repair material + 1x Amethyst Shard` and `0 XP`, requiring full durability and stopping at `Legendary`, backed by a hidden 64-roll escalating pity schedule (`0.05%` early up to `100%` guaranteed at roll 64) and deterministic per-material overrides (such as Netherite Scrap for Netherite, Breeze Rod for Mace, Prismarine Shard for Trident, Phantom Membrane for Elytra).
- **Custom 5-Tier Tooltip Frames:** Added themed tooltip backgrounds and beveled/gem-accented borders rendered exclusively on supported equipment tooltips while leaving blocks, food, materials, and UI buttons untouched.
- **Tier-Prefixed Dynamic Naming & Anvil Color Retention:** Styled supported non-`Common` item names in item tooltips, chat item-hover display names, and the client hotbar selected-item overlay, while automatically recoloring Anvil-renamed items (`DataComponents.CUSTOM_NAME`) to match their active tier color with italic formatting and no prefix.
- **Acquisition & Workstation Integrations:**
  - **Crafting & 2-Item Crafting Repair:** Automatic quality rolls on player 2x2/3x3 crafting (`CRAFT_NEW`: `30/55/13/2/0`) and 2-item repair (`CRAFT_REPAIR`: `50/41/8/1/0`) including shift-click crafting (`CraftingQuickMoveMixin`) with hidden preview until pickup (`RepairItemRecipeMixin`).
  - **Chest Loot Injection:** Added `ApplyQualityLootFunction` via `LootTableEvents.MODIFY` for `chests/*` (`LOOT_CHEST_STANDARD`: `5/38/35/22/0`), with boosted `Legendary` rolls (`LOOT_CHEST_HIGH_TIER`: `5/33/32/20/10`) in `end_city_treasure` (all gear) and `ancient_city` (pickaxes only).
  - **Workstations:** Preserved left-input `QualityData` and pity on Anvil operations (`AnvilMenuMixin`), preserved quality and recalculated Netherite base stats on Smithing Table upgrades (`SmithingTransformRecipeMixin`), and reset 2-item Grindstone repairs to `Common` with `0` pity while keeping single-item disenchanting untouched (`GrindstoneMenuMixin`).
- **Gameplay Stat Hooks:** Added native `DataComponents.MAX_DAMAGE` durability scaling, per-slot `ItemAttributeModifiers` injection, and 5 targeted gameplay micro-mixins (`ProjectileWeaponMixin`, `ThrownTridentMixin`, `PlayerShieldMixin`, `FishingHookMixin`, `LivingEntityGameplayMixin`) for arrow damage, bow/crossbow draw speed, thrown trident damage, shield disable cooldown, fishing bite time + offhand luck, and elytra glide speed.
- **3-Piece Legendary Armor & Elytra Set Bonus:** Added `[Set X/3]` tracking across `HEAD`, `CHEST` (chestplate or elytra), `LEGS`, and `FEET` slots, granting transient attributes (`+1.0` Oxygen, `+30%` Blast Knockback Resistance, `-25%` Burn Time, `+10%` Move Speed) and `-20%` Elytra wall-impact damage reduction once 3 or more Legendary pieces are equipped.
- **Localization & Visual Assets:** Added full English (`en_us.json`) and Vietnamese (`vi_vn.json`) translations alongside custom mod icon (`icon.png`), logo (`docs/logo.png`), banner (`docs/banner.png`), block textures, and dual GUI atlases.

### Changed
- **Crafting & Repair Quality Balance:** Lowered high-tier quality odds for newly crafted (`CRAFT_NEW`: `30%` Poor, `55%` Common, `13%` Uncommon, `2%` Epic, `0%` Legendary) and two-item crafting-repaired (`CRAFT_REPAIR`: `50%` Poor, `41%` Common, `8%` Uncommon, `1%` Epic, `0%` Legendary) gear, keeping a rare `Epic` chance and `0%` `Legendary` to prevent repair-spam farming and emphasize **Reforging Station** progression while preserving `10%` `Legendary` drops in high-tier loot chests (`LOOT_CHEST_HIGH_TIER`).
- **Stateless Zero-BlockEntity Architecture:** Implemented `ReforgingStationBlock` without a `BlockEntity` or tick loop, returning unconsumed items cleanly via `clearContainer` on menu close for zero idle TPS impact.
- **Concise Vanilla+ Tooltips & Multi-Line Set Bonus:** Refined stat labels for readability and split Legendary Set Bonus display into a compact `[Set X/3]` header followed by an indented per-piece bonus line positioned before vanilla advanced tooltip lines.
- **Anvil Custom-Name Color Retention:** Updated display naming so Anvil-renamed items retain their custom name without injecting a tier prefix while dynamically reflecting the current tier color.
- **Gradle & 1.21.1 Modernization:** Centralized metadata expansion in `gradle.properties`, `settings.gradle`, and `build.gradle`, enforced compile-time client/server isolation with `loom.splitEnvironmentSourceSets()`, and enabled strict Java 21 `-Xlint` compiler checks.

### Fixed
- **Null-Safety Hardening:** Added defensive null, empty-stack, and bounds checks across `StackBridge`, `CategoryBridge`, `AttributeBridge`, `ApplyQualityLootFunction`, `ReforgingMenu`, and `GuiBridge`.
- **1.21.1 API & Attribute Collision Fixes:** Resolved deprecated `1.21.1` method calls, eliminated duplicate `AttributeModifier` ID crashes with slot-suffixed `ResourceLocation` keys, and cleared all Gradle build and javac warnings under Java 21.
- **Anvil Anti-Bake Naming Safety:** Kept raw `ItemStack#getHoverName()` untouched so placing non-renamed tiered equipment into an Anvil never bakes tier prefixes into `DataComponents.CUSTOM_NAME`.
- **Crafting & Repair Edge Cases:** Fixed shift-click crafting quality rolls (`CraftingQuickMoveMixin`) and 2-item repair durability calculation (`RepairItemRecipeMixin`, `GrindstoneMenuMixin`) so base max durability resets cleanly when quality changes.
- **Mixin Descriptors & Tooltip Context Cleanup:** Verified all 12 common and 5 client Mixin descriptors against `1.21.1` Official Mojang Mappings and guaranteed hovered tooltip stack state clears on plain tooltips and screen close so non-item tooltips never inherit custom gear frames.

### Removed
- Removed legacy deprecated `1.21.1` API calls and redundant null checks.
- Removed temporary asset-generation scripts and unused tooltip sprite clutter.
- Removed configuration file boilerplate and pity-counter UI display elements to keep gameplay strictly zero-config and Vanilla+.
