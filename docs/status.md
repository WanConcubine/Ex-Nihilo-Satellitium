# 当前状态（交接卡）

> 最后更新：2026-12-31 · 当前版本 **1.6.2**（双线；已发布，tag `v1.6.2` / `v1.6.2-1.20.1`）
> 本文件只写「现在停在哪 / 怎么验的 / 下一步」。1.5.0 之前的批次叙事在 [history.md](history.md)，
> 架构与取舍在 [DESIGN.md](DESIGN.md)。表尺用 `python3 scripts/table-sizes.py` 生成，不要手抄。

## 一句话

**双版本**：主线 **1.21.1 / NeoForge 21.1**（`main`）+ **1.20.1 / Forge 47.4**（`1.20.1-forge`，
worktree `../Ex-Nihilo-Satellitium-1.20.1`）；M1–M10、datagen、三路径 P1–P3、数据包 v2 都已完成。

**1.5.2 已发布**（tag `v1.5.2` / `v1.5.2-1.20.1`，2026-11-26 构建、打 tag 并推送）：内能机器的燃料
容器不再复制（熔岩桶退 1 个空桶、留在燃料槽，自动输出会把它推进相邻容器），燃料槽支持任意「桶是可燃
燃料」的液体容器（Mek 储罐装熔岩实测可烧），自动输出配置界面文字改纯白 + 绿色描边。剩下的是商店上传
（所有者）、画面 / 手感验收、CI 旧 `ci-logs` 分支清理、P4 JEI 同步。

**1.6.0 已发布**（tag `v1.6.0` / `v1.6.0-1.20.1`，2026-12-29 构建、打 tag 并推送）：
压缩机三件套（5×5、箭头/gauge、虚影、JEI、Jade；压缩表纳入 `TableId` 全套）+ 2026-11-27 的
平衡改动（蚕 5%、侵染 30 秒、原生矿锤、石头锤、机器掉落、古代孢子）+ 2026-12-29 的瓷桶 / 坩埚 /
末影蛋糕 / 手动筛修复；jar 版本、大小与 sha 见 [release-1.6.0.md](release-1.6.0.md)。
CurseForge / Modrinth 上传待所有者操作。

**1.6.2 已发布（2026-12-29）**：兑现评论区承诺，坩埚新增根级 `mod` 门控热源
`create:blaze_burner`（`smouldering` 0.2 / `fading` 0.25 / `kindled` 0.35 / `seething` 0.5）、
`mekanism:fuelwood_heater`（`active=true` 0.3）、`mekanism:resistive_heater`（`active=true` 0.4）、
`draconicevolution:awakened_draconium_block`（0.5）、`bamboomod:kagaribi`（篝火 0.25）；
热源基线 9、联动全开 17。tag `v1.6.2` / `v1.6.2-1.20.1`，jar 见
[release-1.6.2.md](release-1.6.2.md)。两线 build + 守卫通过；主线 RCON 已验 Mekanism 加热器
`active=true/false`（0.3 融化 / 关闭不融化）。

**1.6.1 已发布（热修，2026-12-29）**：`HammerRecipes.ruleFor` 改为服务端表为空时回退
`clientRecipes`（与 `BarrelRecipes` 一致），修复专用服客户端上 `HarvestCheck` / `BreakSpeed`
读不到锤表、所有锤子（含龙之进化 / 匠魂联动锤）敲石头等方块变慢或像挖不动的问题。
tag `v1.6.1` / `v1.6.1-1.20.1`，jar 版本、大小与 sha 见 [release-1.6.1.md](release-1.6.1.md)。
两线 `build --offline` + core / data / branch-sync 守卫通过。

**2026-12-29 玩家反馈修复（双线）**：坩埚补 `Capabilities.ItemHandler.BLOCK`（`CrucibleItemHandler`，
槽 0 直接进入熔料队列，漏斗 / 管道任意面可投料；1.20.1 线同时补回此前缺失的
`ForgeCapabilities.FLUID_HANDLER`）；瓷桶舀取改走 `BucketPickup.pickupBlock`，只认源流体并真正移除
世界方块（修复水舀不掉、熔岩可无限复制）。倒出按原版铁桶流程重写：用 `canPlaceLiquid(当前流体)`
决定倒入点击格还是相邻格，放不下时回退相邻格（修复熔岩/已含水树叶右键无反应），并补 `mayUseItemAt`、
创造模式不消耗满桶、失败返回 `fail`。主线 dev 服 RCON 验过侧向漏斗投圆石；瓷桶舀取/倾倒尚未
进游戏目视。详见下方验证表与 [DESIGN §65](DESIGN.md)。

同轮同类排查（双线）：末影蛋糕主线补回“仅空手才吃 / 传送”，手持物品改为正常放置（与 1.20.1 对齐）；
手动筛投料在创造模式不再消耗物品；主线手动筛补上 ticker 客户端保护；坩埚与手动筛的客户端预测
改用客户端侧表（`hasMelt` / `hasDrops` fallback），避免专用服客户端预判不到可熔 / 可筛物品而在
服务端落成方块；1.20.1 木桶补上蘑菇煲客户端预测。

**2026-12-27 #82/#87 已修（双线）**：`compress` 表纳入 `TableId` 全套（`assets/` 镜像、overlay、
`/exnihilo dump compress`、主线 P4 snapshot、KubeJS `CompressEvents`、CraftTweaker
`mods.exnihilosatellitium.Compress`）；`CompressRecipes` 改走 `TableBuilder`，支持 `#tag` 输入、
`mod` 门、`patch` / `remove` 与脚本 overlay（专用服客户端 JEI 压缩分类不再空表）。
验证见下方验证表。

**2026-12-20 第三轮技术债巡查（双线）**：[tech-debt.md](tech-debt.md) 新增 #82–#88，两条线都已确认：
`compress` 表未进 `TableId`（缺 `assets/` 镜像 → 客户端 JEI 压缩分类读到空表；也不进 snapshot / dump /
KJS / CT）、压缩机复制 M10 机器逻辑、每 tick `setChanged()` / 菜单查询全表扫描、零测试仍开放；
1.20.1 分支 core 守卫剩 1 处 KNOWN（`MachineBlockEntity` 的 Forge import）。本轮只跑守卫，
未跑 `build` / `runData` / 进游戏。

**上一版 1.5.0**（2026-11-13）新增电动筛 / 电动锤的第 7 个插件「扩容升级」（每件 +1 页，共 9 页），
管道 / 漏斗 / 自动输出只看平铺的活动页。1.4.2 及更早的批次细节见 [history.md](history.md)。

## 2026-11-27 平衡改动（未发版）

- **蚕的钩表掉率 2% → 5%**：10 张 `crook/*.json` 全部上调，骨钩 ×1.5 后为 **7.5%**。
- **侵染树叶成熟 100 秒 → 30 秒**：`InfestedLeavesBlockEntity` 改成 600 tick 计数
  （`TICKS_TO_FULL`），进度由计数换算，第 600 tick 整到 100 %；老存档只存浮点 `Progress`，
  读档时按 `round(progress × 600)` 反推。扩散阈值仍是 60 %、每 100 tick 一次（18 秒后开始扩散）。
- **锤原生矿方块 → 4–6 个破碎矿**：每种材料新增 `hammer/<id>_ore_natural.json`，`input` 用加载器的
  公共矿标签（`#c:ores/<id>` / `#forge:ores/<id>`），覆盖原版铁 / 金 / 铜和已支持模组的原生矿
  （Mek / Thermal / Create / IE / 匠魂 / 工匠巧思 / ER / DE），不用逐个写方块 id。
  **具体规则优先**，所以本模组自己的矿砾 / 矿砂 / 矿尘仍走原表（→ 粉碎 / 粉末 / 自身）。
  ER 的 yellorite 矿只标在 `ores/yellorite`（石制变种另被标进 `ores/uranium`，1.20.1 的深板岩
  变种没打任何标签），所以另用 `yellorium_ore_natural_yellorite.json` 读别名标签，并用两条具体规则
  （`bigreactors_yellorite_ore` / `bigreactors_deepslate_yellorite_ore`）固定为 `yellorium_broken`。
- **表尺**：见下方「表尺」（随后加入石头规则后锤表为 **80 / 131**）。
- **守卫**：`check-branch-sync.py` 现在把 `#c:` / `#forge:` 归一后比较（原来靠两条通配 ALLOW
  掩盖，也会盖住 `c:strings` / `forge:string` 这种名字差异）；1.20.1 线的数据已同步。
- **验证**：见下方验证表（RCON 实测原矿掉落 4–6、侵染 600 tick 成熟、钩表 5 %）。

**同日晚些的第二批**（瓷桶 / 孢子 / 石头锤 / 机器掉落）：

- **瓷桶只能倒满桶**：装满 1000 mB 才能像水桶一样倒出流体方块；不足 1000 mB 时不能放方块，
  只能倒进容器（木桶 / 坩埚 / 其它模组储罐，走原有流体能力交互）。工具提示里的
  「可装熔岩与巫水」已删除。
- **古代孢子**：右键**草方块**也能变菌丝（原来只认泥土）。
- **锤石头类 → 4 个对应石子**：石头 / 平滑石头 → 圆石石子；花岗岩 / 闪长岩 / 安山岩（含磨制）→
  对应石子；深板岩 / 深板岩圆石 / 磨制深板岩 → 深板岩石子。圆石→砂砾、砂砾→沙子的经典链不动。
- **机器内容物**：**生存和创造**破坏都会掉出工具 / 输入 / 燃料 / 产物 / 升级
  （创造模式原本会跳过，已按所有者要求去掉 `isCreative()` 判断；机器方块本体仍按原版创造规则不掉）。
- **锤 / 钩在创造模式不掉落**：原版创造破坏本来就没有掉落。主线原来另挂 `BlockEvent.BreakEvent`
  给锤子补掉落，1.20.1 线是在 `BreakEvent` 里手动掉；现在两条线都改成「创造模式直接放行、
  不替换掉落」，所以在创造里用锤子 / 钩子敲方块和空手一样，不掉东西。
- **表尺**：锤表基线 **80**、全开 **131**（+11 条石子规则）。

## 2026-11-27 压缩机三件套（未发版，两线）

新增三台 4→1 压缩机（`fuel_compressor` / `electric_compressor` / `solar_compressor`），
共用 `CompressorBlock` + `CompressorBlockEntity` + `CompressorMenu` / `CompressorScreen`：

- **形状**：输入 / 输出各 **6 行 × 4 列 = 24 格**；每个扩容升级给**输入和输出各加一页**。
  - 内能：扩容上限 **4**（5 页），燃料刻消耗是内能筛/锤的 **1/8**，每次 **1 秒**（20 tick）。
  - 电动：速度上限 **2**、扩容量上限 **8**（9 页），FE/t 是电动筛/锤的 **1/8**，每次 **1 秒**。
  - 光能：**亮度 > 7** 才工作，每次 **4 秒**（80 tick），**不能放任何升级**。
  - 三台都接自动输出配置（复用 `MachineOutputScreen`，`AutoOutputHost` 接口）。
- **配方表**：`data/<ns>/compress/*.json`（`input` → `result`，机器固定消耗 4 个、产出 1 个），
  默认 **83 条**：26 种材料的破碎/粉碎/粉末 → 对应矿砾/矿砂/矿尘，加 5 种石子 → 对应方块。
  宝石条目按支持模组 `mod` 门控。`/reload` 重读。
  **暂未接入** `TableId` / `/exnihilo dump` / snapshot / KubeJS / CraftTweaker；JEI 已接（见
  [customization-roadmap.md](customization-roadmap.md) 的缺口记录）。
- **实现**：`common/compress/CompressRecipes`（独立 reload）、`common/machine/compressor/`（power / block /
  BE / 输入输出页）、`platform/machine/CompressorItemHandler`、`CompressorMenu` / `CompressorScreen`、
  共享 `AutoOutputHost` + 泛化后的 `MachineOutputScreen`。GUI 用**原生格子**（`inventory.png` 的槽位贴图）
  + 复用 M10 的 `arrow_track/fill`、`energy_*`、`fuel_*` 贴图（10×44 gauge + 图标）
  + 新太阳图标；没有整张 GUI 贴图。
  方块模型 2026-12-30 重绘为「卧式储气罐 + 泵头 + 皮带轮」（§66）：底座色带 + 13.5×7×13 卧罐 + 双箍带 +
  鳍片泵头（顶面压力表）+ 排气短管法兰 + 东端 10×10 像素圆皮带轮（辐条 / 轮毂 / 橡胶踏面），
  三档靠底座与泵头底部的色带区分；`art/blocks/compressor/generate.py` 同时生成 14 张贴图与 3 个模型 JSON，
  `machine_compressor_top.png` 已删。2026-12-30 同轮加了工作动画：圆盘交给 BER `CompressorRenderer` 旋转
  （`BlockEntityRenderer`，工作周期一圈，停工静止），方块模型只留 hub，物品模型保留静态圆盘。
