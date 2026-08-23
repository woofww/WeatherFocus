# WeatherFocus 重构纲要

## 产品定位

WeatherFocus 不做信息密度堆叠，而是一款“打开即理解今天”的个人天气应用。
首页优先回答三个问题：现在体感如何、接下来几小时怎么变化、今天有什么需要注意。

## 视觉方向

- 以天气和昼夜变化驱动背景色，但保持文字对比度和内容层级稳定。
- 使用大字号温度、紧凑指标卡和连续的小时预报，减少传统列表感。
- 采用 Material 3 作为交互与无障碍基线，建立独立的颜色、排版、间距和圆角令牌。
- 动效只表达刷新、天气变化和页面层级，不做装饰性长动画。
- 深色模式不是简单反色，而是使用低亮度、低饱和的夜间天气色板。

## 首批功能

1. 当前天气、体感温度、湿度、风、能见度和空气质量。
2. 24 小时趋势与 7 日预报。
3. 天气预警和降水时间提示。
4. 自动定位与手动城市搜索并存。
5. 多城市收藏、排序与快速切换。
6. 最近成功数据缓存，以及明确的离线/过期提示。
7. 摄氏/华氏、刷新策略、通知和主题设置。

后续再考虑桌面组件、天气通知和历史趋势，避免首版范围失控。

## 工程结构

采用单 Activity、Compose Navigation、单向数据流。业务代码按职责分层：

```text
app
  navigation / application wiring
core:model
  provider-independent domain models
core:designsystem
  theme, tokens, reusable UI components
core:network
  HTTP client and transport concerns
core:database
  Room database and entities
core:testing
  fixtures, fakes, coroutine test utilities
feature:weather
  home screen, weather state, use cases
feature:locations
  search, current location, saved cities
feature:settings
  preferences and notification controls
data:weather
  repository, API DTO mapping, caching policy
```

首个可运行版本先保留为较少模块；模块边界稳定后再物理拆分，避免为了“工程化”制造空壳模块。

## 状态和数据原则

- UI 只观察不可变 `UiState`，不直接访问 Retrofit、Room 或系统定位对象。
- Repository 负责协调远端数据、本地缓存和过期策略。
- 天气供应商 DTO 不进入 UI，先映射到与供应商无关的领域模型。
- Loading、Content、Refreshing、Offline、Empty 和 Error 都是显式状态。
- API Key 不提交到仓库；客户端 Key 必须配置服务端限制。

## 第一条垂直切片

先实现一条完整而小的闭环：静态示例数据 -> 新首页 -> 状态切换 -> ViewModel 测试。
随后接入真实天气服务和缓存。这样视觉、状态模型和组件可以在 API 选择前独立验证。
