# WeatherFocus · 视觉提升方案（Visual Elevation）

> 版本 v0.9 · 2026-08-29 · 设计草案，供用户审阅
> v0.9 更新：① 扩展调研至 Behance、Mobbin、Apple Design Awards、Yr、Windy、(Not Boring) Weather 与 Awwwards；② 右上角圆形柔光升级为无边界气象场；③ 24H 支持点按移动读数；④ 7D 行进入独立单日详情页；⑤ 详情 Sheet 改为连续仪表布局，强化海拔剖面与太阳轨迹
> v0.6 更新：右上角天气光晕按天气切换不同动效节奏（晴呼吸 / 雨脉动 / 云漂移 / 夜极静 / 雪轻闪 / 雷间歇脉冲）
> v0.7 更新：① hero 天气标志去掉外圈圆环，直接放具象图标；② 指标栏改横向单行紧凑
> v0.8 更新：详情 Sheet 的「海拔」与「日出日落」改为**独立图表**——海拔用山形图标 + 海拔渐变条，日出日落用太阳轨迹图（半圆轨道 + 当前太阳位置 + RISE/SET 标注）
> v0.2 更新：概念稿升级为**可交互多页面原型**（首页 / 详情 / 城市 / 设置），并修复 7D 排版错乱
> v0.3 更新：详情 Sheet 移除重复的 7D 温区
> v0.4 更新：天气标识从大光晕球收敛为右上角渐变徽章（后被 v0.5 取代）
> v0.5 更新：按用户反馈改为**右上角整片区域的天气动态光晕**——不是小徽章，而是右上角背景光效随天气变色并缓慢呼吸，刷新环/齿轮浮于其上，且按主题调节融入度
> 范围：仅本文档与 `weatherfocus-elevation.html` 概念稿，不修改任何生产代码
> 原则：**不改变现有信息架构**（Hero → 指标栏 → 24H → 7D → 今日要点），在现架构上做视觉质感提升；延续 DESIGN.md 的“环 + 焦点”语言、少文字、动效克制与可访问性。

---

## 1. 现状问题诊断（对照 `docs/screenshots/weatherfocus-focus-home.png`）

诊断基于真实界面截图（1080×2400，Focus Black）与 `modernApp` 当前代码逐模块核对。整体结论：信息架构与信息层级合格，**质感差距集中在“图形层次、排版细节、数值秩序、节奏与系统栏同步”**。

### 1.1 Hero —— 结构正确，图形与排版缺少层次

| 位置 | 现状（代码/截图） | 质感差距 |
| --- | --- | --- |
| 地点行 | `SHANGHAI`（SemiBold, letterSpacing 1.4）+ 更新时间 12sp secondary，右侧 52dp 圆形透明 Surface + 6dp padding 的 FocusRing | 地点行与刷新环之间无层级容器；更新时间太小且紧贴地点；刷新环与天气图形都使用“环”但尺寸/粗细不统一，系统感不足 |
| 温度区 | 82sp Light letterSpacing -3；“°”与数字同字号同基线；condition 大写 letterSpacing 1.2；高低温 32° / 27° 同用 secondary | “°”上标缺失，数字列非 tabular（更新时宽度跳动）；condition 与高低温字号梯度不足（同属一档），层级扁平 |
| 天气图形 | 132dp：外圈暗灰细环 + 右上黄橙弧 + 左上红点 + 右上角小淡环 | 单层细线、无层次；弧与红点大小对比生硬；右上小淡环含义不清；背景纯 `#10100F`，无“天空感”，图形像是贴在黑底上的贴纸 |
| 对齐 | 温度列与图形整行垂直居中 | 大图形与文字基线没有对齐关系，视觉重心飘 |

### 1.2 指标栏 MetricRail —— 结构不一、无图标、无秩序

- 现状：`LazyRow` spacedBy 28dp，每项 `value 20sp Medium + label 12sp uppercase letterSpacing .8`；无边框无图标。
- 差距：各项结构不一致（`Force 2` + `SW` 是两行信息，其余是 value+label）；数值非 tabular；点击高度约 44dp 不达 48dp；项间距 28dp 偏散，扫视时“项”的边界弱。

### 1.3 24H 逐小时 —— 是“点列表”，不是 DESIGN.md 的“温度轨道”

- 现状：SectionLabel `24H` + `LazyRow` 每项 42dp 宽：time 12sp / MiniGlyph 20dp / temp 16sp / precip 10sp；无温度曲线；“Now”高亮弱（primary 文字 + 小红点）。
- 差距：DESIGN.md 明确要求首页有 `TemperatureTrack`（无坐标轴温度轨迹），当前首页没有曲线，逐小时是等距点列表；滑动轨道、焦点移动、数字滚动交互均未落地。

