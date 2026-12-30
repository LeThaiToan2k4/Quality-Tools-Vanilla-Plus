# Changelog

All notable changes to **Quality Tools Vanilla+** are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - Minecraft 1.21.4 (Fabric)

**Release Artifact:** `QTVP-fabric-1.21.4-1.0.0.jar`
**Target Platform:** Minecraft `1.21.4` (`~1.21.4`) | Fabric Loader `>=0.20.1` | Fabric API `0.119.4+1.21.4` | Java `21`
**Author Projects:** [CurseForge](https://www.curseforge.com/members/lethaitoan2k4/projects) | **Support:** [Ko-fi](https://ko-fi.com/thaistoanf)

### Added
- **Minecraft 1.21.4 Support:** Upgraded and verified the full 5-tier equipment quality system, Reforging Station block and GUI, 13 equipment categories, workstation preservation hooks, gameplay stat modifiers, and 3-piece Legendary set bonus for Minecraft `1.21.4` on Official Mojang Mappings.
- **1.21.4 Item Model Definition:** Added `assets/quality_tools_vanilla_plus/items/reforging_station.json` (`minecraft:model` -> `quality_tools_vanilla_plus:item/reforging_station`) for Minecraft `1.21.4` `DataComponents.ITEM_MODEL` rendering so the Reforging Station item renders with its full 3D block model and display transforms in inventory, hand, and world drops.
- **Data-Driven 1.21.4 Equipment & Tooltip Style Interop:** Verified `CategoryBridge` classification (`DataComponents.EQUIPPABLE`, `DataComponents.GLIDER`, `DataComponents.TOOL`, `DataComponents.REPAIRABLE`, `ItemStack#isValidRepairItem`) and `TooltipRenderUtilMixin` interop with `DataComponents.TOOLTIP_STYLE` on Minecraft `1.21.4`.

### Changed
- **Toolchain & Dependency Alignment:** Updated `gradle.properties` and `fabric.mod.json` expansion to target Minecraft `1.21.4` (`~1.21.4`), Fabric Loader `0.20.1`, Fabric API `0.119.4+1.21.4`, Gradle `9.2.0`, Fabric Loom `1.14.10`, and Java `21`.
- **1.21.4 Bytecode & Mixin Verification:**
  - Verified all 12 common Mixins (`AnvilMenuMixin`, `CraftingQuickMoveMixin`, `FishingHookMixin`, `GrindstoneMenuMixin`, `ItemStackHoverNameMixin`, `LivingEntityGameplayMixin`, `PlayerShieldMixin`, `ProjectileWeaponMixin`, `RepairItemRecipeMixin`, `ResultSlotMixin`, `SmithingTransformRecipeMixin`, `ThrownTridentMixin`) and all 5 client Mixins (`AbstractContainerScreenTooltipMixin`, `GuiGraphicsTooltipMixin`, `GuiSelectedItemNameMixin`, `ScreenTooltipMixin`, `TooltipRenderUtilMixin`) directly against Minecraft `1.21.4` bytecode (`javap`) and runtime execution.
  - Updated client tooltip Mixin headers (`GuiGraphicsTooltipMixin`, `TooltipRenderUtilMixin`) for Minecraft `1.21.4`.
- **Anti-Conflict Mixin & Environment Hardening:** Audited 100% Mixin compliance with zero `@Overwrite`, zero `@Redirect`, MixinExtras `@ModifyReturnValue` and `@WrapOperation` chaining, full `quality_tools_vanilla_plus$` member isolation, strict client/server source set separation (`loom.splitEnvironmentSourceSets()`), and 46/46 `en_us.json` and `vi_vn.json` localization parity.

### Fixed
- **1.21.4 Item Model Baking & Zero-Warning Verification:** Prevented missing item model rendering in Minecraft `1.21.4` via the new `items/reforging_station.json` definition and confirmed zero compiler `-Xlint` warnings, zero Gradle `9.2.0` deprecation warnings (`--warning-mode=all`), clean client main-menu startup (`runClient`), and clean Dedicated Server startup and shutdown (`runServer`).

### Removed
- Removed `1.21.3`-pinned version constraints and `0.114.1+1.21.3` Fabric API dependency references from build properties and project documentation.
