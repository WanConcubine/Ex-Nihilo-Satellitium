# 当前状态（交接卡）

> 最后更新：2027-01-01 · 当前版本 **1.6.2**（已发布，tag `v1.6.2-1.20.1`）
> 先看这 20 行；批次叙事在 [history.md](history.md)，设计与取舍在 [DESIGN.md](DESIGN.md)。

## 一句话

**1.20.1 / Forge 47.4.28 / Java 17** 线；M1–M10、datagen 三批、P1/P1.5/P2/P3、数据包 v2 都已完成。
**1.4.2 已发**（tag `v1.4.2-1.20.1`，2026-11-11 构建、打 tag 并推送；CurseForge / Modrinth 上传待所有者）；
1.0.0–1.3.2 的商店上传也待所有者。
**1.6.0 已发布**（tag `v1.6.0-1.20.1`，2026-12-29 构建、打 tag 并推送，与主线 `v1.6.0` 同步）：
压缩机三件套、2026-11-27 平衡改动、压缩表纳入 `TableId`、瓷桶 / 坩埚 / 手动筛修复；
jar 版本、大小与 sha 见 [release-1.6.0.md](release-1.6.0.md)。CurseForge / Modrinth 上传待所有者操作。

**2026-12-20 第三轮技术债巡查（与主线同步确认）**：`compress` 表未进 `TableId`（本线 `processResources`
镜像同样从 `TableId` 派生 → 专用服客户端 JEI 压缩分类读到空表；也不进 snapshot / dump / KJS / CT）；
压缩机与 `MachineBlockEntity` 同构复制、每工作 tick `setChanged()` / 菜单查询全表扫描、零测试仍开放；
本线 `check-core-imports.py` 剩 1 处 KNOWN（`common/machine/blockentity/MachineBlockEntity.java:39`
的 Forge import，P1 未做）。详见主线 `docs/tech-debt.md` #82–#88。

**2026-12-27 #82/#87 已修（与主线同步）**：`compress` 表纳入 `TableId` 全套（`assets/` 镜像、overlay、
`/exnihilo dump compress`、KubeJS `CompressEvents`、CraftTweaker `mods.exnihilosatellitium.Compress`）；
`CompressRecipes` 改走 `TableBuilder`，支持 `#tag` 输入、`mod` 门、`patch` / `remove` 与脚本 overlay；
`CustomizationOverlay.forTable` 补上主线的 `modLoaded` 过滤。验证：本线 `./gradlew build --offline`
（含 `verifyTableMirror`，`assets/exnihilosatellitium/compress` 83 文件）+ 纹理 322/119/220 + core 1 known
通过；**未开服实测**（配置 / dump / KJS / CT 入口与主线同一套源码）。

**1.6.2 已发布（2026-12-29）**：兑现评论区承诺，坩埚新增根级 `mod` 门控热源
`create:blaze_burner`（`smouldering` 0.2 / `fading` 0.25 / `kindled` 0.35 / `seething` 0.5）、
`mekanism:fuelwood_heater`（`active=true` 0.3）、`mekanism:resistive_heater`（`active=true` 0.4）、
`draconicevolution:awakened_draconium_block`（0.5）、`bamboomod:kagaribi`（篝火 0.25）；
热源基线 9、联动全开 17。tag `v1.6.2-1.20.1` 与主线 `v1.6.2` 同步，jar 见
[release-1.6.2.md](release-1.6.2.md)。本线 build + 守卫通过；主线 RCON 已验 Mekanism 加热器。

**1.6.1 已发布（热修，2026-12-29）**：`HammerRecipes.ruleFor` 改为服务端表为空时
回退 `clientRecipes`（与 `BarrelRecipes` 一致），修复专用服客户端上 `HarvestCheck` / `BreakSpeed`
读不到锤表、所有锤子（含龙之进化 / 匠魂联动锤）敲石头等方块变慢或像挖不动的问题。
tag `v1.6.1-1.20.1` 与主线 `v1.6.1` 同步；jar 版本、大小与 sha 见 [release-1.6.1.md](release-1.6.1.md)。
本线 `build --offline` + core 守卫通过。

**2026-12-29 玩家反馈修复（与主线同步）**：坩埚补 `ForgeCapabilities.ITEM_HANDLER` 单槽输入
（`CrucibleItemHandler`，插入即进熔料队列），并在 `CrucibleBlockEntity#getCapability` 补回缺失的
`FLUID_HANDLER`；瓷桶舀取改走 `BucketPickup.pickupBlock`，只认源流体并真正移除世界方块；倒出按
原版铁桶 `canPlaceLiquid` + 相邻格回退，修复树叶等目标倒不出其他流体。
本线 `./gradlew build --offline` + 纹理 322/119/220 + core 1 known 通过；**本线未开服实测**。

同轮同类排查：手动筛投料在创造模式不再消耗物品；坩埚 / 手动筛客户端预测按客户端侧表判断
（`hasMelt` / `hasDrops` fallback）；木桶 `canUse` 补上蘑菇煲客户端预测。本线仅构建与守卫通过。

**1.5.0 已发（1.20.1 线，与主线同步）**（tag `v1.5.0-1.20.1`，2026-11-13 构建、打 tag 并推送）。
**当前版本（1.5.0，2026-11-13）：机器扩容升级**——电动筛/锤新增「扩容升级」插件，每个 +1 页
（12 格）产物缓存，最多 8 个（9 页）；GUI 输出区下方翻页；IO 仍把全部活动页当作平铺缓存。
上一版（1.4.2，2026-11-11）：**黏液草与匠魂树苗**——补齐**大地黏液草种子**；我们的
黏液草挖掉时**额外**掉一份黏液泥土（原泥土掉落保留）；黏液泥土过筛出同种匠魂树苗（10%）+ 黏液球。
上一版（1.4.1，2026-11-11）：匠魂碎矿锤配方（1 锤头 + 1 手柄）、砂砾/沙子按锤头速度、
连锁强化 + 锁链 overlay、DE 专属连锁模块 `chain_mining_module`。
更早（1.4.0，2026-11-10）：**材质锤 + 匠魂碎矿锤**——9 把金属锤 + 3 把 Bamboo 宝石锤 +
3 把 DE 锤（21 把）；`ex_nihilo_hammer`（碎矿锤）是真正的匠魂 3 可改造工具，材料属性 / 特性 /
强化槽全走匠魂，掉落走同一张锤表；叶绿素三种碎矿可直接熔成 `tinkers_thinking:molten_chlorophyte`。
同时修掉机器 GUI 不压暗、非 `HammerItem` 的锤白嫖耐久两处问题。
上一批（1.3.2，2026-11-05）：**木桶修复**——满桶右键堆肥材料不再把方块放到桶顶；
新增物品 `BarrelItemHandler`（槽 0 堆肥输入 / 槽 1 泥土·固体输出），补上物品 + 流体 capability。
上一批（1.3.1，2026-11-05）：**深板岩石子 + 末影接口起步**——泥土 50% × 3-5 深板岩石子
（4 → 深板岩圆石）；尘土 2% 出 `enderio:grains_of_infinity`（`mod` 门控）；不新增基岩粉物品、
不写「粉 → 基岩」。
上一批（2026-11-04 深夜）：龙之进化（DE）龙尘材料；**粉碎末地石 1/8** 单源 →
破碎龙矿 → 矿块 → DE 的 `forge:ores/draconium` 标签熔成龙锭；不碰觉醒龙 / 混沌碎片。
上一批（1.2.0）：**内容更新**——Extreme Reactors、BambooMod、
骨粉 / 烈焰粉、ER 矿石/原矿标签与匠魂 yellorium 熔炼/铸造。
上一批（1.1.1）：木桶堆肥“原版泥土模型 + 混合投入物颜色”、坩埚熔料真实方块模型、成土 30 秒。
**联动**：26 种材料（14 金属 + 12 矿物；ER 的 yellorium 与 DE 的 draconium 走 `gems` 门控）；
Mek / Thermal / Create / IE / Tinkers / TiT / AE2 / Extreme Reactors / 龙之进化 / BambooMod /
末影接口（Ender IO，beta）全部可选。
**当前表尺**：筛子 7 输入 / 116 掉落（无科技模组；装匠魂 **+3 输入 +8 掉落** = 10 / 124；
沙/砂砾/尘土比主线少 3 条钴，历史差异）；装末影接口 +1（117）；+AE2 120；
全装 +TiT 150、再加 AE2 154；装 ER 各 +9（159 / 163）；**装 BambooMod +19**
（全装 182）；**装龙之进化 +1**（全装 + Bamboo 183）；再装末影接口各再 +1。
锤表 **全开 131 / 基线 80**（2026-11-27 加原生矿锤与 11 条石头→石子；`gems` 门控条目缺席时更低）；
压缩表 全开 83 / 基线 47（本机无模组 47）；
桶 18（全装）/ 16（缺 Thermal）。
**下一步**：商店上传 → 一次性画面/手感验收 → P4 JEI 同步 → 修钴差异（见文末）。

## 2026-11-28 压缩机三件套（与主线同步）