### 1.4 7D 每日温区 —— 是“列表”，不是 DESIGN.md 的“DailyRangeRail”

- 现状：7 行：day + glyph 22dp + low 44dp（右对齐 secondary）+ high 52dp（右对齐 primary）；行高 padding 15dp；`HorizontalDivider(track)`。
- 差距：只有两个数字，没有“全周统一温标上的温区条”，一周温度形状不可一眼读取；低/高温列宽 44/52dp 不齐；行间距偏松。

### 1.5 今日要点 —— 是“句子”，不是“结论”

- 现状：7dp 红点 + `TODAY` label + summary 整段文字；点按进详情。
- 差距：与 DESIGN.md“首页避免完整句子”冲突；无时间范围/趋势提示；底部无收尾节奏（页面戛然而止）。

### 1.6 排版、主题与动效

- 排版：数值全部未启用 tabular figures；字号梯度集中在 12/16/20/82，中档缺 15sp/22sp 的正文级。
- 主题：`FocusPalette` background `#10100F` 与 surface `#1B1B19` 对比度 ≈ 1.05:1，肉眼不可分——**当前“分层”只能靠留白和细线，缺少质感的第二层**；三套主题只有 8 个语义色，无 `surfaceElevated / glyphRing / skyGlow / scrim` 等图形层令牌。
- 动效：Hero 入场为整屏 650ms alpha 淡入（DESIGN.md 要求 320–420ms 聚焦收拢）；`FocusRing` 用 `rememberInfiniteTransition + infiniteRepeatable` 常驻旋转（inactive 9000ms 周期），无系统“减少动态效果”降级；无天气呼吸动效。

---

## 2. Dribbble 参考清单（8 件，含借鉴点）

以下为检索到的真实作品；Dribbble 页面多为 JS 渲染，设计手法以搜索摘要与作品描述提炼，落地时按 DESIGN.md 过滤“仅留可借鉴的结构/质感，不复制风格”。

| # | 作品 | 链接 | 可借鉴点 |
| --- | --- | --- | --- |
| 1 | Bolt Weather App – Dark Mode | https://dribbble.com/shots/22394240-Bolt-Weather-App-Dark-Mode | “一瞥即懂”的数据优先级：关键天气无需滚动即可全部读到；深色下的数据对比与留白节奏 |
| 2 | Daily UI #24 — Weather Forecast Design | https://dribbble.com/shots/27050877-Daily-UI-24-Weather-Forecast-Design | 深色氛围 + 克制玻璃/柔阴影 + 极简图标：用“软层次”而非彩色玻璃建立深色质感 |
| 3 | Lovely Weather App SF | https://dribbble.com/shots/3508158-Lovely-Weather-App-SF | 圆形表盘隐喻：中心温度、内环降水概率、外环温度色——与 WeatherFocus 的“环 + 焦点”同构，证明环可以作为数据仪表而非装饰 |
| 4 | Nimbus — Weather Radar App | https://dribbble.com/shots/27217448-Nimbus-Weather-Radar-App | 把太阳周期/气压做成“模拟仪表”而非平铺数字；12 小时 scrubber 与逐小时条——首页轨道交互的参照 |
| 5 | Daily UI #037 – Weather App | https://dribbble.com/shots/25844962-Daily-UI-037-Weather-App | 单一色相的灰阶体系 + 让“当前天气”以大字号独占视觉重心——对应温度排版与中性色纪律 |
| 6 | Mobile WeatherApp | https://dribbble.com/shots/23119876-Mobile-WeatherApp | 同一套令牌在深/浅两态下的探索：验证三主题共用一套语义色的可行性 |
| 7 | iWeather – Weather Forecast App | https://dribbble.com/shots/21862664-iWeather-Weather-Forecast-App | 两种字体按信息角色分工（显示用字/正文用字）——对应温度大字号与 15sp 正文的分层 |
| 8 | SkyCast — iOS Weather App | https://dribbble.com/shots/22960353-SkyCast-Ios-Weather-App | 以“可访问性驱动的极简”：图标与动画随天气状态变化，克制而即时——对应 WeatherGlyph 按天气状态演变的呼吸动效 |

### 2.1 扩展调研：Behance、真实产品与交互案例

本轮不把 Pinterest、Savee、Cosmos 等纯情绪板内容直接列作“设计依据”，因为其原始作者、产品状态与交互上下文较难追溯；它们只用于观察色彩与构图趋势。可追溯、可说明借鉴关系的案例如下：

