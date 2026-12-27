# 自定义三路径路线图

> 状态：草案 / 决策记录 · 最后核对：2026-11-03
> 目标：**数据包 / KubeJS / CraftTweaker 三条路径最终等价**，而不是“数据包能用，脚本只能改原版配方”。

## 1. 原则

- 自定义是本模组的产品能力，不是附属功能。
- **数据包是规范来源**：任何新表、新字段先有 JSON 形态，再谈脚本入口。
- **脚本不是二等公民**：KJS / CT 一旦声明支持某张表，就必须能完成和数据包相同的
  add / remove / replace / 条件判断，并且共用同一套校验和 reload 语义。
- **没有测试就不算等价**：三条路径用同一份 fixture，reload 后快照必须一致。
- **文档是 Definition of Done**：见 [`wiki/MAINTAINING.md`](../wiki/MAINTAINING.md)。

## 2. 当前能力矩阵（2026-11-03）

| 能力 | 数据包 | KubeJS | CraftTweaker |
|---|---|---|---|
| 筛子 add / remove / replace | ✅ | ✅ 脚本 API（两版） | ✅ 脚本 API（两版） |
| 锤子 / 钩子 | ✅ | ✅ 脚本 API（两版） | ✅ 脚本 API（两版） |
| 桶转化 | ✅ | ✅ 脚本 API（两版） | ✅ 脚本 API（两版） |
| 堆肥 | ✅ | ✅ 脚本 API + `ServerEvents.tags`（两版） | ✅ 脚本 API（两版） |
| 坩埚熔点 / 热源 | ✅ | ✅ 脚本 API（两版） | ✅ 脚本 API（两版） |
| 压缩机 `compress/`（2026-11-27；2026-12-27 补齐） | ✅ JSON + `/reload`；JEI ✅ | ✅ 脚本 API（两版） | ✅ 脚本 API（两版） |
| `#tag` 输入 | ✅ | ✅ 脚本与 JSON 都接受 | ✅ 脚本与 JSON 都接受 |
| `mod` 条件 | ✅ | ✅ overlay 根级 `mod` 生效 | ✅ overlay 根级 `mod` 生效 |
| 原版合成 / 熔炼 | 只能加，不能删 | ✅ add / remove | ✅ add / remove |
| 注册新物品 / 方块 | ❌ | ✅（KJS 自己的内容） | ❌ |
| 新增材料（`materials.json`） | ❌ | ❌ | ❌ |
| 专用服客户端 JEI 同步 | ❌ | ❌ | ❌ |

**2026-12-27 #82/#87 已关闭（双线）：** `compress/` 已纳入 `TableId` 全套：`assets/` 镜像、
overlay、`/exnihilo dump compress`、P4 snapshot（主线）、KubeJS `CompressEvents`、
CraftTweaker `mods.exnihilosatellitium.Compress`；`CompressRecipes` 改走
`TableBuilder`，支持 `#tag` 输入、`mod` 门、`patch` / `remove` 与脚本 overlay，
与其他表共用一套校验和 reload 语义。之前「专用服客户端 JEI 压缩分类空表」的缺口随之消失。

**结论：** 数据包、KubeJS、CraftTweaker 两版都有八张表入口（含压缩机 `compress/`；
KJS：`SieveEvents` / `HammerEvents` / … / `CompressEvents`；CT：`mods.exnihilosatellitium.Sieve` / … / `Compress`）；
CT 还同时覆盖原版配方。剩下的是专用服客户端 JEI 同步和 fixture CI（P4）。

**P1 更新（2026-11-03）：** 八张表共用 `common/table/TableBuilder`（`compress` 于 2026-12-27 纳入），脚本贡献进
`CustomizationOverlay`，每次 reload 在 JSON 与补丁之后重放；OP 可以用
`/exnihilo customize` 验证 add / remove / replace，用 `/exnihilo dump <table>` 对比快照。

