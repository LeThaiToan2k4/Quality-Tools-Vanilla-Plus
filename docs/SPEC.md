# Quality Tools Vanilla+ — Master Technical Specification (`1.21.1` Mojang Mappings)

- **Mod ID:** `quality_tools_vanilla_plus`
- **Root Package:** `vn.thaistoanf.qualitytools`
- **Target Platform:** Minecraft `1.21.1` (`=1.21.1`), Fabric Loader `>=0.18.4`, Fabric API `0.116.7+1.21.1`, Java `21`
- **Mappings:** Official Mojang Mappings (`loom.officialMojangMappings()`)
- **External Dependencies / Config Files:** None. All pools, deterministic values, and probability weights are immutable constants in `core/`.

---

## 1. Repository & Package Tree

`loom.splitEnvironmentSourceSets()` enforces compile-time client/server isolation (`src/main` has zero `net.minecraft.client.*` visibility). `core/` is 100% pure Java 21 (`java.*` only; zero `net.minecraft.*`, `com.mojang.*`, or `net.fabricmc.*` imports).

```text
Quality-Tools-Vanilla-Plus-1.0/
├── gradle.properties
├── settings.gradle
├── build.gradle
├── LICENSE
├── README.md
├── docs/
│   └── SPEC.md
└── src/
    ├── main/
    │   ├── java/vn/thaistoanf/qualitytools/
    │   │   ├── QualityToolsMod.java
    │   │   ├── core/
    │   │   │   ├── QualityTier.java
    │   │   │   ├── EquipmentCategory.java
    │   │   │   ├── StatType.java
    │   │   │   ├── StatModifier.java
    │   │   │   ├── SetBonusType.java
    │   │   │   ├── RollSource.java
    │   │   │   ├── RollOutcome.java
    │   │   │   ├── StatPoolTable.java
    │   │   │   ├── DurabilityMath.java
    │   │   │   ├── PitySchedule.java
    │   │   │   └── QualityRoller.java
    │   │   ├── bridge/
    │   │   │   ├── QualityData.java
    │   │   │   ├── CategoryBridge.java
    │   │   │   ├── AttributeBridge.java
    │   │   │   └── StackBridge.java
    │   │   ├── content/
    │   │   │   ├── ModDataComponents.java
    │   │   │   ├── ModBlocks.java
    │   │   │   ├── ModMenuTypes.java
    │   │   │   ├── ModLootFunctions.java
    │   │   │   ├── ApplyQualityLootFunction.java
    │   │   │   ├── QualityLootHandler.java
    │   │   │   ├── SetBonusEquipmentHandler.java
    │   │   │   ├── ReforgingStationBlock.java
    │   │   │   └── ReforgingMenu.java
    │   │   └── mixin/
    │   │       ├── ProjectileWeaponMixin.java          # Gameplay Micro-Mixin 1 (Ranged arrow dmg)
    │   │       ├── ThrownTridentMixin.java             # Gameplay Micro-Mixin 2 (Thrown trident dmg)
    │   │       ├── PlayerShieldMixin.java              # Gameplay Micro-Mixin 3 (Shield disable ticks)
    │   │       ├── FishingHookMixin.java               # Gameplay Micro-Mixin 4 (Fishing wait time)
    │   │       ├── LivingEntityGameplayMixin.java      # Gameplay Micro-Mixin 5 (Elytra speed/wall + Bow/Crossbow draw ticks)
    │   │       ├── ItemStackHoverNameMixin.java        # Lifecycle/Display: tier-prefixed display name & tooltip header coloring
    │   │       ├── ResultSlotMixin.java                # Lifecycle: player 2x2/3x3 craft & 2-item repair roll
    │   │       ├── RepairItemRecipeMixin.java          # Lifecycle: suppress preview quality on 2-item repair
    │   │       ├── GrindstoneMenuMixin.java            # Lifecycle: 2-item combine resets to COMMON (pity=0)
    │   │       ├── AnvilMenuMixin.java                 # Lifecycle: preserve left input QualityData + pity
    │   │       └── SmithingTransformRecipeMixin.java   # Lifecycle: preserve QualityData + recalculate Netherite base
    │   └── resources/
    │       ├── fabric.mod.json
    │       ├── quality_tools_vanilla_plus.mixins.json
    │       ├── assets/quality_tools_vanilla_plus/
    │       │   ├── icon.png
    │       │   ├── blockstates/reforging_station.json
    │       │   ├── lang/en_us.json
    │       │   ├── models/
    │       │   │   ├── block/reforging_station.json
    │       │   │   └── item/reforging_station.json
    │       │   └── textures/
    │       │       ├── block/
    │       │       │   ├── reforging_station_top.png
    │       │       │   ├── reforging_station_side.png
    │       │       │   ├── reforging_station_front.png
    │       │       │   └── reforging_station_bottom.png
    │       │       └── gui/
    │       │           ├── container/reforging_station.png
    │       │           └── sprites/tooltip/
    │       │               ├── poor_background.png
    │       │               ├── poor_background.png.mcmeta
    │       │               ├── poor_frame.png
    │       │               ├── poor_frame.png.mcmeta
    │       │               ├── common_background.png
    │       │               ├── common_background.png.mcmeta
    │       │               ├── common_frame.png
    │       │               ├── common_frame.png.mcmeta
    │       │               ├── uncommon_background.png
    │       │               ├── uncommon_background.png.mcmeta
    │       │               ├── uncommon_frame.png
    │       │               ├── uncommon_frame.png.mcmeta
    │       │               ├── epic_background.png
    │       │               ├── epic_background.png.mcmeta
    │       │               ├── epic_frame.png
    │       │               ├── epic_frame.png.mcmeta
    │       │               ├── legendary_background.png
    │       │               ├── legendary_background.png.mcmeta
    │       │               ├── legendary_frame.png
    │       │               └── legendary_frame.png.mcmeta
    │       └── data/
    │           ├── minecraft/tags/block/mineable/pickaxe.json
    │           └── quality_tools_vanilla_plus/
    │               ├── loot_table/blocks/reforging_station.json
    │               └── recipe/reforging_station.json
    ├── client/
    │   ├── java/vn/thaistoanf/qualitytools/
    │   │   ├── client/QualityToolsClient.java
    │   │   ├── bridge/client/GuiBridge.java
    │   │   ├── content/client/ReforgingScreen.java
    │   │   └── mixin/client/
    │   │       ├── GuiSelectedItemNameMixin.java       # Client Hotbar selected-item tier prefix & RGB color
    │   │       └── TooltipRenderUtilMixin.java         # Temporary 1.21.1 Client Tooltip 9-slice Mixin
    │   └── resources/
    │       └── quality_tools_vanilla_plus.client.mixins.json
    └── test/
        └── java/vn/thaistoanf/qualitytools/core/
            └── CoreMathTest.java
```

### Forward-Upgrade Isolation (`1.21.1` -> `1.21.2+` / `26.x`)
- `core/` remains 100% untouched across Minecraft upgrades.
- `1.21.2+` migration touches only `bridge/` and `mixin/client/`:
  1. Delete `TooltipRenderUtilMixin.java` and move `assets/quality_tools_vanilla_plus/textures/gui/sprites/tooltip/<tier>_*` directly to native `DataComponents.TOOLTIP_STYLE` inside `StackBridge`.
  2. Retarget `ItemStackHoverNameMixin` from `getTooltipLines`/`getDisplayName` + `GuiSelectedItemNameMixin` (`1.21.1`) to `ItemStack#getStyledHoverName()` (`1.21.2+`, keeping raw `ItemStack#getHoverName()` clean for Anvil anti-bake safety).
  3. Update `CategoryBridge` armor/repair lookups from `ArmorItem` / `Item#isValidRepairItem` (`1.21.1`) to `DataComponents.EQUIPPABLE` / `DataComponents.REPAIRABLE` (`1.21.2+`).

---

## 2. Gradle Single-Source-of-Truth Plan

