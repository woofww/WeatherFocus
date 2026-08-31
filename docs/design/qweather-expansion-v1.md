# WeatherFocus · QWeather 第一批数据扩展

> 版本：v0.9 增量设计 v1  
> 日期：2026-08-30  
> 状态：供开发确认与实现  
> 范围：GeoAPI 城市搜索、实时 AQI、实时天气预警、now 补充字段、QWeather 署名  
> 约束：不修改首页信息架构，不新增主导航，不修改生产 Kotlin，不覆盖 `weatherfocus-elevation.html` v0.9 基线
> 配套原型：`docs/design/qweather-expansion-v1.html`（基于 v0.9 派生，含正常、预警、部分失败与 Preview 场景）
> 视觉审计：`docs/design/weatherfocus-design-audit-v1.md`

---

## 0. 结论先行

本批扩展采用三个原则：

1. **替换，不增加**：AQI 替换首页已有「空气 / AIR」Preview 槽位，不增加新的首页指标或模块。
2. **升级行动信号，不增加警报卡片**：有有效预警时，由现有「今日要点」承担预警入口；无预警时保持原来的天气结论。
3. **详情解释数据，首页保持克制**：气压、露点、实时降水、风速、云量只进入详情连续仪表；首页不展示。

首页顺序始终保持：

```text
Hero → 指标栏 → 24H → 7D → 今日要点 → 低干扰数据署名
```

数据署名属于页面页脚，不是新的信息模块。

---

## 1. 已批准数据与界面去向

| 数据 | QWeather 能力 | 首页 | 详情 / Sheet | 本批状态 |
| --- | --- | --- | --- | --- |
| 城市搜索 | GeoAPI City Lookup | 不出现 | 集成现有 `CityPickerSheet` | P0 |
| 实时 AQI | Air Quality Current | 替换现有「空气」值 | AQI 类别、主要污染物、健康建议 | P0 |
| 天气预警 | Weather Alert Current | 有预警时进入「今日要点」 | 独立 `AlertDetailSheet` | P0 |
| 气压 | `now.pressure` | 不出现 | 连续仪表网格 | P0 |
| 露点 | `now.dew` | 不出现 | 连续仪表网格 | P0 |
| 实时降水 | `now.precip` | 不出现 | 连续仪表网格 | P0 |
| 风速 | `now.windSpeed` | 不出现 | 合并进「风」仪表 | P0 |
| 云量 | `now.cloud` | 不出现 | 连续仪表网格 | P0 |
| QWeather 署名 | 通用署名 + 响应 attribution | 页脚 | 每个天气数据 Sheet 底部 | P0 / 合规 |

领域层应保持供应商无关。本文中的字段路径用于说明信息来源，不要求 UI 直接读取供应商 DTO。

---

## 2. 页面结构增量

### 2.1 首页

```text
┌──────────────────────────────────┐
│ SHANGHAI                 刷新 / 设置 │
│                                  │
│ 28°                     天气图标    │
│ CLEAR  32° / 27°                 │
├──────────────────────────────────┤
│ 体感 31°  湿度 83%  风 2级  空气 32优 │ ← AQI 替换假数据
├──────────────────────────────────┤
│ 24H                              │
│ 温度轨道                          │
├──────────────────────────────────┤
│ 7D                               │
│ 每日温区                          │
├──────────────────────────────────┤
│ ● TODAY / ALERT                  │
│   暴雨橙色预警 · 有效至 18:00       │ ← 仅有预警时
│   或：阵雨 18:00 前后减弱            │
├──────────────────────────────────┤
│ Weather service by QWeather ↗    │ ← 10–11sp 页脚
└──────────────────────────────────┘
```

### 2.2 详情层职责

```text
温度 / 任一普通指标
  └─ WeatherDetailSheet
      ├─ 当前天气摘要
      ├─ 实时连续仪表网格
      ├─ AQI 跨两列仪表
      ├─ 海拔 / 太阳轨迹 / 24H
      └─ QWeather 署名

有预警时点击今日要点
  └─ AlertDetailSheet
      ├─ 最高优先级预警
      ├─ 其他有效预警
      ├─ 发布机构与时效
      ├─ 官方正文 / 行动说明
      ├─ metadata.attributions 完整原文
      └─ QWeather 署名

无预警时点击今日要点
  └─ WeatherDetailSheet
```

---

## 3. GeoAPI 城市搜索

### 3.1 组件位置

搜索直接集成现有 `CityPickerSheet`，不改成独立页面，不新增底部导航。