**P2 更新（2026-11-03）：** KubeJS 7 插件已接（两版）：`kubejs.plugins.txt` 注册
`ExNihiloKubeJSPlugin`，server 脚本里直接调用 `SieveEvents.add(...)` 等绑定（2026-12-27 起含
`CompressEvents`）；
贡献走同一个 overlay（source `kubejs`，priority 100）；脚本重载前清空旧贡献。
1.21.1 用 2101 API，1.20.1 用 2001 API，绑定对象相同。

**P3 更新（2026-11-03）：** CraftTweaker 入口已接（两版）：
`@ZenRegister` 的 `mods.exnihilosatellitium.*` 八个类（2026-12-27 起含 `Compress`），source `crafttweaker`、priority 200；
`onAddReloadListenerEvent` 在脚本批次前清空旧贡献。没有注册 CT recipe type，JEI 分类后置。

## 3. 目标矩阵

| 能力 | 数据包 | KubeJS | CraftTweaker |
|---|---|---|---|
| 八张表 add / remove / replace | ✅ | ✅ 脚本 API | ✅ 脚本 API |
| `#tag` / `mod` / patch 语义 | ✅ | ✅ 同一套 | ✅ 同一套 |
| 原版配方 add / remove | 加 ✅ / 删 ❌ | ✅ | ✅ |
| 校验、日志、`/exnihilo` 诊断 | ✅ | ✅ | ✅ |
| 专用服 JEI | ✅（网络同步后） | ✅ | ✅ |
| 新物品 | 不支持（保持） | KJS 自有物品（保持） | 不支持（保持） |
| 新材料 | 不支持（保持） | 不支持（保持） | 不支持（保持） |

“等价”的定义：**同一份 fixture 分别用 JSON / KJS / CT 表达，`/reload` 后
`/exnihilo dump` 的输出逐条相同**（顺序可归一化）。

## 4. 架构方向

### 4.1 一张规范表，三个入口

P1（2026-11-03）已落地：

```
JSON 文件 ─┐
补丁       ─┼─> 各表 parser（同一份校验）─> TableBuilder ─> 不可变快照 ─> volatile swap
overlay    ─┘         （KJS/CT 绑定在 P2/P3，payload 仍是同表 JSON）
```

- `TableBuilder` 在 `common/table/`，core 层，不 import NeoForge/Forge
  （`check-core-imports.py` 已把它纳入扫描）。
- 校验仍在各表的 parser 里：每个字段只解析一次；builder 只负责
  add（`putIfAbsent`/`merge`）、replace（`put`）、remove，以及记录 last source。
- 快照类型保持原来的 `SieveDrop` / `Rule` / `Recipe` / `Entry` 等不可变结构。
- reload：读文件 → 展开标签 → 应用补丁 → 重放 overlay → 发布；单条 overlay 异常只跳过，
  整表异常保留旧快照并打日志。

### 4.2 脚本 overlay 的生命周期

- 已实现：`CustomizationOverlay.submit(table, action, payload, source, priority)` 入队，
  `forTable` 在每次 rebuild 时按 **priority 升序 → 提交顺序** 重放；`clear(source)`
  让脚本重载只回收自己的贡献，`clearAll()` 给测试/重置用。
- overlay 不在 JSON 文件里，所以 `/reload` 不会丢；它也不持久化，脚本应在每次加载时重新提交
  （KJS 的 server 脚本本来就会随 reload 重跑）。服务器停止时队列清空，避免单人切世界泄漏。
- 冲突策略：后应用者覆盖；`TableBuilder` 对 overlay 的覆盖/删除/被挡分别打印
  `replaced` / `removed` / `add ignored`（带旧 source），队列日志保留 payload 和 priority。
- 同一 source 重复提交完全相同的操作会去重；总上限 4096 条；空 payload 直接拒绝。

### 4.3 KubeJS

