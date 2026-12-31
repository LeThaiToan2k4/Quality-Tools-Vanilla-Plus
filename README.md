<div align="center">

<img src="docs/banner.png" alt="Quality Tools Vanilla+ Banner" width="100%" />

# Quality Tools Vanilla+

**A balanced Vanilla+ Fabric mod that adds 5 equipment quality tiers, custom themed tooltips, a Reforging Station, and a 3-piece Legendary armor set bonus with zero extra dependencies.**

[English](#english) | [Tiếng Việt](#tieng-viet)

<br />

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.6-1E293B?style=for-the-badge&labelColor=0F172A)
![Mod Loader](https://img.shields.io/badge/Fabric%20Loader-0.20.1-7C3AED?style=for-the-badge&labelColor=0F172A)
![Fabric API](https://img.shields.io/badge/Fabric%20API-0.128.2%2B1.21.6-7C3AED?style=for-the-badge&labelColor=0F172A)
![Java](https://img.shields.io/badge/Java-21-D97706?style=for-the-badge&labelColor=0F172A)

![Language](https://img.shields.io/badge/Language-Java-1E293B?style=for-the-badge&labelColor=0F172A)
![Build Tool](https://img.shields.io/badge/Build-Gradle%20%7C%20Fabric%20Loom%201.14-1E293B?style=for-the-badge&labelColor=0F172A)
![Mappings](https://img.shields.io/badge/Mappings-Mojang%20Official-1E293B?style=for-the-badge&labelColor=0F172A)
[![License](https://img.shields.io/badge/License-GPL--3.0--only-334155?style=for-the-badge&labelColor=0F172A)](LICENSE)

[![CurseForge Projects](https://img.shields.io/badge/CurseForge-Author%20Projects-D97706?style=for-the-badge&labelColor=0F172A)](https://www.curseforge.com/members/lethaitoan2k4/projects)
[![Ko-fi](https://img.shields.io/badge/Ko--fi-Support%20Author-7C3AED?style=for-the-badge&labelColor=0F172A)](https://ko-fi.com/thaistoanf)

</div>

---

<a id="english"></a>

## English

### 1. Overview & Philosophy

**Quality Tools Vanilla+** brings a compact, meaningful equipment quality progression to Minecraft `1.21.6` without turning the game into an overpowered RPG spreadsheet. Crafted tools, weapons, armor, elytra, shields, bows, tridents, and looted dungeon gear naturally roll a quality tier with tuned, authentic Vanilla+ modifiers.

- **Vanilla+ Balance:** Modifiers stay intentionally restrained (`+5%` to `+15%` combat/utility gains, `+10%` to `+30%` durability, or modest reach and armor bonuses) so vanilla enchanting, Netherite upgrades, and combat pacing remain intact.
- **Zero-Config Plug-and-Play:** No JSON config files to manage and no external library dependencies beyond Fabric API. Drop the mod into `mods/` and play.
- **Clean Immersion:** No clutter lines like `Quality: Epic` and no visible pity bars or roll counters in the interface. Quality is communicated directly through tier-colored names and themed tooltip frames.

---

### 2. Key Information & Features

#### Five Quality Tiers

| Tier | Color Hex | Stat Modifiers | Visual Frame & Naming |
|---|---|---|---|
| **Poor** | `#9E9E9E` | `2` distinct negative stats | Weathered cracked iron frame with cobwebs; `Poor <Item>` |
| **Common** | `#FFFFFF` | `0` modifiers (Vanilla baseline) | Ancient beveled slate frame with corner rivets; standard Vanilla name |
| **Uncommon** | `#55FF55` | `1` random positive stat | Mossy emerald rune frame; `Uncommon <Item>` |
| **Epic** | `#C084FC` | `2` distinct random positive stats | Luminous amethyst crystal frame; `Epic <Item>` |
| **Legendary** | `#FFAA00` | `3` fixed optimal stats | Embossed ancient gold filigree frame; `Legendary <Item>` |

#### Supported Equipment & Compatibility
- **13 Supported Equipment Categories:** Swords, Maces, Tridents, Tools (Pickaxes, Axes, Shovels, Hoes, Shears), Ranged (Bows, Crossbows), Shields, Helmets, Chestplates, Leggings, Boots, Elytra, Fishing Rods, and Utility (Flint and Steel, Brush).
- **Modded Equipment Support:** Modded tools, weapons, bows, crossbows, fishing rods, and wearable armor automatically classify into the closest category via vanilla item tags, interfaces, and default attack/durability components. Non-equipment items (blocks, food, materials, animal armor) are left completely untouched.
- **Custom 5-Tier Tooltips:** Themed tooltip backgrounds and borders render exclusively for supported equipment, never on UI buttons or regular items.
- **Dynamic Tier Naming & Anvil Color Retention:** Non-`Common` gear displays a localized tier prefix (`Poor`, `Uncommon`, `Epic`, `Legendary`) and tier color in tooltips, chat hover names, and the hotbar overlay. Renaming an item on an Anvil preserves its italic custom name without baking a tier prefix into the item name, while dynamically recoloring the custom name to match its current tier.
- **Hidden Fair Pity Progression:** Reforging uses a hidden internal pity counter (`0` to `64` rolls). Early rolls start at a `0.05%` Legendary chance, gradually climb through mid/late brackets (`0.45%`, `1.40%`), ramp by `+3.00%` per roll from roll `51` onward (`3.00%` up to `39.00%` at roll `63`), and guarantee `Legendary` on roll `64`.

---

### 3. How to Use

#### Crafting the Reforging Station

Craft the **Reforging Station** on a Crafting Table using `1x Anvil`, `2x Stone Slab`, `1x Crafting Table`, and `2x Obsidian`:

| Left | Center | Right |
|---|---|---|
| *(empty)* | Anvil | *(empty)* |
| Stone Slab | Crafting Table | Stone Slab |
| Obsidian | *(empty)* | Obsidian |

#### Reforging Rules & Controls
- **Inputs:** Place `1x` supported gear (left slot), `1x` matching repair material (middle slot), and `1x Amethyst Shard` (right slot).
- **Cost & Requirements:** Costs `0 XP`. Equipment must be at **100% durability** and cannot already be `Legendary`.
- **Material Overrides:**
  - Netherite gear: `Netherite Scrap`
  - Wood tools/swords & Shields: any `#minecraft:planks`
  - Stone tools/swords: any `#minecraft:stone_tool_materials`
  - Leather armor: `Leather`
  - Chainmail/Iron gear, Shears, Flint and Steel: `Iron Ingot`
  - Gold gear: `Gold Ingot`
  - Diamond gear: `Diamond`
  - Turtle Helmet: `Turtle Scute`
  - Elytra: `Phantom Membrane`
  - Mace: `Breeze Rod`
  - Trident: `Prismarine Shard`
  - Bow, Crossbow, Fishing Rod: `String`
  - Brush: `Copper Ingot`
  - Modded gear: falls back to the item's native repair ingredient.
- **Controls & UI:**
  - **Left-Click** the Reforge button or press **`Enter`** (or Numpad `Enter`) to reforge in place.
  - Hovering the Reforge button displays a **live preview tooltip** showing the input cost, current item tier/name, and current quality modifiers (or the exact reason reforging is disabled).
  - Click the top-right **Theme Toggle** button to switch between **Light Mode** and **Dark Mode** (saved automatically).

#### Acquisition & Workstation Rules

| Source / Workstation | Quality Behavior |
|---|---|
| **Player Crafting (2x2 / 3x3)** | Rolls on pickup: `30%` Poor, `55%` Common, `13%` Uncommon, `2%` Epic, `0%` Legendary (`Crafter` blocks stay `Common`). |
| **2-Item Crafting Repair** | Preview stays hidden; rolls on pickup: `50%` Poor, `41%` Common, `8%` Uncommon, `1%` Epic, `0%` Legendary. |
| **Standard Chest Loot** | Dungeon/structure chests roll: `5%` Poor, `38%` Common, `35%` Uncommon, `22%` Epic, `0%` Legendary. |
| **High-Tier Chest Loot** | `End City Treasure` (all supported gear) and `Ancient City` (pickaxes only) roll: `5%` Poor, `33%` Common, `32%` Uncommon, `20%` Epic, `10%` Legendary. |
| **Villager Trades, Mob Drops, Fishing** | Always default to `Common` (never auto-rolled). |
| **Anvil** | Always preserves the left input's exact quality, stats, and hidden pity across repairs, enchanting, and renaming. |
| **Smithing Table** | Preserves Diamond gear's exact quality and pity when upgrading to Netherite, and recalculates durability/attributes onto Netherite's base stats. |
| **Grindstone** | Combining 2 items resets the output to `Common` (`0` pity); single-item disenchanting keeps existing quality untouched. |

> **Progression Note:** Newly crafted and 2-item crafting-repaired gear have low odds for higher tiers (`Epic` remains rarely obtainable, and `Legendary` can never be rolled through crafting or crafting repair). Use the **Reforging Station** as your primary way to pursue high tiers and `Legendary` equipment, alongside rare `Legendary` drops from high-tier loot chests (`End City Treasure` and `Ancient City` pickaxes).

---

### 4. Effects & Stat System

| Category | Poor (`2` penalties) | Uncommon (`1` bonus) | Epic (`2` bonuses) | Legendary (`3` fixed bonuses) |
|---|---|---|---|---|
| **Sword** | `-10%` Attack Dmg, `-8%` Attack Spd, `-0.25` Attack Reach, `-15%` Durability | `+5%` Attack Dmg, `+5%` Attack Spd, `+0.25` Attack Reach, `+10%` Durability | `+8%` Attack Dmg, `+8%` Attack Spd, `+0.35` Attack Reach, `+10%` Sweeping Dmg | `+10%` Attack Dmg, `+0.5` Attack Reach, `+15%` Sweeping Dmg |
| **Mace** | `-10%` Attack Dmg, `-8%` Attack Spd, `-0.25` Attack Reach, `-15%` Durability | `+5%` Attack Dmg, `+5%` Attack Spd, `+0.25` Attack Reach, `+15%` Durability | `+8%` Attack Dmg, `+8%` Attack Spd, `+0.35` Attack Reach, `+20%` Durability | `+10%` Attack Dmg, `+0.5` Attack Reach, `+30%` Durability |
| **Trident** | `-10%` Attack Dmg, `-10%` Thrown Dmg, `-0.25` Attack Reach, `-15%` Durability | `+5%` Attack Dmg, `+5%` Thrown Dmg, `+0.25` Attack Reach, `+15%` Durability | `+8%` Attack Dmg, `+8%` Thrown Dmg, `+0.35` Attack Reach, `+20%` Durability | `+10%` Attack Dmg, `+10%` Thrown Dmg, `+30%` Durability |
| **Tools** | `-10%` Mining Spd, `-0.25` Block Reach, `-15%` Durability | `+7%` Mining Spd, `+0.25` Block Reach, `+15%` Durability | `+11%` Mining Spd, `+0.35` Block Reach, `+20%` Durability | `+15%` Mining Spd, `+0.5` Block Reach, `+30%` Durability |
| **Bow & Crossbow** | `-10%` Arrow Dmg, `-10%` Draw Speed, `-15%` Durability | `+5%` Arrow Dmg, `+5%` Draw Speed, `+15%` Durability | `+8%` Arrow Dmg, `+8%` Draw Speed, `+20%` Durability | `+10%` Arrow Dmg, `+10%` Draw Speed, `+30%` Durability |
| **Shield** | `-0.5` Toughness, `+20%` Shield Disable, `-15%` Durability | `+0.5` Toughness, `-10%` Shield Disable, `+15%` Durability | `+0.75` Toughness, `-15%` Shield Disable, `+20%` Durability | `+1.0` Toughness, `-20%` Shield Disable, `+30%` Durability |
| **Armor (All 4 Slots)** | `-0.5` Armor, `-0.25` Toughness, `-15%` Durability | `+0.5` Armor, `+0.25` Toughness, `+15%` Durability | `+0.75` Armor, `+0.35` Toughness, `+20%` Durability | `+1.0` Armor, `+0.5` Toughness, `+30%` Durability |
| **Elytra** | `-15%` Durability, `-1.0` Armor, `-8%` Glide Speed | `+15%` Durability, `+1.0` Armor, `+5%` Glide Speed | `+20%` Durability, `+1.5` Armor, `+8%` Glide Speed | `+30%` Durability, `+2.0` Armor, `+10%` Glide Speed |
| **Fishing Rod** | `-1.0` Luck, `+15%` Bite Time, `-15%` Durability | `+0.5` Luck, `-7%` Bite Time, `+15%` Durability | `+1.0` Luck, `-11%` Bite Time, `+20%` Durability | `+1.5` Luck, `-15%` Bite Time, `+30%` Durability |
| **Utility** *(Flint & Steel, Brush)* | `-15%` Durability, `-0.25` Block Reach, `+15%` Burn Time | `+15%` Durability, `+0.25` Block Reach, `-10%` Burn Time | `+20%` Durability, `+0.35` Block Reach, `-15%` Burn Time | `+30%` Durability, `+0.5` Block Reach, `-20%` Burn Time |

#### Legendary 3-Piece Set Bonus (`[Set 3/3]`)
Equipping at least **3** `Legendary` pieces across Helmet, Chestplate/Elytra, Leggings, and Boots (mixing any armor materials or Elytra) activates each equipped Legendary piece's set bonus:

| Equipped Legendary Piece | Active `[Set 3/3]` Effect |
|---|---|
| **Helmet** | `+1.0` Oxygen Bonus |
| **Chestplate** | `+30%` Blast Knockback Resistance |
| **Leggings** | `-25%` Burn Time |
| **Boots** | `+10%` Move Speed |
| **Elytra** | `-20%` Wall-Impact Damage |

---

### 5. Installation

1. Install **Java 21** (`https://adoptium.net/`).
2. Install **Fabric Loader** `0.20.1` or newer for **Minecraft `1.21.6`** (`https://fabricmc.net/use/installer/`).
3. Download **Fabric API** `0.128.2+1.21.6` (or compatible `1.21.6` release) from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/fabric-api).
4. Place `fabric-api` and `QTVP-fabric-1.21.6-1.0.0.jar` into your `.minecraft/mods/` folder and launch Minecraft `1.21.6`.

---

### 6. Mod Architecture

Quality Tools Vanilla+ uses a strict 3-layer architecture with compile-time client/server isolation (`loom.splitEnvironmentSourceSets()`):

```text
src/
+-- main/java/vn/thaistoanf/qualitytools/
|   +-- core/      # Pure Java 21 domain logic (zero Minecraft/Fabric imports)
|   +-- bridge/    # 1.21.6 adapters for DataComponents, Attributes, Tags & Naming
|   +-- content/   # Blocks, Menus, LootFunctions, Server Event Handlers
|   +-- mixin/     # 13 targeted lifecycle, workstation & gameplay micro-mixins
+-- client/java/vn/thaistoanf/qualitytools/
    +-- client/         # ClientModInitializer & persisted Light/Dark UI preference
    +-- bridge/client/  # Client tooltip lines, Set [X/3] display & 5-tier frame renderer
    +-- content/client/ # ReforgingScreen (GUI, Enter shortcut, live preview tooltip)
    +-- mixin/client/   # 5 isolated 1.21.6 tooltip & hotbar display mixins
```

- **Pure Java `core/`:** `QualityTier`, `EquipmentCategory`, `StatType`, `StatPoolTable`, `DurabilityMath`, `PitySchedule`, and `QualityRoller` have zero Minecraft or Fabric dependencies, enabling instant unit-level verification and zero rewrites during Minecraft version upgrades.
- **Zero-`BlockEntity` Zero-TPS Station:** `ReforgingStationBlock` opens a stateless `ReforgingMenu` backed by `ContainerLevelAccess` and returns unconsumed items cleanly on close (`clearContainer`), adding zero ticking block entities or idle server load.
- **`DataComponentType` Persistence:** All quality data (`tier`, `stats`, `reforge_pity`, `schema_version`) is stored in `quality_tools_vanilla_plus:quality_data` with DFU `Codec` persistence and `StreamCodec` network sync, alongside native `DataComponents.MAX_DAMAGE` and slot-scoped `ItemAttributeModifiers`.
- **Multi-Version Porting Readiness:** Version-specific changes stay strictly isolated inside `bridge/`, `content/`, and `mixin/` (such as `1.21.6` 2D `RenderPipelines`, deferred `GuiGraphics` tooltips, `ChunkSectionLayer`, data-driven `BlocksAttacks`/`Weapon`/`Tool`/`TooltipDisplay` components, item model definitions, and `HoverEvent.ShowItem`), leaving `core/` untouched.

---

<a id="tieng-viet"></a>

## Tiếng Việt

### 1. Tổng quan & Triết lý thiết kế

**Quality Tools Vanilla+** mang hệ thống phẩm chất trang bị gọn nhẹ, cân bằng vào Minecraft `1.21.6` mà không biến trò chơi thành một hệ thống RPG quá tải chỉ số. Công cụ, vũ khí, giáp, cánh cứng, khiên, cung, đinh ba từ chế tạo hoặc rương kho báu sẽ nhận phẩm chất ngẫu nhiên với các chỉ số tinh chỉnh vừa vặn theo tinh thần Vanilla+.

- **Cân bằng chuẩn Vanilla+:** Các chỉ số tăng/giảm được giữ ở mức hợp lý (`+5%` đến `+15%` sức mạnh/tiện ích, `+10%` đến `+30%` độ bền, hoặc cộng nhẹ giáp/tầm đánh) để không phá vỡ nhịp chơi, hệ thống phù phép hay nâng cấp Netherite gốc.
- **Cắm là chạy, không cần cấu hình:** Không tệp cấu hình rườm rà và không phụ thuộc thư viện ngoài nào ngoài Fabric API. Chỉ cần bỏ vào thư mục `mods/` và chơi.
- **Trực quan, không rối mắt:** Không chèn dòng chữ thừa kiểu `Quality: Epic` hay thanh tiến độ/bộ đếm pity lên giao diện. Phẩm chất được thể hiện trực tiếp qua tên màu theo bậc và khung tooltip riêng biệt.

---

### 2. Thông tin chính & Tính năng

#### Năm bậc phẩm chất

| Phẩm chất | Mã màu | Số chỉ số | Khung tooltip & Hiển thị tên |
|---|---|---|---|
| **Poor** | `#9E9E9E` | `2` chỉ số âm khác nhau | Khung sắt rỉ nứt có mạng nhện; `Poor <Tên vật phẩm>` |
| **Common** | `#FFFFFF` | `0` chỉ số (chỉ số gốc Vanilla) | Khung đá phiến cổ với đinh tán góc; giữ nguyên tên gốc |
| **Uncommon** | `#55FF55` | `1` chỉ số dương ngẫu nhiên | Khung ngọc lục bảo phủ rêu và rune; `Uncommon <Tên vật phẩm>` |
| **Epic** | `#C084FC` | `2` chỉ số dương khác nhau | Khung thạch anh tím phát sáng; `Epic <Tên vật phẩm>` |
| **Legendary** | `#FFAA00` | `3` chỉ số cố định tối ưu | Khung vàng cổ chạm nổi hoa văn; `Legendary <Tên vật phẩm>` |

#### Trang bị hỗ trợ & Tương thích
- **13 nhóm trang bị:** Kiếm, Chùy (Mace), Đinh ba, Công cụ (Cuốc, Rìu, Xẻng, Cuốc đất, Kéo cắt), Vũ khí tầm xa (Cung, Nỏ), Khiên, Mũ giáp, Áo giáp, Quần giáp, Giày giáp, Cánh cứng (Elytra), Cần câu và Dụng cụ tiện ích (Bật lửa, Chổi quét).
- **Hỗ trợ trang bị từ mod khác:** Công cụ, vũ khí, cung/nỏ, cần câu và giáp từ các mod khác tự động được phân loại thông qua tag vật phẩm, giao diện trang bị và thuộc tính sát thương/độ bền mặc định. Vật phẩm không phải trang bị (khối, thức ăn, nguyên liệu, giáp thú) hoàn toàn không bị ảnh hưởng.
- **Khung Tooltip 5 bậc thiết kế riêng:** Nền và viền tooltip theo chủ đề chỉ hiển thị trên trang bị được hỗ trợ, không ảnh hưởng tới nút giao diện hay vật phẩm thường.
- **Tên theo phẩm chất & Giữ màu tên tùy chỉnh từ Đe:** Trang bị khác `Common` tự động gắn tiền tố (`Poor`, `Uncommon`, `Epic`, `Legendary`) và màu tương ứng trên tooltip, tin nhắn chat và thanh hotbar. Khi đổi tên bằng Đe (Anvil), trang bị vẫn giữ tên tùy chỉnh in nghiêng mà không bị dính tiền tố vào dữ liệu tên, đồng thời tự động đổi màu theo phẩm chất hiện tại.
- **Cơ chế bảo hiểm ẩn (Hidden Pity):** Hệ thống rèn lại tích lũy bộ đếm ẩn từ `0` đến `64` lần. Tỷ lệ `Legendary` khởi đầu ở `0.05%`, tăng dần qua các mốc (`0.45%`, `1.40%`), tăng `+3.00%` mỗi lượt từ lần thứ `51` (`3.00%` đến `39.00%` ở lần `63`) và chắc chắn đạt `Legendary` ở lần thứ `64`.

---

### 3. Hướng dẫn sử dụng

#### Công thức chế tạo Bàn Rèn Lại (Reforging Station)

Chế tạo **Bàn Rèn Lại** trên Bàn Chế Tạo bằng `1x Đe (Anvil)`, `2x Phiến đá (Stone Slab)`, `1x Bàn chế tạo (Crafting Table)` và `2x Hắc diện thạch (Obsidian)`:

| Trái | Giữa | Phải |
|---|---|---|
| *(trống)* | Đe | *(trống)* |
| Phiến đá | Bàn chế tạo | Phiến đá |
| Hắc diện thạch | *(trống)* | Hắc diện thạch |

#### Quy tắc rèn lại & Điều khiển
- **Nguyên liệu đầu vào:** Đặt `1x` trang bị hợp lệ (ô trái), `1x` nguyên liệu sửa chữa tương ứng (ô giữa) và `1x Mảnh Thạch Anh Tím (Amethyst Shard)` (ô phải).
- **Chi phí & Điều kiện:** Không tốn kinh nghiệm (`0 XP`). Trang bị phải còn **100% độ bền** và chưa đạt bậc `Legendary`.
- **Bảng quy đổi nguyên liệu rèn:**
  - Trang bị Netherite: `Mảnh Netherite (Netherite Scrap)`
  - Đồ gỗ & Khiên: bất kỳ `#minecraft:planks` (ván gỗ)
  - Đồ đá: bất kỳ `#minecraft:stone_tool_materials`
  - Giáp da: `Da (Leather)`
  - Giáp xích, đồ sắt, Kéo cắt, Bật lửa: `Thỏi Sắt (Iron Ingot)`
  - Đồ vàng: `Thỏi Vàng (Gold Ingot)`
  - Đồ kim cương: `Kim Cương (Diamond)`
  - Mũ rùa: `Vảy Rùa (Turtle Scute)`
  - Cánh cứng (Elytra): `Màng Phantom (Phantom Membrane)`
  - Chùy (Mace): `Thanh Gió (Breeze Rod)`
  - Đinh ba: `Mảnh Lăng Kính (Prismarine Shard)`
  - Cung, Nỏ, Cần câu: `Sợi Chỉ (String)`
  - Chổi quét: `Thỏi Đồng (Copper Ingot)`
  - Trang bị mod khác: tự dùng nguyên liệu sửa chữa gốc của vật phẩm đó.
- **Điều khiển & Giao diện:**
  - **Chuột trái** vào nút Rèn lại hoặc nhấn phím **`Enter`** (hoặc `Enter` bàn phím số) để rèn trực tiếp tại chỗ.
  - Rê chuột vào nút Rèn lại để xem **tooltip xem trước trực tiếp** gồm chi phí tiêu hao, tên phẩm chất hiện tại và các chỉ số đang có (hoặc lý do chưa thể rèn).
  - Nhấn nút **Chuyển giao diện** ở góc trên bên phải để đổi giữa **Chế độ Sáng (Light)** và **Chế độ Tối (Dark)** (tự động lưu).

#### Nguồn rơi phẩm chất & Tương tác bàn chức năng

| Nguồn / Bàn chức năng | Quy tắc xử lý phẩm chất |
|---|---|
| **Chế tạo thủ công (2x2 / 3x3)** | Random khi lấy ra: `30%` Poor, `55%` Common, `13%` Uncommon, `2%` Epic, `0%` Legendary (máy `Crafter` luôn ra `Common`). |
| **Ghép sửa 2 món ở bàn chế tạo** | Ẩn xem trước; random khi lấy ra: `50%` Poor, `41%` Common, `8%` Uncommon, `1%` Epic, `0%` Legendary. |
| **Rương kho báu thường** | Rương công trình/hầm ngục: `5%` Poor, `38%` Common, `35%` Uncommon, `22%` Epic, `0%` Legendary. |
| **Rương kho báu cao cấp** | `End City Treasure` (mọi trang bị) và `Ancient City` (chỉ Cuốc): `5%` Poor, `33%` Common, `32%` Uncommon, `20%` Epic, `10%` Legendary. |
| **Giao dịch dân làng, rơi từ quái, câu cá** | Luôn mặc định `Common` (không tự roll). |
| **Đe (Anvil)** | Giữ nguyên toàn bộ phẩm chất, chỉ số và bộ đếm pity của món bên trái khi sửa, ép sách hoặc đổi tên. |
| **Bàn Rèn (Smithing Table)** | Giữ nguyên phẩm chất và pity của đồ Kim Cương khi nâng lên Netherite, đồng thời tính lại độ bền và chỉ số theo nền Netherite mới. |
| **Đá Mài (Grindstone)** | Ghép 2 món sẽ đặt lại về `Common` (`0` pity); tách phù phép 1 món giữ nguyên phẩm chất hiện có. |

> **Lưu ý tiến trình:** Trang bị mới chế tạo hoặc ghép sửa 2 món có tỷ lệ ra bậc cao thấp (vẫn có cơ hội hiếm ra `Epic`, không bao giờ ra `Legendary`). Hãy dùng **Bàn Rèn Lại (Reforging Station)** làm con đường chính để nâng lên phẩm chất cao và `Legendary`, bên cạnh tỷ lệ rơi hiếm từ rương kho báu cao cấp (`End City Treasure` và Cuốc ở `Ancient City`).

---

### 4. Hiệu ứng & Hệ thống chỉ số

| Nhóm trang bị | Poor (`2` chỉ số âm) | Uncommon (`1` chỉ số dương) | Epic (`2` chỉ số dương) | Legendary (`3` chỉ số cố định) |
|---|---|---|---|---|
| **Kiếm** | `-10%` Sát thương, `-8%` Tốc độ đánh, `-0.25` Tầm đánh, `-15%` Độ bền | `+5%` Sát thương, `+5%` Tốc độ đánh, `+0.25` Tầm đánh, `+10%` Độ bền | `+8%` Sát thương, `+8%` Tốc độ đánh, `+0.35` Tầm đánh, `+10%` Sát thương quét | `+10%` Sát thương, `+0.5` Tầm đánh, `+15%` Sát thương quét |
| **Chùy (Mace)** | `-10%` Sát thương, `-8%` Tốc độ đánh, `-0.25` Tầm đánh, `-15%` Độ bền | `+5%` Sát thương, `+5%` Tốc độ đánh, `+0.25` Tầm đánh, `+15%` Độ bền | `+8%` Sát thương, `+8%` Tốc độ đánh, `+0.35` Tầm đánh, `+20%` Độ bền | `+10%` Sát thương, `+0.5` Tầm đánh, `+30%` Độ bền |
| **Đinh ba** | `-10%` Sát thương cận chiến, `-10%` Sát thương ném, `-0.25` Tầm đánh, `-15%` Độ bền | `+5%` Sát thương cận chiến, `+5%` Sát thương ném, `+0.25` Tầm đánh, `+15%` Độ bền | `+8%` Sát thương cận chiến, `+8%` Sát thương ném, `+0.35` Tầm đánh, `+20%` Độ bền | `+10%` Sát thương cận chiến, `+10%` Sát thương ném, `+30%` Độ bền |
| **Công cụ** | `-10%` Tốc độ đào, `-0.25` Tầm với khối, `-15%` Độ bền | `+7%` Tốc độ đào, `+0.25` Tầm với khối, `+15%` Độ bền | `+11%` Tốc độ đào, `+0.35` Tầm với khối, `+20%` Độ bền | `+15%` Tốc độ đào, `+0.5` Tầm với khối, `+30%` Độ bền |
| **Cung & Nỏ** | `-10%` Sát thương tên, `-10%` Tốc độ kéo cung, `-15%` Độ bền | `+5%` Sát thương tên, `+5%` Tốc độ kéo cung, `+15%` Độ bền | `+8%` Sát thương tên, `+8%` Tốc độ kéo cung, `+20%` Độ bền | `+10%` Sát thương tên, `+10%` Tốc độ kéo cung, `+30%` Độ bền |
| **Khiên** | `-0.5` Độ cứng giáp, `+20%` Khóa khiên, `-15%` Độ bền | `+0.5` Độ cứng giáp, `-10%` Khóa khiên, `+15%` Độ bền | `+0.75` Độ cứng giáp, `-15%` Khóa khiên, `+20%` Độ bền | `+1.0` Độ cứng giáp, `-20%` Khóa khiên, `+30%` Độ bền |
| **Giáp (4 món)** | `-0.5` Giáp, `-0.25` Độ cứng giáp, `-15%` Độ bền | `+0.5` Giáp, `+0.25` Độ cứng giáp, `+15%` Độ bền | `+0.75` Giáp, `+0.35` Độ cứng giáp, `+20%` Độ bền | `+1.0` Giáp, `+0.5` Độ cứng giáp, `+30%` Độ bền |
| **Cánh cứng (Elytra)** | `-15%` Độ bền, `-1.0` Giáp, `-8%` Tốc độ lượn | `+15%` Độ bền, `+1.0` Giáp, `+5%` Tốc độ lượn | `+20%` Độ bền, `+1.5` Giáp, `+8%` Tốc độ lượn | `+30%` Độ bền, `+2.0` Giáp, `+10%` Tốc độ lượn |
| **Cần câu** | `-1.0` May mắn, `+15%` Thời gian cắn câu, `-15%` Độ bền | `+0.5` May mắn, `-7%` Thời gian cắn câu, `+15%` Độ bền | `+1.0` May mắn, `-11%` Thời gian cắn câu, `+20%` Độ bền | `+1.5` May mắn, `-15%` Thời gian cắn câu, `+30%` Độ bền |
| **Tiện ích** *(Bật lửa, Chổi)* | `-15%` Độ bền, `-0.25` Tầm với khối, `+15%` Thời gian cháy | `+15%` Độ bền, `+0.25` Tầm với khối, `-10%` Thời gian cháy | `+20%` Độ bền, `+0.35` Tầm với khối, `-15%` Thời gian cháy | `+30%` Độ bền, `+0.5` Tầm với khối, `-20%` Thời gian cháy |

#### Hiệu ứng Bộ Huyền Thoại 3 Món (`[Bộ 3/3]`)
Trang bị tối thiểu **3** món `Legendary` trên 4 ô mặc (Mũ, Áo giáp/Cánh cứng, Quần, Giày - có thể phối hợp tự do mọi chất liệu) sẽ kích hoạt hiệu ứng bộ tương ứng của từng món đang mặc:

| Món Legendary đang mặc | Hiệu ứng khi đủ `[Bộ 3/3]` |
|---|---|
| **Mũ giáp** | `+1.0` Dưỡng khí |
| **Áo giáp** | `+30%` Kháng đẩy lùi nổ |
| **Quần giáp** | `-25%` Thời gian cháy |
| **Giày giáp** | `+10%` Tốc độ chạy |
| **Cánh cứng (Elytra)** | `-20%` Sát thương va chạm |

---

### 5. Cài đặt

1. Cài đặt **Java 21** (`https://adoptium.net/`).
2. Cài đặt **Fabric Loader** phiên bản `0.20.1` trở lên cho **Minecraft `1.21.6`** (`https://fabricmc.net/use/installer/`).
3. Tải **Fabric API** `0.128.2+1.21.6` (hoặc bản tương thích `1.21.6`) từ [CurseForge](https://www.curseforge.com/minecraft/mc-mods/fabric-api).
4. Đặt cả `fabric-api` và tệp `QTVP-fabric-1.21.6-1.0.0.jar` vào thư mục `.minecraft/mods/` rồi khởi động Minecraft `1.21.6`.

---

### 6. Kiến trúc Mod

Quality Tools Vanilla+ áp dụng kiến trúc 3 tầng tách biệt rạch ròi giữa máy khách và máy chủ ngay ở lúc biên dịch (`loom.splitEnvironmentSourceSets()`):

```text
src/
+-- main/java/vn/thaistoanf/qualitytools/
|   +-- core/      # Logic Java 21 thuần túy (0 import Minecraft/Fabric)
|   +-- bridge/    # Lớp chuyển đổi 1.21.6 cho DataComponent, Attribute, Tag & Tên
|   +-- content/   # Khối, Menu, LootFunction, xử lý sự kiện phía server
|   +-- mixin/     # 13 micro-mixin cho vòng đời vật phẩm, bàn chế tạo & cơ chế chơi
+-- client/java/vn/thaistoanf/qualitytools/
    +-- client/         # ClientModInitializer & lưu tùy chọn Light/Dark UI
    +-- bridge/client/  # Dòng tooltip, hiển thị [Set X/3] & vẽ khung 5 bậc
    +-- content/client/ # ReforgingScreen (GUI, phím Enter, tooltip xem trước)
    +-- mixin/client/   # 5 mixin tooltip và tên vật phẩm trên hotbar (1.21.6)
```

- **Tầng `core/` Java thuần túy:** `QualityTier`, `EquipmentCategory`, `StatType`, `StatPoolTable`, `DurabilityMath`, `PitySchedule` và `QualityRoller` không phụ thuộc bất kỳ thư viện Minecraft hay Fabric nào, giúp kiểm thử nhanh và nâng cấp phiên bản gọn nhẹ.
- **Không `BlockEntity`, không tốn TPS:** `ReforgingStationBlock` dùng `ReforgingMenu` phi trạng thái thông qua `ContainerLevelAccess` và hoàn trả vật phẩm qua `clearContainer` khi đóng giao diện, không tạo tick ngầm trên máy chủ.
- **Lưu trữ bằng `DataComponentType`:** Dữ liệu phẩm chất (`tier`, `stats`, `reforge_pity`, `schema_version`) được lưu trong `quality_tools_vanilla_plus:quality_data` thông qua DFU `Codec` và đồng bộ mạng qua `StreamCodec`, kết hợp `DataComponents.MAX_DAMAGE` và `ItemAttributeModifiers` theo đúng slot.
- **Sẵn sàng nâng cấp đa phiên bản:** Mọi thay đổi theo phiên bản Minecraft được cô lập hoàn toàn trong `bridge/`, `content/` và `mixin/` (như hệ thống `RenderPipelines` 2D và deferred tooltip trên `GuiGraphics` của `1.21.6`, `ChunkSectionLayer`, component `BlocksAttacks`/`Weapon`/`Tool`/`TooltipDisplay`, định nghĩa item model và `HoverEvent.ShowItem`), giữ nguyên hoàn toàn tầng `core/`.
