<div align="center">

# WeatherFocus

### 少一点解释，多一点感知。

极简天气 · 聚焦动效 · 中英双语 · Android 原生

</div>

![WeatherFocus icon family](docs/brand/weatherfocus-icons.svg)

> [!IMPORTANT]
> WeatherFocus 正在从早期 Android 项目重构为个人使用的现代天气应用。当前重构分支已经具备真实天气、当前位置启动、极简首页、精选城市切换、中英文、主题系统、天气动效和专属图表；GeoAPI 搜索、空气质量与离线能力仍在继续实现。

## 项目愿景

WeatherFocus 不试图把所有天气数据同时摆在首页。它希望用户打开应用后，用很短的时间理解三件事：现在是什么天气、接下来会怎样、是否需要采取行动。

首页尽量由数字、图形和空间关系表达信息。解释性内容在点按后出现，并在用户离开后安静退场。

## 设计预览

![WeatherFocus Focus、Paper 与 Atmosphere 主题设计板](docs/design/weatherfocus-theme-concepts.svg)

<div align="center">
  <img src="docs/screenshots/weatherfocus-focus-home.png" width="320" alt="WeatherFocus Focus Black 模拟器首页" />
  <p><sub>Focus Black · 模拟器真实天气界面</sub></p>
</div>

可交互概念原稿：

- [Minimal Focus 概念稿](docs/design/weatherfocus-minimal-concept.html)
- [早期视觉探索](docs/design/weatherfocus-concept.html)

概念稿用于记录设计推演，不代表最终实现；当前 Android 界面以 Compose 代码和 `DESIGN.md` 为准。

## 设计原则

| 原则 | 实践 |
| --- | --- |
| 一眼读懂 | 首屏突出地点、温度、天气状态与近期变化 |
| 少文字 | 标题和必要信息保留，解释性内容按需展开 |
| 聚焦而非堆叠 | 使用轨道、圆环和趋势表达，减少重复卡片 |
| 动效有含义 | 动画描述对焦、时间变化与天气变化，不做装饰性干扰 |
| 双语先行 | 中文与英文从组件、数据和布局层面同时设计 |
| 轻量优先 | 不内置庞大城市库，不为少量数据提前引入数据库 |
| 安静可靠 | 网络失败、离线缓存和减少动态效果都有明确降级 |

## 当前能力

- Jetpack Compose 原生界面；
- 和风天气实时天气、24 小时与 7 天预报；
- 启动时优先定位设备当前位置，失败或拒绝授权时回退上海；
- 点按地点切换国内及国外精选城市；
- 点按温度进入渐进式天气详情；
- 专属温度轨迹、降水脉冲与每日温区图；
- Focus、Paper、Atmosphere 三套语义主题；
- DataStore 持久化主题与七日日期显示设置；
- 简体中文与英文跟随系统切换；
- 当前位置经纬度与海拔展示：GPS/MSL 优先，气压计结果明确标记为估算；
- 日出、日落时间与 `SunOrbit` 太阳轨迹；
- 晴、夜晴、云、雨、雷、雪、雾、沙尘天气符号体系；
- 首页天气动效单次播放，点按图形可再次播放；
- 24 小时和 7 天预报使用静态极简天气图标；
- 七日预报可选显示星期下的对应日期；
- 深色启动窗口与 Android 12+ 无跳变启动过渡；
- API Key 本地配置且不提交 Git；
- 加载、错误、刷新与内容状态；
- 三套 Adaptive Launcher Icon：Focus、Solar、Mono；
- Launcher Icon 动态切换底层；
- ViewModel 单元测试与 Debug APK 构建。

## 快速开始

在仓库根目录的 `local.properties` 添加：

```properties
QWEATHER_API_HOST=your-host.qweatherapi.com
QWEATHER_API_KEY=your-api-key
```

构建与测试：

```powershell
./gradlew.bat :modernApp:testDebugUnitTest :modernApp:assembleDebug
```

API Key 只适合当前个人使用场景。公开分发前应改用 JWT 和安全的令牌签发方案。

## 工程结构

```text
WeatherFocus/
├── modernApp/                 # 当前现代 Android 应用
│   └── src/main/java/com/woof/weatherfocus/
│       ├── core/              # 领域模型与平台能力
│       ├── data/              # 天气数据与远程请求
│       ├── feature/           # 功能界面与状态
│       └── ui/                # 主题与共享视觉
├── docs/brand/                # 品牌与图标预览
├── docs/design/               # 主题设计板与交互概念稿
├── docs/screenshots/          # 模拟器验证截图
├── DESIGN.md                  # 产品、视觉与动效规范
├── MODERNIZATION.md           # 工程迁移记录
└── WEATHER_API_RESEARCH.md    # 天气服务调研
```

## 技术方向

| 领域 | 方案 |
| --- | --- |
| UI | Jetpack Compose + Material 3 基础能力 |
| 状态 | ViewModel + StateFlow |
| 天气 | QWeather REST API |
| 城市 | 前台设备定位 + 小型内置列表；后续接入 GeoAPI 搜索与轻量缓存 |
| 设置 | Preferences DataStore 1.2.1 |
| 国际化 | Android string resources + API `lang` 参数 |
| 动效 | Compose Animation + Canvas；天气动效仅首次/变化时播放，支持点按重播 |
| 图标 | Adaptive Icon、Monochrome Icon、Activity Alias |

## 路线图

### Milestone 1 · 建立新身份

- [x] 现代 Compose 工程骨架；
- [x] 真实天气数据接入；
- [x] WeatherFocus 图标家族；
- [x] 极简 Focus 首页落地；
- [x] Focus Motion 第一阶段；
- [x] 中英文资源与 QWeather `lang` 联动；
- [x] 三套语义主题与持久化；
- [x] 温度、降水与温区专属图表。

### Milestone 2 · 城市与日常使用

- [x] 定位与当前城市；
- [x] 单次前台定位、经纬度与海拔；
- [x] 日出日落、太阳轨迹与七日日期设置；
- [x] 小时/七日天气符号与首页单次天气动效；
- [ ] 国内区县与全球城市搜索；
- [x] 国内外重点城市种子列表；
- [ ] 收藏与最近访问；
- [ ] 轻量离线天气快照；
- [ ] 温度单位、语言和图标设置。

### Milestone 3 · 天气洞察

- [ ] 空气质量与官方预警；
- [ ] 分钟级降水；
- [ ] 桌面小组件；
- [ ] 真机性能、无障碍和耗电验证。

## 开发约定

- 不提交 API Key、私钥或本地配置；
- 不在 Compose 代码中写死面向用户的文字；
- 动效必须支持系统减少动态效果；
- 新增数据源时保持领域模型不依赖供应商 DTO；
- 提交前执行单元测试与 Debug 构建；
- 保持个人应用所需的轻量边界，避免无收益的依赖。

---

<div align="center">

**WeatherFocus 的目标不是显示更多天气，而是让重要的天气更快进入视线。**

</div>