- 已实现（1.21.1）：`kubejs.plugins.txt` 注册 `ExNihiloKubeJSPlugin`，在
  `registerBindings` 里只给 server 脚本加八个绑定对象（含 `CompressEvents`）。
- 脚本直接调用绑定方法（不是 KJS 的“事件回调”形态）：

  ```js
  SieveEvents.add('minecraft:sand', 'minecraft:diamond', 0.02)
  SieveEvents.remove('minecraft:sand', 'minecraft:cactus')
  BarrelEvents.addItem('minecraft:water', 'minecraft:sugar', 'minecraft:dirt')
  ```

- 绑定方法把参数变成该表 datapack JSON，提交到 `CustomizationOverlay`（source `kubejs`，
  priority 100）；复杂结构用 `addJson(...)`。两条通道共用同一份解析/校验。
- `beforeScriptsLoaded` 在每个 server 脚本批次前清空旧 `kubejs` 贡献；应用由
  tags rebuild / server start 触发。
- KJS 是 compileOnly：没装时插件类不被加载，jar 里只有 `kubejs.plugins.txt` 这个空钩子。
- 1.20.1 已单独适配 `2001.x`：插件是类、绑定用 `BindingsEvent`；绑定对象与脚本写法不变。

### 4.4 CraftTweaker

- **不强行做 RecipeType**：八张表不是 vanilla `RecipeManager` 的 recipe，
  做 recipe type 成本和版本风险都高。
- 已实现 ZenScript API：`mods.exnihilosatellitium.Sieve.add(...)` 这类
  `@ZenRegister` 入口，内部构造 datapack JSON 并提交 `CustomizationOverlay`。
- 没有注册 CT recipe type：先保证“能改表”，JEI 的 CT 配方页后置；
  如果以后要做，再单独注册 recipe type / serializer / category。
- 目标形态：

  ```zenscript
  mods.exnihilosatellitium.sieve.add(<item:minecraft:sand>, <item:minecraft:diamond>, 0.02);
  mods.exnihilosatellitium.sieve.remove(<item:minecraft:sand>, <item:minecraft:cactus>);
  ```

### 4.5 客户端同步

- 专用服客户端 JEI 现在读不到服务端表；要让三条路径“看起来也等价”，
  需要一个 login/reload 后下发表快照的包，客户端 `clientTable` 用它。
- 表很小（百条级别），可以整表同步；注意分页/版本校验。
- 这是 P4，不是 P1–P3 的前置条件。

### 4.6 文档与守卫

- `scripts/check-wiki.py`：结构守卫（链接、JSON、必需页面、版本矩阵、日期头）。
- P1 之后加 `scripts/check-customization.py`：
  - 用同一份 fixture 分别跑 JSON / KJS / CT（需要测试 harness）；
  - 比较 `/exnihilo dump` 快照。
- 字段稳定后再考虑从 schema 生成 API 参考页；玩家解释仍手写。

## 5. 阶段与验收

### P0 — 数据包 v2（已完成，2026-11-03）

- 八张表支持 `#tag` / `mod` / `patch` / `remove`（`compress` 于 2026-12-27 补齐）；
- `TagsUpdatedEvent` 两阶段 reload；
- `/exnihilo` 诊断；
- 示例包 + wiki + 本路线图。

**验收：** 两版 dev server 实测；build + 守卫绿；wiki 结构守卫绿。

### P1 — 规范表 + 脚本 overlay 基座（已完成，2026-11-03）

- `common/table/`：`TableId`（八张表的唯一 id，`compress` 2026-12-27 纳入）、`TableBuilder`（有序工作集 +
  source 记录）、`CustomizationOverlay`（按 source 排队、可清空、按提交顺序重放）、
  `Tables`（统一 rebuild / size 入口）、`TableDump`（稳定行输出）；
- 八张表的 loader 全部改为“建 builder → 喂 JSON/补丁 → 喂 overlay → 发布不可变快照”，
  表内排序与原先一致（筛子/钩子按输入合并掉落，锤子/熔点/热源/桶/堆肥按 key 覆盖）；