新增 `fuel_compressor` / `electric_compressor` / `solar_compressor`，共用 `CompressorBlock` +
`CompressorBlockEntity` + `CompressorMenu` / `CompressorScreen`：

- **4→1**：`data/<ns>/compress/*.json`（输入 → 结果，固定消耗 4 产出 1），默认 **83 条**；
  输入可跨槽聚合；`/reload` 重读。
- 输入 / 输出各 **5×5 = 25 格/页**；扩容升级给两边各 +1 页。
  - 内能：1 秒/次，燃料刻 = 内能筛/锤的 **1/8**（默认 0.25 burn/t），扩容最多 4（5 页）。
  - 电动：1 秒/次，FE/t = 电动筛/锤的 **1/8**（默认 2.5 FE/t），速度最多 2、扩容最多 8（9 页）。
  - 光能：4 秒/次，机器上方亮度 **> 7**，无升级。
- **自动输出**：本线没有 GUI layer，沿用内联的 `MachineOutputPanel`；为了给压缩机和原
  `AbstractMachineScreen` 共用，抽了 `OutputPanelHost` 接口（GUI 原点、高度、加控件、`ContainerData`、
  方块位置），`MachineOutputMsg` 的 handler 改查 `AutoOutputHost`。
- **验证**（本线 dev server + RCON）：`[compress] 47`（无模组）；内能 4 破碎 → 1 矿砾、
  1 煤 1 次耗 5 burn；电动 500→450 FE（50 FE/次）；光能露天工作；第 9 页输入可工作；
  拆容量后旧槽 411 并回 219（新 5×5 对应 428→228）；自动输出推进下方箱子。**1.20.1 客户端已启动并进世界**；界面与主线同为 **228 高 / 5×5 / 中间箭头 / 10×44 gauge / 输入下方控件 / 空格虚影**；JEI 压缩分类与 Jade 已接（客户端表/提供商），但本线界面和内联自动输出面板尚未逐项目视。

## 2026-11-27 平衡改动（未发版，与主线同步）

- **蚕的钩表掉率 2% → 5%**（10 张 `crook/*.json`；骨钩 7.5%）。
- **侵染树叶成熟 100 秒 → 30 秒**：`InfestedLeavesBlockEntity` 改成 600 tick 计数
  （`TICKS_TO_FULL`），第 600 tick 到 100%；老存档按 `round(progress × 600)` 反推；
  扩散仍是 60% 后每 100 tick 一次（18 秒后开始）。
- **锤原生矿方块 → 4–6 个破碎矿**：`hammer/<id>_ore_natural.json` 用 `#forge:ores/<id>` 匹配
  （1.21.1 是 `#c:ores/<id>`），覆盖原版铁 / 金 / 铜和 Mek / Thermal / Create / IE / 匠魂 / TiT /
  ER / DE 的原生矿；具体规则优先，本模组矿砾 / 矿砂 / 矿尘仍走原表。
  ER 的 yellorite 石制 / 深板岩变种用两条具体规则钉在钇链上（1.20.1 的 ER 没给深板岩变种打标签）。
- **验证**（本线）：RCON `/exnihilo hammer` 遍历 thermal/IE/create/tconstruct/TiT/ER 原生矿都是
  `x4-6` 破碎矿；自动锤磷灰石矿 → 6；`InfestTicks=600` 时 `Progress=1.0`；钩表 0.05。
  `[hammer] 144`（`-PtechMods`，加石子规则前）。**手动左键手感与 JEI 未目视。**

**同日晚些的第二批**

- **瓷桶只能倒满桶**：1000 mB 才能像水桶一样放源方块；不足 1000 mB 只能倒进容器
  （木桶 / 坩埚 / 其它模组储罐）。工具提示「可装熔岩与巫水」删除。
- **古代孢子**：右键**草方块**也能变菌丝（原来只认泥土）。
- **锤石头类 → 4 个对应石子**：石头 / 平滑石头 → 圆石石子；花岗岩 / 闪长岩 / 安山岩（含磨制）→
  对应石子；深板岩 / 深板岩圆石 / 磨制深板岩 → 深板岩石子。圆石→砂砾→沙子链不变。
- **机器内容物**：**生存和创造**破坏都会掉出工具 / 输入 / 燃料 / 产物（原来创造会跳过，
  已按所有者要求去掉 `isCreative()`；机器人本体仍按原版创造规则不掉）。
- **锤 / 钩在创造模式不掉落**：原版创造破坏没有掉落；本线原来在 `BlockEvent.BreakEvent` 里手动掉，
  现在 `onBreak` 开头对创造模式直接放行，锤子 / 钩子和空手一样不掉东西、不连锁、不扣耐久。
- **验证**（本线）：临时 FakePlayer 探针：瓷桶 1000 mB 放源方块并清空、500 mB 不放、
  对准石桶不放；草方块 / 泥土都变菌丝；11 条石子规则 `x4-4` + 自动锤石头出 4 圆石石子；
  机器内容物：生存 / 创造都掉；创造模式锤子 / 钩子敲方块零掉落。**真实玩家右键与 JEI 未目视。**

## 1.5.2（2026-11-26）：燃料容器 / 液体燃料 / 自动输出配置

- **玩家反馈**（1.21.1，本条线同样成立）：内能机器烧 1 个熔岩桶会退回 2 个空桶；自动输出配置界面的
  按钮字看不清。
- **根因（复制）**：`loadFuel()` 把 `fuel.getCraftingRemainingItem()` 交给 `Container#addItem`；
  `addItem` 是**复制**进槽、**不动传入的栈**并返回余量，旧代码没接返回值，继续按「传入栈还没空」又
  `popResource` 了一份；空桶留在燃料槽还会被安全网弹出去。
- **修法**：**空容器留在燃料槽**（像熔炉），`canPlaceInSlot(FUEL_SLOT)` 接受空容器；开自动输出时
  `pushSpentContainer()` 把燃料槽里的空容器推进相邻容器；**有燃烧值的燃料绝不弹**。
- **新：液体燃料（无逐模组适配）**：`MachineHooks.fluidFuelTicksPerBucket()` 拿液体的桶物品问原版
  「这个桶能不能烧」，能烧就按 `桶燃烧时间 × 液体量 / 1000` 折算；`drainFuelFluid()` 一次抽 1000 mB，
  容器留在燃料槽继续供能，空了以后由自动输出推出。没有桶物品的液体不算燃料。
- **修复：配置界面文字**：`MachineOutputPanel` 的深绿 / 深灰改成**纯白**，开关状态改用绿色描边。
- **验证**（本线 dev server，RCON）：旧代码 1 熔岩桶 → 机器上方掉 **2 个** `minecraft:bucket`；
  新代码关自动输出 → 燃料槽留 1 个空桶、无掉落；开自动输出 → 空桶进下方箱子、燃料槽清空；
  8 个煤炭烧 1 个仍剩 7 个；空瓷桶同样被推出；瓷桶装 1000 mB 熔岩 → `BurnHalfTotal 40000`
  （20000 tick，与熔岩桶一致）后空桶被推出；水桶走“放错物品”安全网。
  `build` + 纹理守卫 + core 守卫通过。注意：`Block.popResource` 受 `doBlockDrops`
  （`/gamerule doTileDrops`）管控，关着时看不到掉落物。


## 1.5.0（2026-11-13）

- **扩容升级** `capacity_upgrade`：电动筛/锤槽 4 新插件，每个物品 +1 页（12 格）产物缓存，
  堆叠上限 8（基础 1 页 + 8 = 9 页 / 108 格）；不增加 FE/t。合成：
  `铁锭 纸 铁锭 / 纸 任意箱子 纸 / 铁锭 纸 铁锭`，箱子用
  `#exnihilosatellitium:chests`（箱子 / 陷阱箱 / 末影箱）。
- **产物翻页**：输出 3×4 下方 `< 1/9 >`，只对多页机器显示；客户端先切本地页，再走原版
  容器按钮通道，由服务端全量重发菜单内容，避免跨页旧缓存错位。
- **IO 平铺**：漏斗 / 管道 / 自动输出看到全部活动页；页只是 GUI 视图。
- **缩页回收**：拆掉扩容后高页物品先并回活动页，放不下的掉在机器上方，不会静默消失。
- **修复**：`insertOutput` 在“先并进半组、后面没有空槽”时会把已并入部分再整份掉出，
  造成物品复制；现在只掉真正没放下的余量。
- **验证**：`build`、纹理守卫（316 模型 / 116 blockstate / 214 纹理）、
  `check-data-paths.py --target 1.20.1`（202 + 199 recipes / 75 loot / 82 tags 合计）通过；
  RCON 验证 8 扩容时槽 113 物品保留、自动输出与漏斗从槽 100 抽取、锤在基础页塞满后继续
  往槽 18 产出、拆扩容后槽 113 物品并回槽 6。**GUI 翻页 / 配方实际合成 / JEI 未目视。**
- **1.21.1 主线**：同版本 `v1.5.0` 已同步发同一功能；两条线版本号重新对齐。

## 1.4.2（2026-11-11）

- **大地黏液草种子**：`earth_slime_grass_seeds`（条件物品，装匠魂才有），泥土 / 草方块各 2%
  筛出；右键泥土 / 草方块 → `tconstruct:earth_vanilla_slime_grass`。碧空 / 末影两种原本就有。