- **验证**（RCON + 临时手动 tick 命令，验完已删）：内能 8 破碎 → 2 矿砾、1 煤耗 5 burn（2 次共 10）；
  电动 500 FE 起 1 次后 450（50 FE/次，20/8×20）；光能露天 4 破碎 → 1 矿砾、盖住后不工作；
  5 页（4 扩容）/ 9 页（8 扩容）的输入页可工作；拆扩容量时高页物品并回当前页（旧 6×4 槽 411 → 219；新 5×5 对应 428 → 228）；
  自动输出把产物推进下方箱子；三台都能正常加载（本机 Mek+ER 为 `[compress] 59`，全开理论 83）。
  **GUI 已目视**（1.21.1 dev client，GUI scale 3，窗口 1249×748）：输入/输出 **5×5**，界面高 **220**（原 262）；**箭头在两组缓存中间**，FE/燃料/光照是 **10×44 纹理 gauge + 图标**（gauge 有深色底框，0 时也可见），燃料/速度/扩容槽在输入下方；状态行、自动输出抽屉开合与开关正常；真实右键能开 GUI。
  **JEI 已有「压缩（4 → 1）」分类**（59 条，点界面中间箭头可打开，输入槽有料时聚焦该输入）；**Jade** 显示状态、输入/输出数量，内能显示燃烧、光能显示光照，电动沿用原版 FE 行。

## 表尺（唯一出处）

2026-11-27 重算（锤表），其余 2026-11-14；口径写在 `scripts/table-sizes.py` 头部；加条目 / 改门控后重跑它，别手算。
主线基线 **7 输入 / 119 掉落**，1.20.1 基线 **116**（少 3 条钴：沙 / 砂砾 / 尘土各 1/64）。

| 表 | 主线 | 1.20.1 | 模组增量 |
|---|---:|---:|---|
| 筛表 | 119 | 116 | 热力 +18、ER +9、AE2 +4、Mekanism +3、末影接口 +1、龙之进化 +1；匠魂 +4（1.20.1 +12）、工匠巧思 +1；BambooMod 仅 1.20.1 +19 |
| 锤表 | 80 | 80 | 热力 +24、ER +15、Mekanism +4、工匠巧思 +4、龙之进化 +4 |
| 压缩表 | 47 | 47 | 热力 +18、ER +9、Mekanism +3、工匠巧思 +3、龙之进化 +3；全开 83 |
| 钩表 | 10 | 10 | — |
| 桶表 | 16 | 16 | 热力 +2（狂风 / 暴雪人偶） |
| 堆肥 | 67（含 12 个标签） | 67 | — |
| 坩埚 | 39 熔点 / 9 热源 | 39 / 9 | 热源：BambooMod +1、Create +4、龙之进化 +1、Mekanism +2（全开 17） |

「全开」= 基线 + 全部增量：筛表 160 / 184，锤表 131 / 131，压缩表 83 / 83。这是理论值；热力的增量只在装了
Thermal 时生效（本地目前只有 1.20.1 版），主线没装就按基线算。

## 1.5.0（2026-11-13）

- **物品**：`capacity_upgrade`（扩容升级 / Expansion Upgrade），`stacksTo(8)`；第 7 个插件物品。
  合成 3×3：`铁锭 纸 铁锭 / 纸 任意箱子 纸 / 铁锭 纸 铁锭`，箱子用标签
  `#exnihilosatellitium:chests`（箱子 / 陷阱箱 / 末影箱），配方由 datagen 生成。
- **槽位**：电动机器槽 `2` 速度、`3` 时运、`4` 扩容、`5` 预留；内能机器没有插件槽。
  每个扩容物品 +1 页，堆叠上限 8，总页数 1..9；**不加 FE/t 消耗**（电费仍只按速度/时运数量算）。
- **输出布局**：物理库存一次分配 9 页（电动 114 格、内能仍 15 格），`outputSlotEnd()` 只露出
  活动页；基础页仍是 `6..17`，第 2 页 `18..29`，……第 9 页 `102..113`。
- **IO 平铺**：`MachineItemHandler#getSlots()` 返回全部活动页，自动输出/漏斗/管道从第 1 页扫到
  最后一页；页只是 GUI 视图，不是 IO 概念。
- **GUI**：输出 3×4 下方新增 `<` / `x/y` / `>`，只有多于 1 页时出现；客户端先切本地页，
  再走原版容器按钮通道（`clickMenuButton`）让服务端切同一页并全量重发菜单内容。
- **缩页回收**：拆掉扩容后，高页里的物品先并回活动页，放不下的掉在机器上方；不会静默消失。
- **顺手修复**：`insertOutput` 改为返回剩余量；旧实现在“先并进半组、后面满”时会把已并进去的
  部分再整份掉出，造成复制。
- **1.20.1 线**：同功能已同步到 `1.20.1-forge`（tag `v1.5.0-1.20.1`）；同一套页 / IO /
  缩页回收逻辑，`src/main/java` 与 datagen 各自适配 1.20.1 API。
- **验证**：`build`、纹理守卫（308 模型 / 116 blockstate / 191 纹理）、core 守卫、data 守卫
  （298 recipes / 75 loot / 76 tags）、wiki 守卫通过；RCON 验证 8 扩容时槽 113 仍在、自动输出与
  漏斗能从第 9 页（槽 100）抽取、基础页塞满后机器继续往槽 18–20 产出、拆扩容后槽 113 的物品
  并回槽 6、基础页塞满时高页产物弹出且机器停机。1.20.1 线另跑 `build` + 纹理守卫（316 模型 /
  214 纹理）+ data 守卫，并用电动锤 RCON 验证基础页塞满后槽 18 产出砂砾。
  **GUI 翻页、配方实际合成、JEI 未目视。**

## 1.5.1（2026-11-20）

- **`ores.hideUnprovided`**（2026-11-20，来自玩家反馈「没装匠魂也会筛出钴 / 阿迪特」）：`materials.json`
  里列的候选模组一个都没装时，该材料的筛 / 锤产出、创造栏条目、JEI 页面一起隐藏。默认 `false`；
  **不注销注册**（旧存档安全，`/give` 仍能拿到），改完要重启。两线都做了，1.20.1 分支顺带补了
  `common/config/{ConfigSource,ConfigValues}` 门面（此前分支只有 `ExConfig` 静态值）。
- 判定口径：`OreMaterial.hasOwnProduct()` —— 只能回退到本模组自有锭的材料（候选模组一个都没加载，
  或者像铂这样没有任何候选表）都会被隐藏，**除非 id 写在 `ores.keep`（默认 `["platinum"]`）里**；
  铁 / 金 / 铜（原版物品）与宝石条目不受影响。
- 文档：`docs/data-format.md` §8 有完整键表与实现入口；`CHANGELOG.md` 有中英条目。
- **游戏内配置界面**：1.21.1 注册了 `IConfigScreenFactory` → NeoForge 通用 `ConfigurationScreen`
  （`client/ConfigScreens`，构造期按 `FMLEnvironment.dist` 守门）；1.20.1 手写了 `client/ConfigScreens`
  小屏（`[ores]` 两项）。两项都标了重启类型（`gameRestart()` / `worldRestart()`），界面会提示；
  `OreMaterials` 里另外做了**会话快照**，所以中途改配置不会只生效一半，必须重启。
  **界面本身未进游戏目视**（开发客户端探针没起来）。
- 验证：两线 `build` 通过；1.21.1 开发服开 `hideUnprovided=true` 后隐藏集合为
  `silver_/nickel_/aluminum_/zinc_/cobalt_/ardite_`（本机只有 Mekanism，锡 / 铅 / 锇 / 铀 保留；铂因默认
  `keep` 保留），`[hammer] loaded 49 recipes`（基线 67，6 材料 × 3 条）；筛表同样剔除这 18 条。
  **JEI / 创造栏未目视**。

## 1.5.2（2026-11-26）：燃料容器 / 液体燃料 / 自动输出配置

- **玩家反馈**（1.21.1）：内能自动锤 / 内能自动筛往燃料槽放 1 个熔岩桶，开了自动弹出会直接出来
  **2 个铁桶**；另外自动输出配置界面的按钮字看不清。**1.20.1 同样受影响**（同一段 `loadFuel()`）。
- **根因（复制）**：`loadFuel()` 把 `fuel.getCraftingRemainingItem()` 的返回值交给
  `Container#addItem`，但 `addItem` 是**复制**进槽、**不动传入的栈**，还返回“装不下的余量”。旧代码
  没有接返回值，而是继续看传入栈是否为空，于是又走 `popResource` 掉了一份；空桶留在燃料槽还会被
  `relocateInvalidSlotItems` 当“放错物品”再弹一次。
- **修法（所有者定稿）**：
  - **空容器留在燃料槽**（跟熔炉一致）；`canPlaceInSlot(FUEL_SLOT)` 也接受“空容器”，
    所以它不会被安全网弹出去。
  - `pushSpentContainer()`：开了自动输出时，燃料槽里的**空容器**（铁桶、瓷桶、其它模组的水箱/储罐）
    同样推进相邻容器；判据是「没有燃烧值 + `MachineHooks.isEmptyFluidContainer()`
    按物品流体能力为空」，不写死物品 id。
  - **燃料绝不弹**：`isFuelItem()`（有燃烧值，或装着可燃烧液体）一律不动。
  - 只有「燃料槽里还剩另一份燃料、容器放不下」时才退到输出缓存，且只掉真正没放下的余量。
- **新：液体燃料（无逐模组适配）**：`MachineHooks.fluidFuelTicksPerBucket()` 拿液体的**桶物品**去问
  原版「这个桶能不能烧」；能烧就按 `桶燃烧时间 × 液体量 / 1000` 折算，`drainFuelFluid()` 一次抽
  1000 mB（下一次 burn 再抽下一桶的量），容器留在燃料槽里继续供能，空了以后由自动输出推出。
  任何把液体桶注册进燃料表的模组自动适用；没有桶物品的液体（气体等）不算燃料。
- **修复：配置界面字看不清**：`MachineOutputScreen.refreshLabels()` 的深绿 / 深灰改成**纯白**，
  开关状态改用 `drawSelected()` 的**绿色描边**表示（主开关也画）。
- **验证**（RCON，两线同一套场景：内能锤 + 铁锤 + 1 圆石 + 燃料）：
  - 旧代码（1.20.1）1 熔岩桶 → 机器上方掉 **2 个** `minecraft:bucket` 实体。
  - 新代码 1.21.1 / 1.20.1：关自动输出 → 燃料槽里留 **1 个空桶**，无掉落；
    开自动输出 → 空桶进下方箱子、燃料槽清空；8 个煤炭烧掉 1 个后仍剩 **7 个**留在燃料槽；
    空瓷桶同样被推出；装满水的桶走“放错物品”安全网。
  - 液体燃料：1.21.1 **Mekanism 基础流体储罐装 1000 mB 熔岩** → `BurnHalfTotal 40000`
    （20000 tick，与熔岩桶一致），抽空的储罐被自动输出推进箱子；1.20.1 瓷桶装 1000 mB 熔岩同样 40000；
    1.21.1 空 Mek 储罐按空容器推出（说明它的物品流体能力存在）。
  - 两线 `./gradlew build` 通过；`check-textures` / `check-core-imports` / `check-data-paths` /
    `check-branch-sync` 均通过（改动只在 `common/machine` + `platform/machine` + 客户端配置界面，
    不涉及表与数据）。**配置界面的白色文字未目视**（客户端已重启，等所有者看）。

## 功能现状

### 桶 / 堆肥 / 筛子

- 十二种桶（11 种木材 + 石桶）共享一个 BE；木桶 ≤433 K，石桶不限温；堆肥 1000 分制、30 秒成土；
  接雨水、比较器、破坏返还、管道状态互斥都已实现。
- 桶转化 18 条（缺 Thermal 时 16 条）：水+熔岩→圆石、熔岩+水→黑曜石、熔岩+红石→下界岩、熔岩+荧石→末地石、
  水+尘土→粘土、水+牛奶→史莱姆；巫水+沙→灵魂沙、巫水+树苗→深色橡树苗；
  7 条人偶规则（熔岩+愤怒→烈焰人、巫水+诡异→末影人、巫水+漂浮→潜影贝、水+守卫者→守卫者、
  **熔岩+狂风→狂风人、水+暴雪→暴雪人**，后两条只在 Thermal 在场时出现；**巫水+村民人偶→僵尸村民**）；
  糖水 / 蜂蜜 3 条（水+糖→糖水、糖水+蒲公英黄 30 秒→浓缩蜂蜜汁、玻璃瓶抽 250 mB→蜂蜜瓶）。
- 筛子 7 输入 / 119 掉落（无联动：砂砾 / 沙 / 泥土 / 尘土 / 草方块 / 粉碎下界岩 / 粉碎末地石）；
  各模组增量见上面「表尺」（末影接口尘土 2% 无限粉、AE2 沙 / 砂砾各 1/16 陨石粉、
  龙之进化粉碎末地石 1/8 破碎龙矿）。三档筛网只影响耐久。
- 矿物链：26 种材料（14 金属 + 12 矿物；ER 三条与 DE 的 draconium 走 `gems` 门控）；
  4 碎块 → 矿方块 → 熔炼成锭/对方矿物；
  锤矿砾/矿砂掉 4–6、粉尘掉自身；**原生矿方块（原矿）也吃锤表 → 4–6 个破碎矿**
  （`<id>_ore_natural.json`，输入 `#c:ores/<id>` / `#forge:ores/<id>`），
  所以原版铁/金/铜与已支持模组的原生矿都能进矿链。`gems` 材料只在对应模组在场时注册。
- **泥土的石头来源**：四种石子（圆石/安山岩/花岗岩/闪长岩）每次 4-6 个、100% 出，
  四个合成一块对应石头；**深板岩石子 50% × 3-5 个**，四个合成深板岩圆石，熔炉再烧成深板岩。
  草方块表仍只出前四种。**锤石头类方块**（含磨制 / 平滑变种）也会掉 4 个对应石子。