### `gradle.properties` Keys
| Key | Value | Purpose |
|---|---|---|
| `minecraft_version` | `1.21.1` | `com.mojang:minecraft` dependency & JAR suffix |
| `minecraft_range` | `=1.21.1` (encoded `minecraft_range==1.21.1`) | Exact `fabric.mod.json` MC dependency range |
| `loader_version` | `0.18.4` | `net.fabricmc:fabric-loader` & `>=$loader_version` |
| `fabric_version` | `0.116.7+1.21.1` | `net.fabricmc.fabric-api:fabric-api` |
| `loom_version` | `1.14-SNAPSHOT` | Resolved in `settings.gradle` `pluginManagement` |
| `java_version` | `21` | `JavaCompile.options.release`, `JavaVersion`, `JAVA_${java_version}` |
| `mod_version` | `1.0.0` | Project version & `fabric.mod.json` `version` |
| `maven_group` | `vn.thaistoanf.qualitytools` | Maven group, entrypoint prefix, mixin package prefix |
| `archives_base_name` | `QTVP` | `rootProject.name`, JAR prefix, `LICENSE_<base>` |
| `mod_id` | `quality_tools_vanilla_plus` | Mod ID, asset namespace, mixin JSON names |
| `mod_name` | `Quality Tools Vanilla+` | Display name |
| `mod_author` | `thaistoanf` | Author metadata |
| `mod_description` | `A balanced Vanilla+ Fabric mod...` | `fabric.mod.json` description |
| `mod_license` | `GPL-3.0-only` | SPDX license identifier |
| `homepage_url` | `https://github.com/LeThaiToan2k4/Quality-Tools-Vanilla-Plus` | `contact.homepage` |
| `sources_url` | `https://github.com/LeThaiToan2k4/Quality-Tools-Vanilla-Plus` | `contact.sources` |
| `issues_url` | `https://github.com/LeThaiToan2k4/Quality-Tools-Vanilla-Plus/issues` | `contact.issues` |
| `kofi_url` | `https://ko-fi.com/thaistoanf` | `contact.kofi` & `custom.modmenu.links.modmenu.kofi` |

### Expansion & Artifact Rules
- **`settings.gradle`:** `providers.gradleProperty('loom_version').get()` pins `fabric-loom`; `rootProject.name` reads `archives_base_name`.
- **JAR Naming:** `base.archivesName = "${project.archives_base_name}-fabric-${project.minecraft_version}"` + `version = project.mod_version` outputs `build/libs/QTVP-fabric-1.21.1-1.0.0.jar`.
- **Resource Expansion:** `tasks.withType(ProcessResources).configureEach` binds all 17 metadata properties to `inputs.properties` and expands `['fabric.mod.json', '*.mixins.json']` across both `processResources` (`src/main/resources`) and `processClientResources` (`src/client/resources`), expanding `"compatibilityLevel": "JAVA_${java_version}"` -> `"JAVA_21"` and `"package": "${maven_group}.mixin[.client]"`.

---

## 3. DataComponent & Deterministic Stat Table

### 3.1 `QualityData` Schema & Codec
Registered at `quality_tools_vanilla_plus:quality_data` in `BuiltInRegistries.DATA_COMPONENT_TYPE` (`DataComponentType.<QualityData>builder().persistent(QualityData.CODEC).networkSynchronized(QualityData.STREAM_CODEC).cacheEncoding().build()`).

```java
// Current schema_version = 1
public record QualityData(
    QualityTier tier,
    List<StatModifier> stats,   // Immutable, canonical enum order, distinct StatTypes
    int reforgePity,            // Hidden counter [0..63], NEVER rendered in UI/tooltips
    int schemaVersion           // Default 1
)
```

**Persistent Mojang DFU `Codec<QualityData>` (`RecordCodecBuilder`):**
- `"tier"`: `Codec.STRING.comapFlatMap(QualityTier::bySerializedName, QualityTier::serializedName)` (`"poor"`, `"common"`, `"uncommon"`, `"epic"`, `"legendary"`).
- `"stats"`: `StatModifier.CODEC.listOf().optionalFieldOf("stats", List.of())` where `StatModifier.CODEC` encodes:
  - `"type"`: `Codec.STRING` (`StatType#serializedName`, e.g., `"attack_damage_pct"`, `"durability_pct"`).
  - `"value"`: `Codec.DOUBLE` (exact deterministic constant from `StatPoolTable`).
- `"reforge_pity"`: `Codec.intRange(0, 64).optionalFieldOf("reforge_pity", 0)`.
- `"schema_version"`: `Codec.INT.optionalFieldOf("schema_version", 1)`.

**Network `StreamCodec<ByteBuf, QualityData>` (`ByteBufCodecs`):**
- `ByteBufCodecs.idMapper(i -> QualityTier.values()[i], Enum::ordinal)`
- `StatModifier.STREAM_CODEC.apply(ByteBufCodecs.list(3))`
- `ByteBufCodecs.VAR_INT` (`reforgePity`)
- `ByteBufCodecs.VAR_INT` (`schemaVersion`)

### 3.2 Native Durability Scaling (`DataComponents.MAX_DAMAGE`)
- Zero durability Mixin. Base max damage is read from the item prototype: `int baseMax = stack.getItem().components().getOrDefault(DataComponents.MAX_DAMAGE, 0)`.
- If `baseMax > 0`:
  - `int scaledMax = DurabilityMath.computeMaxDamage(baseMax, durabilityPct)` where `scaledMax = Math.max(1, (int) Math.round(baseMax * (1.0 + durabilityPct)))`.
  - If `scaledMax == baseMax`, reset `DataComponents.MAX_DAMAGE` to prototype (`stack.set(DataComponents.MAX_DAMAGE, baseMax)` or remove patch if unmodified); else `stack.set(DataComponents.MAX_DAMAGE, scaledMax)`.
  - Clamp existing damage: if `stack.getDamageValue() >= scaledMax`, clamp `stack.setDamageValue(Math.max(0, scaledMax - 1))`.

### 3.3 Tier Visuals, Naming & Tooltip Rules (Set B)
| Tier | Stat Count | Hex Color | RGB Int | 9-Slice Tooltip Frame Theme (`sprites/tooltip/<tier>_*`) |
|---|---|---|---|---|
| `POOR` | `2` distinct negative | `#9E9E9E` | `0x9E9E9E` | Rusty cracked iron + cobwebs |
| `COMMON` | `0` stats (Vanilla base) | `#FFFFFF` | `0xFFFFFF` | Ancient slate + rivets (**supported gear ONLY; never blocks/food/materials**) |
| `UNCOMMON` | `1` random positive | `#55FF55` | `0x55FF55` | Mossy emerald + runes |
| `EPIC` | `2` distinct random positive | `#C084FC` | `0xC084FC` | Amethyst + runes |
| `LEGENDARY` | `3` fixed optimal | `#FFAA00` | `0xFFAA00` | Ancient embossed gold |

- **Strict Omissions:** NO `Quality: <Tier>` tooltip line. NO `reforge_pity`, roll counters, or progress bars anywhere on the UI or tooltips.
- **Tier-Prefixed Dynamic Naming & Custom Name Color Retention:** Applied dynamically at display layers (`ItemStack#getTooltipLines`, `ItemStack#getDisplayName`, client hotbar `Gui#renderSelectedItemName`, and `ReforgingScreen` live preview) without mutating `DataComponents.CUSTOM_NAME` or raw `ItemStack#getHoverName()` (Anvil anti-bake safety: placing non-renamed gear into an Anvil never populates or bakes a tier prefix into `DataComponents.CUSTOM_NAME`):
  - Supported gear with `tier == COMMON` or unsupported items: 100% untouched Vanilla name and Vanilla rarity color (no prefix).
  - Supported gear with `tier != COMMON` and NO `DataComponents.CUSTOM_NAME`: prepends localized tier prefix (`quality.quality_tools_vanilla_plus.prefix.<tier>`) + single space before base item name, styled in exact tier RGB color (`POOR #9E9E9E`, `UNCOMMON #55FF55`, `EPIC #C084FC`, `LEGENDARY #FFAA00`).
  - Supported gear with `tier != COMMON` AND `DataComponents.CUSTOM_NAME` present (Anvil-renamed): omits tier prefix, preserves Vanilla `ChatFormatting.ITALIC`, and dynamically forces the current tier RGB color (automatically updating on reforge or Grindstone reset to `COMMON`).