- **黏液草额外掉黏液泥土**：种子仍然种 `*_vanilla_slime_grass`（原途径不变）；
  `LootEvents` 在 `LootTableLoadEvent` 里给它的掉落表**追加**一份 `<type>_slime_dirt`，
  原有 `minecraft:dirt` 保留，匠魂文件不改。这是空岛第一条黏液泥土来源。
- **黏液泥土筛表**：`sieve/{earth,sky,ender}_slime_dirt.json`，根级 `mod: tconstruct`，
  每张 10% 出同种匠魂树苗、25% 出同种黏液球（大地那档用原版 `minecraft:slime_ball`，
  匠魂没有 earth slime ball）。
- **连锁图标**：补 `assets/exnihilosatellitium/tinkering/modifier_icons.json` +
  16×16 `gui/modifiers/chain.png`，强化工作台 / JEI 不再空图标（1.4.1 漏的）。
- **验证**：`build`、纹理守卫（315 模型 / 213 纹理）、data 守卫通过；`-PtechMods -PdeMods`
  服务端 `[sieve] 10 inputs, 183 drops`；`-PtinkersMods` 下 `[sieve] 10 inputs, 128 drops`；
  RCON 验证 `sky_vanilla_slime_grass` 的 `/loot` 同时给 `minecraft:dirt` 和
  `tconstruct:sky_slime_dirt`。
  **黏液泥土实际手筛、树苗生长、JEI 页面还没进游戏看**。

## 1.4.1（2026-11-11）

- **匠魂碎矿锤配方（所有者要求）**：装配站从「锤头 + 坚韧手柄 + 2×大板」改成
  **1 锤头 + 1 坚韧手柄**，不再和匠魂大锤同款。
- **数据**：`tinkering/tool_definitions/ex_nihilo_hammer.json` 的 `part_stats.parts` 与
  `default_materials` 都减到 2 项、头部去掉 0.5 缩放、`tool_actions` 加 `shovel_dig`；
  `tinkering/station_layouts/ex_nihilo_hammer.json` 删掉两个 `large_plate` 输入槽；
  新增 `recipes/tools/modifiers/chain.json`（`tconstruct:modifier`）。
- **挖掘速度（2026-11-11）**：`HammerTool#breakSpeed` 之前对匠魂锤返回 0，砂砾 / 沙子这类
  `mineable/shovel` 方块上工具不算“有效”，于是按空手 1.0 走。现在返回头部材料自己的
  挖掘速度（铁头 6.0）；去掉头部 0.5 缩放后耐久也回到 1000（铁头）。
- **连锁（2026-11-11）**：核心 `ChainMining.collect` 做同类方块六面 BFS，
  `HammerTool#chainLimit` 决定上限；`ToolEvents` 在锤表方块被粉碎后逐块结算（每块 1 耐久 /
  一次能量）。匠魂锤靠新强化 `exnihilosatellitium:chain`（I–III，每级 16 块，装配站
  4 燧石 + 1 铁块；装了以后锤头多两节锁链 overlay）；DE 锤靠专属模块
  `exnihilosatellitium:chain_mining_module`（DE 的 `draconicevolution:modules` 注册表，
  `MINING_TOOL` 分类，固定 32 块；4 燧石 + 4 铁锭 + 1 module core 合成）。
- **验证**：`build` + 纹理守卫（314 模型 / 211 纹理）+ 主线 `check-data-paths.py --target 1.20.1`
  （202 / 198 / 75 / 71）通过；`runServer -PtinkersMods` 启动 46 tool definitions /
  24 station layouts、无解析错误，`chain` 静态强化注册成功、`tconstruct:modifier` 配方加载成功；
  临时 FakePlayer 探针（已删）铁头 + 木柄：速度 6.0 / 耐久 1000，连锁 0 级 1 块、I 级 17 块、
  II 级 33 块，夹一块沙子会停。`runServer -PdeMods -PtinkersMods` + DE 探针：模块在
  `draconicevolution:modules` 注册表、物品与合成加载、DE 锤宿主接受，装上后 `chainLimit` 0 → 32。
  **装配站应用强化、锁链 overlay 外观、DE 实机装模块、JEI 强化页还没看**。

## 1.4.0（2026-11-10）

- **物品**：`exnihilosatellitium:ex_nihilo_hammer`（显示名 **碎矿锤**；id 保留，测试世界里已有
  旧 id 的锤子）。不是自有 `HammerItem`，
  而是 TiC 的 `ModifiableItem` 子类 + `HammerTool`；装配站用 **锤头 + 坚韧手柄 + 2×大板**
  （大锤同款部件）合成，钴 / 阿迪特 / 玛玉灵等匠魂材料都能做头。
- **属性**：部件比例与匠魂大锤一致（头 0.5、板各 0.25、手柄），耐久 ×4.0；但**去掉大锤的
  0.4 挖掘惩罚**，单方块速度 = 头部材料速度（铁头 6.0），因为本工具没有基础 3×3；
  攻击 1.35 倍 + 基础 3.0；强化槽 1 能力 / 2 升级；自带 `tconstruct:smite` 1。
- **效果**：实现 `HammerTool`，复用 1.20.1 的 `ToolEvents#onBreak` 锤表判定；命中锤表方块时
  取消原版破坏、掉锤表产物，其余方块正常挖掘。耐久走 `HammerTool#wear` 覆写，
  用 `ToolDamageUtil.damageAnimated` 扣 1 点（强化 / 粘液覆层 / 破损动画都生效）。
- **匠魂特性**：材料特性（铁磁性 / 木质栽培等）、强化槽、材料耐久；工具定义本身不加
  `box_aoe`，也不登记 `modifiable/aoe`，保持“像我们的锤”单方块（锤表方块的破坏由我们接管，
  AOE 强化只对非锤表方块生效，登记了反而误导）。
- **构建 / 注册**：TConstruct 没有官方 1.21.1，所以只有 1.20.1 线；`src/tinkers/java` 可选
  source set 仅在 `libs/` 有 TConstruct + Mantle 时编译并打进 jar，核心反射 `TinkersTools`，
  运行时再按 `tconstruct` 门控。`-PtinkersMods` 只加载 Mantle + TConstruct，便于快速验证。
- **数据**：`tinkering/tool_definitions/ex_nihilo_hammer.json`、`tinkering/station_layouts/...`、
  `recipes/tools/building/...`（`forge:mod_loaded` 条件）；6 个 `data/tconstruct/tags/items/...`
  追加文件把物品接入 harvest / multipart / durability / melee / broad（不登记 aoe）。
- **强化外观**：模型加了 `modifier_maps: ["exnihilosatellitium:ex_nihilo_hammer"]`，对应
  `assets/exnihilosatellitium/tinkering/modifiers/sprites/ex_nihilo_hammer.json`；第一批接了
  16 个强化 overlay（急速/发光/火焰/强化/钻石/绿宝石/下界合金/亡灵杀手/自动烧炼/幸运/丝触/
  经验/不毁/斩首/磁力/坏死），贴图由 `crushing_hammer_overlays.py` 按锤头位置生成。
  流体类（储罐/装桶）和染色/粘液覆层仍没有外观，这是匠魂工具本身的边界；要加其它强化
  只需在 sprite map 里补一条 + 一张 overlay。
- **贴图 / 模型**：`art/items/tools/crushing_hammer_parts.py` 把铁锤底图拆成 **head / handle**
  两张 16×16 灰度部件图；模型走 `exnihilosatellitium:tool` loader——装匠魂时委托 TiC 的
  `tconstruct:tool` 按部件材料染色（创造栏里木/铁/钴/玛玉灵颜色不同），没装匠魂时回退成普通
  layered item，不会刷未知 loader 错误；另补了 `*_tconstruct_unknown` 别名图给裸物品模型。
- **兼容**：自动锤机器也接受它；`MachineBlockEntity` 对非能量锤改为走 `damageTool()`，
  否则会白嫖（机器不触发 TiC 的 `damageAnimated`，只扣原始耐久）。
- **叶绿素熔炼（2026-11-10）**：`tinkers_thinking` 自带 `molten_chlorophyte`；
  破碎 / 粉碎 / 粉末叶绿素矿各 **45 mB**（600°C，`time: 26`）直接熔成熔融叶绿，
  不必再压成矿块 → 熔炉 → compound。矿块本身仍只走熔炉路线。
- **机器 GUI 压暗（2026-11-10）**：1.20.1 的 `AbstractContainerScreen#render` 不画背景，
  机器界面在 `renderBg` 开头补 `renderBackground(graphics)`，打开时世界按原版渐变变暗。