- **末影接口起步**：尘土 2% 出 `enderio:grains_of_infinity`（`sieve/dust_enderio.json`，`mod` 门控），
  供虚空框架 / 电容；1.20.1 的 Primitive Alloy Smelter 另外要 6 个深板岩，由深板岩石子提供。
- **泥土的树苗来源**：橡木 8% / 白桦 4% / 云杉 4% / 丛林 3% / 金合欢 3% +
  **樱花 3% / 红树 3% / 杜鹃 2% / 盛开的杜鹃 1%**（共 9 种、合计 31%；经典 Ex Nihilo 的树种子位）。
- **竹子来源**：泥土筛 5% 出 `minecraft:bamboo`（原版竹子物品就是竹笋）；竹桶、竹坩埚、
  脚手架和竹子堆肥从此有第一个来源。
- **下界树起点**：粉碎下界岩筛出**绯红 / 诡异菌岩孢子**各 5%，右键下界岩变成对应菌岩；
  之后用原版骨粉催菌、再催巨菌，得到绯红 / 诡异菌柄（木桶、木坩埚的来源）。
- **骨粉来源**：尘土筛 20% 出 `minecraft:bone_meal`（对齐经典 Ex Nihilo 的尘土 1/5 骨粉）；
  瓷土、菌岩催菌不再只依赖骷髅掉落。
- **烈焰粉来源**：沙子 3% + 粉碎下界岩 6% 双源；酿造、末影之眼与愤怒人偶不再卡在碎下界岩。
- **M6 补的筛出物**：泥土 → 草种子（右键泥土变草方块）/甜浆果；沙 → 可可豆/海带/5 种珊瑚/
  海晶砂粒/海晶碎片；锤下界岩 → **粉碎下界岩方块**（筛石英/荧石/下界疣/烈焰粉/岩浆膏/灵魂沙）、
  锤末地石 → **粉碎末地石方块**（筛紫颂果/末影珍珠）。两者都是方块类筛料，走原来的方块料层渲染；
  `SieveRenderer` 仍保留了非方块输入的图标兜底。

### 锤 / 钩

- **15 把锤（主线，无 DE）**：6 把基础（木/石/铁/金/钻石/下界合金，耐久 64/128/256/32/1561/2031）
  + 9 把金属材质锤（锡/铝/锌/铜 256、银 320、铅 384、镍 448、锇 512、铂 1920）。
  装 DE 另有 3 把聚合锤（双足飞龙/神龙/混沌，模块 + 能量，无耐久消耗）；
  1.20.1 另有 3 把 Bamboo 宝石锤（樱/枫/银杏 2048，`bamboomod` 条件注册）。
  金/钻石工作台，下界合金锻造台；材质锤沿用同一斜形配方，DE 锤走聚合装置。
- **匠魂碎矿锤**（`ex_nihilo_hammer`，仅 1.20.1）：真正的匠魂 3 工具——材料染色 + 16 个强化
  overlay + 材料特性 / 强化槽，掉落仍走我们的锤表；装配站 1 锤头 + 1 坚韧手柄，另有连锁强化
  `exnihilosatellitium:chain`（I–III，每级 16 块）。主线不加（Tinkers 3 没有 1.21.1 构建）。
- **只有左键破坏**（无右键）；`HarvestCheck` + `BreakSpeed` 6.0 让锤表方块可收获且不慢；
  **创造模式不产生掉落**（原版规则）；耐久扣真实主手栈。
- **锤石头类 → 4 个对应石子**：石头 / 平滑石头 → 圆石石子；花岗岩 / 闪长岩 / 安山岩（含磨制）→
  对应石子；深板岩 / 深板岩圆石 / 磨制深板岩 → 深板岩石子。圆石→砂砾→沙子→尘土链不变。
- 木/骨钩；骨钩叶表概率 ×1.5；蚕已接 M6（右键树叶 → 侵染树叶 → 线），**钩表蚕 5%**（骨钩 7.5%）。

### 坩埚（M4）

- 瓷土（粘土球+骨粉）→ 7 瓷土合未烧制坩埚 → 熔炉烧成坩埚。
- 19 条固体熔点（另有 20 条树叶 / 树苗，共 39）：圆石/石头/砂砾/花岗岩/闪长岩/安山岩（含磨制、深板岩、凝灰岩、方解石）250 mB，
  下界岩 1000 mB，雪块 500 mB 水，冰 1000 mB 水，沙子/红沙/尘土 100 mB。
- 熔料体积 = 产出量（1:1）；默认熔料上限 2000 mB（8 块圆石）。
- 热源必须在正下方；`lit=true` 区分点燃/熄灭的熔炉、篝火。

### 巫水（M6，2026-10-31）

- 自定义流体 `exnihilosatellitium:witch_water`（still/flowing + `FluidType` + 桶 + 液方块），
  紫色贴图由 `art/blocks/witch_water/generate.py` 生成。
- **古代孢子**（`ancient_spores`，紫色）：沙筛 1/128；右键**泥土 / 草方块** → 菌丝；右键牛 → 哞菇（`common/item/AncientSporesItem`）。
- **发酵**：满水桶 + 3×3×3 内有菌丝，每 tick 进度 `+1 + 菌丝数/2`，满 1000 tick（1 个菌丝 50 秒）
  整桶变巫水；直接递蘑菇煲可无菌丝起酵（同样 50 秒，退回碗）。
- **巫水转化**两条：+沙子 → 灵魂沙；+橡树苗 → 深色橡树苗（`barrel/witch_water_*.json`）。
- **木坩埚**（Creatio 的 Wooden Crucible）：**11 种木材变种**（橡木 `wooden_crucible`、云杉、白桦、丛林、
  金合欢、深色橡木、红树、樱花、竹，以及下界的绯红/诡异菌柄），各用**自己的原木** + **任意木台阶** 合成；
  **不需要热源**，按 0.5 mB/t 被动熔化（一块树叶 ~10 秒），只收水类熔料（树叶 100 mB、树苗 250 mB）；
  底下有没有热源都一样，装熔岩会被拒（433 K 上限，和木桶一致）。
- **蚕 / 侵染树叶**（M6）：`silkworm` 右键树叶 → `infested_leaves`（BE 记住原树叶外观）；
  **600 tick（30 秒）成熟**（`TICKS_TO_FULL`，进度由 tick 计数换算；旧存档按浮点进度反推），
  超过 60%（18 秒）后每 100 tick 向 3×3×3 内的树叶扩散一次；
  破坏时按进度掷 `线`（progress 概率 + 1/4 再次判定；**创造模式不掉落**）。渲染 = BER 画回原树叶，
  用 `WhiteningVertexConsumer` 把顶点色按进度混向白色（保留树叶纹理，不再盖白盒）+ 白灰粒子；
  **Jade** 显示原树叶名与侵染百分比。物品形态 `infested_leaves` 带 `infestation` 组件：
  创造栏里 0% 是「侵染中的树叶」、100% 是「被侵染的树叶」，放下即按组件设进度。
- **人偶**（M6）：`doll`（7 瓷土 + 钻石/绿宝石）→ `angry_doll`（烈焰粉×4 + 下界疣 + 荧石×2 + 红石）、
  `creepy_doll`（墨囊×4 + 下界疣 + 青金石×2 + 红石），两者都有「红石↔下界疣」互换的镜像配方；
  `shulker_doll` 漂浮人偶（紫染料×4 + 末地石 + 荧石×2 + 末影珍珠）、
  `guardian_doll` 守卫者人偶（海晶砂粒×4 + 红石 + 荧石×2 + 生鲑鱼）、
  `villager_doll` 村民人偶（8 绿宝石围一圈普通人偶）。
  **热力人偶**（2026-11-04，条件物品）：`blitz_doll` 狂风人偶（硝石粉×4 + 红石 + 荧石×2 + 人偶 +
  下界疣）、`blizz_doll` 暴雪人偶（雪球×4 + 红石 + 荧石×2 + 人偶 + 下界疣），只在 Thermal 在场时
  注册；贴图是金黄 / 冰蓝的同一人偶轮廓。
  **村民人偶**：巫水满桶 + 右键 → 僵尸村民，和平掉腐肉。
  **脑白金**（`brain_platinum`，鸡蛋×4 + 糖×4 + 绿宝石）：右键傻子村民 → 普通无职业村民。
  桶规则：熔岩+愤怒→烈焰人、巫水+诡异→末影人、**巫水+漂浮→潜影贝**、**水+守卫者→守卫者**、
  **熔岩+狂风→狂风人、水+暴雪→暴雪人**，
  **右键立即生效**（不再有 30 秒烹饪）：非和平直接生成生物，和平掉烈焰棒 / 末影珍珠 / 潜影壳 /
  海晶碎片或海晶砂粒（随机）/ 狂风沙尘 / 暴雪立方，桶恢复空桶。
- **糖水 / 浓缩蜂蜜汁**（2026-11-04）：两个可放置流体（source block + 桶，可舀取/放置）：
  满水桶 + 糖 → 糖水；满糖水桶 + 蒲公英黄 → 30 秒后变浓缩蜂蜜汁；浓缩蜂蜜汁桶 + 玻璃瓶 →
  扣 250 mB 给蜂蜜瓶（不要求满桶）；任意数量浓缩蜂蜜汁每 100 tick 有 1/6 概率在 6 格内生成
  1 只蜜蜂（附近上限 5 只）。蜂箱新增 3 木板 + 3 蜂蜜瓶 + 3 木板配方。
- **瓷桶**（`porcelain_bucket`，物品）：通用 1000 mB 容器，能装熔岩/巫水/牛奶；
  内容存 `exnihilosatellitium:fluid_contents` 组件，`IFluidHandlerItem` 已接。
  **装满 1000 mB 时右键可像水桶一样倒出流体方块**；不足 1000 mB 时不放方块，只能倒进容器
  （木桶 / 坩埚 / 其它模组储罐）。3 瓷土按原版桶形（`x x` / ` x `）→ 未烧制瓷桶 →
  熔炉烧 200 tick → 可用瓷桶。

### 联动（supported mods）

- 材料表 `materials.json`：14 金属（铁/金/铜/锡/银/铅/镍/铂/铝/锇/锌/钴/铀/阿迪特）
  + 12 矿物（`gems`：氟石/磷灰石/朱砂/硝石/硫磺/红宝石/蓝宝石/叶绿素/黄铀/铅矾/蓝锥矿/龙尘）。
- 锭候选按数组顺序取第一个已加载模组：Mekanism / Thermal / Create / IE / Tinkers / TiT；
  没有候选时回退自有锭。`gems` 没有自有兜底，模组不在就整条不注册。
- 直接掉落：TiT 阿迪特（碎下界岩 1%）、TiT 叶绿素（草方块 1%）、AE2 赛特斯石英
  （沙 1/6 水晶 + 1/12 粉）。三条都带 `mod` 门，缺失时在查物品之前跳过。
- **龙之进化（两版）**：`draconium` 走 `gems` 门控；粉碎末地石 1/8 出 `draconium_broken` →
  4 合 1 矿块 → 熔成 `draconicevolution:draconium_ingot`；矿块进 `c:ores/draconium`
  （1.20.1 `forge:ores/draconium`），DE 自己的标签熔炼直接吃。觉醒龙 / 混沌碎片不补。
- 所有联动都是可选的；`mods.toml` 不声明硬依赖，发布 jar 不打包对方代码/资源。

### 自动化（M10，2026-11-01）

- 四台机器共用 `MachineBlock`（kind = 筛/锤，power = 电动/内能），BE 分 `ElectricMachineBlockEntity` /
  `FuelMachineBlockEntity`，GUI 分 `ElectricMachineMenu` / `FuelMachineMenu`。
- 槽位：`0` 工具、`1` 输入；电动 `2` 速度、`3` 时运、`4` 扩容、`5` 预留，内能 `2` 燃料；
  输出基础 1 页 12 格（3×4），扩容每件 +1 页、最多 8 件（9 页 / 108 格）。
- 工具消耗：筛网每件 −1 耐久、锤每件 −1 耐久，坏掉即消失；输出满时停机，剩余产物掉在机器上方。
- 电动无电 / 内能无燃料时停机，`Work` 归零，不消耗输入。
- 管道：下方漏斗只抽输出格；上方漏斗可补料。电动机器暴露只进不出的能量能力，内能机器没有能量能力。
- 内能燃料接受任何 `getBurnTime(RecipeType.SMELTING) > 0` 的物品；熔岩桶退回空桶。
  2026-11-25 修掉「1 桶退 2 个空桶」：空容器**留在燃料槽**（像熔炉），开自动输出时会被推进相邻容器；
  燃料本身（煤炭等）不会被弹出。判据见 `MachineHooks.isEmptyFluidContainer`。
- **自动输出**：`AutoOutput` + `OutputMask`（默认关、默认只推底面）；完成一件立刻推，20 tick 重试；
  配置入口是机器面板左侧突出的标签页，点开的配置面板也向左伸出（`MachineOutputScreen` 叠加层），
  不改菜单；面按钮用玩家相对方向（上下前后左右）。掩码只管自动弹出，管道/漏斗仍可从任意面抽输出格；
  自动输出扫全部活动页（扩容后第 9 页也会推）。

### 配置与 JEI