```text
┌─ 城市 / CITIES ───────────────────┐
│ 精选、收藏与全球搜索                 │
│                                    │
│ [⌕ 搜索城市或区县              × ]  │ 48dp
│                                    │
│ ● 当前位置                          │ 60dp
│   使用当前设备位置                   │
├────────────────────────────────────┤
│ 收藏 / FAVORITES                    │
│ ★ 上海                              │
│   上海市 · 中国                      │
├────────────────────────────────────┤
│ 搜索结果 / RESULTS · 6              │
│   朝阳                              │
│   北京市 · 中国                 ☆   │
│ ────────────────────────────────── │
│   朝阳                              │
│   长春市 · 吉林省 · 中国        ★   │
├────────────────────────────────────┤
│ Location data by QWeather ↗         │
└────────────────────────────────────┘
```

Sheet 建议最大高度为可用窗口的 `88%`；键盘弹起后，标题与搜索框保持可见，结果列表占据剩余高度。

### 3.2 输入规则

| 规则 | 设计定义 |
| --- | --- |
| 输入类型 | 城市、区县、英文名；允许中文、拉丁字母、空格、连字符和撇号 |
| 清洗 | 去除首尾空格；连续空格折叠为 1 个；不自动改写用户拼写 |
| 最短输入 | 中文、日文等 CJK：1 个有效字符；纯拉丁字母：2 个有效字符 |
| 最长输入 | UI 限制 64 个字符，超出不继续输入 |
| Debounce | **350ms**；每次输入取消上一个尚未发出的请求 |
| 请求数量 | 每次最多请求 / 展示 10 条 |
| IME Search | 立即取消 debounce 并搜索当前输入 |
| 空输入 | 回到「当前位置 + 收藏 + 最近 / 精选」 |
| 语言 | GeoAPI `lang` 与应用语言同步；简中 `zh-hans`，英文 `en` |

Debounce 期间不显示 spinner，避免用户快速输入时闪烁。请求实际发出且超过 `150ms` 尚未返回，才显示加载状态。

### 3.3 搜索框规格

| 项目 | 参数 |
| --- | --- |
| 高度 | 48dp |
| 左右内边距 | 14dp |
| 圆角 | 8dp |
| 边框 | 1px `track`；聚焦时 `primaryText` alpha .56 |
| 前置图标 | Search，18dp，`secondaryText` |
| 后置区域 | 加载 spinner 或 Clear；触控区 48×48dp |
| 输入文字 | 15sp / primaryText |
| Placeholder | 14sp / secondaryText |
| 错误提示 | 搜索框下 12sp；不使用红色填充框 |

双语：

| 中文 | English |
| --- | --- |
| 搜索城市或区县 | Search city or district |
| 搜索结果 | Results |
| 收藏 | Favorites |
| 最近使用 | Recent |
| 精选城市 | Featured |
| 清除搜索 | Clear search |

### 3.4 结果行与同名城市

结果行最小高度 `60dp`，整行可选择；右侧收藏按钮拥有独立 `48×48dp` 点击目标，点收藏时不关闭 Sheet。

信息层级：

```text
主行：location.name                         16sp Medium
副行：adm2 · adm1 · country                12sp secondary
右侧：Star / StarOutline                    20dp
```

行政区格式规则：

1. 从 `adm2 → adm1 → country` 依次拼接；
2. 与城市名相同的行政区去重；
3. 空值不显示，不保留多余分隔点；
4. 同名结果必须显示至少一级有效行政区；
5. 不用经纬度作为普通用户的同名区分文案；
6. 无可用行政区时显示国家；国家也缺失时才显示 `Location ID` 的末 6 位作为诊断降级，正常产品态不应出现。

示例：

```text
朝阳
北京市 · 中国

朝阳
长春市 · 吉林省 · 中国

Springfield
Illinois · United States
```

收藏规则：

- 只持久化用户主动收藏或选择过的少量城市；
- 保存 Location ID、显示名、行政区、国家、经纬度及最后选择时间；
- 搜索结果只做短期内存缓存，不批量下载，不建立 GeoAPI 离线索引；
- 同一 Location ID 只能收藏一次；
- 收藏成功使用一次轻触觉反馈；减少动态效果不影响触觉。

### 3.5 Geo 搜索状态表