- **验证**：`build` + `check-textures.py`（313 模型 / 209 纹理）+ 主线
  `check-data-paths.py --target 1.20.1`（200 recipes / 10 tags，generated 198 / 75 / 71）通过；
  `runServer -PtinkersMods` 日志 `Loaded 46 tool definitions` / `24 station slot layouts`，
  定义 `dataLoaded=true`、布局命中、合成配方 `exnihilosatellitium:tools/building/ex_nihilo_hammer` 存在；
  RCON `summon item` 正常。临时 FakePlayer 探针（铁头 + 木柄 + 2 铁板）：耐久 1000 / 速度 6.0 /
  攻击 6.75，特性 `magnetic` + `cultivated` + `smite`；破坏砂砾掉 **沙子** 且 `Damage=1`。
  客户端已开（`-PdevMods -PtinkersMods`）：装配站造出 **木碎矿锤**（240 耐久 / 5.05 攻击），
  tooltip 显示 `培植 IV` + `亡灵杀手 I` + 我们的一行说明；强化页可正常装「自动烧炼」；
  创造栏里不同材料的锤头/手柄颜色明显不同（木、铁/钴/玛玉灵等）。强化 overlay 已接入
  （`smite` 默认就有，创造栏的锤子应该都能看到那枚淡黄十字），但**还没逐个强化目视**；
  **JEI 工具页 / 左键手感 / 叶绿素实际熔化**也未单独验。

## 1.4.0 其它内容（材质锤 + DE 锤，2026-11-08）

- **9 把金属锤**：锡 / 铝 / 锌 / 铜 256、银 320、铅 384、镍 448、锇 512、铂 1920；
  `ModItems.METAL_HAMMERS` 从 `materials.json` 生成，配方 head 走 `forge:ingots/<id>`，
  铜用原版铜锭。
- **3 把 Bamboo 宝石锤**：樱 / 枫 / 银杏统一 **2048**，条件注册（`bamboomod`）；
  BambooMod 0.6.2 本身没有宝石锤，这三把是用它的三种宝石做的自有锤。配方手写
  `forge:mod_loaded` 条件。
- **3 把 DE 锤（装 DE 时）**：`wyvern_hammer` / `draconic_hammer` / `chaotic_hammer` 继承
  DE 的 `ModularPickaxe`，走聚合装置升级链（钻石锤 → 双足飞龙 → 神龙 → 混沌，
  8M / 32M / 128M OP），可用 DE 模块；不消耗耐久，走 DE 能量。3D cube 模型
  （左右锤头 + 发光核心 + 长柄），材质在 `textures/item/de_hammer/`。
- **DE 锤能量**：`HammerTool.energyPerUse()` 统一接口；DE 锤 256/次（`-99` 哨兵回退）。
  手锤和自动锤都扣电，空电停机；服务端扣完 `broadcastChanges()` 同步客户端。
- **当时不做**：钴 / 阿迪特自有锤——改走匠魂路线；2026-11-09 由 `ex_nihilo_hammer` 承接。
  铀因放射性不做锤。三者的矿链 / 筛表保留。
- **实现**：耐久 only；`tier` 仍只排序，不改锤表/速度；创造栏与 JEI catalyst 遍历 `HAMMERS`；
  贴图由 `art/items/tools/hammer_variants.py` 换色（主线脚本生成后复制到分支）。
- **数字**：无 DE 18 把锤（6 基础 + 9 金属 + 3 宝石），装 DE 21 把；312 模型 / 189 纹理；394 个配方文件（含手写 + datagen）。
- **验证**：`build` + 纹理守卫通过；`-PtechMods` 真装 BambooMod 后 RCON `summon item`
  樱/枫/银杏 + 锡/铜/铂 全部注册；`-PtechMods -PdeMods` 真装 DE 后 3 把 DE 锤注册。
  3D 模型 / 模块 GUI / 手锤与自动锤能量已在主线由作者实机确认；本线同源但未单独复验
  聚合合成 / AOE / JEI。

## 上一批（1.3.1，深板岩 / 末影接口起步）

- **深板岩石子**（无门控）：`sieve/dirt.json` 泥土 **50% × 3-5**；4 个 → `minecraft:cobbled_deepslate`
  （2×2），熔炉烧成 `minecraft:deepslate`。草方块表不加。1.20.1 的 Primitive Alloy Smelter
  要 **6 个深板岩**，这是它的空岛来源。
- **末影接口起步**：`sieve/dust_enderio.json`（`mod: enderio` + `patch`）——尘土 **2%** 出
  `enderio:grains_of_infinity`（1.20.1/1.21.1 的无限粉）；不新增基岩粉物品、不写「粉 → 基岩」。
- **脑白金提示**：`BrainPlatinumItem#appendHoverText` + 中英 `item.exnihilosatellitium.brain_platinum.tooltip`
  （「对傻子村民使用使其变为普通村民」）；1.3.1 发布内容。
- **数字**：基表 115 → **116**；装 Ender IO **+1**（117）；纹理/模型 **297 / 167**。
- **验证**：`./gradlew build --offline` + `check-textures.py` 通过；**未进游戏筛过**、未真装
  Ender IO、JEI 未目视。

## 当前批次（1.3.2，木桶修复）

- **满桶右键堆肥不再放方块**：可堆肥物品始终被视为「已处理」——`canUse` 对任意可堆肥物品返回
  true；满桶 / 有流体时 `use()` 返回 `CONSUME`，客户端预测也按已处理走。树叶不再被放到桶顶。
- **管道（物品 / 流体）**：BE 的 `getCapability` 现在返回 `ForgeCapabilities.ITEM_HANDLER`
  （`BarrelItemHandler`：槽 0 堆肥输入、槽 1 泥土 / 固体产物输出）和
  `ForgeCapabilities.FLUID_HANDLER`（tank）。
- **验证**：`build` 通过；**未进游戏**测右键拦截 / 管道（没有装管道模组），JEI 未目视。

## 上一批（2026-11-04 深夜，龙之进化）

- `materials.json` 新增 `draconium`（`gems`，`draconicevolution` 门控）：唯一来源
  `sieve/crushed_end_stone_draconicevolution.json`（根级 `mod` + `patch`）**粉碎末地石 1/8**；
  4 破碎 → 矿块 → 3 条锤表（矿砾→粉碎 / 矿砂→粉末 4–6、矿尘→自身，全带 `mod` 门）。
- 矿块进 `forge:ores/draconium`，**直接复用 DE 的标签熔炼**，不写
  `*_smelting_draconicevolution.json`（避免 JEI 重复配方）。
- 验证：真装 DE 3.1.2.621 + Brandons Core 3.2.1.302 + CodeChicken Lib 4.4.0.528；
  全装 `-PtechMods -PdeMods`：`[materials] 26`、`[sieve] 174`、`[hammer] 91`；
  RCON 熔炉把 `draconium_ore_dust` 熔成 `draconicevolution:draconium_ingot`；手筛 / JEI 未目视。
- 1.20.1 的锤表是手写的（本分支没有 `generate_sieve_assets.py`），新增材料时要手补三条。
- 破碎龙矿的石壳跟来源方块：`STONE_PALETTES["draconium"] = END_STONE`（末地石淡黄），
  不是默认灰石。

## 1.2.0（2026-11-04）

### 骨粉 / 烈焰粉

- `dust` 新增 `minecraft:bone_meal` 20%（经典尘土 1/5）；`sand` 新增
  `minecraft:blaze_powder` 3%；碎下界岩 6% 保留。
- 基表 113 → 115；全装 +TiT 139 → 141、+AE2 143 → 145；AE2 117 → 119。
- 验证：`build`（Java 17，`--offline`）+ 纹理守卫通过，数据用主线
  `check-data-paths.py --target 1.20.1` 验过；未进游戏手筛。

### Extreme Reactors

- 三条 `gems` 门控材料：`yellorium`（1/8，common）、`anglesite` / `benitoite`（各 1/64，rare）；
  没装 ER 时物品/方块/筛表补丁不出现，基表 115 不变；装 ER 时筛表 +9、锤表 +9。
- 三档矿链熔成 `bigreactors:yellorium_ingot` / `anglesite_crystal` / `benitoite_crystal`；
  石墨仍烧煤，cyanite/blutonium 等继续由反应堆产出。
- **匠魂**：yellorium 碎/粉/砂 45 mB、矿块 180 mB、ER 锭 90 / 块 810，铸造回 ER 锭/块；
  用 ER 自带的 `forge:yellorium` 流体，共 10 条（6 熔炼 + 2 锭/块熔炼 + 2 铸造），不新增流体。
- **矿石识别（补齐）**：ER 把 `yellorite_ore` 同时登记在 `forge:ores/yellorite` 和
  `forge:ores/uranium`；我们的 yellorium 矿块现在同样进这两个 tag（块 + 物品），
  `yellorium_broken` 进 `forge:raw_materials/yellorium`（及根 tag）。Mekanism 的 `enriching`、
  IE 的 crusher 等按 `forge:ores/uranium` 取矿的机器因此能磨我们的矿，输出对方的铀粉
  （和 ER 原矿一致，不是 yellorium）。
- 验证：全装 `[materials] 25`、`[sieve] 154`、`[hammer] 88`；RCON 熔炉三种产物均出；
  未进游戏手筛、JEI 未目视。

### BambooMod（仅 1.20.1）

- **入口**：泥土/草方块各 8 条（4 树苗 2%、竹笋 4%、米种 5%、豆 4%、番茄 4%），
  砂砾 3 条宝石（银杏/枫/樱各 1/64）；全部 `mod: bamboomod` 门控，没装时整条跳过，
  基表 115 不变；装 BambooMod 时筛表 +19（泥土 8 / 草方块 8 / 砂砾 3）。