- **Non-Attribute Stat Tooltip Lines:** Native `Attribute` stats render automatically via `DataComponents.ATTRIBUTE_MODIFIERS`. Non-attribute `StatType`s (`DURABILITY_PCT`, `ARROW_DAMAGE_PCT`, `DRAW_SPEED_PCT`, `THROWN_TRIDENT_DAMAGE_PCT`, `SHIELD_DISABLE_PCT`, `FISHING_WAIT_TIME_PCT`, `ELYTRA_FLIGHT_SPEED_PCT`) are appended client-side via `ItemTooltipCallback` in `ChatFormatting.BLUE` (beneficial) or `ChatFormatting.RED` (penalty).
- **Legendary Set Bonus Line (Armor & Elytra ONLY, when item tier is `LEGENDARY`):**
  - Client counts `int equippedCount` of `LEGENDARY` items currently equipped in `[EquipmentSlot.HEAD, CHEST, LEGS, FEET]` on `Minecraft.getInstance().player` (any armor material + Elytra all count toward the `3`).
  - Appends `[Set X/3] <localized bonus>` (`X = equippedCount`, e.g. `[Set 2/3]` or `[Set 3/3]` / `[Set 4/3]`): styled `ChatFormatting.DARK_GRAY` when `X < 3`, and `TextColor.fromRgb(0xFFAA00)` (`LEGENDARY` gold) when `X >= 3`.

### 3.4 `StatType` Engine Mapping Table
| `StatType` | Serialized ID | Resolution Mechanism in `1.21.1` | Value Semantics |
|---|---|---|---|
| `DURABILITY_PCT` | `durability_pct` | `DataComponents.MAX_DAMAGE` | Fractional delta (`+0.30` = `+30%`) |
| `ATTACK_DAMAGE_PCT` | `attack_damage_pct` | `Attributes.ATTACK_DAMAGE` (`ADD_MULTIPLIED_BASE`) | Fractional delta (`+0.10` = `+10%`) |
| `ATTACK_SPEED_PCT` | `attack_speed_pct` | `Attributes.ATTACK_SPEED` (`ADD_MULTIPLIED_BASE`) | Fractional delta (`+0.08` = `+8%`) |
| `ENTITY_REACH` | `entity_reach` | `Attributes.ENTITY_INTERACTION_RANGE` (`ADD_VALUE`) | Flat blocks (`+0.5`) |
| `SWEEPING_DAMAGE_PCT` | `sweeping_damage_pct` | `Attributes.SWEEPING_DAMAGE_RATIO` (`ADD_VALUE`) | Flat ratio delta (`+0.15` = `+15%`) |
| `MINING_SPEED_PCT` | `mining_speed_pct` | `Attributes.BLOCK_BREAK_SPEED` (`ADD_MULTIPLIED_BASE`) | Fractional delta (`+0.15` = `+15%`) |
| `BLOCK_REACH` | `block_reach` | `Attributes.BLOCK_INTERACTION_RANGE` (`ADD_VALUE`) | Flat blocks (`+0.5`) |
| `ARMOR` | `armor` | `Attributes.ARMOR` (`ADD_VALUE`) | Flat armor points (`+1.0`, `+2.0`) |
| `ARMOR_TOUGHNESS` | `armor_toughness` | `Attributes.ARMOR_TOUGHNESS` (`ADD_VALUE`) | Flat toughness (`+0.5`, `+1.0`) |
| `LUCK` | `luck` | `Attributes.LUCK` (`ADD_VALUE`) | Flat luck (`+1.5`) |
| `BURNING_TIME_PCT` | `burning_time_pct` | `Attributes.BURNING_TIME` (`ADD_MULTIPLIED_BASE`) | Fractional delta (`-0.20` = `-20%`) |
| `ARROW_DAMAGE_PCT` | `arrow_damage_pct` | `ProjectileWeaponMixin` (`AbstractArrow#setBaseDamage`) | Fractional delta (`+0.10` = `+10%`) |
| `DRAW_SPEED_PCT` | `draw_speed_pct` | `LivingEntityGameplayMixin` (`updateUsingItem` tick accum.) | Fractional speed (`+0.10` = `+10%`) |
| `THROWN_TRIDENT_DAMAGE_PCT` | `thrown_trident_damage_pct` | `ThrownTridentMixin` (`onHitEntity` base `8.0F` scale) | Fractional delta (`+0.10` = `+10%`) |
| `SHIELD_DISABLE_PCT` | `shield_disable_pct` | `PlayerShieldMixin` (`disableShield` cooldown ticks) | Fractional delta (`-0.20` = `-20%` duration) |
| `FISHING_WAIT_TIME_PCT` | `fishing_wait_time_pct` | `FishingHookMixin` (`catchingFish` `timeUntilLured`) | Fractional delta (`-0.15` = `-15%` wait) |
| `ELYTRA_FLIGHT_SPEED_PCT` | `elytra_flight_speed_pct` | `LivingEntityGameplayMixin` (`travel` glide `move` vector) | Fractional delta (`+0.10` = `+10%`) |

**Attribute Slot & ID Rules (Prevents `1.21.1` Duplicate Modifier ID Crashes):**
- Every injected `ItemAttributeModifiers.Entry` uses `ResourceLocation.fromNamespaceAndPath("quality_tools_vanilla_plus", "quality_" + stat.serializedName() + "_" + slotSuffix)` and matching `EquipmentSlotGroup`:
  - `SWORD`, `MACE`, `TRIDENT`, `TOOL`, `FISHING_ROD`, `UTILITY`: `EquipmentSlotGroup.MAINHAND` (`_mainhand`).
  - `SHIELD`: `EquipmentSlotGroup.OFFHAND` (`_offhand`).
  - `ARMOR_HELMET`: `EquipmentSlotGroup.HEAD` (`_head`).
  - `ARMOR_CHESTPLATE`, `ELYTRA`: `EquipmentSlotGroup.CHEST` (`_chest`).
  - `ARMOR_LEGGINGS`: `EquipmentSlotGroup.LEGS` (`_legs`).
  - `ARMOR_BOOTS`: `EquipmentSlotGroup.FEET` (`_feet`).

### 3.5 Complete Deterministic Stat Pools by Equipment Category
All numeric values are fixed constants. `POOR` draws **2 distinct** `StatType`s uniformly without replacement from the `POOR` pool; `UNCOMMON` draws **1** `StatType` uniformly from the `UNCOMMON` pool; `EPIC` draws **2 distinct** `StatType`s uniformly without replacement from the `EPIC` pool; `LEGENDARY` grants all **3 fixed** entries.