| 状态 | 搜索框 | 列表区域 | 用户动作 | TalkBack |
| --- | --- | --- | --- | --- |
| Idle | 空，未聚焦 | 当前位置 + 收藏 + 最近 / 精选 | 点输入或选择城市 | 宣读 Sheet 标题与当前位置 |
| Typing / Debounce | 有输入 | 保留当前稳定内容，不显示加载 | 继续输入、Clear、IME Search | 不逐字播报加载 |
| Loading | 有输入，尾部 spinner | 3 条静态占位行；无 shimmer | 继续输入可取消当前请求 | 「正在搜索城市」 |
| Success | 有输入 | 结果 1–10 条 | 选择或收藏 | 响应完成后播报「找到 N 个结果」 |
| Empty | 有输入 | 「没有找到城市」+ 简短建议 | 修改关键词 | 「没有搜索结果」 |
| Recoverable error | 保留输入 | 「搜索暂不可用」+ 文字按钮「重试」 | 重试或修改输入 | 宣读错误，不自动反复播报 |
| Rate limited | 保留输入 | 「请求较频繁，请稍后再试」 | 修改输入；重试暂时禁用 | 宣读暂不可重试 |
| Offline | 保留输入 | 本地收藏 / 精选过滤结果；标注「离线」 | 选择本地城市 | 宣读「离线，仅显示已保存城市」 |
| No Key / Preview | 可输入 | 只过滤内置精选和收藏 | 本地选择 | 「预览模式，仅搜索内置城市」 |

空结果双语：

- 中文：`没有找到“朝杨”` / `尝试城市全名、上级行政区或英文名`
- English: `No results for “Chaoynag”` / `Try a full city name, region, or local spelling`

错误态禁止：

- 不把错误显示成「无结果」；
- 不保留与当前查询不一致的旧结果；
- 不显示虚构的远程城市；
- 不因无 Key 而无限加载。

### 3.6 键盘与焦点

- 打开 CityPicker 时不强制弹出键盘，保留「当前位置」的直接可见性；
- 点搜索框后自动滚动，使输入框保持在 IME 上方；
- IME Search：立即请求，不自动选择第一条；
- 硬件键盘 `↑ / ↓`：在结果行间移动焦点；
- `Enter`：选择当前焦点结果；
- `Space`：当焦点在收藏按钮时切换收藏；
- `Esc`：优先关闭 IME；IME 已关闭时关闭 Sheet；
- 系统 Back：先关闭 IME，再按一次关闭 Sheet；
- 关闭 Sheet 后清除本次临时查询；收藏和最近使用保留。

---

## 4. 实时 AQI

### 4.1 数据选择

AQI Current 可能返回多个指数标准。显示策略：

1. 优先使用接口返回的**当地首选 / 主指数**；
2. 展示 API 返回的 `aqiDisplay`、`category` 与 `level`，不在 UI 层重新硬算分段；
3. 详情必须显示指数名称或标准，例如 `AQI (CN)` / `AQI (US)`；
4. 如果接口没有明确主指数，开发前必须确认选取策略，禁止静默使用数组第一项后永不记录标准。

主要字段映射：

| 产品字段 | 推荐来源 | 中文标签 | English |
| --- | --- | --- | --- |
| 指数值 | `indexes[].aqiDisplay` | 空气质量指数 | Air quality index |
| 类别 | `indexes[].category` | 类别 | Category |
| 指数标准 | `indexes[].name / code` | 指数标准 | Index |
| 主要污染物 | `indexes[].primaryPollutant` | 主要污染物 | Primary pollutant |
| 普通人群建议 | `health.advice.generalPopulation` | 健康建议 | Health advice |
| 敏感人群建议 | `health.advice.sensitivePopulation` | 敏感人群 | Sensitive groups |
| 详细污染物 | `pollutants[]` | 污染物 | Pollutants |

字段路径以接入时的实际 API contract 为准；领域模型只保留产品所需语义。

### 4.2 首页空气指标

首页不新增模块，只替换已有「空气」Preview 假数据。

```text
[空气图标] [32] [优]
```

或当前生产布局尚未升级到 v0.9 横向指标时：

```text
32 优
空气
```

规格：

| 项目 | 参数 |
| --- | --- |
| AQI 数值 | 15sp Medium / tabular figures |
| 类别短标签 | 9sp Medium；中文最多 4 字，英文最多 10 字 |
| 图标 | 13dp，使用统一空气波纹图标 |
| 点击目标 | ≥48dp |
| 内容 | 只显示数值 + 类别，不显示污染物与建议 |

双语示例：

| 中文 | English |
| --- | --- |
| `32 优` / `空气` | `32 Good` / `Air` |
| `87 良` / `空气` | `87 Moderate` / `Air` |
| `—` / `空气` | `—` / `Air` |

类别过长时，视觉短标签可按产品映射为「敏感」「较差」「严重」；TalkBack 和详情必须使用完整 API 类别。禁止只用颜色表达等级。

### 4.3 AQI 详情仪表

AQI 在 WeatherDetailSheet 的连续仪表中跨两列，不使用独立卡片。

```text
├──────────────────────────────────┤
│ AIR QUALITY · AQI (CN)           │
│                                  │
│ 32        优                      │
│ ─────────●────────────────────── │ 等级轨道，静态
│ 主要污染物  无                    │
│                                  │
│ 一般人群可正常进行户外活动。          │
│ 敏感人群：无需特殊防护。              │ 有字段才显示
├──────────────────────────────────┤
```