- **堆肥**：它的树叶/树苗/竹笋已在 `#minecraft:leaves` / `#minecraft:saplings`，
  现有 `#exnihilosatellitium:compostable` + `default.json` 已按 125 分处理，没有新增 JSON。
- **验证**：BambooMod 0.6.2 真装；`[sieve] 173 drops`（全装）/ `[hammer] 88`；
  RCON `/exnihilo sieve` 泥土 32 条、砂砾 31 条含新条目；树苗/竹笋 `/setblock` 成功；
  未进游戏手筛、JEI 未目视、树苗生长未测。

## 当前批次（2026-11-04 晚，1.1.2 Bug 修复）

- **木钩 / 骨钩不掉耐久**：`common/event/ToolEvents#onBreak` 的 crook 分支只加钩子表掉落，
  漏了工具磨损。现在非创造模式、且方块确实有钩子表时，对实际手持的钩子扣 1 点耐久；
  耐久耗尽走正常损坏回调（与 hammer 同款）。
- **验证**：服务端 FakePlayer + `gameMode.destroyBlock` 破坏橡树树叶，木钩/骨钩各
  `damage=1`（修复前 0）；`build` + 纹理守卫通过。
- **性质**：纯 bug 修复，不改数据表/贴图/渲染。

## 上一批（2026-11-04 晚，1.1.1 视觉修正）

- 木桶 `CompostItems` + `ItemTint`（灰度树叶乘 `ItemColors`）+ 泥土方块模型 +
  `TintVertexConsumer` 加权混色；成土后显示原版泥土色。
- `CrucibleRenderer` 画真实方块模型；木坩埚在固体未熔完时显示树叶/树苗，不中途切水。
- `COMPOST_TICKS` 1000 → 600（30 秒），JEI 提示同步；删除 `barrel_compost.png`。
- 验证：本线 dev client 截图（腐肉红褐 / 树叶绿 / 50-50 黄褐 / 成土泥土色；木坩埚树叶）；
  `build` + 纹理守卫通过。详情见主仓库 DESIGN §49。
- **1.1.2 修复（1.20.1 独有）**：木钩 / 骨钩在 1.20.1 不掉耐久；`ToolEvents#onBreak` 的
  crook 分支只加了掉落、漏了 `hurtAndBreak`。已按锤子同款逻辑补上（非创造模式，每次有效
  树叶破坏 −1）。服务端 fake player 实测两把钩子各掉 1 点耐久。

## 上一批（2026-11-04 下午，村民 / 脑白金 / 蜂蜜 / 蜜蜂）

- **村民人偶**（`villager_doll`）：8 绿宝石围一圈普通人偶；巫水满桶 + 右键 → 僵尸村民，
  和平掉腐肉。**脑白金**（`brain_platinum`）：蛋 4 + 糖 4 + 绿宝石，右键傻子村民 → 普通村民。
- **糖水 → 浓缩蜂蜜汁**：两个可放置流体（source block + 桶）；满水 + 糖 → 糖水，
  满糖水 + 蒲公英黄 30 秒 → 浓缩蜂蜜汁；玻璃瓶扣 250 mB → 蜂蜜瓶；浓缩蜂蜜桶每 100 tick
  1/6 概率在 6 格内养 1 只蜜蜂（上限 5）。
- **蜂箱**：3 木板 + 3 蜂蜜瓶 + 3 木板 → 原版蜂箱。
- **AE2 陨石粉**：沙、砂砾各 1/16 `ae2:sky_dust`；AE2 掉落 141 → 143。
- **实现**：`BarrelRecipes` 增加 `resultFluid` / `delayTicks` / `drain`；BE 增加延迟换液状态机
  （NBT `PendingFluidFrom/To/Ticks`）、玻璃瓶抽取、蜂蜜养蜂；JEI 流体结果槽 + 延迟/抽取提示；
  Jade 显示“转化中”。流体用 `TintedWaterFluidType` + 原版水贴图 tint。
- **验证**：`-PtechMods` 下 `[barrel] 18 transforms (2 fluid, 16 item)`、`[sieve] 143 drops`；
  data merge 验证 30 秒换液与养蜂；`/summon` 两个新物品正常；sand/gravel dump 含
  `sky_dust 0.0625`。**未验**：真实右键链条、脑白金右键、JEI、流体亮度。

## 历史批次（详细见 [history.md](history.md)）

- **2026-11-03 晚**：工匠巧思（TiT）阿迪特 / 叶绿素 + AE2 赛特斯石英。
- **2026-11-03**：数据包 v2 移植、末影蛋糕移植、三路径 P1/P1.5/P2/P3、Mek 氟石 + Thermal 六种。
- **2026-11-02**：datagen 第二/三批移植、Tinkers 3 / IE 接入、科技模组锭、0.1.0 发布。
- **2026-11-01**：M1–M10（桶/筛/锤钩/坩埚/巫水/瓷桶/蚕/人偶/机器）、P1 薄门面、P2 数据管线。

## 交接清单（新会话先看）

- **工作区**：`/Users/kaifengcrt/Projects/Ex-Nihilo-Satellitium-1.20.1`（`1.20.1-forge` worktree）；
  主工作区 `/Users/kaifengcrt/Projects/Ex-Nihilo-Satellitium` 是 `main`。两条线都已推 origin
  （匠魂批次：`1.20.1-forge` 的 `662a235`；主线说明：`main` 的 `b078814`）。
- **构建**：`JAVA_HOME=/Users/kaifengcrt/Library/Java/JavaVirtualMachines/temurin-17.jdk/Contents/Home ./gradlew build`。
- **客户端**：`./gradlew runClient -PdevMods -PtechMods`；**专用服**：`./gradlew runServer -PtechMods`
  （`libs/` 有 jar 才加载；不带 `-PtechMods` 是 116 / 55 的基表）。
  **只测匠魂锤**：`./gradlew runServer -PtinkersMods`（Mantle + TConstruct，不加载其它科技模组）。
- **先跑**：`./gradlew build` + `python3 scripts/check-textures.py` + `python3 scripts/check-core-imports.py`
  （1 known leak）；分支没有 data / wiki / branch-sync 脚本，涉及数据表时回主线跑
  `check-data-paths.py --target 1.20.1`。
- **已知不一致**：沙/砂砾/尘土各少 1 条钴（1/64），基表 116 vs 主线 119；分支没有
  `generate_sieve_assets.py`，要么补脚本要么手工对齐。
- **dev 环境**：`libs/` 有 Mek/Thermal/Create/IE/Tinkers/TiT + AE2/GuideME + ER/ZeroCore + BambooMod；删掉即回基表。
  热力人偶只在 Thermal 在场（`-PtechMods`）时注册；不带时桶 16 条、物品不存在。
- **进游戏验收（剩余）**：一次性验收清单里的画面/右键手感；村民人偶/脑白金/糖水链/养蜂/
  热力人偶；TiT/AE2 实际筛出与 JEI 页；匠魂炉实际熔化；自动输出抽屉。
- 不要提交 `build/`、`run/`、`reference/`、`libs/`、`.gradle/`。

## 功能现状

- 核心循环与主线一致：12 桶、7 输入筛表、6 基础锤 + 9 材质锤 + 3 Bamboo 宝石锤 + 3 DE 锤 + 1 匠魂锤（装匠魂时）/ 2 钩、39 熔点 + 9 基线热源（联动全开 17）、巫水/瓷桶/11 木坩埚/
  蚕/8 人偶（含 2 只热力条件人偶、村民人偶）、四台机器 + 压缩三件套 + 自动输出。
- 村民/蜂蜜：村民人偶、脑白金、糖水/浓缩蜂蜜汁（source block + 桶）、养蜂、蜂箱配方。
- 数据布局：`recipes/`、`loot_tables/`、`tags/blocks|items/`，标签命名空间 `forge:`；
  JSON 字段是 1.20.1 形态（裸 `conditions`）。
- 25 种材料（14 金属 + 11 矿物；ER 三条走 `gems` 门控）；`gems` 只在对应模组在场时注册；锭候选顺序与主线相同。
- 联动：Mek / Thermal / Create / IE / Tinkers / TiT / AE2 / Extreme Reactors，全部可选、缺失降级。
- 已知差异：筛表少 3 条钴（沙 / 砂砾 / 尘土 1/64）；分支没有 data / wiki / branch-sync 守卫脚本
  （`check-core-imports.py` 有，剩 1 处 KNOWN）。

## 一次性验收清单（作者进游戏）

> 服务端逻辑都已 RCON 验过；下面只列“要看一眼/摸一下”的项。建议创造模式 + JEI。

- [ ] **桶**：12 种桶合成（4 板 + 台阶）；水+熔岩→圆石、熔岩+水→黑曜石；堆肥成土；
      木桶拒绝熔岩的提示；满桶上方倒流体固化。
- [ ] **筛/锤/钩**：7 张筛料表（泥土/沙/砂砾/尘土/草方块/粉碎下界岩/粉碎末地石），三种筛网耐久；6 基础锤 + 9 材质锤 + 3 Bamboo 宝石锤 + 3 DE 锤左键、2 钩；
      粉碎下界岩/末地石能筛。