| 来源 | 作品 / 产品 | 链接 | WeatherFocus 可借鉴点 |
| --- | --- | --- | --- |
| Behance | Weather UI/UX app design · Natalia Tarasova | https://www.behance.net/gallery/75315295/Weather-UIUX-app-design | 完整项目而非单屏：天气状态、移动端与 Web 视图保持同一视觉语法；借鉴“同一信息在多层级视图中递进”，不在详情重复首页 7D |
| Behance | Minimal Weather App UI/UX Design · Dakeshwar Mani Prakash | https://www.behance.net/gallery/247766917/Minimal-Weather-App-UIUX-Design | 明确以 clarity、simplicity、real-time usability 为目标；借鉴短标签、少容器、即时读数 |
| Behance | The Weather App UI Design · Nishank Sharma | https://www.behance.net/gallery/44987913/The-Weather-App-UI-Design | 用必要符号和昼夜配色降低阅读负担；借鉴天气图标的直接语义与主题色温差异 |
| Mobbin | iOS Weather 类目真实流程 | https://mobbin.com/browse/ios/apps/categories/weather | 观察主流 App 的城市切换、逐小时查看、详情展开与设置路径；借鉴“首页扫描、详情解释、单日下钻”的三级结构 |
| Awwwards | When to Travel · SOTD | https://www.awwwards.com/sites/when-to-travel | 以时间轴选择天气与旅行信息，并使用少量青/珊瑚色建立状态对比；借鉴“时间选择是主交互、颜色只服务状态”的原则 |
| Apple Design Awards 2026 | Tide Guide · Design Winner | https://developer.apple.com/design/awards/2026/ | 复杂环境数据通过克制动画、清晰时间轴与跨设备一致性变得易读；借鉴动态色彩随时间变化、图表可探索但静态时安静 |
| Yr | Sky visual forecast | https://hjelp.yr.no/hc/en-us/articles/360007751634-Sky | 用连续天空画面表达天气随时间的变化，并允许手势移动时间；借鉴“气象场是连续背景，不是独立圆球/徽章” |
| (Not Boring) Weather | App Store 产品页 | https://apps.apple.com/us/app/not-boring-weather/id1531063436 | 用天气驱动的 3D 场景、物理与声音建立情绪；WeatherFocus 只吸收“天气状态驱动不同运动规律”，不采用重 3D 和高频动效 |
| Windy | Weather Radar & Forecast | https://www.windy.com/ | 多图层数据通过统一色标、时间轴和直接操控保持可读；借鉴降水/风/温度使用稳定语义色，避免每个模块各自发明颜色 |

### 2.2 本轮筛选后的设计结论

1. **天气氛围必须是环境层，不是控件**：它应从右上角自然扩散并在页面中消失，不出现圆形边界、徽章轮廓或独立装饰物。
2. **首页负责扫描，详情负责解释，单日页负责下钻**：首页保留五段架构；温度/指标进入综合详情；7D 行进入单日页，避免详情与首页重复。
3. **图表需要一个明确焦点**：24H 点按后应同步移动焦点与读数；海拔、太阳轨迹必须是可读图形，而不只是图标旁一个数字。
4. **动态由天气决定，但频率由产品克制**：晴是低频扩散、云是横向漂移、雨是斜向细纹、雪是缓降散点、雷是低频亮度脉冲；减少动态效果时全部静止。

---

## 3. 逐模块改进方案

每条给出：**保留了什么 / 提升了什么 / Compose 落地关键参数**。色值沿用现有语义色并给出建议微调；所有新增令牌仅为设计建议，落地前需用户授权修改 `Theme.kt`。

### 3.1 Hero

- **保留**：地点 + 更新时间左列；刷新环右上；大温度 + 状态 + 高低温左列；右侧天气图形；点按语义（地点→城市，温度→详情，环→刷新）。
- **提升**：
  1. 地点行层级化：地点 15sp SemiBold letterSpacing 2.0；更新时间 11sp secondary 前加 3dp 定位状态点；刷新环缩至 44dp（点击区用透明 padding 扩到 ≥48dp）。
  2. 温度排版：84sp Light + `fontFeatureSettings = "tnum"`；`°` 用 40sp Light 上标（baseline 上移约 0.32em）；condition 13sp letterSpacing 2.6；高低温 15sp tabular，`32° / 27°` 用窄空格分隔。
  3. WeatherGlyph 图形系统化（三层结构）：外环 1.5dp `track` 描边 + 内层淡环 1dp primary alpha .06 + 能量弧（`Brush.sweepGradient` 由 `energy` 过渡到 `focus`，弧长对应天气/时刻）+ 焦点红点 3dp（置于弧末端）+ 右上状态微点（更新/加载语义）。背景加极淡径向辉光（energy alpha ≤ .05，半径约图形 1.4 倍）。
  4. 对齐：图形中心与温度数字中线对齐（`alignByBaseline` 或固定高度的 `Row` 内 `Alignment.CenterVertically` 改为按温度区中线对齐）。
  5. 天空感：Hero 顶部叠一层极淡径向渐变（energy alpha .04 → transparent，约 160dp），不加卡片。