规格：

| 项目 | 参数 |
| --- | --- |
| 区域 | 跨 2 列；上下 1px divider；无独立圆角背景 |
| 标题 | 10sp / letterSpacing 1.2sp / secondary |
| AQI 数值 | 36sp Light / tabular |
| 类别 | 14sp Medium |
| 等级轨道 | 高 4dp；背景 track；焦点 6dp |
| 主要污染物 | 12sp secondary；无污染物时显示「无 / None」 |
| 建议 | 13sp / lineHeight 19sp；普通人群最多 2 行 |
| 展开 | 建议超过 2 行时提供「展开 / More」，不截断 TalkBack |

健康建议必须来自 AQI 响应，不自行生成医疗建议。没有建议字段时直接省略建议区，不显示虚构文案。

### 4.4 AQI 主题色

不直接把 API 返回颜色用于大面积背景。使用 `level / category` 映射 WeatherFocus 语义色；API 颜色仅可作为映射测试参考。

| 语义 | Focus | Paper | Atmosphere | 非颜色编码 |
| --- | --- | --- | --- | --- |
| airGood | `#72B98A` | `#2F7A50` | `#7BC6A0` | 类别文字「优 / Good」 |
| airModerate | `#F3B63E` | `#A86E0B` | `#FFC65C` | 类别文字「良 / Moderate」 |
| airSensitive | `#E79A56` | `#A95B2B` | `#F0A16A` | 类别文字 + 单环焦点 |
| airUnhealthy | `warning #FF7A59` | `#B73525` | `#FF806C` | 类别文字 + 双环焦点 |
| airSevere | `focus #E44C3B` | `#8E281F` | `#FF6557` | 完整类别 + 双线标记 |
| airUnknown | `secondaryText` | `secondaryText` | `secondaryText` | `—` +「暂不可用」 |

轨道只着色已到达区间，alpha `0.62–0.78`；不使用整块绿、黄、红背景。

### 4.5 AQI 状态

| 状态 | 首页 | 详情 | 规则 |
| --- | --- | --- | --- |
| Complete | 数值 + 类别 | 指数、类别、污染物、建议 | 正常 |
| Index only | 数值 + 类别 | 隐藏污染物 / 建议缺失项 | 不用「未知」填满页面 |
| Pollutant missing | 正常 | 「主要污染物 无」或省略细项 | 指数仍有效 |
| AQI request failed | `— 空气` | 「空气质量暂不可用 · 重试」 | 其他天气数据正常显示 |
| Cached | 正常 | 标注「缓存 · HH:mm」 | 首页不增加时间文字 |
| Preview / No Key | `32 优` 仅当明确为 fixture | 标注「预览数据，非实时」 | 禁止伪装成实时 QWeather |

AQI 失败不能让整个 WeatherSnapshot 进入全屏错误；它是可独立失败的数据域。

TalkBack 首页：

```text
空气质量指数 32，类别优。双击查看详情。
```

详情轨道：

```text
空气质量指数 32，使用中国空气质量指数，类别优，主要污染物无。
```

---

## 5. 天气预警

### 5.1 首页呈现

有一条或多条有效预警时，现有 TodayNote 切换为 Alert 模式。没有预警时完全不出现预警 UI。

普通模式：

```text
● TODAY
  阵雨 18:00 前后减弱                         >
```

预警模式：

```text
● ALERT / 预警
  暴雨橙色预警 · 有效至 18:00                 >
  另有 2 条                                   可选
```

规则：

- 只展示最高优先级的有效预警；
- 多条时增加 `另有 N 条 / N more`，不在首页轮播；
- 首页摘要优先使用官方预警标题 + 有效截止时间；
- 不把完整预警正文塞入首页；
- 不使用大面积红底、渐变红卡片或持续闪烁；
- 预警存在时，普通天气 TodayNote 摘要让位，但仍可在 WeatherDetailSheet 查看。

视觉参数：

| 项目 | 参数 |
| --- | --- |
| Leading signal | 7dp warning 实心点 + 1.5dp 外环 |
| Label | `预警 / ALERT`，10–11sp，warning |
| 标题 | 14–15sp Medium，最多 2 行 |
| 截止时间 | 与标题同行或第二行，secondary |
| 多条提示 | 11sp secondary |
| 整行点击高度 | ≥56dp |
| Divider | 上方 1px track |

严重度不只靠颜色：