- [ ] **坩埚**：瓷土→未烧制→烧制；投圆石/沙子；篝火/火把热源；熔料与流体显示切换；
      11 种木坩埚被动熔树叶/树苗、拒绝熔岩。
- [ ] **巫水线**：满水桶 + 菌丝发酵；巫水桶装/倒；巫水+沙→灵魂沙、巫水+树苗→深色橡树苗；
      沙筛古代孢子 → 泥土变菌丝、牛变哞菇。
- [ ] **瓷桶**：未烧制→烧制；舀水/熔岩/巫水；倒进木桶/坩埚；图标流体层染色。
- [ ] **蚕/人偶**：蚕右键树叶→侵染、变白、扩散、掉线、Jade 百分比；8 种人偶配方与
      桶规则（和平掉战利品 / 非和平生成生物）；热力两只 / 村民人偶的右键 / JEI / 模型。
- [ ] **热力人偶**：工作台配方（硝石粉 / 雪球两条）；满熔岩 + 狂风人偶出狂风人、
      满水 + 暴雪人偶出暴雪人；和平模式掉 `thermal:*_rod`。
- [ ] **村民 / 蜂蜜**：村民人偶 + 巫水 → 僵尸村民；脑白金右键傻子村民；
      水+糖 / 糖水+蒲公英黄 30 秒 / 玻璃瓶抽蜂蜜；浓缩蜂蜜桶养蜂；蜂箱配方。
- [ ] **四台机器**：合成；右键开 GUI；能量/火焰/进度条；空槽虚影与状态行；
      插件槽只收对应插件（锤子时运槽上限 1）；燃料槽只收燃料；JEI 箭头点击。
- [ ] **自动输出**：左侧标签页 → 面板；6 个面按钮（上/下/前/后/左/右）与 tooltip 世界方向；
      开启后产物弹出；关掉最后一个面自动关总开关；Esc/E 返回。
- [ ] **机器动画**：锤头下压、筛料薄层变薄、电动蓝火花/内能火焰烟；破坏机器掉全部内容。
- [ ] **管道**：下方漏斗只抽输出格；上方漏斗补料；电动只进不出能量。
- [ ] **配置**：`run/config/exnihilosatellitium-common.toml` 的 `crucible.*` / `machine.*`
      热改生效（坩埚容量、机器速度/耗电）。
- [ ] **TiT / AE2**：草方块筛出叶绿素碎矿、碎下界岩筛出阿迪特碎矿；沙筛出赛特斯水晶/粉；
      两条 AE2 掉落在 JEI 筛子页可见。
- [ ] **匠魂锤**：装配站放下锤头 / 坚韧手柄 → 合成碎矿锤；材料属性 / 特性
      与强化槽显示；左键砂砾掉沙子、耐久 −1、速度跟锤头材料走（1.4.1 修）；
      装配站用 4 燧石 + 1 铁块应用「连锁」（看锤头是否出现锁链 overlay），
      再锤一条砂砾看连锁；装 JEI 看强化配方页。
- [ ] **DE 锤连锁**：用 4 燧石 + 4 铁锭 + 1 module core 合成 `chain_mining_module`，
      装到 DE 锤上锤砂砾 / 沙子看是否一次连锁 32 块；没装模块时不应连锁。

## 验证状态

> 只保留当前仍有效的证据；更早的逐项记录见 [history.md](history.md)。
> **测试绿 ≠ 画面/手感验过**；没进游戏看过的一律标 ⚠️。

| 项 | 状态 | 证据 / 说明 |
|---|---|---|
| 匠魂锤（1.20.1） | ✅ / ⚠️ | 真装 TConstruct 3.12.1 + Mantle 1.11.117：46 tool definitions / 24 station layouts、`tconstruct:modifier` 配方加载无错；`exnihilosatellitium:chain` 静态强化注册成功；FakePlayer 探针（临时命令，已删，铁头 + 木柄）：挖掘速度 **6.0**、最大耐久 **1000**；连锁 0 级 1 块 / 1 耐久、I 级 17 块 / 17 耐久、II 级 33 块 / 33 耐久，中间夹沙子会停在沙子前；build + 纹理守卫 + data 守卫通过。更早的装配站 / 强化页 / tooltip / 材质染色已由作者目视；**未做**：装配站里应用连锁强化的画面、锁链 overlay 的实机外观、JEI 强化配方页。DE 链：模块在 DE 注册表、物品与配方加载、DE 锤宿主接受，`chainLimit` 0 → 32（临时探针，已删） |
| 机器 GUI 压暗（1.20.1） | ✅ | 1.4.0：`AbstractMachineScreen#renderBg` 先调 `renderBackground`；作者实机确认打开机器界面时世界变暗 |
| 叶绿素碎矿熔炼（1.20.1） | ⚠️ | 3 条 `tconstruct:melting`（broken/crushed/powdered 各 45 mB，600°C，`time: 26`，`tinkers_thinking:molten_chlorophyte`）；build + data 守卫通过；**未在游戏里实际熔化过** |
| 木/骨钩耐久（1.20.1） | ✅ | 服务端 FakePlayer + `gameMode.destroyBlock` 破坏橡树树叶：木钩、骨钩各 `damage=1`；修复前为 0 |
| `./gradlew build` | ✅ | 2026-11-13：`BUILD SUCCESSFUL`（`--offline`，Java 17，1.5.0；jar 1007 KB / `50678cbc…`） |
| 1.5.0 发布 | ✅ | `mod_version=1.5.0`；tag `v1.5.0-1.20.1` 与主线 `v1.5.0` 同步；jar 版本 / 大小 / sha 见 [release-1.5.0.md](release-1.5.0.md) |
| 1.6.0 发布 | ✅ | `mod_version=1.6.0`；tag `v1.6.0-1.20.1` 与主线 `v1.6.0` 同步；jar 版本 / 大小 / sha 见 [release-1.6.0.md](release-1.6.0.md) |
| 1.6.1 发布 | ✅ | `mod_version=1.6.1`；tag `v1.6.1-1.20.1` 与主线 `v1.6.1` 同步；jar 版本 / 大小 / sha 见 [release-1.6.1.md](release-1.6.1.md) |
| 1.6.2 发布 | ✅ | `mod_version=1.6.2`；tag `v1.6.2-1.20.1` 与主线 `v1.6.2` 同步；jar 版本 / 大小 / sha 见 [release-1.6.2.md](release-1.6.2.md) |
| `check-textures.py` | ✅ | 322 模型 / 119 blockstate / 220 纹理（2026-12-20 复跑）；七个子模型只引用 vanilla block 贴图 |
| datagen 三批 | ✅ | `ModRecipes` 143 条；71 blockstate + 29 方块模型 + 157 物品模型；`written: 0` 幂等 |
| 数据表加载 | ✅ | 全装 + ER + BambooMod：`[materials] 25`、`[sieve] 7 inputs / 173 drops`、`[hammer] 88`、`[barrel] 18`（缺 Thermal 16）、`[compost] 67`、`[crucible] 39/9` |
| 三路径 P1–P3 | ✅ | 七张表 add/remove/replace/`dump`；`/reload` 前后 dump 逐字节一致；KJS 2001 + CT 14 生效 |
| P1 守卫 | ⚠️ | 2026-12-20 复跑 `check-core-imports.py`：1 known leak（`MachineBlockEntity.java:39` 6 hits，1.20.1 未做 P1）；`common/table` 已纳入扫描；分支仍无 data / wiki / branch-sync 脚本 |
| TiT 阿迪特 / 叶绿素 | ✅ | 22 entries；`ardite → tinkers_thinking:ardite_ingot`、`chlorophyll → chlorophyte_compound`；RCON 熔炉通过；缺 TiT 静默跳过；1.4.0 加 3 条叶绿素碎矿熔炼（见上一行） |
| AE2 赛特斯 / 陨石粉 | ✅ | 141 → 145 drops；RCON sand 含 crystal 0.16667 / dust 0.08333 / sky_dust 0.0625，gravel 含 sky_dust；缺 AE2 时 141、无 unknown |
| Extreme Reactors | ✅ | ER 2.0.84 + ZeroCore 2.1.45 真装：`[materials] 25`、`[sieve] 154`、`[hammer] 88`；`yellorium` 1/8、`anglesite`/`benitoite` 各 1/64；RCON 三种矿块熔炉分别出 ER 锭 / 铅矾 / 蓝锥矿，`RecipesUsed` 指向 `*_smelting_bigreactors`；手筛/JEI 未目视 |
| BambooMod 资源 | ✅ | BambooMod 0.6.2 真装：`[sieve] 173`（+19，泥土/草各 8、砂砾 3）；RCON 泥土 32 / 砂砾 31 含 4 树苗 + 竹笋 + 3 作物 + 3 宝石；`/setblock` 树苗/竹笋成功；堆肥靠现有 leaves/saplings 标签；手筛/生长/JEI 未测 |
| Mek / Thermal / Create / IE | ✅ | 锭候选与矿砾熔炼 6/6、IE 五锭、Create 锌 + 12 条 crushing；多方块未跑 |
| Tinkers 钴 / 种子 / 熔炼 | ✅ | 钴 → `tconstruct:cobalt_ingot`；两个黏液草种子条件注册；95 条匠魂熔炼 + 2 条铸造（共 97）加载无报错（含 ER yellorium 10 + 叶绿素 3） |
| M10 机器 | ✅ | 电动/内能 × 筛/锤、插件、漏斗、自动输出 RCON 全过；JEI 箭头点击已修 |
| 桶 / 堆肥 / 固化 | ✅ | RCON：堆肥成土、满桶固化、牛奶史莱姆、比较器/雨水 |
| 坩埚 / 巫水 / 瓷桶 | ✅ / ⚠️ | 39+9 基线表（联动热源全开 17）、篝火/熔炉速率、巫水发酵与转化、瓷桶 capability；2026-11-27 瓷桶满桶倒出 / 半桶不放已验；2026-12-29 补坩埚物品能力（并补回流体能力）与瓷桶舀取移除源方块，本线仅构建通过、未开服实测；主线 RCON 已验漏斗侧向投料与 Mekanism 加热器 `active=true/false`（0.3 融化 / 关闭不融化）；Create / DE / Bamboo 热源仅数据与构建验证 |
| 同类低级错误排查（2026-12-29） | ✅ / ⚠️ | 手动筛创造投料不再消耗；坩埚 / 手动筛客户端预测走客户端表 fallback（`hasMelt` / `hasDrops`）；木桶 `canUse` 补蘑菇煲；本线 `build --offline` + 纹理/core 守卫通过，未进游戏目视 |
| 蚕 / 人偶 | ✅ | 侵染进度/扩散、8 种人偶（含热力 2 只、村民）生成与和平掉落 RCON 验过；2026-11-27：600 tick（30 秒）成熟、钩表蚕 0.05 |
| 石头锤 / 孢子 / 机器掉落（2026-11-27） | ✅ / ⚠️ | 临时 FakePlayer：11 条石子规则 `x4-4`、自动锤石头出 4 圆石石子、圆石→砂砾 / 砂砾→沙子不变；草方块 / 泥土 → 菌丝、圆石 PASS；机器内容物：生存 / 创造都掉；创造模式锤子 / 钩子零掉落。**真实玩家右键与 JEI 未目视** |
| 原生矿锤（2026-11-27） | ✅ / ⚠️ | RCON：Thermal / IE / Create / 匠魂 / TiT / ER 原生矿 → 4–6 破碎矿，本模组矿块规则不变；自动锤磷灰石矿 → 6；`[hammer] 144`（`-PtechMods`）；**手动左键与 JEI 未目视** |
| 热力人偶 | ✅ / ⚠️ | `[barrel] 18`、dump 两条规则（`thermal:blitz` / `thermal:blizz`，和平 `thermal:*_rod`）、`/summon` 两物品通过；配方经 `/reload` 解析探测；合成 / 右键 / JEI 未实测 |
| 村民 / 蜂蜜 | ✅ / ⚠️ | 两个新物品 `/summon` 正常、配方由 datagen 生成；data merge 验证 30 秒换液、蜜蜂生成（`PersistenceRequired`）；流体有 source block + 桶，桶内改四面盒渲染；脑白金已改为 `EntityInteract`（免 Shift）；真实右键 / 玻璃瓶抽取 / JEI 未测 |
| 压缩机三件套（2026-11-28） | ✅ / ⚠️ | RCON：内能 4 破碎 → 1 矿砾（1 煤 1 次 5 burn）、电动 500→450 FE、光能露天工作；第 9 页输入可工作；拆容量 411→219（旧布局）；自动输出进下方箱子；`[compress] 47`。**GUI / JEI / 真实右键未目视** |
| 压缩机模型重绘（2026-12-30） | ✅ | 与主线同步：卧罐 + 泵头 + 皮带轮模型 / 14 张贴图由 `art/blocks/compressor/generate.py` 生成；`build --offline`、`check-textures`（322/119/230）、core（1 known）通过；模型 / 贴图与主线逐字节相同，**2026-12-31 主线 dev client 实机验收通过**（本线未单独开客户端） |
| 压缩机工作动画（2026-12-30） | ✅ | 与主线同步：皮带轮圆盘交给 `CompressorRenderer`（BER）按工作周期旋转；物品模型保留静态圆盘（`HAND_MODELS` +3，删 generated 物品模型）；`build --offline`、`check-textures`（322/119/230）、core（1 known）通过；**2026-12-31 主线 dev client 实机验收通过**（本线未单独开客户端） |
| 压缩机 Jade 翻译 / BER 崩溃修复（2026-12-31） | ✅ | `0b98d2d9` Jade 配置翻译键（`config.jade.plugin_exnihilosatellitium.compressor`，1.6.0 起客户端启动清资源包）；`507189e6` 先盘面后踏面两个 render type 分段绘制（`Not building!` 崩溃）；与主线同修，dev client 实机验收通过 |
| 客户端画面 | ✅ / ⚠️ | 1.4.0 机器 GUI 压暗已由作者实机确认；其余新物品/流体、热力人偶、TiT/AE2 物品、自动输出抽屉、JEI 页仍未目视 |
| 合成 / 右键手感 | ⚠️ | 全部配方 JSON 已加载，但没有玩家逐项实测 |