- overlay 的 payload 用**该表 datapack 文件的同一套 JSON 字段**，因此复用同一份解析和校验：
  `ADD` = 普通文件语义，`REPLACE` = 先删目标再写入，`REMOVE` = 删整条或 `remove` 列表；
- 命令测试入口 `/exnihilo customize <table> add|remove|replace <json>`、
  `clear [source]`、`list`；`/exnihilo dump <table>` 输出按行排序、可 diff；
- 失败语义：单条 overlay 异常只跳过该条并打 `[customize]` 警告；整表 rebuild 抛异常时
  保留上一份不可变快照（日志 `rebuild failed, keeping previous snapshot`）；
- 不引入 KJS/CT 依赖。

**验收（2026-11-03，dev server + RCON）：** 七张表各跑 add / remove / replace；
每次操作后 `/exnihilo dump` 只出现预期的那一行变化；`/reload` 后七张表 dump 逐字节一致；
21 条 overlay 全部 clear 后七张表 dump 与基线逐字节一致；坏 overlay（`chance` 非数字）
与坏数据包（同文件）都不会改动旧快照；`replace` 的坏 payload（越界 chance / speed 0 /
未知 result）保留原规则。细节见 `docs/status.md`。
**1.20.1 分支**用同一套代码跑了 add / replace、`/reload` 一致、clear 回基线，
build + 纹理守卫通过（分支没有 core/data 守卫脚本）。

**P1.5（P1 边角，已完成，2026-11-03）：**

- overlay 操作带显式 `priority`（默认 0）；应用顺序为 **priority 升序 → 提交顺序**，
  高 priority 后应用所以赢。KJS/CT（P2/P3）应给自己的 source 固定 tier，不依赖模组加载顺序。
- `TableBuilder` 记录并打印 overlay 的 `replaced` / `removed` / `add ignored`，带旧 source，
  “谁覆盖了谁”不再靠猜。
- 生命周期：server stop 清空 overlay（防单人切世界泄漏）；同一 source 的完全相同操作去重；
  上限 4096 条；空 payload 拒绝；`/exnihilo dump all` 一次看七张表。

### P2 — KubeJS 插件（已完成，2026-11-03，两版）

- `compileOnly` KubeJS + Rhino（不随 jar 分发）：1.21.1 用 `2101.7.2-build.348` /
  Rhino `2101.2.7-build.81`；1.20.1 用 `2001.6.5-build.26` / Rhino `2001.2.3-build.10`，
  开发服还需 Architectury `9.2.14`（`runServer -PkjsMods`）；
- `kubejs.plugins.txt` + `ExNihiloKubeJSPlugin`，server 脚本注册
  `SieveEvents` / `HammerEvents` / `CrookEvents` / `BarrelEvents` / `CompostEvents` /
  `CrucibleMeltEvents` / `CrucibleHeatEvents` 七个绑定对象；
- 每个绑定提供 `add` / `remove` / `replace`（常用签名）以及 `addJson` / `removeJson` /
  `replaceJson` 逃生口，内部复用 `CustomizationOverlay` 的同一套解析与校验；
- KJS source 固定 priority 100（数据包之后）；`beforeScriptsLoaded` 在脚本重载前清空旧贡献，
  避免改脚本留下旧条目；`ServerStartedEvent` 与 tags rebuild 负责应用；
- `kubejs/data` JSON 通道保留；KJS 不在时模组正常启动（插件类不会被加载）；
- 文档 `wiki/kubejs.md` 重写，能力矩阵更新。

**验收（2026-11-03，KubeJS 2101.7.2 + Rhino，dev server）：**

- 七个绑定各写一条，startup 后 `[sieve] 90 → 91 drops`、hammer 52 → 53、barrel 12 → 13、
  compost 67 → 68、melt 39 → 40、heat 9 → 10、crook 22 → 23；
