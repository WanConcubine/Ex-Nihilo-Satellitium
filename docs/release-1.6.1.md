# 1.6.1 发布材料

> 状态：**已构建、打 tag 并推送；GitHub Release 资产上传待代理；CurseForge / Modrinth 上传待所有者操作。**
> 版本号：`1.6.1`；两条线同版本、同功能（`v1.6.1` / `v1.6.1-1.20.1`）。
> **性质：1.6.0 发布后热修**——修复专用服客户端锤表读空，导致锤子（含联动锤）挖石头等方块变慢/像挖不动。
> 上一版：1.6.0（2026-12-29，压缩机 / 平衡改动 / 交互修复）。

## 产物

| 线 | 加载器 | jar | 大小 | sha256 |
|---|---|---|---|---:|
| `main` | NeoForge 21.1.x / MC 1.21.1 | `build/libs/exnihilosatellitium-1.21.1-1.6.1.jar` | 1139902 B | `a939f21cd604b2b1efef5fada28725b82835f01d8484da9459eb3188a052ab64` |
| `1.20.1-forge` | Forge 47.4.x / MC 1.20.1 | `build/libs/exnihilosatellitium-1.20.1-1.6.1.jar` | 1252362 B | `ea312da344cee8b6ad6ea6858dd591256949064e671483e853b8e05cad6346f0` |

jar 的 `META-INF/*.toml` 里 `version="1.6.1"`；sha256 取自本次最终构建，
重建会写入新的时间戳，sha 不会相同。

## 本版内容（相对 1.6.0）

- **修复专用服客户端锤表读空**：`HammerRecipes.ruleFor` 之前只读 `recipes`（服务端表），
  专用服客户端的 `recipes` 为空，导致客户端 `HarvestCheck` / `BreakSpeed` 认不出石头等锤表方块。
  现在服务端表为空时回退 `clientRecipes`（与 `BarrelRecipes` 的既有做法一致）。
- **覆盖全部锤子**：普通锤 / 材质锤 / 龙之进化（DE）三把联动锤 / 1.20.1 匠魂碎矿锤都实现
  `HammerTool`，共用 `ToolEvents`；修复后客户端侧同样能识别石头、平滑石头、花岗岩 / 闪长岩 /
  安山岩（含磨制）、深板岩三种等锤表规则，不再出现敲不动、敲得极慢或看起来不掉落。
- **验证**：两线 `./gradlew build --offline` + 纹理 / core / data / branch-sync 守卫通过；
  jar 内 `version="1.6.1"`，锤表镜像 131 条、`stone_pebbles.json` 等规则在包内。

## 商店更新日志（可直接粘贴）

**中文**

> **1.6.1 — 锤子挖掘热修（1.21.1 / 1.20.1 同版本）**
>
> - 修复在专用服务器上游玩时，锤子敲石头等方块变得很慢或像挖不动/不掉落的问题。
> - 普通锤、材质锤以及龙之进化 / 匠魂联动锤都已覆盖。
> - 客户端现在正确读取内置锤表；服务器玩法与 1.6.0 一致。

**English**

> **1.6.1 — hammer mining hotfix (1.21.1 / 1.20.1, same version)**
>
> - Fixed hammers feeling unminable or very slow (and appearing to drop nothing) on stone and other
>   hammer-table blocks when playing on a dedicated server.
> - Covers plain hammers, material hammers, and the Draconic Evolution / Tinkers' Construct compat hammers.
> - The client now falls back to its built-in hammer table; server gameplay is unchanged from 1.6.0.

## 发布前检查

- [x] 两条线 `mod_version=1.6.1`
- [x] `CHANGELOG.md` 的 1.6.1 节（中英双语）
- [x] README 下载表版本号
- [x] 主线 `build` + 纹理 / core / data / branch-sync 守卫；1.20.1 `build` + 纹理 / core 守卫
- [x] tag `v1.6.1` / `v1.6.1-1.20.1`（已推送）
- [ ] GitHub Release（两条线，附对应 jar；待开启代理上传）
- [ ] CurseForge / Modrinth 上传（所有者）
