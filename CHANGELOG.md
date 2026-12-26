# Changelog

All notable changes to **Quality Tools Vanilla+** are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - Minecraft 1.21.2 (Fabric)

**Release Artifact:** `QTVP-fabric-1.21.2-1.0.0.jar`
**Target Platform:** Minecraft `1.21.2` (`~1.21.2`) | Fabric Loader `>=0.20.1` | Fabric API `0.106.1+1.21.2` | Java `21`
**Author Projects:** [CurseForge](https://www.curseforge.com/members/lethaitoan2k4/projects) | **Support:** [Ko-fi](https://ko-fi.com/thaistoanf)

### Added
- **Minecraft 1.21.2 Support:** Upgraded and verified the full 5-tier equipment quality system, Reforging Station block and GUI, 13 equipment categories, workstation preservation hooks, gameplay stat modifiers, and 3-piece Legendary set bonus for Minecraft `1.21.2` on Official Mojang Mappings.
- **Data-Driven 1.21.2 Equipment & Glider Support:** Extended `CategoryBridge` to classify equipment and modded gear using `1.21.2` `DataComponents.EQUIPPABLE`, `DataComponents.GLIDER`, `DataComponents.TOOL`, and `DataComponents.REPAIRABLE` tag keys alongside `ItemStack#isValidRepairItem(ItemStack)`.
- **Explicit Tooltip Style Interop:** Updated `TooltipRenderUtilMixin` on `1.21.2` to preserve custom `DataComponents.TOOLTIP_STYLE` styles defined by other mods while rendering the 5-tier procedural frames on standard and modded supported gear.

### Changed
- **Toolchain & Dependency Alignment:** Updated `gradle.properties` and `fabric.mod.json` to target Minecraft `1.21.2` (`~1.21.2`), Fabric Loader `0.20.1`, Fabric API `0.106.1+1.21.2`, Gradle `9.2.0`, Fabric Loom `1.14.10`, and Java `21`.
- **1.21.2 Block & Item Registry Keys:** Updated `ModBlocks` to construct `ResourceKey<Block>` and `ResourceKey<Item>` and pass `.setId(...)` (with `.useBlockDescriptionPrefix()` on the `BlockItem`) prior to instantiating `ReforgingStationBlock` and its item.
- **1.21.2 BlockState Property Migration:** Updated `ReforgingStationBlock.FACING` from the removed `DirectionProperty` type to `EnumProperty<Direction>` (`BlockStateProperties.HORIZONTAL_FACING`).
- **1.21.2 Recipe Schema Migration:** Updated `data/quality_tools_vanilla_plus/recipe/reforging_station.json` shaped key ingredients to the `1.21.2` string item ID format.
- **1.21.2 Display Name & Gameplay Mixin Targets:**
  - Migrated `ItemStackHoverNameMixin` to MixinExtras `@ModifyReturnValue` on `ItemStack#getStyledHoverName()` and `ItemStack#getDisplayName()` so tier-prefixed names propagate cleanly without mutating tooltip lists in place or baking prefixes into Anvil inputs.
  - Migrated `LivingEntityGameplayMixin` Elytra glide scaling to `LivingEntity#travelFallFlying()` and Legendary Elytra wall-impact damage reduction to `LivingEntity#hurtServer(ServerLevel, DamageSource, float)`.
  - Migrated `PlayerShieldMixin` to MixinExtras `@WrapOperation` on `Player#disableShield(ItemStack)` -> `ItemCooldowns#addCooldown(ItemStack, int)`.
  - Updated `AnvilMenuMixin` super-constructor to include `1.21.2` `ItemCombinerMenuSlotDefinition`.
- **1.21.2 Client GUI & Tooltip Rendering:**
  - Updated `ReforgingScreen` texture atlas rendering to `GuiGraphics#blit(RenderType::guiTextured, ...)`.
  - Updated `GuiGraphicsTooltipMixin` and `TooltipRenderUtilMixin` descriptors to include the `1.21.2` `@Nullable ResourceLocation` tooltip style parameter.
- **Anti-Conflict Mixin Isolation:** Standardized all non-shadow Mixin fields, helper methods, injector handlers, and `CraftingSlotCarrier` bridge methods under the full `quality_tools_vanilla_plus$` namespace prefix.

### Fixed
- **Hidden Tooltip Mutability Guard:** Added an early empty-list guard in `GuiBridge#onItemTooltip` so items carrying `DataComponents.HIDE_TOOLTIP` never trigger `UnsupportedOperationException` on immutable empty tooltip lists.
- **Cross-Mod Mixin Chaining:** Replaced cancellable return overrides on `ItemStack` naming and argument interception on `Player#disableShield` with MixinExtras `@ModifyReturnValue` and `@WrapOperation` so multiple equipment/combat mods chain safely in modpacks.

### Removed
- Removed obsolete `1.21.1` references to `Tier`, `Tiers`, `TieredItem`, `ArmorMaterial` (`net.minecraft.world.item`), `Equipable`, `ElytraItem`, `DirectionProperty`, and legacy `RenderSystem.enableBlend()` / `disableBlend()` wrappers around GUI blits.
