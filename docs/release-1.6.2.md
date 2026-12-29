# 1.6.2 发布材料

> 状态：**已构建、打 tag 并推送；GitHub Release 资产上传待代理；CurseForge / Modrinth 上传待所有者操作。**
> 版本号：`1.6.2`；两条线同版本、同功能（`v1.6.2` / `v1.6.2-1.20.1`）。
> **性质：坩埚联动热源**——兑现评论区承诺，加入 Create / Mekanism / 龙之进化 / BambooMod 热源。
> 上一版：1.6.1（2026-12-29，专用服客户端锤表回退热修）。

## 产物

| 线 | 加载器 | jar | 大小 | sha256 |
|---|---|---|---|---:|
| `main` | NeoForge 21.1.x / MC 1.21.1 | `build/libs/exnihilosatellitium-1.21.1-1.6.2.jar` | 1144717 B | `94d8973d6731d20bc0de820289b8e27b04b1caa26bd437aa7a43ef13e60f205c` |
| `1.20.1-forge` | Forge 47.4.x / MC 1.20.1 | `build/libs/exnihilosatellitium-1.20.1-1.6.2.jar` | 1257434 B | `b8a8fd7cabddab31aec6b9a48cdcd605a2a36e5407503fe26dde189ac22a64ee` |

jar 的 `META-INF/*.toml` 里 `version="1.6.2"`；sha256 取自本次最终构建，
重建会写入新的时间戳，sha 不会相同。

## 本版内容（相对 1.6.1）

- **坩埚新增联动热源**（两条线同步；每个文件根级 `"mod"` 门控，未装对应模组自动跳过）：

  | 热源 | 方块 / 状态 | 速度 (mB/t) |
  |---|---|---:|
  | Create 烈焰人燃烧室 | `create:blaze_burner`：`blaze=smouldering / fading / kindled / seething` | 0.2 / 0.25 / 0.35 / 0.5 |
  | Mekanism 固体燃料加热器 | `mekanism:fuelwood_heater[active=true]` | 0.3 |
  | Mekanism 电阻型加热器 | `mekanism:resistive_heater[active=true]` | 0.4 |
  | 龙之进化觉醒龙块 | `draconicevolution:awakened_draconium_block` | 0.5 |
  | BambooMod 篝火（仅 1.20.1 实际有该模组） | `bamboomod:kagaribi` | 0.25 |

- **数值梯度**：原版基线 0.1（火把）→ 0.15（熔炉 / 高炉 / 烟熏炉）→ 0.2（熔岩）→
  0.25（篝火）→ 0.3（火）→ 0.35（灵魂篝火）→ 0.4（灵魂火）。联动热源按同一梯度落位：
  竹篝火 = 篝火档 0.25；固体燃料加热器 = 火档 0.3；电阻加热器 = 灵魂火档 0.4；
  Create 按 `smouldering / fading / kindled / seething` 对应 0.2 / 0.25 / 0.35 / 0.5；
  觉醒龙块封顶 0.5。热源表基线 9 条，联动全开 17 条。
- **文档**：`docs/data-format.md`、`DESIGN.md`、`status.md`、`parity.md`、两线 `CHANGELOG.md`。

## 验证

- 两线 `./gradlew build --offline`；主线纹理 314/119/197、core 0 leak、data 301/78/76、branch-sync 34 known；
  1.20.1 纹理 322/119/220、core 1 known；`table-sizes.py` 热源基线 9，全开 17。
- 主线 dev 服（Mekanism 在场）RCON：`dump crucible_heat` 共 11 条（9 基线 +
  `fuelwood_heater[active=true]` 0.3 / `resistive_heater[active=true]` 0.4）；
  `fuelwood_heater[active=true]` 下坩埚 `SolidVolume` 250 → 241.6，`active=false` 保持 250 不融化。
- **未验**：Create / 龙之进化 / BambooMod 热源的实装开服验证；1.20.1 开服实测。

## 商店更新日志（可直接粘贴）

**中文**

> **1.6.2 — 坩埚联动热源（1.21.1 / 1.20.1 同版本）**
>
> 坩埚现在可以使用以下联动模组方块作为正下方热源：
>
> - **Create 烈焰人燃烧室**：按火焰状态提供 0.2 / 0.25 / 0.35 / 0.5 mB/t（点燃 0.35，烈焰蛋糕 0.5）。
> - **Mekanism 固体燃料加热器**（运行中 0.3）、**电阻型加热器**（运行中 0.4）。
> - **龙之进化 觉醒龙块**：0.5 mB/t。
> - **BambooMod 篝火**（1.20.1）：0.25 mB/t。
>
> 未安装对应模组时自动跳过；原版热源数值不变。

**English**

> **1.6.2 — compat crucible heat sources (1.21.1 / 1.20.1, same version)**
>
> Crucibles now accept these modded blocks directly below as heat sources:
>
> - **Create Blaze Burner**: 0.2 / 0.25 / 0.35 / 0.5 mB/t by flame state (kindled 0.35, seething 0.5).
> - **Mekanism Fuelwood Heater** (active 0.3) and **Resistive Heater** (active 0.4).
> - **Draconic Evolution Awakened Draconium Block**: 0.5 mB/t.
> - **BambooMod Bonfire / Kagaribi** (1.20.1): 0.25 mB/t.
>
> Entries are skipped automatically when the mod is absent; vanilla heat values are unchanged.

## 发布前检查

- [x] 两条线 `mod_version=1.6.2`
- [x] `CHANGELOG.md` 的 1.6.2 节（中英双语）
- [x] README 下载表版本号
- [x] 主线 `build` + 纹理 / core / data / branch-sync 守卫；1.20.1 `build` + 纹理 / core 守卫
- [x] tag `v1.6.2` / `v1.6.2-1.20.1`（已推送）
- [ ] GitHub Release（两条线，附对应 jar；待开启代理上传）
- [ ] CurseForge / Modrinth 上传（所有者）