| 严重度 | 图形 | 文字 |
| --- | --- | --- |
| Minor / Unknown | 单点 | 显示完整级别 |
| Moderate | 点 + 单环 | 显示完整级别 |
| Severe | 点 + 双环 | 显示完整级别 |
| Extreme | 点 + 双环 + 1px 左侧短线 | 显示完整级别，不闪烁 |

严重度排序由领域层统一定义，开发前确认 QWeather 枚举与排序。

### 5.2 预警详情 Sheet

```text
╭──────────────────────────────────╮
│             ━━━━━                │
│ 预警 · ALERT                     │
│                                  │
│ 暴雨橙色预警                       │
│ Severe · Active                  │
│ 上海市气象局 · 14:20 发布            │
│ 14:20 生效 — 18:00 结束             │
├──────────────────────────────────┤
│ 官方内容                           │
│ 预计未来三小时……                    │
│                                  │
│ 行动说明                           │
│ 请减少不必要的户外活动……             │
├──────────────────────────────────┤
│ 其他有效预警 · 2                    │
│ 雷电黄色预警                        │
│ 大风蓝色预警                        │
├──────────────────────────────────┤
│ ATTRIBUTIONS / 来源与归属           │
│ [metadata.attributions 第 1 条原文] │
│ [metadata.attributions 第 2 条原文] │
│                                  │
│ Weather service by QWeather ↗    │
╰──────────────────────────────────╯
```

信息层级：

1. 官方标题；
2. 严重度、状态；
3. 发布机构 `senderName / sender` 与发布时间；
4. 生效、结束时间；
5. 官方正文；
6. 官方行动说明 / instruction，有字段才显示；
7. 其他有效预警；
8. attribution 完整内容。

预警正文与行动说明应忠实呈现 API 内容，不进行模型生成、营销化改写或擅自合并。

### 5.3 多预警排序

排序建议：

```text
有效状态优先
→ 严重度 Extreme > Severe > Moderate > Minor > Unknown
→ urgency Immediate > Expected > Future > Unknown
→ 发布时间较新
```

首页只显示第一条；Sheet 中所有有效预警均可展开。取消、结束或 `endTime` 已过的预警不进入首页。

### 5.4 无预警与失败的区别

| 数据状态 | 首页 TodayNote | 详情 / 来源区域 |
| --- | --- | --- |
| 请求成功，alerts 为空 | 正常天气摘要 | 不显示预警区域 |
| 请求成功，有有效预警 | Alert 模式 | 可打开 AlertDetailSheet |
| 请求失败，无缓存 | 正常天气摘要 | 低干扰显示「预警状态暂不可用」 |
| 请求失败，有未过期缓存 | 显示缓存预警 +「待确认」 | 标注上次更新时间 |
| 缓存预警已过期 | 不显示预警 | 标注预警数据暂不可用 |
| Preview / No Key | 仅 fixture 明确配置时展示 | 标注「预览预警，非实时」 |

禁止把「请求失败」解释为「当前无预警」。

缓存预警的可用时限与刷新策略属于开发前必须确认项。设计建议：只在 `endTime` 未过且缓存年龄不超过 30 分钟时保留首页入口，并显示「待确认」。

### 5.5 attribution 强制规则

预警响应中的 `metadata.attributions`：

- 必须完整展示；
- 保持原顺序；
- 不翻译；
- 不改写；
- 不合并；
- 不省略；
- 不用省略号截断；
- 有 URL 时保持可点击；
- TalkBack 按原文宣读并声明为链接；
- 不仅放在“关于”页面，必须与预警数据位于同一个 AlertDetailSheet。

如果 attribution 内容较长，允许 Sheet 滚动，但不能折叠为默认不可见的二级弹窗。

---

## 6. now 补充字段与连续仪表网格

### 6.1 字段标签

| 字段 | 中文主标签 | English | 值格式 | 辅助说明 |
| --- | --- | --- | --- | --- |
| `pressure` | 气压 | Pressure | `1005 hPa` | 不换算单位 |
| `dew` | 露点 | Dew point | `24°` | 跟随 °C / °F 设置 |
| `precip` | 实时降水 | Precip now | `0.0 mm` | 本小时累计 / Current-hour total |
| `windSpeed` | 风速 | Wind speed | `15 km/h` | 合并进风仪表 |
| `cloud` | 云量 | Cloud cover | `75%` | 0–100% |

`precip` 与 24H 的降水概率是不同概念。UI 必须分别使用：

- `实时降水 / Precip now`：毫米；
- `降水概率 / Precip chance`：百分比。

### 6.2 网格顺序

使用 v0.9 的 2 列连续仪表，无卡片套卡片：