| `EquipmentCategory` | `POOR` Pool (Pick 2 Distinct) | `UNCOMMON` Pool (Pick 1) | `EPIC` Pool (Pick 2 Distinct) | `LEGENDARY` Fixed (All 3) | Legendary Set Bonus (`>= 3` Equipped) |
|---|---|---|---|---|---|
| `SWORD` | `-10%` Attack Dmg (`-0.10`)<br>`-8%` Attack Spd (`-0.08`)<br>`-0.25` Entity Reach<br>`-15%` Durability (`-0.15`) | `+5%` Attack Dmg (`+0.05`)<br>`+5%` Attack Spd (`+0.05`)<br>`+0.25` Entity Reach<br>`+10%` Durability (`+0.10`) | `+8%` Attack Dmg (`+0.08`)<br>`+8%` Attack Spd (`+0.08`)<br>`+0.35` Entity Reach<br>`+10%` Sweeping Dmg (`+0.10`) | `+10%` Attack Dmg (`+0.10`)<br>`+0.5` Entity Reach<br>`+15%` Sweeping Dmg (`+0.15`) | None |
| `MACE` | `-10%` Attack Dmg (`-0.10`)<br>`-8%` Attack Spd (`-0.08`)<br>`-0.25` Entity Reach<br>`-15%` Durability (`-0.15`) | `+5%` Attack Dmg (`+0.05`)<br>`+5%` Attack Spd (`+0.05`)<br>`+0.25` Entity Reach<br>`+15%` Durability (`+0.15`) | `+8%` Attack Dmg (`+0.08`)<br>`+8%` Attack Spd (`+0.08`)<br>`+0.35` Entity Reach<br>`+20%` Durability (`+0.20`) | `+10%` Attack Dmg (`+0.10`)<br>`+0.5` Entity Reach<br>`+30%` Durability (`+0.30`) | None |
| `TRIDENT` | `-10%` Melee Dmg (`-0.10`)<br>`-10%` Thrown Dmg (`-0.10`)<br>`-0.25` Entity Reach<br>`-15%` Durability (`-0.15`) | `+5%` Melee Dmg (`+0.05`)<br>`+5%` Thrown Dmg (`+0.05`)<br>`+0.25` Entity Reach<br>`+15%` Durability (`+0.15`) | `+8%` Melee Dmg (`+0.08`)<br>`+8%` Thrown Dmg (`+0.08`)<br>`+0.35` Entity Reach<br>`+20%` Durability (`+0.20`) | `+10%` Melee Dmg (`+0.10`)<br>`+10%` Thrown Dmg (`+0.10`)<br>`+30%` Durability (`+0.30`) | None |
| `TOOL` *(Pickaxe, Axe, Shovel, Hoe, Shears)* | `-10%` Mining Spd (`-0.10`)<br>`-0.25` Block Reach<br>`-15%` Durability (`-0.15`) | `+7%` Mining Spd (`+0.07`)<br>`+0.25` Block Reach<br>`+15%` Durability (`+0.15`) | `+11%` Mining Spd (`+0.11`)<br>`+0.35` Block Reach<br>`+20%` Durability (`+0.20`) | `+15%` Mining Spd (`+0.15`)<br>`+0.5` Block Reach<br>`+30%` Durability (`+0.30`) | None |
| `RANGED` *(Bow, Crossbow)* | `-10%` Arrow Dmg (`-0.10`)<br>`-10%` Draw/Load Spd (`-0.10`)<br>`-15%` Durability (`-0.15`) | `+5%` Arrow Dmg (`+0.05`)<br>`+5%` Draw/Load Spd (`+0.05`)<br>`+15%` Durability (`+0.15`) | `+8%` Arrow Dmg (`+0.08`)<br>`+8%` Draw/Load Spd (`+0.08`)<br>`+20%` Durability (`+0.20`) | `+10%` Arrow Dmg (`+0.10`)<br>`+10%` Draw/Load Spd (`+0.10`)<br>`+30%` Durability (`+0.30`) | None |
| `SHIELD` | `-0.5` Armor Toughness<br>`+20%` Disable Dur. (`+0.20`)<br>`-15%` Durability (`-0.15`) | `+0.5` Armor Toughness<br>`-10%` Disable Dur. (`-0.10`)<br>`+15%` Durability (`+0.15`) | `+0.75` Armor Toughness<br>`-15%` Disable Dur. (`-0.15`)<br>`+20%` Durability (`+0.20`) | `+1.0` Armor Toughness<br>`-20%` Disable Dur. (`-0.20`)<br>`+30%` Durability (`+0.30`) | None |
| `ARMOR_HELMET` | `-0.5` Armor<br>`-0.25` Toughness<br>`-15%` Durability (`-0.15`) | `+0.5` Armor<br>`+0.25` Toughness<br>`+15%` Durability (`+0.15`) | `+0.75` Armor<br>`+0.35` Toughness<br>`+20%` Durability (`+0.20`) | `+1.0` Armor<br>`+0.5` Toughness<br>`+30%` Durability (`+0.30`) | `+1.0` `oxygen_bonus` (`Attributes.OXYGEN_BONUS`, `ADD_VALUE`) |
| `ARMOR_CHESTPLATE` | `-0.5` Armor<br>`-0.25` Toughness<br>`-15%` Durability (`-0.15`) | `+0.5` Armor<br>`+0.25` Toughness<br>`+15%` Durability (`+0.15`) | `+0.75` Armor<br>`+0.35` Toughness<br>`+20%` Durability (`+0.20`) | `+1.0` Armor<br>`+0.5` Toughness<br>`+30%` Durability (`+0.30`) | `+30%` `explosion_knockback_resistance` (`ADD_VALUE`, `+0.30`) |
| `ARMOR_LEGGINGS` | `-0.5` Armor<br>`-0.25` Toughness<br>`-15%` Durability (`-0.15`) | `+0.5` Armor<br>`+0.25` Toughness<br>`+15%` Durability (`+0.15`) | `+0.75` Armor<br>`+0.35` Toughness<br>`+20%` Durability (`+0.20`) | `+1.0` Armor<br>`+0.5` Toughness<br>`+30%` Durability (`+0.30`) | `-25%` `burning_time` (`ADD_MULTIPLIED_BASE`, `-0.25`) |
| `ARMOR_BOOTS` | `-0.5` Armor<br>`-0.25` Toughness<br>`-15%` Durability (`-0.15`) | `+0.5` Armor<br>`+0.25` Toughness<br>`+15%` Durability (`+0.15`) | `+0.75` Armor<br>`+0.35` Toughness<br>`+20%` Durability (`+0.20`) | `+1.0` Armor<br>`+0.5` Toughness<br>`+30%` Durability (`+0.30`) | `+10%` `movement_speed` (`ADD_MULTIPLIED_BASE`, `+0.10`) |
| `ELYTRA` | `-15%` Durability (`-0.15`)<br>`-1.0` Armor<br>`-8%` Flight Spd (`-0.08`) | `+15%` Durability (`+0.15`)<br>`+1.0` Armor<br>`+5%` Flight Spd (`+0.05`) | `+20%` Durability (`+0.20`)<br>`+1.5` Armor<br>`+8%` Flight Spd (`+0.08`) | `+30%` Durability (`+0.30`)<br>`+2.0` Armor<br>`+10%` Flight Spd (`+0.10`) | `-20%` `fly_into_wall` damage (`DamageTypes.FLY_INTO_WALL`) |
| `FISHING_ROD` | `-1.0` Luck<br>`+15%` Wait Time (`+0.15`)<br>`-15%` Durability (`-0.15`) | `+0.5` Luck<br>`-7%` Wait Time (`-0.07`)<br>`+15%` Durability (`+0.15`) | `+1.0` Luck<br>`-11%` Wait Time (`-0.11`)<br>`+20%` Durability (`+0.20`) | `+1.5` Luck<br>`-15%` Wait Time (`-0.15`)<br>`+30%` Durability (`+0.30`) | None |
| `UTILITY` *(Flint & Steel, Brush)* | `-15%` Durability (`-0.15`)<br>`-0.25` Block Reach<br>`+15%` Burning Time (`+0.15`) | `+15%` Durability (`+0.15`)<br>`+0.25` Block Reach<br>`-10%` Burning Time (`-0.10`) | `+20%` Durability (`+0.20`)<br>`+0.35` Block Reach<br>`-15%` Burning Time (`-0.15`) | `+30%` Durability (`+0.30`)<br>`+0.5` Block Reach<br>`-20%` Burning Time (`-0.20`) | None |