- **Compose 关键参数**：地点 `15sp / FontWeight.SemiBold / letterSpacing 2.sp`；更新时间 `11sp / secondary`；温度 `84.sp / Light / tnum / letterSpacing (-2.5).sp`；° `40.sp / Light`（用 `baselineShift = 0.32.em`）；状态 `13.sp / letterSpacing 2.6.sp`；高低温 `15.sp / secondary / tnum`；图形 `132.dp`（可 128–136dp）；外环 `Stroke(1.5.dp)`；能量弧 `sweepGradient(listOf(energy, focus))`；辉光 `Brush.radialGradient(energy.copy(alpha=.05f), Color.Transparent)`。

### 3.2 指标栏 MetricRail（v0.7 横向紧凑）

- **保留**：一行 4 项；点按弹详情；无卡片；上下 hairline。
- **提升**：
  1. 布局由「图标 / 数值 / 标签」竖向三行改为**横向单行**：`[12dp 图标] [数值+单位] [短标签]`，行高由约 64dp 压到 28dp，消除大段留白；
  2. 标签使用短词（FEELS / HUM / WIND / VIS；中文：体感 / 湿度 / 风 / 能见度），完整名称在详情 Sheet 呈现；
  3. 数值沿用 tabular figures；点击目标保持 ≥48dp（用透明 padding 补偿）。
- **Compose 关键参数**：Row(CenterVertically, spacedBy 7dp)；value 15sp Medium tnum；label 9sp letterSpacing .8；图标 13dp secondary；hairline 上下 1px track；容器 padding 9dp 垂直。
### 3.3 24H 逐小时

- **保留**：横滑轨道；时间/图标/温度/降水；`Now` 高亮；SectionLabel `24H`。
- **提升**：
  1. 首页引入轻量 `TemperatureTrack`：小时图标下方画一条贯穿全行的平滑温度曲线（Canvas `cubicTo` 穿过各时刻温度点），当前时刻点 focus 色 + 4dp 光晕；曲线 1.5dp primary alpha .18；深色主题下曲线下方 area 填充 alpha ≤ .05。
  2. 项宽 44dp、间距 20dp；时间 11sp；温度 13sp Medium tnum；降水 10sp precipitation。
  3. `Now` 高亮：红点 + 外环（9dp focus alpha .2）；时间文字 primary。
  4. 交互：点按轨道任意点 → 焦点沿轨道滑动 + 温度数字滚动（180ms），对齐 DESIGN.md 时间轨道。
  5. 降级：数据 < 4 点回退点线；reduce-motion 下静态曲线。
- **Compose 关键参数**：曲线区高 `48–56.dp`；stroke `1.5.dp / primary.copy(alpha=.18f)`；area 填充 `primary.copy(alpha=.05f)`；当前点 `5.dp / focus` + 外环 `9.dp / focus.copy(alpha=.2f)`；项宽 `44.dp`；间距 `20.dp`；数字滚动 `tween(180, easing=FastOutSlowInEasing)`。

### 3.4 7D 每日温区

- **保留**：7 行；day + glyph + low/high；可选日期；分隔线。
- **提升**：
  1. 引入首页版 `DailyRangeRail`：以全周 min~max 归一化温标，每行 low↔high 之间一条 4dp 高、圆角 2dp 的温区条（底 `track alpha .25`，填充段 `primary alpha .5` 或 `focus→primary` 渐变）；两端 2dp 圆点；今天行端点 focus 色 + day 前红点。
  2. 行结构：day（64dp）+ glyph 20dp + 温区条（weight，min 72dp）+ low 40dp secondary tnum + high 48dp primary tnum。
  3. 行高 52dp（vertical padding 13dp）；温区条端点与 low/high 数字中心对齐。