- 改脚本（删掉 sieve 一条、compost 300 → 150）后 `/reload`：旧 6 条被清、新 6 条应用，
  sieve emerald 消失、compost 变 150；
- 同一份 fixture 用命令 overlay（priority 100）重放，七张表 `dump` 与 KJS 结果逐字节一致；
- 把 KJS/Rhino 从 `run/mods` 移除后服务端正常启动，无 `NoClassDefFoundError`。

**1.20.1 分支：** 2001 API 的 `KubeJSPlugin` 是类、绑定走 `BindingsEvent`（不是 2101 的
`KubeJSPlugin`/`BindingRegistry`），已单独实现插件；在 `registerBindings`（脚本批次前）
清旧贡献。Forge 开发服用 `-PkjsMods` 跑 deobf 的 KJS/Rhino/Architectury。
验收：七个绑定全部生效；改脚本 `/reload` 后旧 6 条清掉、新条目生效；
KJS 脚本与 datapack fixture 的七张表 dump 逐字节一致；不带 `-PkjsMods` 正常启动。

**未做：** 专用服客户端 JEI 同步（P4）；CT（P3）。

### P3 — CraftTweaker API（已完成，2026-11-03，两版）

- `compileOnly` CT：1.21.1 用 21.0.39，1.20.1 用 14.0.60；不随 jar 分发。
  BlameJared maven 的 Gradle TLS 问题用构建内 `downloadCraftTweaker` 下载到
  `libs/crafttweaker/`（gitignored）绕过；1.20.1 开发服 `-PctMods` 用 deobf 运行时。
- `@ZenRegister` + `@ZenCodeType.Name` 的七个类：
  `mods.exnihilosatellitium.Sieve` / `Hammer` / `Crook` / `Barrel` / `Compost` /
  `CrucibleMelt` / `CrucibleHeat`；常用 `add` / `remove` / `replace` +
  `addJson` / `removeJson` / `replaceJson`；
- 内部构造 datapack JSON 提交 `CustomizationOverlay`（source `crafttweaker`，
  priority 200，晚于数据包和 KJS）；`#tag` / `mod` / 校验 / replace 语义共用；
- 不注册 recipe type；JEI 分类后置；
- `onAddReloadListenerEvent` 在每次 reload 清空旧 `crafttweaker` 贡献（CT 脚本在该事件后执行）。

**验收（2026-11-03，两版 dev server）：** 七个入口各一条，七张表条数正确；改脚本
`/reload` 后旧贡献被清、新条目生效；同一 fixture 用 datapack 跑，七张表 dump 与 CT
逐字节一致；CT 不在时正常启动（1.20.1 旧世界会有 `Missing data pack mod:crafttweaker` 警告）。

### P4 — 客户端同步 + 自动守卫

**问题（2026-11-17 调研）。** 客户端只加载 `assets/`，所以构建期用 `processResources` 把 7 个
`data/` 目录复制成 `assets/` 镜像（`build.gradle:151-172`，tech-debt #36 / #79），客户端注册表
再从镜像重建（`SieveRegistry.load(manager, clientView)`、`Tables.rebuildAll(clientView)`）。后果：

1. 服务器用数据包 / KJS / CT 改表后，专用服客户端的 JEI 仍显示**打包时**的镜像——JEI 在骗人，
   而三路径是产品目标；
2. 镜像目录是手工列的（#64），新增第 8 张表漏加一行就**静默缺页**。

**目标：** 专用服客户端 JEI 与服务端 `/exnihilo dump` 一致；镜像**保留为兜底**（2026-11-17 决定 C，不删）。

**已量到的数据**（`data/exnihilosatellitium` 全开文件口径，2026-11-17）：**406 条记录 /
25.9 KB 紧凑 JSON**——sieve 160、hammer 91、compost 67、crucible_melt 39、crook 22、barrel 18、
crucible_heat 9。→ 单包足够，**不需要分页**；等表涨到 ~100 KB 再谈。