### 3.6 Acquisition Probability Matrix & Hidden Reforge Pity Schedule
| `RollSource` | `POOR` | `COMMON` | `UNCOMMON` | `EPIC` | `LEGENDARY` | Pity Behavior |
|---|---|---|---|---|---|---|
| `CRAFT_NEW` (Player 2x2 / 3x3) | `15%` | `52%` | `23%` | `10%` | `0%` | `reforge_pity = 0` |
| `CRAFT_REPAIR` (Player 2-item combine) | `10%` | `50%` | `28%` | `12%` | `0%` | Preview hidden; roll on pickup; `reforge_pity = 0` |
| `LOOT_CHEST_STANDARD` (`*:chests/*`) | `5%` | `38%` | `35%` | `22%` | `0%` | `reforge_pity = 0` |
| `LOOT_CHEST_HIGH_TIER` (`end_city_treasure` all gear; `ancient_city` `#minecraft:pickaxes` ONLY) | `5%` | `33%` | `32%` | `20%` | `10%` | `reforge_pity = 0` |
| `REFORGE` (Reforging Station) | `12%` of `(1 - P_leg)` | `44%` of `(1 - P_leg)` | `29%` of `(1 - P_leg)` | `15%` of `(1 - P_leg)` | `P_leg(roll)` | `roll = pity + 1`; on Legendary -> `0`, else -> `roll` |

- **Non-Rolling Sources (Always Default `COMMON`, No Auto-Roll):** Villager trades, mob drops, fishing loot, `CrafterBlock`, pre-existing items, Creative inventory items.
- **Hidden Reforge Pity Basis-Point Schedule (`roll = currentPity + 1`, out of `10,000` bp):**
  - `roll` in `1..10`: `5` bp (`0.05%` / roll)
  - `roll` in `11..32`: `45` bp (`0.45%` / roll)
  - `roll` in `33..50`: `140` bp (`1.40%` / roll)
  - `roll` in `51..63`: `(roll - 50) * 300` bp (`3.00%` at roll `51`, `+3.00%`/roll up to `39.00%` at roll `63`)
  - `roll >= 64`: `10_000` bp (`100.00%` Hard Pity)