- **Compose 关键参数**：条高 `4.dp`、圆角 `2.dp`；底 `track.copy(alpha=.25f)`；填充 `primary.copy(alpha=.5f)`；端点 `2.dp`；today 端点 `focus`；day `15.sp`、日期 `11.sp secondary`；low/high `14–15.sp / tnum`。

### 3.5 今日要点 TodayNote

- **保留**：红点 + `TODAY` + 摘要一句话 + 点按进详情。
- **提升**：
  1. 文案排版规则：摘要 ≤ 2 行、15sp/22 行高；内容走“结论短语”（如“阵雨午后减弱 · 18:00 转晴”），首屏避免长句。
  2. 视觉：红点 6dp focus + 4dp alpha .18 光晕；右侧 chevron `›` 12sp secondary alpha .5；`TODAY` label 11sp letterSpacing 1.6。
  3. 分隔：上方 1px track 横贯细线，与指标栏“地面线”形成节奏闭环。
- **Compose 关键参数**：摘要 `15.sp / lineHeight 22.sp`；红点 `6.dp / focus` + 光晕 `10.dp / focus.copy(alpha=.18f)`；chevron `12.sp / secondary.copy(alpha=.5f)`。

### 3.6 排版系统（跨模块）

- 建立与 `Theme.kt` Typography 对齐的 token 表：

| 角色 | 建议（sp / weight / 其他） | 用途 |
| --- | --- | --- |
| Display/Temperature | 84 / Light / tnum / -2.5 | 首页大温度 |
| Headline | 22–24 / SemiBold / 28 | 详情标题、错误标题 |
| Title | 16 / SemiBold / 22 | 地点、模块主文字 |
| Body | 15 / Normal / 22 | 摘要、普通文本 |
| Label | 11–13 / Medium / letterSpacing 1.0–2.6 | 模块标签、时间、指标名 |
| Micro | 10 / Medium | 降水、日期副行 |

- **所有数值启用 tabular figures**（`TextStyle(fontFeatureSettings = "tnum")`），避免更新跳动；中英文共用同一套字号，英文大写用 letterSpacing，中文不做 uppercase（string resource 原样显示）。
- 单位与数字间距：`32° / 27°` 统一窄空格；中文环境“体感 31°”保持 label 不 uppercase。

### 3.7 主题色微调（建议，待授权）

- 新增语义令牌（设计建议，落地需改 `Theme.kt`）：`surfaceElevated`、`glyphRing`、`glyphArcStart/End`、`skyGlow`、`scrim`、`shadow`。
- Focus：background `#10100F` 保留；surface `#1B1B19` → `#171716`；新增 `surfaceElevated #21201D`；secondary alpha `.56 → .60`；track alpha `.16` 保留。
- Paper：background `#F2F0E9` 保留；surface `#E7E3D8` → `#EBE7DB`；focus `#D84435` 保留；阴影色 `rgba(23,23,21,.06)`。
- Atmosphere：background `#111820`、surface `#1A2530` 保留；新增 `skyGlow #72C7E8 alpha .05`。
- 明确禁止（延续 DESIGN.md）：大面积渐变、彩色玻璃卡片、多种强调色。

### 3.8 动效规范（聚焦 + 降级矩阵）

| 动效 | 现状 | 建议 | 参数 |
| --- | --- | --- | --- |
| Hero 入场 | 整屏 650ms alpha | 聚焦收拢：外环 360ms FastOutSlowIn + 温度 420ms 延迟 80ms；保留 220ms 交叉淡化作基础 | `tween(360)`, `tween(420, delay=80)` |
| WeatherGlyph 呼吸 | 无 | 晴：光环低频扩张 ±1.2%；多云：视差；雨：滴落；全部 transform/alpha，页面静置暂停 | 周期 2.4–3s，幅度 ≤2% |
| FocusRing | 常驻无限旋转（inactive 9000ms） | inactive 静止 + 数据点脉冲（1.6s 一次 alpha .2→0）；active 4200ms 旋转 + 缺口 | 脉冲 `tween(1600, repeat=Restart)` |
| 数字更新 | 直接跳 | 数字滚动 | 180ms FastOutSlowIn |
| 详情展开 | 默认 sheet | 240ms easeOut | `tween(240, easing=FastOutSlowIn)` |
| 主题切换 | 直接换色 | 260ms 交叉淡化 | `crossfade(260)` |

**reduce-motion 降级矩阵**：

| 元素 | 开启减少动态效果时 |
| --- | --- |
| 持续环境动画（呼吸/常驻旋转） | 全部关闭，显示静态图形 |
| 页面转场 | 120ms 短交叉淡化 |
| 数字更新 | 直接更新 |
| 加载/错误反馈 | 保留一次脉冲反馈 |
| 24H/7D 图表 | 静态呈现，无描线动画 |

