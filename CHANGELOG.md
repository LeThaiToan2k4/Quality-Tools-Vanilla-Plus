# Changelog

All notable changes to **Quality Tools Vanilla+** are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - Minecraft 1.21.6 (Fabric)

**Release Artifact:** `QTVP-fabric-1.21.6-1.0.0.jar`
**Target Platform:** Minecraft `1.21.6` (`~1.21.6`) | Fabric Loader `>=0.20.1` | Fabric API `0.128.2+1.21.6` | Java `21`
**Author Projects:** [CurseForge](https://www.curseforge.com/members/lethaitoan2k4/projects) | **Support:** [Ko-fi](https://ko-fi.com/thaistoanf)

### Added
- **Minecraft 1.21.6 Support:** Upgraded and verified the full 5-tier equipment quality system, Reforging Station block and GUI, 13 equipment categories, workstation preservation hooks, gameplay stat modifiers, and 3-piece Legendary set bonus for Minecraft `1.21.6` on Official Mojang Mappings.
- **Deferred 1.21.6 Tooltip Context Binding:** Bound hovered `ItemStack` tooltip context in `GuiGraphicsTooltipMixin` directly to `GuiGraphics`'s scheduled `deferredTooltip` (`setTooltipForNextFrameInternal` -> `renderDeferredTooltip`) so custom 5-tier tooltip frames render accurately across container slots, Creative Search tabs, Recipe Book entries, and chat item hover events while never leaking onto plain UI button tooltips.

### Changed
- **Toolchain & Dependency Alignment:** Updated `gradle.properties` and `fabric.mod.json` expansion to target Minecraft `1.21.6` (`~1.21.6`), Fabric Loader `0.20.1`, Fabric API `0.128.2+1.21.6`, Gradle `9.2.0`, Fabric Loom `1.14.10`, and Java `21`.
- **1.21.6 Official Mojang Mappings 2D RenderPipeline & GUI Migrations:**
  - Migrated `QualityToolsClient` block render layer registration from `net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap` (`RenderType.cutout()`) to Fabric Rendering v1 `net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap.putBlock(..., ChunkSectionLayer.CUTOUT)`.
  - Migrated `ReforgingScreen` texture atlas rendering to `RenderPipelines.GUI_TEXTURED` and updated UI tooltips to `GuiGraphics#setTooltipForNextFrame` / `setComponentTooltipForNextFrame`.
  - Updated `GuiBridge` procedural 5-tier tooltip frame rendering and `TooltipRenderUtilMixin` (`TooltipRenderUtil#renderTooltipBackground`) to Minecraft `1.21.6`'s stratum-based `GuiGraphics#fill` and `GuiGraphics#fillGradient` signatures (without explicit `z` offsets).
  - Updated `AbstractContainerScreenTooltipMixin` and `ScreenTooltipMixin` to feed pending item context into `GuiBridge` during deferred tooltip scheduling and clear pending state before and after every screen render pass.
- **Anti-Conflict Mixin & Environment Hardening:** Verified 100% Mixin compliance across all 13 common Mixins and 5 client Mixins against `1.21.6` bytecode with zero `@Overwrite`, zero `@Redirect`, full `quality_tools_vanilla_plus$` `@Unique` member isolation, strict client/server source set separation (`loom.splitEnvironmentSourceSets()`), untouched pure-Java `core/`, and 46/46 `en_us.json` and `vi_vn.json` localization parity.

### Fixed
- **Opaque ARGB Container Labels for 1.21.6 `GuiGraphics#drawString`:** Updated `ReforgingScreen` title and player inventory label colors to explicit opaque ARGB (`0xFF404040` in Light Mode, `0xFFE4E4EC` in Dark Mode) so labels remain visible under Minecraft `1.21.6`'s `ARGB.alpha(color) == 0` early-return behavior.
- **Zero-Warning Build & Dual Runtime Verification:** Confirmed zero compiler `-Xlint` warnings, zero Gradle `9.2.0` deprecation warnings (`--warning-mode=all`), clean client main-menu startup with strict Mixin verification (`runClient -Dmixin.debug.verify=true`), and clean Dedicated Server startup and shutdown (`runServer`).

### Removed
- Removed deprecated `1.21.5` `RenderType::guiTextured`, `BlockRenderLayerMap.INSTANCE`, `z`-parameterized `GuiGraphics` 2D fill calls, and `1.21.5`-pinned dependency constraints.