### 3.7 Reforge Material Resolution Order (`1 Material + 1 Amethyst Shard + 0 XP`)
Checked in strict priority order so Vanilla non-repairable or special-override items resolve before `Item#isValidRepairItem`:
1. Netherite gear (`Tiers.NETHERITE` / `ArmorMaterials.NETHERITE`) -> `Items.NETHERITE_SCRAP` *(overrides Vanilla's `netherite_ingot` repair ingredient)*
2. Wood tools/sword & `Items.SHIELD` -> `#minecraft:planks` (`ItemTags.PLANKS`)
3. Stone tools/sword -> `#minecraft:stone_tool_materials` (`ItemTags.STONE_TOOL_MATERIALS`)
4. Leather armor -> `Items.LEATHER`
5. Chainmail armor, Iron tools/sword/armor, `Items.SHEARS`, `Items.FLINT_AND_STEEL` -> `Items.IRON_INGOT`
6. Gold tools/sword/armor -> `Items.GOLD_INGOT`
7. Diamond tools/sword/armor -> `Items.DIAMOND`
8. `Items.TURTLE_HELMET` -> `Items.TURTLE_SCUTE`
9. `Items.ELYTRA` -> `Items.PHANTOM_MEMBRANE`
10. `Items.MACE` -> `Items.BREEZE_ROD`
11. `Items.TRIDENT` -> `Items.PRISMARINE_SHARD`
12. `Items.BOW`, `Items.CROSSBOW`, `Items.FISHING_ROD` -> `Items.STRING`
13. `Items.BRUSH` -> `Items.COPPER_INGOT`
14. **Modded Gear Fallback:** `gear.getItem().isValidRepairItem(gear, material)`

---

## 4. Class & Interface API Contracts

### 4.1 `core/` (Pure Java 21 — Zero Minecraft Imports)
```java
package vn.thaistoanf.qualitytools.core;

import java.util.List;
import java.util.Optional;
import java.util.function.IntUnaryOperator;

public enum QualityTier {
    POOR("poor", 0x9E9E9E, 2, true),
    COMMON("common", 0xFFFFFF, 0, false),
    UNCOMMON("uncommon", 0x55FF55, 1, false),
    EPIC("epic", 0xC084FC, 2, false),
    LEGENDARY("legendary", 0xFFAA00, 3, false);

    public String serializedName();
    public int rgbColor();
    public int statCount();
    public boolean isNegative();
    public static Optional<QualityTier> bySerializedName(String name);
}

public enum EquipmentCategory {
    SWORD, MACE, TRIDENT, TOOL, RANGED, SHIELD,
    ARMOR_HELMET, ARMOR_CHESTPLATE, ARMOR_LEGGINGS, ARMOR_BOOTS,
    ELYTRA, FISHING_ROD, UTILITY;

    public boolean countsForLegendarySet();
    public Optional<SetBonusType> setBonus();
}

public enum StatType {
    DURABILITY_PCT("durability_pct", false, false),
    ATTACK_DAMAGE_PCT("attack_damage_pct", true, false),
    ATTACK_SPEED_PCT("attack_speed_pct", true, false),
    ENTITY_REACH("entity_reach", true, false),
    SWEEPING_DAMAGE_PCT("sweeping_damage_pct", true, false),
    MINING_SPEED_PCT("mining_speed_pct", true, false),
    BLOCK_REACH("block_reach", true, false),
    ARMOR("armor", true, false),
    ARMOR_TOUGHNESS("armor_toughness", true, false),
    LUCK("luck", true, false),
    BURNING_TIME_PCT("burning_time_pct", true, true),
    ARROW_DAMAGE_PCT("arrow_damage_pct", false, false),
    DRAW_SPEED_PCT("draw_speed_pct", false, false),
    THROWN_TRIDENT_DAMAGE_PCT("thrown_trident_damage_pct", false, false),
    SHIELD_DISABLE_PCT("shield_disable_pct", false, true),
    FISHING_WAIT_TIME_PCT("fishing_wait_time_pct", false, true),
    ELYTRA_FLIGHT_SPEED_PCT("elytra_flight_speed_pct", false, false);

    public String serializedName();
    public boolean isNativeAttribute();
    public boolean lowerIsBetter();
    public boolean isBeneficial(double value);
    public static Optional<StatType> bySerializedName(String name);
}

public record StatModifier(StatType type, double value) {}

public enum SetBonusType {
    HELMET_OXYGEN_BONUS(1.0),
    CHESTPLATE_EXPLOSION_KB_RESISTANCE(0.30),
    LEGGINGS_BURNING_TIME(-0.25),
    BOOTS_MOVEMENT_SPEED(0.10),
    ELYTRA_WALL_DAMAGE_REDUCTION(-0.20);

    public static final int REQUIRED_PIECES = 3;
    public double amount();
}

public enum RollSource {
    CRAFT_NEW, CRAFT_REPAIR, LOOT_CHEST_STANDARD, LOOT_CHEST_HIGH_TIER, REFORGE
}

public record RollOutcome(QualityTier tier, List<StatModifier> stats, int nextReforgePity) {}

public final class StatPoolTable {
    public static List<StatModifier> poolFor(EquipmentCategory category, QualityTier tier);
}

public final class DurabilityMath {
    public static int computeMaxDamage(int baseMaxDamage, double durabilityPct);
}

public final class PitySchedule {
    public static final int HARD_PITY_ROLL = 64;
    public static final int BASIS_POINTS_SCALE = 10_000;
    public static int legendaryBasisPoints(int rollNumber); // 1-indexed rollNumber
}

public final class QualityRoller {
    // boundedRandom: IntUnaryOperator returning uniform int in [0, bound)
    public static RollOutcome rollAcquisition(RollSource source, EquipmentCategory category, IntUnaryOperator boundedRandom);
    public static RollOutcome rollReforge(EquipmentCategory category, int currentPity, IntUnaryOperator boundedRandom);
    public static List<StatModifier> rollStatsForTier(EquipmentCategory category, QualityTier tier, IntUnaryOperator boundedRandom);
}
```

### 4.2 `bridge/` & `bridge/client/` (Version-Isolated Minecraft `1.21.1` Adapters)
```java
package vn.thaistoanf.qualitytools.bridge;

public record QualityData(QualityTier tier, List<StatModifier> stats, int reforgePity, int schemaVersion) {
    public static final int CURRENT_SCHEMA = 1;
    public static final QualityData DEFAULT_COMMON = new QualityData(QualityTier.COMMON, List.of(), 0, CURRENT_SCHEMA);
    public static final Codec<QualityData> CODEC;
    public static final StreamCodec<ByteBuf, QualityData> STREAM_CODEC;
    public double statValue(StatType type);
}

public final class CategoryBridge {
    public static Optional<EquipmentCategory> classify(ItemStack stack);
    public static boolean isSupported(ItemStack stack);
    public static boolean isValidReforgeMaterial(ItemStack gear, ItemStack material);
}

public final class AttributeBridge {
    public static void applyAttributes(ItemStack stack, EquipmentCategory category, QualityData data);
    public static void syncPlayerSetBonuses(LivingEntity entity);
    public static int countEquippedLegendarySetPieces(LivingEntity entity);
}

public final class StackBridge {
    public static Optional<QualityData> getExplicitQuality(ItemStack stack);
    public static QualityTier getEffectiveTier(ItemStack stack); // COMMON for supported gear without component
    public static double getStatValue(ItemStack stack, StatType type);
    public static void applyRollOutcome(ItemStack stack, RollOutcome outcome);
    public static void applyQualityData(ItemStack stack, QualityData data);
    public static void reapplyQualityEffects(ItemStack stack);   // Smithing / Anvil recalculation
    public static void resetToCommon(ItemStack stack);           // Grindstone 2-item combine (pity = 0)
    public static boolean hasStyledNameOverride(ItemStack stack);
    public static String tierPrefixTranslationKey(QualityTier tier);
    public static MutableComponent buildStyledDisplayName(ItemStack stack);
    public static MutableComponent applyStyledDisplayName(ItemStack stack, MutableComponent original);
    public static Component applyStyledHoverName(ItemStack stack, Component baseHoverName);
}
```

```java
package vn.thaistoanf.qualitytools.bridge.client;

public final class GuiBridge {
    public static void registerClientTooltipHooks();
    public static void setActiveTooltipStack(ItemStack stack);
    public static ItemStack consumeActiveTooltipStack();
    public static void clearActiveTooltipStack();
    public static boolean renderTierTooltipFrame(GuiGraphics graphics, ItemStack stack, int x, int y, int width, int height, int z);
}
```

### 4.3 `content/` & `content/client/`
```java
package vn.thaistoanf.qualitytools.content;

public final class ModDataComponents {
    public static final DataComponentType<QualityData> QUALITY_DATA;
    public static void register();
}

public final class ModBlocks {
    public static final Block REFORGING_STATION;
    public static final Item REFORGING_STATION_ITEM;
    public static void register();
}

public final class ModMenuTypes {
    public static final MenuType<ReforgingMenu> REFORGING_MENU;
    public static void register();
}

public final class ModLootFunctions {
    public static final LootItemFunctionType<ApplyQualityLootFunction> APPLY_QUALITY;
    public static void register();
}

public final class ReforgingStationBlock extends Block {
    public ReforgingStationBlock(BlockBehaviour.Properties properties);
    // Overrides useWithoutItem & getMenuProvider; NO BlockEntity
}

public final class ReforgingMenu extends AbstractContainerMenu {
    public static final int SLOT_GEAR = 0;
    public static final int SLOT_MATERIAL = 1;
    public static final int SLOT_AMETHYST = 2;
    public static final int BUTTON_REFORGE = 0;

    public ReforgingMenu(int containerId, Inventory playerInventory);
    public ReforgingMenu(int containerId, Inventory playerInventory, ContainerLevelAccess access);
    public boolean canReforge();
    @Override public boolean clickMenuButton(Player player, int id);
    @Override public void removed(Player player); // Calls clearContainer(player, inputSlots)
    @Override public ItemStack quickMoveStack(Player player, int index);
    @Override public boolean stillValid(Player player);
}
```

```java
package vn.thaistoanf.qualitytools.content.client;

public final class ReforgingScreen extends AbstractContainerScreen<ReforgingMenu> {
    public ReforgingScreen(ReforgingMenu menu, Inventory playerInventory, Component title);
    @Override protected void init();
    @Override protected void containerTick();
    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY);
    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick);
}
```

---

## 5. `1.21.1` Mojang Mappings Mixin Blueprint

All method names and JVM descriptors below are verified directly against the remapped `minecraft-common` and `minecraft-clientOnly` `1.21.1` Official Mojang Mappings bytecode.

### 5.1 The 5 Gameplay Micro-Mixins (`quality_tools_vanilla_plus.mixins.json`)

| # | Mixin Class | Target Vanilla Class | Verified `1.21.1` Target Method & Descriptor | Injection & Exact Mechanics |
|---|---|---|---|---|
| 1 | `ProjectileWeaponMixin` | `net.minecraft.world.item.ProjectileWeaponItem` | `createProjectile(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/world/entity/projectile/Projectile;` | `@Inject(at = @At("RETURN"))`: Reads `ARROW_DAMAGE_PCT` from `weaponStack` (arg 2). If `returnValue instanceof AbstractArrow arrow && bonus != 0.0`, calls `arrow.setBaseDamage(arrow.getBaseDamage() * (1.0 + bonus))`. Covers both `BowItem` and `CrossbowItem` (and modded subclasses). |
| 2 | `ThrownTridentMixin` | `net.minecraft.world.entity.projectile.ThrownTrident` | `onHitEntity(Lnet/minecraft/world/phys/EntityHitResult;)V` | `@ModifyArg(at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;modifyDamage(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;F)F"), index = 4)` (with fallback `@ModifyVariable` on local `float f = 8.0F` prior to `hurt` for non-`ServerLevel` edge): scales base thrown damage `8.0F` by `(float)(1.0 + StackBridge.getStatValue(this.getWeaponItem(), THROWN_TRIDENT_DAMAGE_PCT))`. |
| 3 | `PlayerShieldMixin` | `net.minecraft.world.entity.player.Player` | `disableShield()V` | `@ModifyArg(at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemCooldowns;addCooldown(Lnet/minecraft/world/item/Item;I)V"), index = 1)`: Reads `SHIELD_DISABLE_PCT` from `this.getUseItem()` (executed right before `this.stopUsingItem()`). Scales base `100` ticks to `Math.max(10, Math.round(ticks * (float)(1.0 + mod)))` (`-20%` -> `80` ticks). |
| 4 | `FishingHookMixin` | `net.minecraft.world.entity.projectile.FishingHook` | `catchingFish(Lnet/minecraft/core/BlockPos;)V` | `@Inject(at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/projectile/FishingHook;timeUntilLured:I", opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER, ordinal = 3))` (immediately after `this.timeUntilLured -= this.lureSpeed;` on initial lure roll): Resolves active rod from `getPlayerOwner()` (mainhand first, then offhand) and scales `this.timeUntilLured = Math.max(20, Math.round(this.timeUntilLured * (float)(1.0 + mod)))` (`-15%` reduces wait time cleanly after Vanilla Lure). |
| 5 | `LivingEntityGameplayMixin` | `net.minecraft.world.entity.LivingEntity` | 1) `startUsingItem(Lnet/minecraft/world/InteractionHand;)V`<br>2) `updateUsingItem(Lnet/minecraft/world/item/ItemStack;)V`<br>3) `travel(Lnet/minecraft/world/phys/Vec3;)V`<br>4) `hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z` | **1 & 2 (Bow/Crossbow Draw & Load Speed):** `@Unique float qualitytools$drawAccum` reset in `startUsingItem`. In `updateUsingItem` (`@Inject(at = @At("HEAD"))`), if `CategoryBridge.classify(stack)` is `RANGED` and `DRAW_SPEED_PCT != 0`: accumulates `bonus`; while `accum >= 1.0F && useItemRemaining > 1`, decrements `useItemRemaining--` (calling `stack.onUseTick(level(), self, useItemRemaining)` so Crossbow sound milestones never skip) and `accum -= 1.0F`; while `accum <= -1.0F`, increments `useItemRemaining++` and `accum += 1.0F`. Syncs server charge & client pull/FOV natively.<br>**3 (Elytra Flight Speed):** `@ModifyArg` on `LivingEntity#move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V` inside `@Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isFallFlying()Z"))`, `index = 1`: scales horizontal displacement `(vec.x * (1 + bonus), vec.y, vec.z * (1 + bonus))` using `CHEST` slot `ELYTRA_FLIGHT_SPEED_PCT` without compounding `deltaMovement` across ticks.<br>**4 (Elytra Wall-Impact Set Bonus):** `@ModifyVariable(method = "hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z", at = @At("HEAD"), argsOnly = true, ordinal = 0)`: if `source.is(DamageTypes.FLY_INTO_WALL)`, `CHEST` has `LEGENDARY` `ELYTRA`, and `AttributeBridge.countEquippedLegendarySetPieces(self) >= 3`, returns `amount * 0.80F` (`-20%`). |

