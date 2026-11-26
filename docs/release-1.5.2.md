# 1.5.2 发布材料

> 状态：**已构建、打 tag 并推送；CurseForge / Modrinth 上传待所有者操作。**
> 版本号：`1.5.2`；两条线同版本、同功能（`v1.5.2` / `v1.5.2-1.20.1`）。
> **性质：内能机器修复 + 液体燃料**——燃料容器不再复制、空容器留在燃料槽由自动输出清走、
> 燃料槽接受任意「桶能当燃料烧」的液体容器，配置界面文字改白。
> 上一版：1.5.1（2026-11-20，矿物开关 + 游戏内配置界面）。

## 产物

| 线 | 加载器 | jar | 大小 | sha256 |
|---|---|---|---|---:|
| `main` | NeoForge 21.1.x / MC 1.21.1 | `build/libs/exnihilosatellitium-1.21.1-1.5.2.jar` | 1002976 B | `38b80616d5d631388ae4b03d73deae228a1ea08f8aba66e8ff49045d90b76944` |
| `1.20.1-forge` | Forge 47.4.x / MC 1.20.1 | `build/libs/exnihilosatellitium-1.20.1-1.5.2.jar` | 1109184 B | `f2fa26960c4496ae0a4b0ca0f5a4d0416e974c4b3bee0dc36a6b4451b5acbddb` |

jar 的 `META-INF/*.toml` 里 `version="1.5.2"`，包含本版新增的
`platform/machine/MachineHooks`（`fluidFuelTicksPerBucket` / `drainFuelFluid`）与
`MachineBlockEntity#isFuelItem` / `pushSpentContainer`；sha256 取自本次最终构建，
重建会写入新的时间戳，sha 不会相同。

## 本版内容（相对 1.5.1）

- **修复：1 个熔岩桶退回 2 个空桶**（玩家反馈，1.21.1）。旧代码把
  `getCraftingRemainingItem()` 交给 `Container#addItem` 后仍检查传入的栈，而 `addItem` 是
  **复制**进槽、不动入参并返回余量，于是又 `popResource` 了一份；空桶留在燃料槽还会被
  `relocateInvalidSlotItems` 当“放错物品”再弹一次。两线同一段 `loadFuel()`，一起修。
- **空容器留在燃料槽**（与熔炉一致）；`canPlaceInSlot(FUEL_SLOT)` 接受空容器，不再被安全网弹出。
- **自动输出会清空燃料槽里的空容器**：`pushSpentContainer()` 把空桶 / 空储罐推进启用的面，
  免得一个空桶把燃料槽永久占住；**有燃烧值的燃料（煤炭、木板、熔岩桶）绝不弹出**。
  只有「燃料槽里还剩另一份燃料、容器放不下」时才退到输出缓存，且只掉真正没放下的余量。
- **新：液体燃料，无逐模组适配**：`MachineHooks.fluidFuelTicksPerBucket()` 拿液体的**桶物品**
  去问原版「这个桶能不能烧」，能烧就按 `桶燃烧时间 × 液体量 / 1000` 折算；`drainFuelFluid()`
  一次抽 1000 mB，容器留在燃料槽，这次烧完再抽下一桶，抽空后由自动输出推出。
  任何把液体桶注册进燃料表的模组自动适用；没有桶物品的液体（气体等）不算燃料。
- **修复：自动输出配置界面文字看不清**：深绿 / 深灰文字压在浅灰按钮上读不出来，改为**纯白**；
  开关状态改用**绿色描边**表示（主开关与每个面一致）。
- **文档**：`CHANGELOG.md`、`docs/status.md`（两线）。

## 验证

- 两线 `./gradlew build` 通过；jar 内 `version="1.5.2"`。
- `check-textures.py`：主线 308 模型 / 116 blockstate / 191 纹理；1.20.1 316 / 116 / 214。
- `check-core-imports.py`：主线 0 known leak；1.20.1 仍是原有 1 个（`MachineBlockEntity` 的能力引用）。
- `check-data-paths.py`：主线 298 recipes / 75 loot / 76 tags。
- `check-branch-sync.py`：48 条已知差异（本版未改表）。
- `check-wiki.py`：8 页 / 8 译文 / 91 链接 / 74 JSON / 8 nav。
- 1.21.1 / 1.20.1 开发服 RCON（内能锤 + 铁锤 + 1 圆石 + 燃料）：
  - 修复前（1.20.1 旧代码）1 熔岩桶 → 机器上方掉 **2 个** `minecraft:bucket`；
  - 关自动输出 → 燃料槽留 1 个空桶、无掉落；开自动输出 → 空桶进下方箱子、燃料槽清空；
  - 8 个煤炭烧掉 1 个仍剩 7 个留在燃料槽（不被弹出）；空瓷桶同样被推出；
  - 液体燃料：1.21.1 **Mekanism 基础流体储罐 + 1000 mB 熔岩** → `BurnHalfTotal 40000`
    （20000 tick，与熔岩桶一致），抽空的储罐被自动输出推出；1.21.1 空 Mek 储罐按空容器推出；
    1.20.1 瓷桶装 1000 mB 熔岩同样 20000 tick 后空桶被推出；
  - 装满水的桶按“放错物品”安全网弹到机器上方（原有行为）。
- **未目视**：自动输出配置抽屉的白色文字 / 绿色描边、Mek 熔岩储罐在客户端里的实际燃烧与 UI
  （服务端逻辑已验证）。

## 商店更新日志（可直接粘贴）

**中文**

> **1.5.2 — 内能机器燃料修复与液体燃料（1.21.1 / 1.20.1 同版本）**
>
> - 修复：内能自动锤 / 自动筛烧 1 个熔岩桶会退回 2 个空桶（复制）。现在空容器留在燃料槽，
>   和熔炉一致；开了自动输出时，空桶 / 空储罐会被推进相邻容器，燃料槽不会一直被占着。
> - 煤炭、木炭、木板这类燃料**不会被自动输出弹走**。
> - 新增：燃料槽接受「装着可当原版燃料的液体」的容器，例如 **Mekanism 流体储罐装满熔岩**，
>   不需要为每个模组单独适配；1000 mB 熔岩 = 和熔岩桶一样的 20 秒燃烧时间。
> - 修复：自动输出配置界面的按钮文字改成白色、开启状态用绿色描边，之前灰字在灰底上看不清。

**English**

> **1.5.2 — fuel machine fixes and fluid fuel (1.21.1 / 1.20.1, same version)**
>
> - Fixed: burning one lava bucket in a fuel machine returned two empty buckets. The empty container
>   now stays in the fuel slot like in a furnace; with auto output on it is pushed into the neighbouring
>   inventory so a spent bucket never blocks refuelling.
> - Coal, charcoal, planks and other fuels are **never** ejected by auto output.
> - New: the fuel slot accepts containers holding a fluid that counts as furnace fuel — e.g. a
>   **Mekanism fluid tank full of lava** — with no per-mod adapter. 1000 mB of lava burns exactly like
>   a lava bucket (20 seconds).
> - Fixed: the auto-output configuration screen used dark grey text on a light grey button; labels are
>   now white and the enabled state is shown by a green outline.

## 发布前检查

- [x] 两条线 `mod_version=1.5.2`
- [x] `CHANGELOG.md` 的 1.5.2 节（中英双语）
- [x] README 下载表版本号
- [x] 主线 `build` + 纹理 / core / data / wiki / branch-sync 守卫；1.20.1 `build` + 纹理 / core 守卫
- [x] tag `v1.5.2` / `v1.5.2-1.20.1`（已推送）
- [ ] CurseForge / Modrinth 上传（所有者）