```text
┌────────────────┬────────────────┐
│ 体感            │ 湿度            │
│ 31°             │ 83%             │
├────────────────┼────────────────┤
│ 风              │ 能见度           │
│ 西南 · 2级       │ 22 km           │
│ 15 km/h         │                 │
├────────────────┼────────────────┤
│ 气压            │ 露点             │
│ 1005 hPa        │ 24°             │
├────────────────┼────────────────┤
│ 实时降水         │ 云量             │
│ 0.0 mm          │ 75%             │
│ 本小时累计       │                 │
├──────────────────────────────────┤
│ AIR QUALITY · AQI (CN)           │
│ 32 · 优 ……                       │
└──────────────────────────────────┘
```

风速并入「风」单元，避免产生第 9 个孤立单元。

规格：

| 项目 | 参数 |
| --- | --- |
| 网格列数 | 2 |
| 单元最小高度 | 64dp；风单元可 72dp |
| 单元内边距 | 水平 11–12dp，垂直 12dp |
| 分隔线 | 1px track |
| 标签 | 9–10sp / secondary / letterSpacing 1sp |
| 主值 | 17–18sp Medium / tabular |
| 辅助值 | 10–11sp secondary |
| 缺失值 | `—`，单元位置保留 |

部分字段缺失时保持网格稳定，避免每次刷新导致所有单元重新排列。

TalkBack 示例：

- `风，西南风 2 级，风速每小时 15 公里`
- `实时降水 0.0 毫米，本小时累计`
- `云量 75%`
- 缺失：`露点，数据暂不可用`

---

## 7. QWeather 署名

### 7.1 通用署名

所有展示 QWeather 天气数据的页面，底部显示：

```text
Weather service by QWeather ↗
```

建议继续沿用项目调研文档中的既定英文短语，最终法务文字与目标链接在开发前对照当前 QWeather 条款确认。

位置：

| 页面 | 位置 |
| --- | --- |
| 首页 | TodayNote 下方页脚，不作为独立模块 |
| WeatherDetailSheet | 全部图表之后、底部安全区之前 |
| AlertDetailSheet | 完整 attributions 之后 |
| CityPickerSheet | 远程结果列表底部，文案可为 `Location data by QWeather ↗` |

规格：

| 项目 | 参数 |
| --- | --- |
| 可见文字 | 10–11sp |
| 点击目标 | 高度 ≥48dp |
| 图标 | 外链箭头 12dp |
| 对齐 | 左对齐，与页面 24dp 内容边距一致 |
| Focus 色 | `#B7B5AF` |
| Paper 色 | `#5A5751` |
| Atmosphere 色 | `#A8B7BE` |
| TalkBack | 「Weather service by QWeather，链接」 |

小字号署名不能直接使用对比不足的 `secondaryText alpha .56`；建议增加 `sourceText` 语义令牌。

### 7.2 Preview / 无 Key

如果页面展示固定 fixture 而非实时 QWeather：

```text
Preview data · Not live
预览数据 · 非实时
```

此时不要用 QWeather 署名暗示数据来自实时接口。若 fixture 明确源自 QWeather 示例响应，是否仍需署名由条款确认。

### 7.3 响应级 attribution

- AQI 和预警若返回 `metadata.attributions`，在对应详情区域完整呈现；
- 通用 QWeather 品牌署名不能替代响应级 attribution；
- 响应级 attribution 也不能替代通用品牌署名，除非当前条款明确允许；
- attribution URL 应通过系统浏览器或安全 Custom Tab 打开；
- URL 无效时仍显示完整原文，但禁用链接并保留可复制能力。

---

## 8. 独立失败与组合状态

天气、AQI、预警、Geo 搜索必须能够独立失败。

| Weather | AQI | Alert | 首页 |
| --- | --- | --- | --- |
| 成功 | 成功 | 成功无预警 | 正常首页 + AQI + 普通 TodayNote |
| 成功 | 成功 | 成功有预警 | 正常首页 + AQI + Alert TodayNote |
| 成功 | 失败 | 成功 | 空气 `—`；其余正常 |
| 成功 | 成功 | 失败 | AQI 正常；普通 TodayNote；详情提示预警状态不可用 |
| 成功 | 失败 | 失败 | 天气仍可用；AQI `—`；不宣称无预警 |
| 失败 | 任意 | 任意 | 沿用现有天气全屏错误 / 缓存策略 |

刷新时：

- 首页天气成功后可先显示，不等待 AQI 与预警；
- AQI / 预警晚到时只更新对应区域；
- 数据到达不触发整页 Hero 入场动画；
- AQI 值变化可用 `180ms` 数字交叉淡化；
- 预警从无到有可用一次 `220ms` TodayNote 淡入；
- 减少动态效果时全部直接更新。

---

## 9. 组件交付表