### 5.2 Temporary `1.21.1` Client Tooltip 9-Slice Mixin (`quality_tools_vanilla_plus.client.mixins.json`)

| Mixin Class | Target Vanilla Class | Verified `1.21.1` Target Method & Descriptor | Injection & Exact Mechanics |
|---|---|---|---|
| `TooltipRenderUtilMixin` | `net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil` | `renderTooltipBackground(Lnet/minecraft/client/gui/GuiGraphics;IIIII)V` | `@Inject(at = @At("HEAD"), cancellable = true)`: Calls `ItemStack stack = GuiBridge.consumeActiveTooltipStack()` (populated during `ItemTooltipCallback.EVENT` and cleared on `ScreenEvents.AFTER_RENDER` so non-item button tooltips never inherit a frame). If `!stack.isEmpty() && CategoryBridge.isSupported(stack)`, calls `GuiBridge.renderTierTooltipFrame(graphics, stack, x, y, width, height, z)` which renders `quality_tools_vanilla_plus:tooltip/<tier>_background` and `quality_tools_vanilla_plus:tooltip/<tier>_frame` using `GuiGraphics#blitSprite(ResourceLocation, int, int, int, int, int)` with 9-slice `.mcmeta` scaling matching `1.21.2+` `DataComponents.TOOLTIP_STYLE` layout (`x - 9, y - 9, width + 18, height + 18`), then `ci.cancel()`. |

### 5.3 Item Lifecycle, Display & Workstation Hooks

| Hook / Mixin | Target Class & Verified `1.21.1` Method Descriptor | Exact Business Rule Enforcement |
|---|---|---|
| `ItemStackHoverNameMixin` | `net.minecraft.world.item.ItemStack`<br>`getTooltipLines(...)` & `getDisplayName()Lnet/minecraft/network/chat/Component;` | `@Inject(at = @At("RETURN"))` on both display methods: delegates to `StackBridge.buildStyledDisplayName(self)` ONLY when `StackBridge.hasStyledNameOverride(self)` (`supported && tier != COMMON`). Prepends localized tier prefix + space on default names; omits prefix while forcing tier RGB color + `ChatFormatting.ITALIC` on `DataComponents.CUSTOM_NAME` items; leaves `COMMON` and unsupported items 100% untouched Vanilla. Raw `ItemStack#getHoverName()` is intentionally untouched so `AnvilScreen`/`AnvilMenu` never bake tier prefixes into `DataComponents.CUSTOM_NAME`. *(Note: `getStyledHoverName()` does not exist in `1.21.1` bytecode; introduced in `1.21.2`.)* |
| `GuiSelectedItemNameMixin` *(Client)* | `net.minecraft.client.gui.Gui`<br>`renderSelectedItemName(Lnet/minecraft/client/gui/GuiGraphics;)V` | `@ModifyVariable(at = @At("STORE"), ordinal = 0)`: Delegates to `StackBridge.applyStyledDisplayName(this.lastToolHighlight, original)` before font width centering so the hotbar selected-item overlay renders the tier-prefixed / custom-name tier-colored text centered cleanly. |
| `ResultSlotMixin` | `net.minecraft.world.inventory.ResultSlot`<br>`checkTakeAchievements(Lnet/minecraft/world/item/ItemStack;)V` | `@Inject(at = @At("HEAD"))`: Runs ONLY for player 2x2/3x3 `ResultSlot` (never `CrafterBlock`, `MerchantResultSlot`, or `SmithingMenu`) when `this.removeCount > 0 && !this.player.level().isClientSide()`. Inspects `this.craftSlots` prior to slot shrinking: if 2 non-empty matching damageable items (`RepairItemRecipe`), rolls `RollSource.CRAFT_REPAIR` (`10/50/28/12/0`, `pity = 0`); else rolls `RollSource.CRAFT_NEW` (`15/52/23/10/0`, `pity = 0`). |
| `RepairItemRecipeMixin` | `net.minecraft.world.item.crafting.RepairItemRecipe`<br>`assemble(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;` | `@Inject(at = @At("RETURN"))`: Strips any `QUALITY_DATA` and restores prototype `MAX_DAMAGE`/`ATTRIBUTE_MODIFIERS` on the crafting grid preview stack so preview hides rolled quality until `ResultSlot#checkTakeAchievements`. |
| `GrindstoneMenuMixin` | `net.minecraft.world.inventory.GrindstoneMenu`<br>`mergeItems(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;` | `@Inject(at = @At("RETURN"))`: Calls `StackBridge.resetToCommon(cir.getReturnValue())` (`COMMON`, empty stats, `reforge_pity = 0`, no reroll). Single-item disenchant (`removeNonCursesFrom`) is untouched and keeps existing `QualityData`. |
| `AnvilMenuMixin` | `net.minecraft.world.inventory.AnvilMenu`<br>`createResult()V` | `@Inject(at = @At("TAIL"))`: Ensures non-empty `resultSlots.getItem(0)` preserves the exact `QualityData` (tier, stats, `reforge_pity`) of `inputSlots.getItem(0)` and re-synchronizes `MAX_DAMAGE` + `ATTRIBUTE_MODIFIERS`. |
| `SmithingTransformRecipeMixin` | `net.minecraft.world.item.crafting.SmithingTransformRecipe`<br>`assemble(Lnet/minecraft/world/item/crafting/SmithingRecipeInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;` | `@Inject(at = @At("RETURN"))`: `transmuteCopy` preserves full `QualityData` (tier, stats, `reforge_pity`) from Diamond gear; hook immediately calls `StackBridge.reapplyQualityEffects(cir.getReturnValue())` to recalculate `MAX_DAMAGE` and `ATTRIBUTE_MODIFIERS` onto Netherite's base prototype stats. |
| `QualityLootHandler` *(Fabric API)* | `LootTableEvents.MODIFY` + `ApplyQualityLootFunction` (`LootItemFunction`) | Zero Mixin. Attaches `ApplyQualityLootFunction(tableId)` ONLY when `key.location().getPath().startsWith("chests/")` (excluding mob drops, fishing, villager gifts, block drops). Rolls once per generated supported `ItemStack` using `LootContext#getRandom()`: `minecraft:chests/end_city_treasure` (all supported gear) and `minecraft:chests/ancient_city` (`stack.is(ItemTags.PICKAXES)` ONLY) roll `LOOT_CHEST_HIGH_TIER` (`5/33/32/20/10`); all other chest gear rolls `LOOT_CHEST_STANDARD` (`5/38/35/22/0`). |
| `SetBonusEquipmentHandler` *(Fabric API)* | `ServerEntityEvents.EQUIPMENT_CHANGE` | Zero Mixin. On armor/elytra slot change (`HEAD`, `CHEST`, `LEGS`, `FEET`), counts equipped `LEGENDARY` pieces; applies or removes transient `AttributeModifier`s (`OXYGEN_BONUS`, `EXPLOSION_KNOCKBACK_RESISTANCE`, `BURNING_TIME`, `MOVEMENT_SPEED`) on the player's `AttributeInstance`s when `count >= 3` vs `< 3`. |