## 下一步（按价值排序）

> **2026-12-20 第三轮技术债（与主线同步）**：先 #82 `compress` 进 `TableId` / `assets/` 镜像 / snapshot
> （主线 `docs/tech-debt.md`，两线同改）；#83 抽共享机器逻辑（燃料容器 / 自动输出 / 缩页）；
> #84/#54 去抖 `setChanged` 与缓存状态；#51 的 1 处 KNOWN（`MachineBlockEntity` Forge import）清零；
> #52 最小 JUnit。

1. **匠魂锤收尾**：逐个强化看 overlay 位置/大小（急速 / 发光 / 钻石 / 自动烧炼等），
   决定要不要补流体罐/装桶；再看 JEI 工具页与左键手感；如果决定连 id 改成
   `crushing_hammer`，要接受测试世界旧锤失效。
2. **1.5.0 商店收尾**：`v1.5.0-1.20.1` 与主线 `v1.5.0` 已推送；CurseForge / Modrinth
   上传待所有者。1.3.2 / 1.4.x 的旧包上传也仍待所有者。
3. **一次性进游戏验收 M1.5–M10**：桶/筛/锤/钩/坩埚/巫水/瓷桶/蚕/人偶（含热力两只、村民）+
   糖水链/养蜂、四台机器、自动输出抽屉、BER 动画、JEI 页面、TiT/AE2 实际筛出。
4. **修分支筛表钴差异**：沙/砂砾/尘土各补 1 条 1/64（或补 `generate_sieve_assets.py`），
   与主线基表 119 对齐。
5. **P4 JEI 同步 + fixture CI**；P3 状态机拆分；advancement / CI。
6. **更多 supported mods**：AE2 充能赛特斯 / 天石粉、TiT 其它矿、IE 1.21.1。

## 已拍板的决策

- **匠魂可改造锤（2026-11-09，所有者指定）**：只做 1.20.1（匠魂 3 无官方 1.21.1）；
  装配站用 **锤头 + 坚韧手柄 + 2×大板**（1.4.1 改掉，见下条）；**单方块**粉碎，不加基础 AOE、
  不登记 `aoe` tag；去大锤的 0.4 挖掘惩罚、耐久 ×4.0；**显示名「碎矿锤」**（英文 Crushing Hammer），
  物品 id **保留 `ex_nihilo_hammer`**（测试世界旧锤仍可用）；材料染色 + 16 个常用强化 overlay，
  流体罐/染色/粘液覆层外观暂不做。
- **碎矿锤配方（2026-11-11，所有者指定）**：装配站改成 **1 锤头 + 1 坚韧手柄**，别和大锤同款；
  只动部件列表 / `default_materials` / 装配站槽位，属性与耐久倍率保持 1.4.0 的值
  （所以同材料耐久比四件时低）。
- **项目名**：`Ex Nihilo: Satellitium` /「无中生有：众星捧月」；mod id `exnihilosatellitium`，
  Java 包 `com.kaifengcrt.exnihilosatellitium`，资源命名空间 `exnihilosatellitium`（2026-10-28）。
- **许可证 MIT**（2026-10-27 从 ARR 转）；Forge MDK 仍 LGPL-2.1，见 [THIRD-PARTY.md](../THIRD-PARTY.md)。
- **材料表 + 自持矿物链**（2026-10-29）：自动发现保留，但注册只认材料表。表内材料由我们
  手写颜色 / `tier` / `rarity`，并在游戏里拥有完整自有链（矿砾 → 破碎 → 粉碎 → 粉末 → 锭）；
  表外材料只生成骨架行、默认关闭，作者填值并重启后开启。不做“扫到即生效”。
  详见 [DESIGN.md](DESIGN.md) §6.1 第 4 条、§6.4；表结构见 [data-format.md](data-format.md) §8。