---

## 4. 实施顺序与验收建议

1. **阶段 1 排版/数字**：tnum + 字号表落地 → 生成三主题基准截图。
2. **阶段 2 Hero**：地点行层级、° 上标、WeatherGlyph 三层图形、天空感渐变。
3. **阶段 3 数据模块**：指标栏结构统一、24H 曲线、7D 温区条、今日要点排版。
4. **阶段 4 动效**：聚焦收拢入场、呼吸动效、reduce-motion 降级、主题切换淡化。
5. **验收**：三主题 × 中英 × 加载/错误/内容截图矩阵；TalkBack 语义；点击目标 ≥48dp；`developer_settings` 开启“移除动画”后无持续动画；对照 `weatherfocus-elevation.html` 概念稿逐模块核对。

---

## 5. 风险与依赖

- 本方案不改变信息架构，所有改动均为视觉/动效层；需用户或协调任务授权后才进入 `modernApp` 实现。
- 已知风险（基线检查遗留，与本任务无冲突）：R1 硬编码中文（`WeatherViewModel.kt` / `PreviewWeatherRepository.kt`）、R2 动效无 reduce-motion 降级、R5 双语布局未验证、R6 系统栏同步不完整。视觉提升验收需先修 R1/R2，否则 Paper/Atmosphere 与动效方案无法完整验证。
- 概念稿 `weatherfocus-elevation.html` 为纯 HTML/CSS 高保真，三主题实时切换，供实现对照；不代表最终实现，以用户审阅结果为准。



---

## 6. 交互设计（v0.2 新增）

> 用户反馈：不应只有单页静态展示。本版将 weatherfocus-elevation.html 升级为**可点击原型**：纯 HTML/CSS/JS 单文件、零依赖、390×844 手机画幅、三主题实时切换。所有交互均可在浏览器直接操作。

### 6.1 页面结构与导航流

~~~text
首页（Home）
 ├─ 点地点 → 城市页 City（搜索 + 国内/国际分组 + 选择即切换）
 ├─ 点温度/天气图形 → 详情 Sheet（连续指标仪表 + 24H + 海拔 + 日照 + 来源）
 ├─ 点任一指标 → 详情 Sheet
 ├─ 点 7D 任一行 → 单日详情页 Day（温度曲线 + 降水/风/UV + 日照）
 ├─ 点今日要点 → 详情 Sheet
 ├─ 点刷新环 → 1s 旋转反馈 + 更新时间刷新
 └─ 点右上齿轮 → 设置页 Settings（主题/语言/单位/日期/动效/图标）

城市页 / 单日页 / 设置页：左上返回箭头 → 回首页
详情 Sheet：点遮罩关闭，或拖动顶部把手向下关闭
~~~

### 6.2 交互清单（触发 → 行为 → 参数）

| 触发 | 行为 | 转场 / 参数 |
| --- | --- | --- |
| 顶部 Focus/Paper/Atmosphere | 全局主题切换，首页/城市/设置/详情同步变色 | CSS 变量切换 + 0.3s 背景过渡 |
| 地点行 | 打开城市页，列表高亮当前城市 | 全屏右入 340ms cubic-bezier(.32,.72,.24,1) |
| 城市搜索框 | 实时过滤（中/英文名子串） | 即时重绘 |
| 选择城市 | 更新首页：地点/温度/状态/高低温/指标/今日文案/天气图形/24H/7D 温区 | 返回 + 数据替换 |
| 温度区/图形/指标/今日要点 | 打开详情 Sheet | 底部滑入 340ms，遮罩 0.3s 淡入 |
| 详情 Sheet 遮罩 / 下拖把手 | 关闭 | 拖动距离 >72px 后反向滑出 |
| 24H 小时项 | 焦点沿曲线移动，并更新右上角「时间 · 温度」读数 | 220ms ease |
| 7D 行 | 打开对应单日详情页，显示该日温度曲线、降水/风/UV 与日照 | 全屏右入 340ms |
| 刷新环 | 弧旋转 1s + 更新时间 23:33→23:38 | CSS animation .8s |
| 设置·主题 | 同顶部按钮，双向同步 | 同上 |
| 设置·单位 °C/°F | 全页温度即时换算（含详情/城市列表/7D） | 即时 |
| 设置·语言 | 选中态（原型演示，文案未全量翻译） | — |
| 设置·7日日期 | 首页/详情 7D 日期行显示/隐藏 | 即时 |
| 设置·减少动态效果 | body 全局禁用 transition/animation | 即时 |
| 设置·启动图标 | Focus→Solar→Mono 循环（演示态） | 即时 |