---

## 6. Staged Implementation Plan (Stages 2–5)

Every stage below is self-contained and MUST pass `.\gradlew.bat build` with zero errors before advancing.

### Stage 2: Pure Java `core/` Engine & Deterministic Unit Tests
- **Scope:** Implement 100% pure Java math, deterministic stat tables, distinct multi-stat sampling, durability scaling, and 64-roll hidden pity schedule, plus JUnit 5 verification (`testImplementation` JUnit Jupiter or pure `assert` test task; zero runtime libraries added to mod JAR).
- **Files Created / Modified:**
  - `src/main/java/vn/thaistoanf/qualitytools/core/QualityTier.java`
  - `src/main/java/vn/thaistoanf/qualitytools/core/EquipmentCategory.java`
  - `src/main/java/vn/thaistoanf/qualitytools/core/StatType.java`
  - `src/main/java/vn/thaistoanf/qualitytools/core/StatModifier.java`
  - `src/main/java/vn/thaistoanf/qualitytools/core/SetBonusType.java`
  - `src/main/java/vn/thaistoanf/qualitytools/core/RollSource.java`
  - `src/main/java/vn/thaistoanf/qualitytools/core/RollOutcome.java`
  - `src/main/java/vn/thaistoanf/qualitytools/core/StatPoolTable.java`
  - `src/main/java/vn/thaistoanf/qualitytools/core/DurabilityMath.java`
  - `src/main/java/vn/thaistoanf/qualitytools/core/PitySchedule.java`
  - `src/main/java/vn/thaistoanf/qualitytools/core/QualityRoller.java`
  - `src/test/java/vn/thaistoanf/qualitytools/core/CoreMathTest.java`

### Stage 3: `QualityData` Component, `bridge/` Adapters, Acquisition Lifecycle & Set Bonus Sync
- **Scope:** Register `ModDataComponents.QUALITY_DATA` and `ModLootFunctions.APPLY_QUALITY`; implement `CategoryBridge`, `AttributeBridge`, and `StackBridge`; wire crafting, 2-item repair, grindstone, anvil, smithing, chest loot generation, dynamic tier name coloring, and server-side transient Armor Set Bonuses.
- **Files Created / Modified:**
  - `src/main/java/vn/thaistoanf/qualitytools/bridge/QualityData.java`
  - `src/main/java/vn/thaistoanf/qualitytools/bridge/CategoryBridge.java`
  - `src/main/java/vn/thaistoanf/qualitytools/bridge/AttributeBridge.java`
  - `src/main/java/vn/thaistoanf/qualitytools/bridge/StackBridge.java`
  - `src/main/java/vn/thaistoanf/qualitytools/content/ModDataComponents.java`
  - `src/main/java/vn/thaistoanf/qualitytools/content/ModLootFunctions.java`
  - `src/main/java/vn/thaistoanf/qualitytools/content/ApplyQualityLootFunction.java`
  - `src/main/java/vn/thaistoanf/qualitytools/content/QualityLootHandler.java`
  - `src/main/java/vn/thaistoanf/qualitytools/content/SetBonusEquipmentHandler.java`
  - `src/main/java/vn/thaistoanf/qualitytools/mixin/ItemStackHoverNameMixin.java`
  - `src/main/java/vn/thaistoanf/qualitytools/mixin/ResultSlotMixin.java`
  - `src/main/java/vn/thaistoanf/qualitytools/mixin/RepairItemRecipeMixin.java`
  - `src/main/java/vn/thaistoanf/qualitytools/mixin/GrindstoneMenuMixin.java`
  - `src/main/java/vn/thaistoanf/qualitytools/mixin/AnvilMenuMixin.java`
  - `src/main/java/vn/thaistoanf/qualitytools/mixin/SmithingTransformRecipeMixin.java`
  - `src/main/java/vn/thaistoanf/qualitytools/QualityToolsMod.java`
  - `src/main/resources/quality_tools_vanilla_plus.mixins.json`

### Stage 4: Reforging Station Block, Container Menu, Recipe & Client Screen
- **Scope:** Register `ReforgingStationBlock` (no `BlockEntity`), `ReforgingMenu` (3 slots + `clickMenuButton` in-place reforge + `clearContainer` on close), `ReforgingScreen`, shaped 3x3 recipe (`[_, anvil, _]`, `[stone_slab, crafting_table, stone_slab]`, `[obsidian, _, obsidian]`), loot table, pickaxe mineable tag, models, blockstates, and GUI textures.
- **Files Created / Modified:**
  - `src/main/java/vn/thaistoanf/qualitytools/content/ModBlocks.java`
  - `src/main/java/vn/thaistoanf/qualitytools/content/ModMenuTypes.java`
  - `src/main/java/vn/thaistoanf/qualitytools/content/ReforgingStationBlock.java`
  - `src/main/java/vn/thaistoanf/qualitytools/content/ReforgingMenu.java`
  - `src/client/java/vn/thaistoanf/qualitytools/content/client/ReforgingScreen.java`
  - `src/main/java/vn/thaistoanf/qualitytools/QualityToolsMod.java`
  - `src/client/java/vn/thaistoanf/qualitytools/client/QualityToolsClient.java`
  - `src/main/resources/data/quality_tools_vanilla_plus/recipe/reforging_station.json`
  - `src/main/resources/data/quality_tools_vanilla_plus/loot_table/blocks/reforging_station.json`
  - `src/main/resources/data/minecraft/tags/block/mineable/pickaxe.json`
  - `src/main/resources/assets/quality_tools_vanilla_plus/blockstates/reforging_station.json`
  - `src/main/resources/assets/quality_tools_vanilla_plus/models/block/reforging_station.json`
  - `src/main/resources/assets/quality_tools_vanilla_plus/models/item/reforging_station.json`
  - `src/main/resources/assets/quality_tools_vanilla_plus/textures/block/reforging_station_*.png`
  - `src/main/resources/assets/quality_tools_vanilla_plus/textures/gui/container/reforging_station.png`

### Stage 5: 5 Gameplay Micro-Mixins, Client Tooltip Lines & 9-Slice Frame Renderer
- **Scope:** Implement the 5 gameplay Micro-Mixins (`ProjectileWeaponMixin`, `ThrownTridentMixin`, `PlayerShieldMixin`, `FishingHookMixin`, `LivingEntityGameplayMixin`), `GuiBridge` (`ItemTooltipCallback` non-attribute stat lines + `[Set X/3]` dynamic Set Bonus line + active tooltip stack lifecycle), `TooltipRenderUtilMixin`, 5 themed 9-slice tooltip frame sprite pairs + `.mcmeta`, and complete `en_us.json` localization.
- **Files Created / Modified:**
  - `src/main/java/vn/thaistoanf/qualitytools/mixin/ProjectileWeaponMixin.java`
  - `src/main/java/vn/thaistoanf/qualitytools/mixin/ThrownTridentMixin.java`
  - `src/main/java/vn/thaistoanf/qualitytools/mixin/PlayerShieldMixin.java`
  - `src/main/java/vn/thaistoanf/qualitytools/mixin/FishingHookMixin.java`
  - `src/main/java/vn/thaistoanf/qualitytools/mixin/LivingEntityGameplayMixin.java`
  - `src/client/java/vn/thaistoanf/qualitytools/bridge/client/GuiBridge.java`
  - `src/client/java/vn/thaistoanf/qualitytools/mixin/client/TooltipRenderUtilMixin.java`
  - `src/client/java/vn/thaistoanf/qualitytools/client/QualityToolsClient.java`
  - `src/main/resources/quality_tools_vanilla_plus.mixins.json`
  - `src/client/resources/quality_tools_vanilla_plus.client.mixins.json`
  - `src/main/resources/assets/quality_tools_vanilla_plus/lang/en_us.json`
  - `src/main/resources/assets/quality_tools_vanilla_plus/textures/gui/sprites/tooltip/*`
