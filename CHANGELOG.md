# Changelog

All notable changes to **Quality Tools Vanilla+** are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - Minecraft 1.21.5 (Fabric)

**Release Artifact:** `QTVP-fabric-1.21.5-1.0.0.jar`
**Target Platform:** Minecraft `1.21.5` (`~1.21.5`) | Fabric Loader `>=0.20.1` | Fabric API `0.128.2+1.21.5` | Java `21`
**Author Projects:** [CurseForge](https://www.curseforge.com/members/lethaitoan2k4/projects) | **Support:** [Ko-fi](https://ko-fi.com/thaistoanf)

### Added
- **Minecraft 1.21.5 Support:** Upgraded and verified the full 5-tier equipment quality system, Reforging Station block and GUI, 13 equipment categories, workstation preservation hooks, gameplay stat modifiers, and 3-piece Legendary set bonus for Minecraft `1.21.5` on Official Mojang Mappings.
- **Data-Driven 1.21.5 Component Classification & Blocking Support:**
  - Added `BlocksAttacksMixin` (`BlocksAttacks#disable`) via MixinExtras `@WrapOperation` so shield-disable cooldown scaling (`StatType.SHIELD_DISABLE_PCT`) works seamlessly with Minecraft `1.21.5` `DataComponents.BLOCKS_ATTACKS`.
  - Added `AbstractArrowAccessor` (`@Accessor("baseDamage")`) for conflict-free arrow base damage scaling in `ProjectileWeaponMixin`.
  - Extended `CategoryBridge` modded fallback classification for `1.21.5` data-driven `DataComponents.BLOCKS_ATTACKS`, `DataComponents.WEAPON`, and `DataComponents.TOOL` items.

### Changed
- **Toolchain & Dependency Alignment:** Updated `gradle.properties` and `fabric.mod.json` expansion to target Minecraft `1.21.5` (`~1.21.5`), Fabric Loader `0.20.1`, Fabric API `0.128.2+1.21.5`, Gradle `9.2.0`, Fabric Loom `1.14.10`, and Java `21`.
- **1.21.5 Official Mojang Mappings API & Bytecode Migrations:**
  - Migrated `AttributeBridge` to the single-argument `ItemAttributeModifiers(List<Entry>)` constructor while leaving per-stack `DataComponents.TOOLTIP_DISPLAY` untouched.
  - Migrated `GuiBridge#hasDisplayedAttributeSection` to query `DataComponents.TOOLTIP_DISPLAY` (`TooltipDisplay#shows(DataComponents.ATTRIBUTE_MODIFIERS)`).
  - Updated `CategoryBridge` for `1.21.5` flattened item classes (replacing removed `SwordItem`, `DiggerItem`, `ArmorItem`, and `AnimalArmorItem` checks with `ItemTags`, `Equippable` slot `EquipmentSlot.BODY` exclusion, `AxeItem`/`ShovelItem`/`HoeItem`, and `Tool`/`Weapon`/`BlocksAttacks` components).
  - Migrated `ItemStackHoverNameMixin` chat hover metadata to `new HoverEvent.ShowItem(self)`.
  - Updated `LivingEntityGameplayMixin` fall-flying displacement target descriptor to `travelFallFlying(Lnet/minecraft/world/phys/Vec3;)V`.
- **Anti-Conflict Mixin & Environment Hardening:** Audited 100% Mixin compliance across all 13 common Mixins and 5 client Mixins with zero `@Overwrite`, zero `@Redirect`, MixinExtras `@ModifyReturnValue` and `@WrapOperation` chaining, full `quality_tools_vanilla_plus$` member isolation, strict client/server source set separation (`loom.splitEnvironmentSourceSets()`), and 46/46 `en_us.json` and `vi_vn.json` localization parity.

### Fixed
- **Zero-Warning Build & Dual Runtime Verification:** Confirmed zero compiler `-Xlint` warnings, zero Gradle `9.2.0` deprecation warnings (`--warning-mode=all`), clean client main-menu startup with strict Mixin verification (`runClient -Dmixin.debug.verify=true`), and clean Dedicated Server startup and shutdown (`runServer`).

### Removed
- Replaced legacy `PlayerShieldMixin` (`Player#disableShield` removed in Minecraft `1.21.5`) with component-driven `BlocksAttacksMixin`.
- Removed `1.21.4`-pinned version constraints and `0.119.4+1.21.4` Fabric API dependency references from build properties and project documentation.