### 6.3 各视图说明（对照 Compose 落地）

- **首页**：保持五段架构不变；顶部右侧新增 34dp 设置齿轮（IconButton），刷新环 40dp 保留。
- **详情 Sheet**：对应现有 WeatherDetailSheet——顶部温度/状态/高低温；体感、湿度、风、能见度、降水、气压、紫外线、露点采用**无卡片连续仪表网格**；海拔采用独立剖面图；日出日落采用独立太阳轨迹；下方仅保留 24H 温度轨迹与数据来源。**不放 7D**，避免和首页重复。建议 ModalBottomSheet 圆角 26dp、内容 padding 22dp。
- **单日页**：由首页 7D 行进入，标题显示星期与日期；温区作为首要数字，下面依次是日内温度曲线、降水/风/UV、日照轨迹。它承担“某一天的解释”，不回填到综合详情 Sheet。
- **城市页**：对应现有 CityPickerSheet；原型改为全屏页更利于搜索；列表分组“国内/国际”，当前城市以 focus 色高亮；选择后更新 Hero 与图表数据。
- **设置页**：目前生产代码尚无独立设置页（基线风险 R4）。原型给出建议结构：主题 / 语言 / 单位 / 7日日期 / 减少动态效果 / 启动图标 / 关于；单位切换与日期开关可直接映射到 DataStore 设置。

### 6.4 7D 排版修复记录（用户反馈）

- **根因**：① 非 Today 行的 day 名与日期结构不一致，且 day-name 宽 62px 放不下 “Tomorrow”（13px 字号 ≈ 62–66px），导致换行/溢出；② Today 行红点与加粗与其他行不同构，视觉错乱；③ 首页整体内容超出 844 画幅约 43px，底部被裁。
- **修复**：统一 day-name 结构（dn 名称行 + date 日期行，宽 74px）；Today 行通过 .today 类加红点与 focus 色，其余行结构一致；行高 35→34px；整页垂直间距压缩（hero/metrics/hours/days/today 的 margin 与 padding 微调），最终 homeScroll = client，844 内零溢出。
- **验证**：Chrome headless 渲染 + DOM 布局自检确认：7 行温区条均生成、day-name 无水平溢出（scrollWidth ≤ clientWidth）、首页内容高度与可视区一致、三主题切换正常。

### 6.5 尚未交互化（列为后续）

- 单日详情的曲线拖动连续取值（当前为页面级静态曲线）；
- 语言切换全量文案（原型仅选中态）；
- 城市数据的真实天气联动（原型为内置演示数据）。


---

## 7. 首页天气标识设计（v0.9）

> 用户反馈澄清：不要球、徽章或圆形光晕，而是**右上角这一片区域整体成为动态天气环境层**。v0.9 将此前 300px 圆形柔光改为无可见边界的多层气象场，刷新环 / 设置齿轮与具象天气图标浮于其上。

### 7.1 设计

- **形态**：约 430×318px 的无边界气象场，从右上角向左下自然衰减；绘制范围大于手机宽度，避免出现矩形或圆形边缘。它不是独立装饰物，不承载点击；刷新环（40dp）、设置齿轮（34dp）与 82dp 具象天气图标保持在其上。
- **动态（随天气差异化）**：每种天气有独立的节奏与形态，低幅度、不闪烁，系统「减少动态效果」时全部静止（原型通过 body 级动画禁用实现）：

| 天气 | 动效 | 周期 | 表达 |
| --- | --- | --- | --- |
| 晴 clear | 扩散：scale 1→1.035 + 轻微位移 | 7.2s | 温暖空气缓慢扩散 |
| 夜晴 moon | 极缓呼吸 | 11s | 月光安静 |
| 多云 cloud | 两层柔带横向错速漂移 | 10s / 13s | 云层缓慢移动 |
| 雨 rain | 青蓝气象场 + 细斜雨纹移动 | 4.2s / 2.6s | 雨势有方向但不喧闹 |
| 雪 snow | 淡蓝气象场 + 稀疏微点缓降 | 4.8s / 8s | 雪粒轻缓下降 |
| 雷 storm | 深蓝灰底上的低频两次亮度脉冲 | 4.6s | 远处闪电，不做高频闪烁 |
- **颜色随天气**（两层大椭圆径向扩散，中心位于右上角画幅之外）：

