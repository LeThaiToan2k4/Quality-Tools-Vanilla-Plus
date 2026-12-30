# Changelog

All notable changes to **Quality Tools Vanilla+** are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - Minecraft 1.21.3 (Fabric)

**Release Artifact:** `QTVP-fabric-1.21.3-1.0.0.jar`
**Target Platform:** Minecraft `1.21.3` (`~1.21.3`) | Fabric Loader `>=0.20.1` | Fabric API `0.114.1+1.21.3` | Java `21`
**Author Projects:** [CurseForge](https://www.curseforge.com/members/lethaitoan2k4/projects) | **Support:** [Ko-fi](https://ko-fi.com/thaistoanf)

### Added
- **Minecraft 1.21.3 Support:** Upgraded and verified the full 5-tier equipment quality system, Reforging Station block and GUI, 13 equipment categories, workstation preservation hooks, gameplay stat modifiers, and 3-piece Legendary set bonus for Minecraft `1.21.3` on Official Mojang Mappings.
- **Data-Driven 1.21.3 Equipment & Modpack Interop:** Verified `CategoryBridge` equipment classification against `1.21.3` `DataComponents.EQUIPPABLE`, `DataComponents.GLIDER`, `DataComponents.TOOL`, and `DataComponents.REPAIRABLE` tag keys alongside `ItemStack#isValidRepairItem(ItemStack)` fallback for modded gear.
- **Custom Tooltip Style Preservation:** Verified `TooltipRenderUtilMixin` compatibility with `DataComponents.TOOLTIP_STYLE` on `1.21.3` so explicit custom tooltip styles from other mods are respected while rendering the 5-tier procedural frames on standard and modded supported gear.

### Changed
- **Toolchain & Dependency Alignment:** Updated `gradle.properties` and `fabric.mod.json` metadata expansion to target Minecraft `1.21.3` (`~1.21.3`), Fabric Loader `0.20.1`, Fabric API `0.114.1+1.21.3`, Gradle `9.2.0`, Fabric Loom `1.14.10`, and Java `21`.
- **1.21.3 Registry, Workstation & Gameplay Mixin Verification:**
  - Verified `ModBlocks` `ResourceKey`-scoped `.setId(...)` registration (`useBlockDescriptionPrefix()` on `BlockItem`) and `ReforgingStationBlock` `EnumProperty<Direction>` (`BlockStateProperties.HORIZONTAL_FACING`) state definition on `1.21.3`.
  - Verified all 12 common Mixins (`AnvilMenuMixin`, `CraftingQuickMoveMixin`, `FishingHookMixin`, `GrindstoneMenuMixin`, `ItemStackHoverNameMixin`, `LivingEntityGameplayMixin`, `PlayerShieldMixin`, `ProjectileWeaponMixin`, `RepairItemRecipeMixin`, `ResultSlotMixin`, `SmithingTransformRecipeMixin`, `ThrownTridentMixin`) and all 5 client Mixins (`AbstractContainerScreenTooltipMixin`, `GuiGraphicsTooltipMixin`, `GuiSelectedItemNameMixin`, `ScreenTooltipMixin`, `TooltipRenderUtilMixin`) against `1.21.3` bytecode and runtime execution.
  - Updated client tooltip Mixin documentation headers (`GuiGraphicsTooltipMixin`, `TooltipRenderUtilMixin`) for Minecraft `1.21.3`.
- **Anti-Conflict Mixin & Environment Hardening:** Audited 100% Mixin compliance with zero `@Overwrite`, zero `@Redirect`, MixinExtras `@ModifyReturnValue` and `@WrapOperation` chaining, full `quality_tools_vanilla_plus$` member isolation, strict client/server source set separation (`loom.splitEnvironmentSourceSets()`), and 46/46 `en_us.json` and `vi_vn.json` localization parity.

### Fixed
- **Zero-Warning Build & Runtime Verification:** Confirmed zero compiler `-Xlint` warnings, zero Gradle `9.2.0` deprecation warnings (`--warning-mode=all`), clean client main-menu startup (`runClient`), and clean Dedicated Server startup and shutdown (`runServer`) on Minecraft `1.21.3`.

### Removed
- Removed `1.21.2`-pinned version constraints and `0.106.1+1.21.2` Fabric API dependency references from build properties and project documentation.