| 组件 | 归属 | 输入状态 | 输出事件 | 优先级 |
| --- | --- | --- | --- | --- |
| `GeoSearchField` | CityPickerSheet | query、loading、error、preview | queryChange、clear、search | P0 |
| `GeoSearchResults` | CityPickerSheet | results、selectedId、favorites | select、toggleFavorite、retry | P0 |
| `GeoLocationRow` | CityPickerSheet | city、行政区、收藏态 | select、favorite | P0 |
| `QWeatherAttribution` | Shared | label、url、enabled | openLink | P0 |
| `AirMetricItem` | MetricRail | aqiDisplay、category、availability | openDetails | P0 |
| `AirQualityInstrument` | Detail grid | index、pollutant、health、source | expandAdvice、openSource | P0 |
| `NowMetricGrid` | WeatherDetailSheet | now fields + per-field availability | 无或 metric explain | P0 |
| `TodaySignal` | Home | normal / alert / staleAlert | openWeather / openAlert | P0 |
| `AlertDetailSheet` | Overlay | alerts、attributions、freshness | dismiss、openLink | P0 |
| `InlineDataStatus` | Shared | loading、error、cached、preview | retry | P1 |

开发实现可以沿用现有命名，但状态边界与行为不能合并成一个布尔值。

建议状态类型：

```text
AsyncData<T>
├─ Idle
├─ Loading(previous?)
├─ Success(data, fetchedAt, cached)
└─ Error(kind, previous?)

AlertAvailability
├─ NoAlert
├─ Active(alerts, fetchedAt, cached)
├─ Unavailable
└─ Preview(alerts)
```

`NoAlert` 必须只由成功响应的空有效预警列表产生。

---

## 10. 动效与减少动态效果

| 元素 | 默认 | 减少动态效果 |
| --- | --- | --- |
| Geo 结果更新 | 120ms alpha 交叉淡化 | 直接替换 |
| Geo loading | 旋转进度，延迟 150ms 出现 | 静态进度图标 + progress semantics |
| 收藏 | 120ms 图标填充 + 轻触觉 | 直接切换 + 轻触觉 |
| AQI 数值更新 | 180ms 数字淡化 | 直接更新 |
| AQI 等级轨道 | 240ms 焦点移动 | 静态 |
| Alert TodayNote 出现 | 220ms alpha | 直接显示 |
| Alert signal | 静态点 / 环 | 静态，不脉冲 |
| Sheet | 现有底部 Sheet 转场 | 系统缩短或 120ms fade |

禁止 shimmer、常驻 AQI 呼吸、预警闪烁和循环红色脉冲。

---

## 11. TalkBack 与可访问性

### 11.1 Geo

- 搜索框 role 为 text field，label 与 placeholder 分离；
- 加载使用 progress semantics；
- 结果返回后通过 polite live region 播报数量；
- 结果行与收藏按钮分离语义，避免一次点击同时选择和收藏；
- 同名城市读出完整行政区；
- 错误与空结果使用不同语义。

示例：

```text
上海，上海市，中国，当前城市，未收藏。
收藏上海，开关，关闭。
```

### 11.2 AQI

- 完整读出指数值、标准、类别；
- 颜色轨道标记为 decorative，避免重复朗读；
- 建议折叠时，TalkBack 仍可访问完整文本；
- AQI 不可用时读出「空气质量数据暂不可用」，不只读 `—`。

### 11.3 预警

- 首页读出预警标题、严重度、有效截止时间和「查看官方详情」；
- 预警详情标题使用 heading；
- 发布机构、时间、正文、行动说明分为独立语义段；
- attribution 原文按顺序可聚焦，链接提供 role；
- 严重度不得只用 warning 色表达。

### 11.4 字体与触控

- 所有操作触控区 ≥48dp；
- 正文支持至少 1.3× 字体缩放；
- AQI 建议和预警正文允许自然增高，不固定高度；
- 首页 Alert 标题在 1.3× 下最多 2 行，超出以可访问的安全截断处理，并在详情完整显示；
- attribution 不截断。

---

## 12. 验收尺寸与优先级

### P0 · 数据与合规

- [ ] 首页信息架构顺序不变；
- [ ] AQI 替换空气假数据，不增加首页模块；
- [ ] 预警只在成功返回有效预警时出现；
- [ ] 请求失败不显示「无预警」；
- [ ] `metadata.attributions` 完整、原序、不可改写、可点击；
- [ ] 通用 QWeather 署名在首页与天气详情清晰可读；
- [ ] Preview 明确标注非实时；
- [ ] 气压、露点、实时降水、风速、云量不进入首页；
- [ ] 不实现 AQI 5d、分钟降水、指数、月相。

### P1 · 交互与布局