- **方块走 vanilla-sampled**：模型直接引用 `minecraft:block/*`，不复制/不打包原版贴图。
  七种桶共用 `barrel_base.json` 几何；木桶侧重木种木板 + 去皮原木内壁 + `gray_concrete` 深灰箍，
  石桶用 `stone` + `smooth_stone` + `deepslate_tiles`。
- **物品与特殊表面自有像素**：瓷土、堆肥面；不把 AI 生图放进 release。
- **原版 Ex Nihilo 与 Omnia 都是 GPLv3**：只对照玩法数值/行为，不复制代码、JSON、贴图、模型、
  音效；`reference/` 和本地 Omnia jar 只读、gitignore、不随包分发。复制 GPL 资源就必须改 GPLv3。
- **木桶 14×16×14 内缩**；物品模型用开口 block model + `display` 变换（没有封闭盖）。
- **七种桶共享一个 BE 类型**；行为/NBT/Jade 完全一致，石桶暂不做差异化。
- **堆肥用 1000 分制**：以 **Omnia 1.10.2** 的表为骨架，原版 1.7.10 校验比例；
  Sequentia 只借 1000 刻度，不采用它的重平衡。树苗/树叶 125、面包 125、花/蘑菇 100、
  腐肉/蜘蛛眼/小麦 85、肉/南瓜派 175、鱼 120、瓜块 150、胡萝卜等 80。
  满 1000 后 600 tick（30 秒）变 DIRT。老存档按 `CompostScale` 缺失自动 ×10 迁移。
- **Jade 是可选依赖**：`compileOnly` API，不打包；没装时插件类不加载。
- **月光魔法是可选软依赖**：`moonlight_magic`，目前只占位，没有实际联动内容。

## 踩过的坑

（改代码前先看）

- **可选兼容类不能挂 `@EventBusSubscriber`**：`TinkersClient` 一旦带注解，FML 在没有匠魂的
  客户端也会加载它，类里的 TiC 引用直接让游戏崩在 `common_setup`。正确做法是核心在
  “客户端 + 模组在场”时反射调用 compat 的 `register(modBus)`，已改。

- **ForgeGradle 卡 `Checking server connections`**：加 `-Dnet.minecraftforge.gradle.check.certs=false`。
- **直连 TLS 失败（libraries.minecraft.net / repo.maven TLS handshake）**：缓存已齐时用 `--offline` 构建/启动。
- **`FluidTank` NBT 是顶层** `FluidName` / `Amount`，不是 `{Fluid:{...}}`。
- **`#minecraft:crops` / `#minecraft:seeds` 不是 1.20.1 物品标签**；用 `#forge:*` 或具体 id。
  `minecraft:carrots/potatoes` 是方块 id，物品是 `carrot` / `potato`。
- **内缩模型的外侧面不能加 `cullface`**：墙在 z=1/x=1，不在方块边界，加了会整面被剔除。
- **堆肥标签和 JSON 必须同步**：服务端也先查 `#exnihilosatellitium:compostable`，JSON 里有但标签没有 = 不能堆肥。
- **堆肥刻度从 100 改成 1000**：老存档没有 `CompostScale`，`load()` 会 ×10 并缩放计时；新存档写 `CompostScale:1000`。
- **共享 BE 类型要列全七种方块**：`BlockEntityType.Builder.of` 漏一个，放置后 BE 不创建 / ticker 为 null。
- **旧配方 `#minecraft:planks` 必须删掉**：它会和具体木种配方同时匹配，产物不可预测。
- **子模型不要直接当方块模型用**：`barrel_base.json` 没有 `textures`，只作为 parent。
- **Jade / 月光魔法生产 jar 不能直接丢 `run/mods` 做 dev 测试**：SRG 名会 `NoSuchFieldError`；
  联调要正式服务端/客户端，或用 deobf 依赖。本分支已改成 `libs/` + `fg.deobf` +
  `mixin.env.remapRefMap`（见「现在停在哪」），新加 mod 照这个套路放。
- **Jade provider 缺 `config.jade.plugin_<ns>.<uid>` 翻译会直接崩客户端**：jade 11 在
  `JadeClient.onGui` 里 `AssertionError`（`Missing config translation`），不是可选提示。
  分支的木桶插件 uid 是 `barrel`，`config.jade.plugin_exnihilosatellitium.barrel` 已补。
- **AE2 生产 jar 不能直丢 `run/mods`**：ForgeGradle dev 会因 SRG mixin
  `@Shadow field f_129762_ was not located` 崩服；必须放 `libs/` 并由 `-PtechMods` 走 `fg.deobf`。
- **1.20.1 `FluidType.initializeClient` 在构造器里调用，早于子类字段赋值**：tint 不能存实例字段，
  否则客户端拿到 0（黑色/透明）；按 `descriptionId` 映射常量。
- **条件物品的模型不能交给 datagen**：热力人偶只在 Thermal 在场时注册，模型手写；
  `ModItemModels.HAND_FLAT_MODELS` 按名字跳过，否则 datagen 一旦看到 Thermal 就会写出同名
  模型和手写文件撞路径。字段是 `@Nullable`，用它的地方（创造栏等）必须 null 检查。
- **村民交易界面会抢右键**：`Item#interactLivingEntity` 在村民身上只有潜行时才走到
  （Forge 只在 `Villager#mobInteract` 的 `!isSecondaryUseActive()` 分支里继续）；
  要免 Shift 必须在 `PlayerInteractEvent.EntityInteract` 里取消事件（该事件在 `Entity#interact`
  之前）。脑白金走这个入口，`BrainPlatinumItem.tryConvert` 仍保留给潜行/其它路径。
- **TiT 阿迪特/叶绿素是单源**：只从碎下界岩 / 草方块出，不再扩散到砂砾/沙子/尘土；
  改筛表前先看 `scripts/generate_sieve_assets.py`（分支没有这个脚本，需手工对齐）。
## 常用命令

```bash
export JAVA_HOME=/Users/kaifengcrt/Library/Java/JavaVirtualMachines/temurin-17.jdk/Contents/Home
./gradlew build --offline
python3 scripts/check-textures.py

./gradlew runServer -PtechMods          # RCON：localhost:25575 / eni
./gradlew runClient -PdevMods -PtechMods
./gradlew runData --offline

# 推送（SakuraCat 代理；代理开着时走 ssh.github.com:443；代理没开时直连 22 也可，2026-11-04 实测）
export GIT_SSH_COMMAND='ssh -i ~/.ssh/id_ed25519_github -o IdentitiesOnly=yes -o ProxyCommand="nc -X connect -x 127.0.0.1:12450 %h %p"'
git -c url."ssh://git@ssh.github.com:443/WanConcubine/Ex-Nihilo-Satellitium.git".insteadOf="git@github.com:WanConcubine/Ex-Nihilo-Satellitium.git" push origin 1.20.1-forge
```

## 文件地图

```
src/main/java/com/kaifengcrt/exnihilosatellitium/
├── ExNihiloSatellitium.java        # 入口（Forge 的 FMLJavaModLoadingContext）
├── registry/                       # Block / Item / BlockEntity / MenuType / CreativeTab
├── common/
│   ├── block/                      # Barrel / Sieve / Crucible / UnfiredCrucible / Machine / Liquid
│   ├── blockentity/                # 桶 / 筛 / 坩埚 / 侵染树叶的状态机、NBT、比较器
│   ├── fluid/                      # 巫水（ForgeFlowingFluid + FluidType）
│   ├── barrel/ compost/            # 转化表 / 堆肥表 + reload listener
│   ├── sieve/ hammer/ crook/       # 筛表 / 锤表 / 叶表 + reload listener
│   ├── crucible/                   # 熔点 + 热源表 + reload listener
│   ├── machine/                    # 四台机器：SieveRolls / HammerRolls / UpgradeItem
│   │   ├── block/ blockentity/ menu/
│   ├── material/                   # materials.json 读取（注册期，ingots 候选）
│   ├── config/                     # ExConfig（ForgeConfigSpec）
│   ├── network/                    # 机器输出配置用的 C2S 包
│   ├── event/                      # CommonEvents（reload）、能力注册
│   └── tag/ModTags.java
├── client/                         # BER（桶/筛/坩埚/机器/蚕）、GUI 屏、ClientEvents
├── compat/                         # MoonlightCompat、jade、jei、kubejs、crafttweaker（可选软依赖）
├── datagen/                        # 三批：标签/掉落表 + 配方 + blockstate/模型
└── platform/                       # 本版的机器能量/物品能力适配
```

数据在 `src/main/resources/data/exnihilosatellitium/`（`recipes/`、`loot_tables/`、`tags/`），
格式见 [data-format.md](data-format.md)；datagen 现状见 [datagen.md](datagen.md)。

## 文档维护

- **当前状态只写在本文件**；DESIGN 写“为什么/架构/里程碑”，data-format 写“JSON/NBT/命令”，textures 写“美术规则”。
- 改完功能先回写本文件的验证表，再改 DESIGN 的实现记录。
- 不要在本文件抄大段设计；链接过去。
- **批次叙事只留当前批次**；上一批/更早的搬到 [history.md](history.md)（2026-11-02 整理时搬走过约 100 行）。