**实施拆分（提案，未定；2026-11-17 由 agent 起草，按依赖顺序、不排时间）**

| 步骤 | 内容 | 依赖 | 验收 |
|---|---|---|---|
| S1 快照序列化 | ✅ 已做（2026-11-17）：`TableSnapshot` 导出全部 `TableId` 表（当前 8 张，2026-12-27 起含 `compress`）+ schema 版本；`TableDump.lines(table, clientView)` 可渲染客户端视图 | `TableDump` / `TableBuilder` | 专用服实测（2026-11-17，7 张表时）：快照 → JSON → codec → 重建后，**358 行与服务器 dump 逐行一致** |
| S2 传输 | `playToClient` payload：登录后、以及每次 reload 完成（`TagsUpdatedEvent` 之后）广播；**集成服跳过**（客户端共享静态表） | S1、`ModNetwork` 先例 | 专用服客户端日志收到 N 条；`all()` 非空且与服务器 dump 一致 |
| S3 JEI 换源（镜像保留为兜底） | **数据侧已通、界面侧未验**：客户端 `applyClientView()` 已能重建（服务端自检 358 行一致）；
镜像降级为兜底 + WARN 尚未实现；JEI 刷新语义未确认 | S2 | 见下方「客户端验收清单」；未通过前不标完成 |
| S4a 数据包 fixture（CI） | ✅ 已做（2026-11-17）：`scripts/check-fixture.py` + `scripts/rcon.py` + `scripts/fixtures/datapack`，CI 作业 `fixture-datapack`；装 fixture → `/reload` → 断言 `exnihilo dump sieve` 行 | 无（独立完成） | 实测：fixture 行出现；把 chance 改成 0.25 → 失败；恢复 → 通过 |
| S4b 脚本 fixture | ✅ 已做（2026-11-17）：`scripts/fixtures/scripts` 里 KJS / CT 各一条；`check-fixture.py --scripts` 断言三行；CI 作业先拉 KubeJS / Rhino / CraftTweaker 运行时 jar | S4a + 运行时 jar | 实测三行同时通过；把 KJS 的 chance 改成 0.45 → 只有 KJS 行缺失并失败 |
| S5 文档校验 | ✅ 第一步已做（2026-11-17）：`check-wiki-json.py` 校验 id 格式 / `chance` 0..1 / `min<=max` / `amount` 非负，接进 CI；**语义校验**（与 Java loader 一致，含未知字段）仍待 S4a 的 fixture | S4a | 已做：坏示例能红（`diamond` 缺命名空间、`chance 1.5` 都报错） |

**客户端验收清单（S2 投递 + S3 界面；需要一台能进游戏的客户端）**

2026-11-17 在开发机上试过 `runServer` + `runClient --quickPlayMultiplayer 127.0.0.1:25565`：
客户端能起（LWJGL/OpenAL 正常、镜像表加载 7 表），但**连接约 2 秒后即断开**
（服务端 `Dev lost connection: Disconnected`，客户端日志无异常），因此下面第 3–5 步没有验成。

1. `./gradlew runServer`（RCON 已配），等 `Done (`；
2. 另开终端 `./gradlew runClient`，手动进入 `localhost`；
3. 客户端日志应出现 `[snapshot] applied N file(s) from the server`（S2 投递）；
4. 改一条数据包或脚本 → 服务端 `/reload` → 客户端日志应再次出现 `applied`；
   打开 JEI 看该表分类是否出现新条目（S3 结论）；
5. 若 JEI 不刷新：记录客户端启动时与刷新后的 `[jei] registered N sieve recipes`，
   再决定用 `IRecipeManager#addRecipes`（无 `remove`，可能重复）还是 `IRecipeManagerPlugin`。

**未决（需要 Owner 定）**