| 天气 | 光晕渐变（中心色 → 外缘） |
| --- | --- |
| 晴 clear | rgba(243,182,62,.38) → rgba(228,76,59,.12) |
| 夜晴 moon | rgba(143,176,207,.32) → rgba(66,95,122,.12) |
| 多云 cloud | rgba(190,200,212,.29) → rgba(126,140,153,.13) |
| 雨 rain | rgba(120,187,214,.38) → rgba(46,91,122,.15) |
| 雪 snow | rgba(201,220,232,.34) → rgba(143,166,184,.12) |
| 雷 storm | rgba(159,180,200,.32) → rgba(60,80,112,.16) |

- **与当前主题的融入感**：气象场为半透明叠加，主题越亮透明度越低——Focus 约 .58、Atmosphere .48、Paper .32；使用 25dp 等效模糊扩散，边缘在进入正文前完全消失。

### 7.2 Compose 落地参数

- 气象场：Box 约 430×318dp，对齐 TopEnd，右移 34dp、上移 58dp；drawBehind 绘制两个中心位于右上角之外的大椭圆径向渐变，等效 blur 24–28dp；pointerInput 不拦截。
- 动效：晴/夜仅 transform + alpha；云增加第二层错速柔带；雨/雪纹理建议使用低密度 Canvas 粒子并限制到 Hero 高度；reduce-motion 时只保留静态颜色场。
- 融入度：alpha 由主题令牌控制（建议 weatherFieldAlpha：Focus .58 / Atmosphere .48 / Paper .32）。
- 颜色映射：WeatherConditionType → 两组半透明颜色 + 可选纹理类型，复用 energy / precip / text 语义色派生。
- 若担心极端天气颜色刺眼，可对中心色统一限饱和（saturation clamp）。

### 7.3 Hero 天气标志（v0.7 去圈）

- hero 右侧为**具象天气图标**（太阳 / 云 / 雨），**不套外圈圆环**（用户反馈）；尺寸 82dp，城市切换按 clear/cloud/rain 切换变体；
- 图标颜色复用语义色：太阳 = energy、云 = text、雨 = precip；图标形状本身表达天气，右上角光晕负责氛围，两者互不干扰；
- 无光晕球、无大面积渐变，保持极简。

---

## 8. v0.9 原型落地参数与验收

### 8.1 新增 / 调整参数

| 项目 | 原型参数 | Compose 建议 |
| --- | --- | --- |
| 无边界气象场 | 430×318px；右移 34px、上移 58px；blur 25px | 430×318dp 设计基准，按屏宽等比约束；RenderEffect blur 24–28dp 或 Canvas 多层径向渐变 |
| 24H 焦点 | 实心 8px + 5px 外光；位置 220ms | 8dp focus 点 + 5dp alpha .16 halo；animateOffsetAsState 220ms |
| 24H 当前读数 | 右上 9px，时间与温度使用 tabular figures | 10sp / secondary / tnum；与焦点同一 selectedHour 状态 |
| 单日页转场 | 全屏右入 340ms | Navigation enterTransition 300–340ms，FastOutSlowIn |
| 单日温度图 | 高 118px；2px 主曲线；面积填充 alpha .17→0 | Canvas 高 118dp；stroke 2dp；area brush energy alpha .17→0 |
| 连续指标仪表 | 2 列；无卡片；1px 横纵分隔 | 两列 Grid；Divider 1px / line；单元 padding 12×11dp |
| 海拔剖面 | 高 72px；1.4px 轮廓；当前位置 4px focus 点 | 高 72dp；stroke 1.5dp；marker 4dp；0m/上界标签 8–9sp |
| 太阳轨迹 | 高 92px；2px 弧；当前太阳 4.5px + 9px halo | 高 92dp；stroke 2dp；太阳 4–5dp + 9dp alpha .14 halo |
| Sheet 下拖关闭 | 把手区域起拖；位移 >72px 关闭 | anchoredDraggable / sheetState；阈值 72dp；不足阈值弹回 |

### 8.2 验收结果

- Chrome 无头渲染已检查 Focus 晴天、Atmosphere 雨天、单日页与详情 Sheet；未发现文字重叠或图表越界。
- 目标 390×844 画幅下：Home clientHeight = scrollHeight = 785px；Day clientHeight = scrollHeight = 785px。
- 首页 7D 正好生成 7 行；详情 Sheet 内不存在 7D 结构；海拔剖面图与太阳轨迹图各 1 个。
- `prefers-reduced-motion` 的生产实现仍需 Compose 侧接入系统动画缩放设置；HTML 原型通过「减少动态效果」开关演示静态降级。