- `config/exnihilosatellitium-common.toml`：`crucible.capacity`、`crucible.meltCapacity`、
  `crucible.heatSpeedMultiplier`，运行时读取。
- `machine.ticksPerOperation` / `energyPerTick` / `energyCapacity` / `burnPerOperation`（M10）。
- JEI 分类：`sieve`、`barrel`、`barrel_compost`、`hammer`、`crook`、`crucible`、`crucible_heat`；
  锤子页隐藏“粉尘→自身”的 no-op 规则。

## 交接清单（下次会话先做）

- **工作树**：主线 `/Users/kaifengcrt/Projects/Ex-Nihilo-Satellitium`；分支
  `/Users/kaifengcrt/Projects/Ex-Nihilo-Satellitium-1.20.1`（`1.20.1-forge`）。
  两条线都已提交；推送前确认远端状态。
- **先跑**：`./gradlew build` + `python3 scripts/check-textures.py` +
  `python3 scripts/check-core-imports.py` + `python3 scripts/check-data-paths.py` +
  `python3 scripts/check-wiki.py`。分支有 `check-textures.py` 与 `check-core-imports.py`
  （`KNOWN` 1 处 `MachineBlockEntity`），没有 data / wiki / branch-sync 脚本；
  数据改动回主线跑 `check-data-paths.py --target 1.20.1`。
- **表尺**：`python3 scripts/table-sizes.py`（加 `--root ../Ex-Nihilo-Satellitium-1.20.1` 看分支）；
  文档里的表尺数字只贴它的输出，别手抄。
- **datagen 自检**：`./gradlew runData --offline` 后 `git status` 应为空；配方比对用
  `python3 scripts/compare-recipes.py`，模型比对用 `python3 scripts/compare-models.py`。
- **dev 环境**：主线 `run/mods` 有 AE2 + GuideME + ER/ZeroCore + **Mekanism 10.7.19 + Generators**
  （AE2+ER 时 131 drops；再加 Mek 的氟石条目，锭候选切到 `mekanism:ingot_*`）；DE 三个 jar 放在
  `libs/de/`（gitignored），测 DE 时 `cp libs/de/*.jar run/mods/` 再 `runServer`（132），
  **测完移回**——`runData` 会加载 `run/mods` 里的 DE，而 DE 的 datagen 需要 Curios，缺了直接崩。
  分支 `libs/` 有 Mek/Thermal/Create/IE/Tinkers/TiT + AE2/GuideME，
  用 `-PtechMods` 启动；DE 三个 jar 也在 `libs/`，用 `-PdeMods` 单独加载（两个 flag 可叠加）。
  删掉即回基表。热力人偶只在 `-PtechMods`（Thermal 在场）时出现；不带 `-PtechMods` 时桶只有 16 条。
- **已知不一致**：1.20.1 分支筛表少 3 条钴（沙/砂砾/尘土各 1/64），基表 116 vs 主线 119；
  分支生成器缺失（没有 `generate_sieve_assets.py`），下次要么补脚本要么手工对齐。
- **进游戏验收（剩余）**：M1.5–M10 的画面/右键手感（机器 GUI/自动输出抽屉/BER/筛料渲染/
  木桶竖棱/镐挖机器）、村民人偶/脑白金/糖水链/蜜蜂/JEI、热力人偶合成/右键、TiT 与 AE2 的实际筛出。
- 不要提交 `build/`、`run/`、`reference/`、`libs/`、`.gradle/`。

## 已完成的里程碑

| 里程碑 | 内容 | 记录 |
|---|---|---|
| M1 | 木桶：堆肥 1000 分制 → 泥土、1000 mB 流体、比较器、七材质、内缩模型 | [DESIGN §8/§10](DESIGN.md) |
| M1.5 | 水/熔岩凝固、木桶限温 433 K、接雨水、熔岩掺红石/荧石；转化表 JSON 化 | [DESIGN §13/§14](DESIGN.md) |
| M2 | 筛子 + 三档筛网 + 数据驱动掉落 + JEI；4 碎块 → 矿方块 → 熔炼成锭 | [DESIGN §12](DESIGN.md) |
| 桶 JEI | `barrel` / `barrel_compost` 两个分类，读同一张 `BarrelRecipes` / `CompostRegistry` | [DESIGN §14](DESIGN.md) |
| M3 | 6 锤 / 2 钩 / `dust` / 蚕动画 / 熟蚕 / 粘土 / 80 条基础锤表（现全开 131）/ 锤钩 JEI | 🚧 待验收（[DESIGN §15–16、§18](DESIGN.md)） |
| M4 | 坩埚 + 热源；39 熔点（19 固体 + 20 树叶 / 树苗）/ 9 基线热源（联动全开 17）；容量可配；Creatio 模型；熔料/流体显示；Jade；JEI 两页 | 服务端✅ / 画面🚧（[DESIGN §17](DESIGN.md)） |
| M6 | 巫水 / 古代孢子 / 瓷桶 / 11 种木坩埚 / 12 种木桶 / 蚕 / 5 种人偶 / 筛出物扩充 | 服务端✅ / 画面🚧（[DESIGN §21–26](DESIGN.md)） |
| M10 | 电动/内能 × 自动筛/自动锤 + 速度/时运/扩容插件 + 自动输出配置；手动与机器共用判定函数 | ✅（GUI/模型/动画作者已验收；自动输出 GUI 待目视）（[DESIGN §27](DESIGN.md)） |

## 验证状态

> 只保留当前仍有效的证据；2026-11-02 之前的逐项记录见 [history.md](history.md)。
> **测试绿 ≠ 画面/手感验过**；没进游戏看过的一律标 ⚠️。