1. ~~删不删镜像~~ **已定（2026-11-17，所有者选 C）：永久保留为兜底。** 理由：JEI 在客户端启动时
   就注册配方，那时还没连服务器；镜像同时是专用服的数据来源和离线兜底。前提是它不能冒充真相——
   快照到达后一律用快照，兜底时打 WARN；#64 已由构建期检查修掉（`verifyTableMirror`）。
2. **JEI 刷新语义**：API 里有 `IRecipeManager#addRecipes`，但**没有 `removeRecipes`**；
   `IAdvancedRegistration#addTypedRecipeManagerPlugin` + `IRecipeManagerPlugin` 可做动态查询。
   登录首次同步用哪种、`/reload` 后怎么避免重复注册，要对着 JEI 19 运行时验一次。
3. `compost` 的**标签交互预测**（§8 问题 5）是否也走快照。

**验收：** 专用服客户端 JEI 与服务端 `/exnihilo dump` 一致——自动部分为「快照与 dump 等价」断言，
目视部分为专用服客户端看一次并记进 `status.md` 验证表；三路径 fixture 在 CI 里跑。

### P5（可选）— 材料表外置

- `materials.json` 支持外部文件 / config；
- 注册期读取，仍然是重启生效，不是 `/reload`；
- 数据包/脚本都不能在运行期新增材料，这一条不为了“等价”而破坏注册期约束。

## 6. 非目标

- 让数据包在运行期注册新物品/方块。
- 让 CT/KJS 直接改 `materials.json` 并热重载。
- 把八张表塞进 vanilla `RecipeManager` 来“兼容”所有配方查看器。
- 为脚本路径牺牲服务端权威性（客户端永远不能决定掉落）。

## 7. 风险

| 风险 | 处理 |
|---|---|
| KJS / CT 版本 API 漂移 | compileOnly + 反射隔离；CI 只测声明支持的版本 |
| 三路径 overlay 冲突 | 统一 `TableBuilder` + 冲突日志 + fixture 对比 |
| CT recipe type 成本高 | 先做 ZenScript API，recipe type 后置 |
| 客户端同步包过大/版本不一致 | 表快照加 schema 版本，登录时校验；必要时分页 |
| 文档再次过时 | `check-wiki.py` + 发布前检查 + 维护契约 |

## 8. 待定问题

1. ~~KJS 和 CT 同时改同一条目时，优先级按加载顺序还是显式 `priority`？~~
   **P1.5 已定：显式 `priority`，默认 0；升序应用（高的后应用所以赢），同 priority 按提交顺序。**
   KJS/CT 插件应给各自 source 固定 tier；`clear(source)` 仍用于脚本重载回收自己的贡献。
2. `remove` 的粒度：只按产物删，还是支持按 chance/条件删？
3. ~~`/exnihilo dump` 的输出格式要不要稳定成可 diff 的 JSON？~~
   **P1 已定：先用按行排序的纯文本**（`<table> <key> ... -> ...`），因为命令输出
   就是 RCON 日志，文本最方便粘贴/对比；需要机器可读时再在 P4 加 JSON 模式。
4. ~~CT 是否需要 recipe type 才能在 JEI 里显示，还是接受“脚本 API + 无 JEI 分类”？~~
   **P3 已定：接受“脚本 API + 无 JEI 分类”。** 先保证能改表；recipe type 的成本
   和版本风险留到确实需要 JEI 页时再评估。
5. 客户端同步是否也覆盖 `compost` 的标签交互预测？
6. ~~P2/P3 暴露脚本 API 时，payload 继续用 JSON 形状，还是给每张表加类型化 wrapper？~~
   **P2 已定：两者都要。** 常用签名（`SieveEvents.add(input, output, chance)`）做类型化薄 wrapper，
   底层仍是 datapack JSON；复杂/新字段用 `addJson(...)` 直接喂 JSON，保证不用改 API 就能跟上表结构。

这些问题在 P1/P2 开始前由 Owner 定；先记在这里，避免实现时临时拍脑袋。
