# 1.6.0 发布材料

> 状态：**已构建、打 tag 并推送；CurseForge / Modrinth 上传待所有者操作。**
> 版本号：`1.6.0`；两条线同版本、同功能（`v1.6.0` / `v1.6.0-1.20.1`）。
> **性质：压缩机三件套 + 平衡改动 + 瓷桶 / 坩埚 / 交互修复**。
> 上一版：1.5.2（2026-11-26，燃料容器修复 + 液体燃料）。

## 产物

| 线 | 加载器 | jar | 大小 | sha256 |
|---|---|---|---|---:|
| `main` | NeoForge 21.1.x / MC 1.21.1 | `build/libs/exnihilosatellitium-1.21.1-1.6.0.jar` | 1139863 B | `5d174e9250231d9986a9490cf2f2376f0e60ea3128cecce665673bc5bedd3adc` |
| `1.20.1-forge` | Forge 47.4.x / MC 1.20.1 | `build/libs/exnihilosatellitium-1.20.1-1.6.0.jar` | 1252319 B | `3405dfa87738e21102a93d094420e798952a5bcf55c7f157a587fcf59d90c29e` |

jar 的 `META-INF/*.toml` 里 `version="1.6.0"`；sha256 取自本次最终构建，
重建会写入新的时间戳，sha 不会相同。

## 本版内容（相对 1.5.2）

- **压缩机三件套**：`fuel_compressor` / `electric_compressor` / `solar_compressor`，4→1；
  输入 / 输出各 **5×5**，每个扩容给两边各 +1 页（旧 6×4 存档自动迁移）。
  - 内能：1 秒/次，燃料刻是内能筛 / 锤的 **1/8**，扩容上限 4（5 页）；
  - 电动：1 秒/次，FE/t 是电动筛 / 锤的 **1/8**，速度上限 2、扩容量上限 8（9 页）；
  - 光能：4 秒/次，上方亮度 **> 7** 才工作，不能放升级；三台都接自动输出。
  - 配方表 `compress/*.json` 默认 83 条，已接入 `TableId`：`assets/` 镜像、
    `/exnihilo dump compress`、主线 snapshot、KubeJS `CompressEvents`、CraftTweaker
    `mods.exnihilosatellitium.Compress`，支持 `#tag` / `patch` / `remove`；JEI 新增
    「压缩（4 → 1）」分类，Jade 显示状态 / 输入输出 / 燃烧 / 光照。
- **平衡改动**：蚕钩表 2% → 5%（骨钩 7.5%）；侵染树叶 100 秒 → 30 秒（600 tick，老存档进度换算）；
  锤原生矿方块 → 4–6 个破碎矿（公共矿标签）；石头类 → 4 个对应石子（11 条规则）；
  古代孢子右键草方块也变菌丝；生存 / 创造破坏机器都掉内容物；创造模式锤 / 钩敲方块不掉落。
- **瓷桶**：舀取只认源流体并真正移除源方块，修复水舀不掉、熔岩可无限复制；满 1000 mB 倒出对齐
  原版铁桶（`canPlaceLiquid` 判断点击格 / 相邻格、失败回退相邻格、`mayUseItemAt`、失败返回
  `fail`、创造保留满桶）；不足 1000 mB 只进容器。
- **坩埚**：补物品能力（单槽输入直接进熔料队列），漏斗 / 管道任意面可投料；1.20.1 线补回缺失的
  流体能力。
- **交互修复**：末影蛋糕手持物品不再被直接吃 / 传送（空手才吃）；手动筛创造投料不消耗；
  主线手动筛 ticker 不再注册到客户端；坩埚 / 手动筛客户端预测改读客户端表，避免幽灵放置；
  1.20.1 木桶补上蘑菇煲预测。

## 验证

- 两线 `./gradlew build --offline` 通过；主线 `check-textures.py` 314/119/197、
  `check-core-imports.py` 0 leak、`check-data-paths.py` 301/78/76、`check-wiki.py` 78 JSON、
  `check-wiki-json.py` 74 段、`check-branch-sync.py` 34 known 全过；1.20.1 纹理 322/119/220、
  core 1 known 通过。