| 项 | 状态 | 证据 / 说明 |
|---|---|---|
| 三路径 P1–P3 | ✅ | TableBuilder/overlay、KubeJS 2101+2001、CraftTweaker 21+14；两版八张表（含 `compress`）add/remove/replace；`/reload` 前后 dump 逐字节一致 |
| P1 生命周期/失败隔离 | ✅ | 重复提交去重、空 payload 拒绝、server stop 清 overlay；坏 overlay 只 warning、坏数据包保留旧快照 |
| P1 core 守卫 | ✅ | 主线 `check-core-imports.py` → `0 known leak(s)`，`common/table` 已纳入扫描；1.20.1 分支剩 1 known（`MachineBlockEntity.java:39`，2026-12-20 复跑） |
| `./gradlew build` | ✅ | 2026-11-13 主线 `1.5.0` `BUILD SUCCESSFUL`（`--offline`）；1.20.1 分支 1.5.0 另跑 `build` + 纹理 / data 守卫 |
| 1.0.0 发布 | ✅ | 两版 `mod_version=1.0.0`；tag `v1.0.0` / `v1.0.0-1.20.1`；jar 版本与 sha 见 [release-1.0.0.md](release-1.0.0.md) |
| 1.1.0 发布 | ✅ | 两版 `mod_version=1.1.0`；tag `v1.1.0` / `v1.1.0-1.20.1`；jar 版本与 sha 见 [release-1.1.0.md](release-1.1.0.md) |
| 1.1.1 发布 | ✅ | 两版 `mod_version=1.1.1`；tag `v1.1.1` / `v1.1.1-1.20.1`；jar 版本与 sha 见 [release-1.1.1.md](release-1.1.1.md) |
| 1.1.2 发布 | ✅ | 两版 `mod_version=1.1.2`；tag `v1.1.2` / `v1.1.2-1.20.1`；jar 版本与 sha 见 [release-1.1.2.md](release-1.1.2.md) |
| 1.2.0 发布 | ✅ | 两版 `mod_version=1.2.0`；tag `v1.2.0` / `v1.2.0-1.20.1`；jar 版本与 sha 见 [release-1.2.0.md](release-1.2.0.md) |
| 1.3.0 发布 | ✅ | 两版 `mod_version=1.3.0`；tag `v1.3.0` / `v1.3.0-1.20.1`；jar 版本与 sha 见 [release-1.3.0.md](release-1.3.0.md) |
| 1.3.1 发布 | ✅ | 两版 `mod_version=1.3.1`；tag `v1.3.1` / `v1.3.1-1.20.1`；jar 版本与 sha 见 [release-1.3.1.md](release-1.3.1.md)（按 tag 重建，见文内说明） |
| 1.3.2 发布 | ✅ | 两版 `mod_version=1.3.2`；tag `v1.3.2` / `v1.3.2-1.20.1`；jar 版本与 sha 见 [release-1.3.2.md](release-1.3.2.md) |
| 1.5.0 发布 | ✅ | 两条线 `mod_version=1.5.0`；tag `v1.5.0` / `v1.5.0-1.20.1`；jar 版本 / 大小 / sha 见 [release-1.5.0.md](release-1.5.0.md) |
| 1.5.1 发布 | ✅ | 两条线 `mod_version=1.5.1`；tag `v1.5.1` / `v1.5.1-1.20.1`；jar 版本 / 大小 / sha 见 [release-1.5.1.md](release-1.5.1.md) |
| 1.5.2 发布 | ✅ | 两条线 `mod_version=1.5.2`；tag `v1.5.2` / `v1.5.2-1.20.1`；jar 版本 / 大小 / sha 见 [release-1.5.2.md](release-1.5.2.md) |
| 1.6.0 发布 | ✅ | 两条线 `mod_version=1.6.0`；tag `v1.6.0` / `v1.6.0-1.20.1`；jar 版本 / 大小 / sha 见 [release-1.6.0.md](release-1.6.0.md) |
| 1.6.1 发布 | ✅ | 两条线 `mod_version=1.6.1`；tag `v1.6.1` / `v1.6.1-1.20.1`；jar 版本 / 大小 / sha 见 [release-1.6.1.md](release-1.6.1.md) |
| 1.6.2 发布 | ✅ | 两条线 `mod_version=1.6.2`；tag `v1.6.2` / `v1.6.2-1.20.1`；jar 版本 / 大小 / sha 见 [release-1.6.2.md](release-1.6.2.md) |
| 木/骨钩耐久（1.20.1） | ✅ | 服务端 FakePlayer + `gameMode.destroyBlock` 破坏橡树树叶：木钩、骨钩各 `damage=1`；修复前为 0 |
| 木/骨钩耐久（1.21.1） | ✅ | 2026-11-09 修复后服务端实测：`FakePlayer` + `ServerPlayerGameMode#destroyBlock` 破坏橡树树叶，木钩 / 骨钩各 `damage=1`，木锤 `damage=1`，创造模式钩 `damage=0`（临时探针命令，已删除）；修复前该路径因 `wearMainHand` 只认 `HammerItem` 不会扣耐久 |
| 1.1.1 画面（堆肥混色 / 坩埚树叶） | ✅ | 两版 dev client 临时截图（脚本已删）：腐肉=红褐、树叶=绿、50/50=黄褐、`DirtReady`=原版泥土色；木坩埚 solid 60 / water 50 时显示树叶方块。截图 [images/1.1.1-compost-crucible.png](images/1.1.1-compost-crucible.png) |
| `check-textures.py` | ✅ | 主线 314 模型 / 119 blockstate / 197 纹理；1.20.1 分支 322 / 119 / 220（2026-12-20 复跑）；无 `minecraft:item/*` |
| `check-data-paths.py` | ✅ | 1.21.1：301 recipes / 78 loot / 76 tags（2026-12-20 复跑）；1.20.1 用 `--target 1.20.1` 验过 |
| `check-wiki.py` | ✅ | 8 页 / 8 译文 / 91 链接 / 78 JSON / 8 nav；`check-wiki-json.py` 74 段（2026-12-27 复跑） |
| `check-branch-sync.py` | ✅ | 34 known diff(s)（2026-12-27 复跑；`compress` 两线 83/83、0 diff） |
| CI 工作流 | ✅ | 2026-11-10 首跑通过（[run 42840322972](https://github.com/WanConcubine/Ex-Nihilo-Satellitium/actions/runs/42840322972)）：materials 动态断言、core/data/wiki 守卫、compile、headless smoke 全绿；日志走 artifact，`contents: read`，不再强推 `ci-logs` |
| 数据表 JSON | ✅ | 基线：7 输入 119 筛表、80 锤、10 钩、16 桶（装 Thermal 18）、67 堆肥、39 熔点 / 9 热源（热源联动全开 17）；模组增量见「表尺」；全部可解析 |
| 桶：堆肥 / 流体 / 固化 | ✅ | RCON：苹果+100、树叶+125，满 1000 成土；熔岩/水装填与圆石/黑曜石固化通过 |
| 桶：牛奶 / 巫水 / 人偶 | ✅ | RCON：牛奶→史莱姆（和平掉粘液球）；巫水发酵与 4 条转化；人偶右键立即生成/掉落 |
| 木桶：满桶右键 / 管道 | ⚠️ | 可堆肥物品满桶返回 `CONSUME`；新增 `BarrelItemHandler`（0 输入 / 1 输出）+ 两版流体 capability；`build` 通过，**未进游戏**测右键拦截与管道 |
| 热力人偶：注册 / 桶规则 | ✅ | 1.20.1 `-PtechMods`：`[barrel] 18`、dump = 熔岩+`blitz_doll`→`thermal:blitz`（和平 `thermal:blitz_rod`）、水+`blizz_doll`→`thermal:blizz`（和平 `thermal:blizz_rod`）；物品 `/summon` 出 Gale / Blizzard Doll；主线无 Thermal 时桶 16、物品不存在 |
| 热力人偶：配方 / JEI / 手感 | ⚠️ | 两张工作台配方经 `/reload` 解析探测（坏 JSON 会报 `Couldn't parse`，恢复后无错）；未实际摆放合成、未进游戏右键、未看 JEI |
| 村民人偶 / 脑白金 | ✅ / ⚠️ | 两个物品 `/summon` 正常、配方由 `runData` 生成；巫水+村民人偶→僵尸村民 在 dump 中；脑白金已改为 `EntityInteract` 抢先于交易界面（免 Shift），右键僵尸村民 / 傻子村民待实测 |
| 脑白金 tooltip | ⚠️ | `BrainPlatinumItem#appendHoverText` + 中英 `item.exnihilosatellitium.brain_platinum.tooltip`；`build` 通过，**未进游戏看提示** |
| 糖水 / 浓缩蜂蜜 / 蜜蜂 | ✅ / ⚠️ | 1.20.1 与 1.21.1：`[barrel] 18 / 16`；data merge 验证 30 秒延迟换液、浓缩蜂蜜生成蜜蜂（`PersistenceRequired`）；流体有 source block + 桶；桶内流体改为四面盒渲染（不再只画顶面）；真实右键链条 / 玻璃瓶抽取 / JEI 未测 |
| 巫水 / 古代孢子 | ✅ | 满水+菌丝约 25 秒变巫水；蘑菇煲起酵；流体方块可放置；沙筛 1/128 |
| 坩埚：熔点/热源/容量 | ✅ | RCON：19+9 条加载；篝火 0.25 / 熔炉 0.15 / 熄灭 0；容量 8000→3000 热改生效 |
| 坩埚：联动热源（1.6.2） | ✅ / ⚠️ | 主线 dev 服（Mekanism 在场）RCON：`dump crucible_heat` 共 11 条（9 基线 + `mekanism:fuelwood_heater[active=true]` 0.3 / `resistive_heater[active=true]` 0.4）；`fuelwood_heater[active=true]` 下 `SolidVolume` 250 → 241.6，`active=false` 保持 250 不融化；Create 4 态 / DE 觉醒龙块 / Bamboo 篝火仅数据与构建验证，1.20.1 仅构建；热源全开 17 |
| 坩埚：显示 / Jade / JEI | ⚠️ | 熔料↔流体切换、Jade 剩余、两页 JEI 未目视 |
| 筛子：基础表 | ✅ | 2026-11-05 审计：`[sieve] 7 inputs, 119 drops`（无科技模组），含树苗 9 种、竹子、海晶、菌岩孢子、下界合金碎片、**尘土 20% 骨粉**、**沙子 3% / 碎下界岩 6% 烈焰粉**、**泥土 50% × 3-5 深板岩石子** |
| 筛子：矿物/联动 | ✅ | 增量见「表尺」：热力 +18、ER +9、AE2 +4、Mekanism +3、末影接口 / 龙之进化各 +1；RCON 概率与 JSON 一致，无 unknown item |
| 筛子：草方块 / 泥土 | ✅ | 草方块 = 泥土 24 条（不含深板岩石子）+ 叶绿素碎矿 1%；四种石子 4-6 个 100% 出；泥土另有深板岩石子 50% × 3-5 |
| 筛子：手筛 / 机器 / JEI | ⚠️ | 实际出货手感、JEI 筛子页未目视（尤其 TiT/AE2 条目） |
| 锤 / 钩 | ⚠️ | 6 基础锤 / 2 钩、左键唯一路径、耐久与 4–6 掉落逻辑就位；手感与 JEI 未验 |
| 锤原生矿（2026-11-27） | ✅ / ⚠️ | 两线 RCON：`/exnihilo hammer` 对 `minecraft:iron_ore` / `deepslate_gold_ore` / `nether_gold_ore` / `mekanism:osmium_ore` / `fluorite_ore` / `bigreactors:yellorite(+deepslate)` / Thermal·IE·Create·匠魂·TiT 各种原生矿都给出 4–6 破碎矿；自动锤实跑铁 5 / 锇 6 / yellorite 4 / 磷灰石 6；本模组矿砾 / 矿砂 / 矿尘规则不变。1.21.1 `[hammer] 88`（Mek+ER）、1.20.1 `-PtechMods` `[hammer] 144`；**手动左键手感和 JEI 未目视** |
| 石头锤 / 瓷桶 / 孢子 / 机器内容物（2026-11-27） | ✅ / ⚠️ | 两线 RCON + 临时 FakePlayer：石头 / 平滑石头 / 三种石头（含磨制）/ 深板岩三种 → `x4-4` 对应石子，自动锤石头出 4 圆石石子，圆石→砂砾、砂砾→沙子不变；瓷桶 1000 mB 右键石头把熔岩放成源方块并清空，500 mB 不放，对准石桶不放（留给容器交互）；古代孢子右键草方块 / 泥土 → 菌丝，圆石 PASS；机器内容物：生存 / 创造都掉（创造原来是跳过的）；创造模式用锤子 / 钩子敲方块不掉落（与空手一致）。**JEI 新条目、真实玩家右键未目视** |
| 压缩机三件套（2026-11-27） | ✅ / ⚠️ | RCON：内能 8 破碎 → 2 矿砾（1 煤 2 次共 10 burn）、电动 500→450 FE（50 FE/次）、光能露天工作 / 盖住不工作；输入页 1..9（容量）可工作；拆容量后高页物品并回（旧槽 411→219（新 5×5 对应 428→228））；自动输出推进下方箱子；本机 Mek+ER 下 `[compress] 59`（全开 83）。1.20.1 同样实测：内能 4 破碎 → 1 矿砾、电动 500→450 FE、光能露天、第 9 页、拆容量 411→219（旧布局）、自动输出。**GUI 已目视（1.21.1，scale 3，5×5 / 228 高 / 中间箭头 + 10×44 gauge / 控件在输入下方 / 空格虚影）；真实右键开 GUI；自动输出抽屉；JEI 分类与箭头跳转；Jade 状态/数量/燃烧/光照** |
| 压缩机模型重绘（2026-12-30） | ✅ | 模型 + 贴图由 `art/blocks/compressor/generate.py` 生成（14 张贴图 + 3 个模型 JSON）；两线 `build --offline`、主线 `check-textures`（314/119/207）/ core / data / branch-sync（34 known）、1.20.1 `check-textures`（322/119/230）/ core（1 known）通过；离线渲染核对 [images/compressor-model.png](images/compressor-model.png)；**2026-12-31 所有者 dev client 实机验收通过** |
| 压缩机工作动画（2026-12-30） | ✅ | 皮带轮圆盘移出方块模型，由 `client/CompressorRenderer` 按工作周期旋转（`phase*360°`，速度升级更快，停工回 0°）；物品模型保留静态圆盘（手写几何，`HAND_MODELS` +3，删除 3 个 generated 物品模型）；两线 `build --offline` + 纹理/core/data/branch-sync 通过；同轮修了 Jade 配置翻译缺失（`config.jade.plugin_exnihilosatellitium.compressor`，1.6.0 起客户端启动清资源包）与 BER 交错两个 RenderType 的 `Not building!` 崩溃；**2026-12-31 所有者 dev client 实机验收通过** |
| 压缩机 Jade 翻译 / BER 崩溃修复（2026-12-31） | ✅ | `d272a55a` Jade 配置翻译键（双线）；`14fe0fc3` 先盘面后踏面两个 render type 分段绘制（双线）；dev client 启动无 `Missing config translation`、实机渲染无异常 |
| 压缩表进 TableId（#82/#87，2026-12-27） | ✅ / ⚠️ | 两线 `./gradlew build --offline`（含 `verifyTableMirror`）通过，`build/resources/main/assets/exnihilosatellitium/compress` 镜像 83 文件；主线 `check-textures` 314/119/197、`check-core-imports` 0 leak、`check-data-paths` 301/78/76、`check-wiki` 78 JSON / `check-wiki-json` 74 段、`check-branch-sync` 34 known 全过；1.20.1 线 build + 纹理 322/119/220 + core 1 known。主线 dev 服（`run/mods`：Mek+ER+AE2+KJS+CT+JEI）RCON：`/exnihilo tables` 含 `compress 58`；`/exnihilo dump compress` 58 行、`dump all` 有 `# compress 60 lines`；数据包 `patch: true` 把 `iron_broken` 改到 `minecraft:iron_ingot`、`remove: true` 删掉 `andesite_pebble`；KJS `CompressEvents.add('minecraft:cobblestone','minecraft:stone')` 与 CT `mods.exnihilosatellitium.Compress.add("minecraft:sand","minecraft:glass")` 各一行出现在 dump；`/exnihilo customize compress replace/add/remove` 生效（60→60 / 60→61 / 61→60），`clear command` 后回到 60 行；`/reload` 后 `[compress] loaded 60 recipes (0 tag files, 2 patches, 2 overlay)`；对已有输入 `add` 打 `[customize] compress add ignored for ...`；`[snapshot] selftest OK: 239 file(s), 33492 chars, codec ok, 448 line(s) identical (schema 1)`（含 compress）。fixture 测完已恢复。**未验**：专用服客户端 JEI 压缩分类（需进客户端）、1.20.1 开服实测、JEI 页条目数 |
| 材质锤（主线） | ⚠️ | 9 把金属锤：`build` + 纹理 / 数据 / 核心守卫通过（当前数字见上方守卫行）；RCON `summon item` 9/9 注册且名字正确；**未进游戏**验合成、耐久、JEI |
| DE 锤（主线） | ✅ | `wyvern_hammer` / `draconic_hammer` / `chaotic_hammer`：真装 DE 3.1.4.633 后三把注册；模块 GUI / 能量模块可用；手锤与自动锤均 256/次扣电、空电停机；作者实机确认。聚合实际合成 / AOE / JEI 未目视 |
| 材质锤（1.20.1） | ⚠️ | +3 把 Bamboo 宝石锤（2048，条件注册）：`build` + 分支纹理守卫通过（316 模型 / 214 纹理）；`-PtechMods` 真装 BambooMod 后 RCON `summon item` 樱/枫/银杏 + 锡/铜/铂 全部注册；未验合成 / 耐久 / JEI |
| 矿物链 | ✅ | 4 碎块→矿块→熔炼 RCON 通过；14 金属 + 11 矿物按候选解析；`gems` 缺模组整条不注册（含 ER 三条） |
| 蚕 / 侵染树叶 | ⚠️ | 进度/扩散 RCON 验过；2026-11-27 两线 RCON：`InfestTicks=600` 时 `Progress=1.0`（30 秒），钩表蚕 0.05（10 张）；右键、变白渲染、破坏掉线未目视 |
| 瓷桶 / 木坩埚 / 人偶 | ⚠️ | 组件/熔化/生成 RCON 验过；2026-11-27 瓷桶满桶倒出 / 半桶不放已用 FakePlayer 验过；2026-12-29 瓷桶舀取改为走 `BucketPickup` 真正移除源方块（水 / 岩浆 / 巫水；**未进游戏目视**）；坩埚漏斗投料主线 RCON 已验、1.20.1 仅构建；11 变种外观未目视 |
| 坩埚自动化 / 瓷桶舀取（2026-12-29） | ✅ / ⚠️ | 主线 dev 服 RCON：侧向漏斗（`facing=west`）装 1 圆石投入坩埚，1 秒后 `SolidVolume=229.5`、`FluidTotal=250`、`MeltFluid=minecraft:lava`、`PendingStack=minecraft:cobblestone`，漏斗清空（已清理测试方块与 forceload）；瓷桶倒出改按原版铁桶 `canPlaceLiquid` + 相邻格回退；两线 `./gradlew build --offline`、主线纹理/core/data/branch-sync 守卫、1.20.1 纹理/core 守卫通过；**瓷桶舀水 / 熔岩、1.20.1 开服实测未验** |
| 同类低级错误排查（2026-12-29） | ✅ / ⚠️ | 修复末影蛋糕空手契约、手动筛创造投料消耗、主线筛 ticker 客户端保护、坩埚/筛客户端预测（`hasMelt` / `hasDrops` 按客户端表）、1.20.1 木桶蘑菇煲预测；两线 `build --offline` + 纹理/core/data/branch-sync 守卫通过。**本批交互未进游戏目视** |
| M10 机器 | ✅ | 电动/内能 × 筛/锤、插件、管道、自动输出（下推/关闭/换面/20 tick 重试）RCON 全过 |
| 内能燃料容器（熔岩桶） | ✅ | 2026-11-25 玩家反馈 + RCON：旧代码 1 个熔岩桶退 2 个空桶（1.20.1 实测）。修后空桶留在燃料槽（自动输出关）/ 被推进箱子（自动输出开），8 煤炭烧 1 剩 7 不被弹出，空瓷桶同样推出，两线 `build` 与守卫通过 |
| 内能液体燃料（任意可烧液体） | ✅ | 2026-11-25：判定走「液体的桶物品能否烧」+ 每 1000 mB 折算。1.21.1 Mek 基础储罐装 1000 mB 熔岩 → 20000 tick、空罐被自动输出推出；1.20.1 瓷桶装 1000 mB 熔岩同样 20000 tick。未测其它模组充液容器 |
| 扩容升级：注册 / 配方 | ✅ / ⚠️ | `capacity_upgrade` 进 `Items` 后能被 BE 正常解析；datagen 生成 `recipe/capacity_upgrade.json`、`tags/item/chests.json`、物品模型；**未实际摆工作台合成、未看 JEI** |
| 扩容升级：9 页与 IO 平铺 | ✅ | RCON：8 个扩容时槽 113 的钻石保留；`AutoOutput=1,OutputMask=1` 把槽 100 的钻石推进下方箱子；漏斗同样从槽 100 抽走绿宝石；基础页 `6..17` 塞满 64 石头后机器继续在槽 18–20 产出 |
| 扩容升级：缩页回收 / 停机 | ✅ | RCON：拆掉扩容后槽 113 的钻石并回槽 6；基础页仍满时槽 18–20 的产物掉在机器上方，6 秒内输入不再减少（输出满停机） |
| 扩容升级：GUI 翻页 | ⚠️ | 输出区下方 `< 1/9 >`、容器按钮通道与页标签已编译进包；**未进游戏点过** |
| M10 GUI / 自动输出面板 | ⚠️ | 机器 GUI/仪表作者已验收；自动输出左侧抽屉与面按钮待目视 |
| supported mods：Mek | ✅ | 1.21.1 + 1.20.1：`tin/lead/osmium/uranium` 熔成 `mekanism:ingot_*`；氟石矿砾 → `mekanism:fluorite_gem` |
| supported mods：Thermal | ✅ | 1.20.1：磷灰石/朱砂/硝石/硫磺/红宝石/蓝宝石 6/6 熔成 `thermal:*`；两只热力人偶的桶规则与物品注册通过 |
| supported mods：Create / IE | ✅ | Create 锌锭 + 12 条 crushing；IE 五锭候选与 `forge:ores` 标签；多方块未跑 |
| supported mods：Tinkers / TiT | ✅ | 钴 → `tconstruct:cobalt_ingot`；阿迪特/叶绿素 22 entries、RCON 熔炉两条都通过 |
| supported mods：AE2 | ✅ | 1.21.1 119→123 / 1.20.1 116→120（+4，含沙 / 砂砾各 1/16 陨石粉）；RCON sand/gravel 含 `sky_dust 0.0625`；缺 AE2 静默跳过、无 unknown |
| supported mods：末影接口（Ender IO） | ✅ / ⚠️ | 两版 `sieve/dust_enderio.json`：尘土 2% 出 `enderio:grains_of_infinity`（`mod: enderio` + `patch`，缺 Ender IO 整文件跳过）；`build` + 守卫通过，**未真装 Ender IO 验过**、JEI 未目视；不新增基岩粉物品/基岩合成 |
| supported mods：Extreme Reactors | ✅ | 1.20.1 ER 2.0.84 / 1.21.1 ER 2.4.9（+ ZeroCore）；yellorium 1/8、anglesite/benitoite 各 1/64 走 `gems` 门控；三档矿链熔成 ER 锭/晶体；RCON 熔炉三种产物 + `RecipesUsed` 验证；手筛/JEI 未目视 |
| supported mods：龙之进化 | ✅ / ⚠️ | 两版真装 DE 3.1.4.633（1.21.1）+ 3.1.2.621（1.20.1），带 Brandons Core / CodeChicken Lib；主线 AE2+ER+DE `[materials] 18`、`[sieve] 132`、`[hammer] 67`；1.20.1 全装+Bamboo+DE `[materials] 26`、`[sieve] 174`、`[hammer] 91`；RCON 熔炉两版都把 `draconium_ore_sand` / `draconium_ore_dust` 熔成 `draconicevolution:draconium_ingot`；手筛/JEI 未目视 |
| supported mods：BambooMod（仅 1.20.1） | ✅ | 0.6.2 真装：泥土/草各 +8（树苗/竹笋/作物）、砂砾 +3 宝石，全带 `mod` 门；`bamboomod` 共 +19；RCON 泥土 32 / 砂砾 31；堆肥靠现有 leaves/saplings 标签；手筛/生长/JEI 未测 |
| 客户端画面 | ⚠️ | **1.1.1 的堆肥混色 / 坩埚树叶已在两条线 dev client 目视**；其余（机器 GUI、自动输出抽屉、热力人偶、TiT/AE2 物品与 JEI 页）仍停在 2026-10-31 之后未看 |
| 旧内容目视 | ⚠️ | 桶/筛比例、木桶竖棱、筛料层、Jade tooltip 等仍待作者确认 |

## 下一步（按价值排序）

> 自定义三路径：P1 + P1.5 + P2（KubeJS）+ P3（CraftTweaker）两版都已完成；
> 下一步是 [roadmap](customization-roadmap.md) 的 **P4 客户端 JEI 同步 + fixture CI**（2026-11-17：P4 的实施拆分已由 agent 起草进 roadmap，**提案未定**，含快照体积实测；镜像保留为兜底（所有者选 C），#64 由 `verifyTableMirror` 修掉；同日所有者授权 agent 按候选顺序继续执行，上架与实机目视验收仍归所有者）。
>
> **2026-11-09 第二轮技术债审计**：[tech-debt.md](tech-debt.md)。P0 #47 已修并实测通过；
> P1 #48–#50 已修，2026-11-10 首跑通过；**#51/#53 已于 2026-11-17 完成**（见下）。
>
> **2026-11-17：#51/#53 已完成**：新增 `scripts/check-branch-sync.py`，按**条目**比对两版的
> sieve/hammer/crook/compost/barrel/crucible_*，48 条差异全部写进 `ALLOW` 并带理由
> （Bamboo +19、黏液泥土链、钴缺口、`c:`↔`forge:`、`grass`→`short_grass`）；注入一条假 diff 能红。
> 1.20.1 分支补上 `check-core-imports.py`（`KNOWN` 只剩机器 BE 的能力引用），顺手把 `ExConfig`
> 从 `common/config` 挪到 `platform/config`、`OreMaterials` 改走 `Platform` 门面；分支
> `compileJava` 通过。CI 加了 `branch-sync` 作业（需要先推送分支）。
>
> **2026-11-17（晚）：P4 进度**：**S1 快照序列化 ✅**（专用服自检：149 文件 / 24,880 字符 /
> 358 行与 `/exnihilo dump` 逐行一致）；**S2 同步包 ✅ 代码**（codec 往返 + `/reload` 实测，
> **真实客户端投递未验**：开发机 `runClient` 连本机服约 2 秒断开、客户端无异常）；
> **S4a 数据包 fixture ✅**、**S4b 三路径 fixture ✅**（数据包 / KubeJS / CraftTweaker 三行同时
> 通过；改 KJS 的 chance 后只有那一行缺失并失败）；**S5 结构校验 ✅**、语义校验未做；
> **S3 数据侧 ✅、界面侧未验**（镜像兜底 + WARN 未实现）。
>
> **留给所有者的三件事**：① 推 `main`（本地领先 10 个提交）并让 CI 跑一遍；② 按
> [roadmap](customization-roadmap.md) 的「客户端验收清单」进一次游戏，确认
> `[snapshot] applied` 与 JEI 是否刷新；③ 上架（1.0.0–1.5.0 仍全部待传）。
>
> **2026-12-20 第三轮技术债**：见 [tech-debt.md](tech-debt.md) #82–#88（双线已确认）。
> **2026-12-27：#82/#87 已完成（双线）**（`compress` 进 `TableId` / 镜像 / snapshot / dump / KJS / CT，
> 支持 `patch` / `remove`）。剩余优先顺序：#83 抽共享机器逻辑 → #84/#54 去抖与缓存 →
> #86 主线移植分支 `AbstractMachineScreen` → #52 最小 JUnit。

1. **CI 收尾**：2026-11-10 首跑已全绿（run 42840322972）；只剩远端旧 `ci-logs` 分支需要所有者手动删除。
2. **1.4.x–1.5.0 实机验收**：两版进游戏看 9 把金属锤的合成 / 耐久条 / JEI；主线另看 3 把 DE 锤的
   聚合合成 / AOE；**扩容升级的工作台合成、输出区翻页按钮、JEI 显示**；1.20.1 用 `-PtechMods` 验
   Bamboo 宝石锤、匠魂碎矿锤（1.4.1 改成两件配方，装配站与耐久待复测）与叶绿素熔化。
3. **商店上传**：两条线 `mod_version=1.5.0` 已构建、tag 已推送；**1.0.0–1.5.0 的
   CurseForge / Modrinth 上传全部待所有者**，另有 README 下载链接。
4. **一次性画面/手感验收 M1.5–M10**：机器 GUI/自动输出抽屉、BER 动画、筛料渲染、
   木桶竖棱、镐挖机器、村民人偶 / 脑白金 / 糖水链 / 蜜蜂 / 热力人偶；清单见「交接清单」。
5. **P4 客户端 JEI 同步 + fixture CI**：专用服客户端 JEI 目前只读本地镜像/数据包。
6. **P3 状态机拆分**：`BarrelState` 等纯类 + 第一批 JUnit（tech-debt #66/#52）。
7. **工程收尾**：advancement 树、零测试（tech-debt #52）、1.20.1 分支守卫（#51）；
   M8 月光魔法联动占位。
8. **更多 supported mods**：AE2 充能赛特斯 / 天石粉（若所有者要）、TiT 其它矿（锆/锆石）、
   IE 1.21.1、其它科技模组；按 [data-format.md](data-format.md) §8 加候选/补丁（只接基础资源）。
9. **修 1.20.1 分支筛表钴差异**：沙/砂砾/尘土各缺 1 条 1/64（基表 116 vs 119），
   决定是补生成器还是手工对齐。

## 已拍板的决策

- **扩容升级（2026-11-13，所有者指定）**：电动筛/锤的槽 4 新插件；**每个物品 +1 页（12 格）**，
  堆叠上限 8（总 9 页）。GUI 翻页查看；**管道 / 漏斗 / 自动输出只看平铺的全部活动页**，不引入
  “第几页”概念。燃料机器没有插件槽，保持 1 页。合成固定为
  `铁锭 纸 铁锭 / 纸 任意箱子 纸 / 铁锭 纸 铁锭`；扩容不增加 FE/t。
- **材质锤（2026-11-08，所有者指定）**：9 把金属锤耐久为锡/铝/锌/铜 **256**、银 **320**、
  铅 **384**、镍 **448**、锇 **512**、铂 **1920**；Bamboo 樱/枫/银杏统一 **2048**。
  **钴 / 阿迪特不做锤**（转匠魂工具路线），**铀不做**（放射性）；只做耐久，不加锤速/时运特性；
  宝石锤只在 1.20.1 分支条件注册。
- **龙之进化（2026-11-04，所有者拍板）**：两版都做；完整矿链（破碎 → 矿块 → 熔炼）；
  唯一来源是**粉碎末地石 1/8**；不碰觉醒龙 / 混沌碎片。靠 DE 自己的 `c:ores/draconium`
  标签熔炼，不写自有熔炼变体。
- **深板岩 / 末影接口起步（2026-11-05，所有者指定）**：泥土 **50% × 3-5** 深板岩石子
  （4 → 深板岩圆石，熔炉 → 深板岩）；尘土 **2%** 出 `enderio:grains_of_infinity`
  （1.20.1/1.21.1 的无限粉，`mod` 门控）。**不新增基岩粉物品、不写「粉 → 基岩」配方**；
  1.12.2 的「基岩粉 / 基岩粉块」在 1.20.1/1.21.1 的 Ender IO 里不存在。
- **1.1.1 堆肥/坩埚视觉（2026-11-04，所有者指定）**：堆肥 = 原版泥土模型 + 投入物按点数
  加权混色，成土后显示泥土本色；木坩埚在固体未熔完时显示被熔方块（树叶）模型，不中途
  切成水盒；成土时间 30 秒。
- **项目名 / 许可证**：`Ex Nihilo: Satellitium` /「无中生有：众星捧月」；mod id `exnihilosatellitium`；
  MIT（Forge MDK 仍 LGPL-2.1），见 [THIRD-PARTY.md](../THIRD-PARTY.md)。
- **材料表 + 自持矿物链**：注册只认 jar 内 `materials.json`；表内材料有完整自有链；表外材料不自动发现。
- **方块贴图**：一般 vanilla-sampled；**坩埚例外**：采用 Creatio（MIT）模型/贴图并做模糊 + 5 色现代化，
  原始文件在 `art/blocks/crucible/creatio/`。
- **物品贴图**：自有或采用 Creatio（MIT）；Sequentia 是 CC BY-NC-SA，只作风格对照，不采用。
- **热力人偶（2026-11-04，所有者指定）**：中文名「狂风人偶 / 暴雪人偶」，**不沿用参考图的
  「劲风 / 冻结」**；熔岩 + 狂风 → 狂风人、水 + 暴雪 → 暴雪人，和平掉 `thermal:*_rod`；
  只在 `thermal_foundation` 在场时注册（条件物品，模型 / 配方 / 桶规则手写）。
- **糖水 / 浓缩蜂蜜（2026-11-04）**：两个可放置流体（source block + 桶）；水+糖 → 糖水，
  糖水+蒲公英黄 30 秒 → 浓缩蜂蜜；玻璃瓶抽 250 mB → 蜂蜜瓶；浓缩蜂蜜每 100 tick 1/6 概率
  在 6 格内养 1 只蜜蜂、附近上限 5 只。
- **桶表新字段（2026-11-04）**：`result_fluid` + `delay_ticks`（满桶换液，延迟按 tick）、
  `drain` + `result`（部分抽取，不要求满桶）；JEI/Jade/`dump` 同步。
- **AE2 陨石粉（2026-11-04）**：沙与砂砾各 1/16 `ae2:sky_dust`，走原 `mod` 门补丁。
- **锤/钩**：6 锤 / 2 钩，左键唯一路径；粉粉尘→自身是安全兜底，不作为 JEI 配方展示。
- **坩埚**：熔料与流体分开记，熔料 1:1 产出流体；一般坩埚“固体 > 流体显示熔料，反之流体”，
  **木坩埚例外**：只要还有固体就显示熔料（树叶/树苗），避免中途切成水盒（1.1.1）；
  容量/熔料/热源倍率走 config，热源与熔点走数据包。**流动熔岩与源方块都按 0.2**
  （2026-11-02 所有者决定；`crucible_heat` 只按方块 id 匹配，不加 `level` 范围）。
- **坩埚被破坏时内容物一起消失**（只掉方块本体），不做返还：忠于 1.7.10 原版，
  也避免“先熔满再挖走”当免费流体袋。
- **数据包优先**：所有玩法表可覆盖/新增；单人 JEI 优先服务端表，专用服客户端回退内置镜像。
- **Jade 是可选依赖**：`compileOnly`，不打包；每个 provider 都要有 `config.jade.plugin_<ns>.<uid>` 翻译。
- **月光魔法是可选软依赖**：目前只占位。
- **分层契约（P1）**：`common/` 是 core（两版共用，可整包复制），顶层 `platform/` 是每版重写的胶水；
  core 只通过 `ConfigValues` / `Platform` / `MachineHooks` / `GuiLayers` 这几个窄门面碰平台，
  不用 `ModList` / `ModConfigSpec` / capability 类型。

## 踩过的坑

- **桶内流体可以暂不挂方块/桶**：`BaseFlowingFluid.Properties` 不调 `.block()` / `.bucket()` 也能
  被 `FluidTank`、JEI 和渲染器使用；但玩家无法舀取。糖水/蜂蜜后来补了 source block + 桶
  （`LiquidBlock` + `BucketItem`），否则只能“有流体没桶装物”。无论哪种形态，都必须注册
  still/flowing 对与 `FluidType`，并在客户端注册 tint，否则渲染成紫黑格。
- **1.20.1 的 `FluidType.initializeClient` 在构造器里调用，早于子类字段初始化**：tint 不能
  存到实例字段再在 `initializeClient` 里读，否则读到 0（黑色 tint）；应按 `descriptionId`
  映射常量，或在 1.21.1 的 `RegisterClientExtensionsEvent` 里传常量。
- **`result_fluid` 规则的 `result()` 是空栈**：JEI 必须按 `producesFluid()` 分流到流体槽，
  `TableDump` 也必须输出 `fluid:`；任何“取 `result().getItem()`”的旧代码都要加分支。
- **`drain` 规则不要求满桶**：`itemMixRule` 只看满桶，抽取规则走单独的 `drainRule`，且在
  `use()` 中先于普通物品规则判断；`drain` 配 `added.fluid` / `entity` / `result_fluid` 会被跳过。
- **1.21.1 与 1.20.1 的 `FluidTank` NBT 不同**（嵌套 `{Fluid:{id,amount}}` vs 顶层
  `FluidName`/`Amount`）：用 RCON `data merge` 测糖水/蜂蜜时按版本写对。
- **村民交易界面会抢右键**：`Item#interactLivingEntity` 在村民身上只有潜行时才走到
  （Forge/NeoForge 只在 `Villager#mobInteract` 的 `!isSecondaryUseActive()` 分支里继续）；
  要免 Shift 必须在 `PlayerInteractEvent.EntityInteract` 里取消事件（该事件在 `Entity#interact`
  之前）。脑白金走这个入口，`BrainPlatinumItem.tryConvert` 仍保留给潜行/其它路径。
- **Jade provider 缺配置翻译会炸资源包**：`config.jade.plugin_exnihilosatellitium.<uid>` 必须有，
  否则 `AssertionError` 会导致 "removing all selected resourcepacks"。
- **`BlockDropsEvent#getTool()` 是复制栈**：扣耐久要扣 `player.getMainHandItem()`，扣事件里的工具无效。
- **`BlockDropsEvent` 创造模式不触发**：所以创造模式锤 / 钩不掉落（原版规则）；早期为方便测试另挂 `BreakEvent` 补掉落，2026-11-27 按所有者要求删除。
- **锤子不是镐**：不加 `HarvestCheck`/`BreakSpeed` 时 `canHarvestBlock` 会让方块直接掉空。
- **本地构建需要访问 `maven.neoforged.net`**：国内网络要挂代理（见 [migration-neoforge.md](migration-neoforge.md)）。
- **JEI/界面类改动先上原生控件**：筛子页曾因自绘背景返工；复盘见
  [incidents/2026-10-29-jei-layout.md](incidents/2026-10-29-jei-layout.md)。
- **直连 TLS 失败（libraries.minecraft.net / repo.maven）**：缓存已齐时用 `--offline`。
- **NeoForge 21.1 `FluidTank` NBT 是嵌套 `{Fluid:{id,amount}}`**，不是 1.20.1 的顶层 `FluidName`/`Amount`。
- **1.21.1 没有 `#forge:*` 物品标签**：用 `#c:*`；`#minecraft:crops/seeds` 也不是物品标签。
- **树叶/草/藤等贴图是灰度的**：直接采样物品图标的平均色会得到灰白；必须再乘
  `ItemColors#getColor(stack, 0)`（生物群系植被/草色），否则堆肥混色里树叶是白的。
- **BER 里画真实方块模型**：`renderSingleBlock` 走自己的 `MultiBufferSource`，要染色得
  包一层 `VertexConsumer` 乘顶点色；1.21.1 走 `setColor(int...)`，1.20.1 还要转发
  `defaultColor` / `unsetDefaultColor`。
- **1:1 熔料（树叶→水）不能只按“固体 > 流体”决定显示**：水量超过固体后就会切成水盒；
  木坩埚要按 `isWooden()` 在 `solidVolume > 0` 时始终显示熔料。
- **堆肥标签和 JSON 必须同步**：标签有、JSON 没有 = 按 1 点处理。
- **`#minecraft:saplings` 包含杜鹃 / 盛开的杜鹃**（1.21.1 与 1.20.1 都是），它们会按
  树苗标签的 125 堆肥；别把它们当成标签外物品再补 100。菌岩孢子不在任何原版标签里，
  才需要 `ModItemTags` 与 `compost/default.json` 两处都加。
- **内缩模型的外侧面不能加 `cullface`**：只保留在方块边界；坩埚模型已按此规则清洗。
- **`Properties.ofFullCopy(Blocks.FURNACE)` 会带上 `lit` 光照函数**：新方块没有 `lit` 状态，
  注册期就崩（`Cannot get property BooleanProperty{name=lit}`）。机器方块用 `IRON_BLOCK` 复制 + 手调强度。
- **`EnergyStorage(maxExtract = 0)` 的 `extractEnergy` 永远返回 0**：机器内部扣电要走自己的
  `MachineEnergy#drain`；同时 `receiveEnergy` 受 `maxReceive` 限制，读档要用 `setEnergyStored` 直写。
- **`Container#addItem` 是复制语义**：`SimpleContainer.addItem` 把传入栈**复制**进槽，并**返回**
  装不下的余量；传入的那个栈不会被消耗（1.20.1 / 1.21.1 一致）。按「传入栈还没空 = 没放下」
  再补一次掉落就会复制一份——燃料槽退回熔岩桶空桶时表现为 1 桶退 2 个。要么接返回值，要么走
  `insertOutput` 这种自己算余量的入口。
- **`Block.popResource` 受 `doBlockDrops` / `doTileDrops` 游戏规则管控**（1.20.1 Forge 与
  1.21.1 NeoForge 都查 `RULE_DOBLOCKDROPS`）：用 RCON 验证「掉在机器上方」的产物时，
  这条规则关着会看不到任何掉落，容易误判成物品消失。
- **没有玩家时普通区块的 BE 不 tick**：RCON 测机器先 `forceload add`，否则会看到“摆放后只动了几十 tick 就停”。
- **漏斗会把机器里所有槽位当可抽**：`InvWrapper` 全开会让漏斗抽走筛网/插件，必须用
  `MachineItemHandler` 限制抽取范围。
- **`ContainerData` 客户端不能直接挂 BE**：BE 的 `set` 是空实现，菜单同步过来的数据写不进去，
  进度/能量/火焰条会永远冻在初始值。客户端菜单要用 `SimpleContainerData`，服务端才用 BE。
- **`renderBg` 里全局 pose 还没有平移到 `leftPos/topPos`**：自绘虚影/图标要自己加偏移，
  否则全部画到屏幕左上角。
- **1.21.1 的 `Slot#mayPlace` 默认恒为 `true`**，不会调用 `Container#canPlaceItem`；只用容器校验
  挡不住 GUI 拖拽/shift-click（插件会进筛网格）。必须给槽位写 `MachineSlot#mayPlace` 显式转发
  `canPlaceInSlot`（2026-11-01 修）。
- **`Active` 不写 NBT 就不会同步**：`getUpdateTag` 走 `saveAdditional`，漏了 `Active` 会让 BER/粒子
  永远判定停机；必须持久化并在翻转时 `sendBlockUpdated`（2026-11-01 修）。
- **`ambientocclusion: false` 会把机器渲染成纯黑**：别为了提亮凹槽关 AO，改用浅色内壁贴图。
- **相邻机器共面会 z-fighting**：模型整体内缩 1px（x/z 1..15），尤其是实心底座/四壁。
- **BER 头会遮住方块模型**：锤头交给 BER 后，方块模型要去掉静态头，否则会重影；物品模型要单独
  留一个带头版本，不然图标是空架子。
- **机器贴图 32×32 要放行检查脚本**：`check-textures.py` 只对 `machine_*` 允许 16/32，其他方块仍 16。
- **BER 里整块渲染输入物会穿模**：`renderSingleBlock` 铺 0.875 时方块占 1..15 px，正好穿过托盘内壁
  并与盘壁外侧面共面，表现为「料层和盘边交替闪烁」；缩到 0.6（3.2..12.8）并抬高 0.15 px 才干净。
- **1px 宽的端面不能带 `rotation: 90`**：面只有 1 px 宽、UV 矩形是 1×15，旋转后木纹被压进
  1 px → 棱上出现一排细条纹；端面用默认 UV（不旋转）才干净（木桶 2026-11-01 修）。
- **生成器不能无条件覆盖手写数据**：`lang` 只补缺失键、筛表按 item 合并；否则重跑
  `generate_sieve_assets.py` 会删掉 M2/M6 手加的 13 条沙筛掉落（P2 修）。
  新写生成器时，凡是作者可能手改的 JSON，都要走“合并”而不是整文件重写。
- **`art/items/sieve_extras/generate.py` 曾缺 `CHARS` 和 `SPRITES` 的收尾**（`20de823` 删块时带走），
  重跑会 `NameError`；本次补回并把菌岩孢子并进同一脚本（重跑能生成同样像素）。
- **`port_data.py` 只改路径/字段/命名空间，不改数值**：数值漂移要回生成器或手写源改，
  别在移植产物上打补丁（改完下一次 port 就丢）。
- **core 门面必须在注册之前安装**：`Platform.install()` / `ConfigValues.install()` /
  `OreMaterials.init()` 都在 mod 构造函数最前面；漏装会抛带说明的 `IllegalStateException`
  （`OreMaterials.all()` 同理），而不是到世界加载时才 NPE。配置门面是**委托读 spec**，
  所以 `/reload` 或改配置文件不需要重启。
- **`platform/` 不进 core 守卫**：判断标准是“1.20.1 要重写它吗”；要重写的才放顶层 `platform/`。
  core 门面（`common/config`、`common/platform`、`MachineHooks` 的调用方）永远不带 NeoForge import。
- **`ofFullCopy(IRON_BLOCK)` 不会把方块放进镐标签**：只继承 `requiresCorrectToolForDrops`，
  不加 `#minecraft:mineable/pickaxe` 时镐挖不掉方块；石镐门槛还要 `#minecraft:needs_stone_tool`。
- **配置层别用 `setScreen` 开**：那会把机器菜单关掉（`Screen#removed` → 菜单失效）。1.21.1 用
  `Minecraft#pushGuiLayer`（NeoForge `IMinecraftExtension` 的默认方法）+ 免写 `onClose`
  （`Screen#onClose` 已改成 `popGuiLayer`）；背景层会保留并自动按叠加顺序渲染（2026-11-01）。
- **`ContainerData` 的原版同步包是 short，NeoForge 客户端是 int**：`AdvancedContainerSetDataPayload`
  只有 NeoForge 客户端才走；48000 FE 在 NeoForge 客户端没问题，但新增字段别假设原版客户端能读。
- **`IContainerFactory` 菜单只调 `openMenu(provider)` 会崩客户端**：原版 `handleOpenScreen` 走
  `MenuType.create(id, inv)`，额外数据 buffer 为 `null`，客户端工厂 `readBlockPos()` 直接 NPE。
  必须 `openMenu(provider, buf -> buf.writeBlockPos(pos))`，让 NeoForge 发 `AdvancedOpenScreenPayload`
  （2026-11-01 修，`fff3535`）。
- **共享 BE 类型要列全七种方块**：漏一个放置后 BE 不创建。
- **子模型不要直接当方块模型用**：`barrel_base.json` 没有 textures，只作 parent。
- **JEI / 月光魔法生产 jar 不能直接丢 `run/mods`**：SRG 名会 `NoSuchFieldError`。
- **JEI 的 Modrinth maven 会拿到 Fabric jar**：用 `maven.blamejared.com` 的 neoforge 坐标。
- **IE 1.20.1 的锭 id 是 `ingot_aluminum`**（不是 `aluminum_ingot`），模组 id 是
  `immersiveengineering`；它的 crusher 输入只认 `forge:ores/<m>`（1.20.1），不吃 `c:ores`。
  IE 没有 1.21.1 版，主线只保留候选 / 变体。
- **IE 在专用服会打 `DISTXFORM` 报错**：那是 IE 自己尝试加载 client 类，server 仍然 `Done`，
  不要当成本项目的错误。
- **Tinkers 3 已经移除阿迪特**：3.12.1 本体没有 `molten_ardite` / `ardite_ingot`（只有残留贴图），
  阿迪特由 **工匠巧思（`tinkers_thinking`，只有 1.20.1）** 提供；我们筛**自己**的 `ardite_broken`
  走三档链，再熔成 TiT 的锭（或没装时熔成自有锭）。不要在 Tinkers 3 上自己造阿迪特。
- **条件物品不能交给 datagen**：`sky/ender_slime_grass_seeds` 只在 `tconstruct` 在场时注册，
  `runData` 没有匠魂 → 不会生成模型；这两个模型/贴图必须手写。条件物品的创造栏也要 null 检查。
  热力人偶同样手写模型，并在 `ModItemModels.HAND_FLAT_MODELS` 里按名字跳过：临时强制注册后跑
  `runData` 不会写出同名模型；字段用 `@Nullable` 标注。
- **热力人偶有三处门必须同一个 mod id**：物品注册（`thermal_foundation`）、配方条件
  （1.21.1 `neoforge:conditions` / 1.20.1 根级 `conditions`）、桶规则根级 `"mod"`。
  漏一处就是「物品在但没有配方」或「配方指向未注册物品」。两张配方与两个桶规则都手写，
  因为 datagen 既看不到条件物品，也看不到 `thermal:niter_dust` / `thermal:blitz_rod`。
- **加物品会打 Forge registry id remap WARN**：旧存档里 `blitz_doll` / `blizz_doll` 的新 id
  与旧映射不同，`Object did not get ID it asked for` 属正常；Forge 会按名字重映射，不是错误。
- **匠魂熔炼的 `result` 是流体**（`{tag, amount}`，没有 `item`/`id`）：`check-data-paths.py`
  现在只对带 item/id 的 result 检查版本键，否则 78 条熔炼会被误报。
- **筛表 `mod` 字段**：`"mod": "tconstruct"` 的条目在模组缺失时**在查物品之前**跳过，
  这样条件物品不会刷 unknown item；没有这个字段的条目行为不变。
- **数据表客户端只认 `assets/`**：`processResources` 把 `barrel/`、`compost/`、`sieve/`、`hammer/`、
  `crook/`、`crucible_melt/`、`crucible_heat/` 镜像到 `assets/`；data 仍是唯一源。
- **RCON 测桶前先 `forceload add`**；测熔炉要自己写 `CookTimeTotal`。
- **`/tick step` 仍按 20 TPS 走**：`step 250` 约 12.5 秒。
- **原版的锤/钩配方是斜的**：锤 `" x "/" yx"/"y  "`、钩 `"xx "/" x "/" x "`；写成十字/对角棍会被玩家一眼看出不对
  （2026-10-31 修正）。改配方前先翻 `reference/ex-nihilo-original/.../Recipes.java` 对形状。
- **方块交互别随便 `PASS_TO_DEFAULT_BLOCK_INTERACTION`**：坩埚满了以后右键熔料会落到默认交互上，
  在坩埚顶放一个方块（2026-10-31 修）。熔料/流体容器被拒时返回 `ItemInteractionResult.CONSUME`；潜行仍能放置。
- **`ItemInteractionResult.FAIL` 拦不住放置**：`InteractionResult.FAIL` 不 `consumesAction()`，
  `ServerPlayerGameMode#useItemOn` 会继续走 `ItemStack#useOn`。要“点了但什么都不做”只能用 `CONSUME`
  或 `SUCCESS`。
- **`/tick freeze` + `step` 不驱动强制加载区块里的方块实体**（没有玩家时）：坩埚/桶这类要验就得
  `tick unfreeze` 后按真实时间等，用 `/time query gametime` 前后差值算 tick 数再对照速率。
- **RCON 放比较器/中继器要先垫实心方块**（下方必须可支撑），否则 `setblock` 报成功但方块立刻掉落；
  比较器 `facing` 指向**输入**侧，输出在反方向。
- **不要用 `data merge` 往 `FluidTank` 写 `{id:"minecraft:air",amount:0}`**：日志会刷
  `Tried to load invalid fluid`（测试副作用，不影响存档）；清空直接不写 `Fluid` 键。
- **AE2 1.20.1 dev 必须 deobf**：生产 jar 直丢 `run/mods` 会在 ForgeGradle dev 里报
  `@Shadow field f_129762_ was not located`（SRG mixin），服务端起不来；放 `libs/` 由
  `-PtechMods` 走 `fg.deobf`。1.21.1 NeoForge dev 用官方名，生产 jar 可直接进 `run/mods`。
- **AE2 是可选依赖**：不写 `mods.toml`；`sieve/sand_ae2.json` 根级 `mod` 门保证缺模组时
  在查物品之前整文件跳过。发布 jar 不带 AE2 / GuideME。
- **TiT 阿迪特 / 叶绿素是单源**：`scripts/generate_sieve_assets.py` 的 `SINGLE_SOURCE`
  把两种材料从砂砾/沙子/尘土（以及 gems 的 patch 文件）排除，只保留碎下界岩 / 草方块入口；
  重跑生成器不会把旧的多源条目加回来。龙尘同理（粉碎末地石），已加入 `SINGLE_SOURCE`。
- **DE 的熔炼按标签吃矿**：`draconium_ingot_from_ore` 用 `c:ores/draconium`
  （1.20.1 `forge:ores/draconium`），我们 datagen 的同名标签已经包含三个矿块
  （`required: false`），所以**不要手写** `*_smelting_draconicevolution.json`——同一输入会匹配
  两条配方，JEI 里出现两个相同条目；标签合并已经足够。
- **1.20.1 的锤表是手写的**：分支没有 `generate_sieve_assets.py`，`generate_ore_variants.py`
  也不写锤表；新增 gems 材料要同时手补 `data/exnihilosatellitium/hammer/<m>_ore_{gravel,sand,dust}.json`
  （带 `mod` 门），否则 `[hammer]` 计数不会涨。
- **DE 放 `run/mods` 会让 `runData` 崩**：`runData` 也会加载 `run/mods`；DE 的
  `DataGenEventHandler` 引用 `top.theillusivec4.curios.api.CuriosDataProvider`，没装 Curios 就
  `NoClassDefFoundError`。测 DE 时临时把三个 jar 放进 `run/mods`，**测完移回 `libs/de/`**；
  不要常驻。
## 常用命令

```bash
./gradlew build
python3 scripts/check-textures.py
python3 scripts/check-core-imports.py                # core 层不得出现 NeoForge/Forge import
python3 scripts/check-data-paths.py                  # 数据目录/字段/命名空间与目标版本一致

# 数据管线（P2）
python3 scripts/port_data.py --out build/port-1.20.1 --force     # 1.21.1 -> 1.20.1 数据
python3 scripts/check-data-paths.py --target 1.20.1 --root build/port-1.20.1

# datagen（标签 / 掉落 / 配方 / blockstate+model）
./gradlew runData --offline
python3 scripts/compare-recipes.py --expect-old-only '*_mekanism.json'
python3 scripts/compare-models.py --expect-old-only 'models/block:barrel_base'  # 完整清单见 datagen.md §4.4

# 推送（SakuraCat 代理；代理开着时走 ssh.github.com:443；代理没开时直连 22 也可，2026-11-04 实测）
export GIT_SSH_COMMAND='ssh -i ~/.ssh/id_ed25519_github -o IdentitiesOnly=yes -o ProxyCommand="nc -X connect -x 127.0.0.1:12450 %h %p"'
git -c url."ssh://git@ssh.github.com:443/WanConcubine/Ex-Nihilo-Satellitium.git".insteadOf="git@github.com:WanConcubine/Ex-Nihilo-Satellitium.git" push origin main
git -c url."ssh://git@ssh.github.com:443/WanConcubine/Ex-Nihilo-Satellitium.git".insteadOf="git@github.com:WanConcubine/Ex-Nihilo-Satellitium.git" push origin 1.20.1-forge

# 分支（worktree ../Ex-Nihilo-Satellitium-1.20.1）
./gradlew runServer -PtechMods      # 全装 Mek/Thermal/Create/IE/Tinkers/TiT + AE2/GuideME（libs/ 有 jar 才加载）
./gradlew runClient -PdevMods -PtechMods
python3 scripts/generate_ore_variants.py             # 矿物链物品贴图 + 锤表 + lang（JSON 归 datagen）
python3 art/items/tools/restyle.py                   # 锤/钩/蚕/熟蚕/尘土贴图 + 预览
python3 art/blocks/crucible/restyle.py               # 坩埚模型/贴图（Creatio 现代化）
python3 scripts/generate_machine_assets.py           # M10 机器方块/插件/GUI 贴图（模型归 datagen）
./gradlew runServer   # RCON：localhost:25575 / eni（`[sieve]` 日志看 run/mods 当前掉落数）
./gradlew runClient
```

> `generate_ore_variants.py`、`generate_sieve_assets.py`、`generate_machine_assets.py`、
> 两个 restyle 脚本都依赖 Pillow；系统 Python 没有时用 DSH 自带 Python 跑。
> 生成器现在**只写 PNG + 手写玩法表**：blockstate / 模型 / 配方 / 掉落 / 标签都归 `runData`。

## 文件地图

```
src/main/java/com/kaifengcrt/exnihilosatellitium/
├── ExNihiloSatellitium.java           # 入口 + config 注册
├── registry/                          # Block / Item / BlockEntity / CreativeTab
├── platform/                          # 版本胶水（1.20.1 只重写这一层）
│   ├── NeoForgeModProbe.java          # ModProbe 的 NeoForge 实现（ModList）
│   ├── config/ModConfig.java          # ModConfigSpec + ConfigSource 实现
│   └── machine/                       # MachineEnergy / MachineItemHandler / MachineHooks
├── common/
│   ├── block/{Barrel,Sieve,Crucible,UnfiredCrucible}Block.java
│   ├── blockentity/{Barrel,Sieve,Crucible}BlockEntity.java
│   ├── config/                        # ConfigSource + ConfigValues 门面（core）
│   ├── platform/                      # ModProbe + Platform 门面（core）
│   ├── barrel/                        # BarrelRecipes + reload
│   ├── compost/                       # CompostRegistry + reload
│   ├── sieve/                         # SieveRegistry + reload + SieveDrop
│   ├── hammer/                        # HammerRecipes + reload
│   ├── crook/                         # CrookDrops + reload
│   ├── crucible/                      # CrucibleRecipes / CrucibleHeat + reload
│   ├── machine/                       # M10：SieveRolls / HammerRolls / UpgradeItem
│   │   ├── block/MachineBlock.java    # 四台机器共用一个方块类
│   │   ├── blockentity/               # MachineBlockEntity + 电动/内能子类 + MachineInventory
│   │   └── menu/                      # ElectricMachineMenu / FuelMachineMenu
│   ├── material/                      # materials.json 读取（注册期）
│   ├── event/{Common,Capability,Tool}Events.java
│   └── tag/ModTags.java
├── client/                            # BarrelRenderer / SieveRenderer / CrucibleRenderer / ClientEvents
│                                      # + screen/{Electric,Fuel}MachineScreen
└── compat/
    ├── MoonlightCompat.java
    ├── jade/                          # 可选 HUD：桶/筛/坩埚
    ├── jei/                           # 筛/桶/堆肥/坩埚/锤/钩/机器 分类
    ├── kubejs/                        # P2：八张表的 KubeJS 绑定（含 CompressEvents）
    └── crafttweaker/                  # P3：八张表的 ZenScript 入口（含 Compress）
└── datagen/                           # runData：标签、掉落、配方、blockstate+模型
                                       # ModRecipes / ModBlockStates / ModItemModels / WoodTypes
```

数据在 `src/main/resources/data/exnihilosatellitium/`，格式见 [data-format.md](data-format.md)。
JEI 截图与贴图预览在 `docs/images/`。

## 文档维护

- **当前状态只写在本文件**；DESIGN 写“为什么/架构/里程碑/实现记录”，data-format 写“JSON/NBT/命令”，
  textures 写“美术规则”。
- 改完功能先回写本文件的验证表，再改 DESIGN 的实现记录；不要把同一份进度抄到多处。
- 新的“本轮”记录先加在 [DESIGN.md](DESIGN.md) 对应章节，本文件只留一行摘要。
- **批次叙事不要堆在这里**：只留当前版本；上一版/更早的搬运到 [history.md](history.md)。
  2026-11-02 搬过一次（约 250 行），2026-11-14 又把 1.1.1–1.4.2 的批次搬了过去。