- [ ] Geo debounce 为 350ms，范围符合 300–400ms；
- [ ] 搜索框高 48dp；
- [ ] 结果行高 ≥60dp；
- [ ] 收藏按钮点击区 48×48dp；
- [ ] CityPicker 键盘弹起后搜索框不被遮挡；
- [ ] 同名城市至少显示一级行政区 + 国家；
- [ ] AQI 轨道、预警严重度均有文字编码；
- [ ] now 连续仪表保持 2 列稳定布局；
- [ ] 风速合并进风仪表，不产生孤立单元；
- [ ] 无卡片套卡片。

### P2 · 视觉与体验

- [ ] Focus / Paper / Atmosphere 三主题均验证；
- [ ] 中文、英文、最长行政区和最长预警标题均验证；
- [ ] 1.0× / 1.3× 字体验证；
- [ ] TalkBack 顺序验证；
- [ ] 系统移除动画后无 shimmer、脉冲或持续动效；
- [ ] 离线、429、无 Key、AQI 部分失败、预警部分失败均有截图。

### 关键视觉尺寸

| 元素 | 尺寸 |
| --- | --- |
| CityPicker 最大高度 | 可用高度 88% |
| 搜索框 | 48dp |
| 城市结果行 | 60dp min |
| 收藏触控区 | 48×48dp |
| 首页 AQI 指标触控区 | 48dp min |
| TodaySignal | 56dp min |
| Alert leading dot | 7dp |
| 普通仪表单元 | 64dp min |
| AQI 跨列仪表 | 132dp min，内容驱动可增高 |
| Attribution 触控高度 | 48dp min |
| Sheet 水平边距 | 24dp |

---

## 13. 明确不做

本批不包含：

- AQI 5 天预报；
- 分钟级降水；
- 生活指数；
- 月相；
- AQI 地图；
- 预警地图；
- 后台推送与系统通知；
- 城市搜索独立首页或新主导航；
- 批量下载 GeoAPI 城市库；
- 自动收藏搜索结果；
- 对官方预警正文做 AI 摘要；
- 新增常驻预警大卡片；
- 新增首页气压、露点、风速、云量或实时降水指标。

---

## 14. 开发前必须确认

以下项目未确认前，不应直接进入 UI 实现：

1. **接口版本**：GeoAPI 使用 `/geo/v2/city/lookup`；AQI 与预警使用当前 v1 contract；确认专属 API Host、鉴权方式和实际响应样例。
2. **AQI 主指数选择**：响应含多个 `indexes` 时，如何识别当地首选指数；详情必须展示指数标准。
3. **AQI 类别映射**：使用 `level / category` 映射主题令牌，不按固定中国阈值重新计算全球数据。
4. **预警排序**：确认 QWeather severity、urgency、status 枚举及排序；取消和更新类型如何处理。
5. **预警缓存**：确认网络失败时缓存预警的最大年龄；是否采用本文建议的 30 分钟且未过 `endTime`。
6. **attribution contract**：拿到 AQI 与预警真实样例，确认 `metadata.attributions` 的字段、顺序、URL 和展示义务。
7. **通用署名文字与链接**：确认最终使用 `Weather service by QWeather`、QWeather Logo 或条款指定格式，以及目标 URL。
8. **Geo 收藏上限**：建议个人应用收藏 20 个、最近使用 10 个；确认 DataStore / JSON 方案和去重规则。
9. **首页空气槽位顺序**：以真实分支为准确认「空气」当前是第 4 项还是可横滑列表中的固定项；只替换值，不扩容首页。
10. **部分失败模型**：Weather、AQI、Alert 必须独立状态；确认刷新、缓存与重试职责，不把它们绑进单一 `WeatherSnapshot` 成败。
11. **单位**：露点跟随温度单位；风速首批是否固定 km/h；实时降水固定 mm。
12. **Preview fixture**：预览 AQI 与预警必须显式标注非实时，不得继续使用看似真实但无来源标识的假数据。

---

## 15. QWeather 官方参考

- GeoAPI City Lookup：<https://dev.qweather.com/docs/api/geoapi/city-lookup/>
- Real-time Air Quality：<https://dev.qweather.com/docs/api/air-quality/air-current/>
- Weather Alert：<https://dev.qweather.com/docs/api/warning/weather-alert/>
- Weather Now：<https://dev.qweather.com/docs/api/weather/weather-now/>
- Attribution：<https://dev.qweather.com/docs/terms/attribution/>
- API Host：<https://dev.qweather.com/docs/configuration/api-host/>
- Authentication：<https://dev.qweather.com/docs/configuration/authentication/>

> 接口字段与署名条款可能更新。开发联调时应以当前专属 Host 返回的真实响应和当期 QWeather 条款为准。