- 主线 dev 服 RCON 实测：压缩机功率 / 页 / 拆容量 / 自动输出、侵染 600 tick、原生矿锤、
  石头锤、瓷桶满桶倒出 / 半桶不放、坩埚侧向漏斗投圆石等。
- **未逐项目视**：压缩机 GUI / JEI / Jade、瓷桶舀取与倒出的真实玩家右键、1.20.1 开服实测；
  以 [status.md](status.md) 验证表为准。

## 商店更新日志（可直接粘贴）

**中文**

> **1.6.0 — 压缩机、平衡调整与瓷桶 / 坩埚修复（1.21.1 / 1.20.1 同版本）**
>
> 新内容：
> - 三台压缩机（内能 / 电动 / 光能）：4 个碎料或石子压成 1 个方块，输入、输出各 5×5 格，
>   扩容给两边各加一页；支持自动输出、JEI「压缩（4 → 1）」分类和 Jade 信息。
> - 压缩配方表支持数据包 / KubeJS / CraftTweaker 的增删改，`/exnihilo dump compress` 可查。
>
> 平衡与玩法：
> - 蚕的钩表掉率 2% → 5%（骨钩 7.5%）；侵染树叶 100 秒 → 30 秒成熟。
> - 锤子可砸原生矿方块（含支持模组），产出 4–6 个对应破碎矿；石头类可砸出对应石子。
> - 古代孢子可把草方块变菌丝；生存 / 创造破坏机器都返还内容物；创造模式锤 / 钩敲方块不再额外掉落。
>
> 修复：
> - 瓷桶舀水 / 熔岩会真正移除世界源方块，不再复制流体；满桶倒出按原版铁桶流程
>   （可含水方块 / 容器优先，否则倒相邻格；创造模式保留满桶）。
> - 坩埚支持漏斗 / 管道从任意面自动投料（1.20.1 同时补回管道注液能力）。
> - 末影蛋糕手持物品右键改为正常放置，只有空手才吃；手动筛创造投料不再消耗物品。
> - 修复坩埚 / 手动筛的客户端预测，避免专用服出现幽灵方块。

**English**

> **1.6.0 — compressors, balance changes and porcelain bucket / crucible fixes (1.21.1 / 1.20.1, same version)**
>
> New:
> - Three compressors (fuel / electric / solar): compress four matching pieces or pebbles into one block,
>   with 5x5 input and output buffers and capacity upgrades adding one page to both; auto output,
>   a JEI "Compression (4 -> 1)" category and Jade info are included.
> - The compression table supports datapack / KubeJS / CraftTweaker add / remove / replace and can be
>   inspected with `/exnihilo dump compress`.
>
> Balance and gameplay:
> - Silkworm crook drop 2% -> 5% (bone crook 7.5%); infested leaves mature in 30 s instead of 100 s.
> - The hammer crushes natural ore blocks (including supported mods) into 4–6 matching broken pieces;
>   stone blocks hammer into 4 matching pebbles.
> - Ancient spores also turn grass blocks into mycelium; breaking a machine returns its contents in both
>   survival and creative; creative hammer / crook breaks no longer add extra drops.
>
> Fixes:
> - Porcelain bucket pickup removes the world source block, so water can be collected and lava can no
>   longer be duplicated; pouring follows vanilla buckets (waterloggable / container block first,
>   otherwise the adjacent block; creative keeps the full bucket).
> - Crucibles accept hopper / pipe input from any side (and regain pipe fluid input on 1.20.1).
> - End Cake places the held item normally instead of eating / teleporting; creative sieve input no
>   longer consumes items.
> - Client prediction for crucibles / manual sieves now uses the client-side table, avoiding ghost
>   placements on dedicated servers.

## 发布前检查

- [x] 两条线 `mod_version=1.6.0`
- [x] `CHANGELOG.md` 的 1.6.0 节（中英双语）
- [x] README 下载表版本号
- [x] 主线 `build` + 纹理 / core / data / wiki / branch-sync 守卫；1.20.1 `build` + 纹理 / core 守卫
- [x] tag `v1.6.0` / `v1.6.0-1.20.1`（已推送）
- [ ] CurseForge / Modrinth 上传（所有者）
