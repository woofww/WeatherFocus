# WeatherFocus 天气数据服务调研

调研日期：2026-08-22

## 结论

和风天气（QWeather）适合作为 WeatherFocus 面向中国用户的首选数据源，但应用层必须保持
供应商无关。原型期可以直接调用 REST API；正式发布前，认证建议改为服务端签发短期令牌或
由轻量代理转发，不能把长期 API Key 或 Ed25519 私钥作为“秘密”打包进 APK。

不建议直接依赖官方 Android JAR 作为核心数据层。REST + Retrofit 更符合当前工程架构，便于
测试、缓存、错误映射、替换供应商，也避免把业务模型绑定到 SDK 响应类型。

## 能力匹配

WeatherFocus 首版所需能力与接口：

| 产品能力 | 和风天气接口 | 备注 |
| --- | --- | --- |
| 当前天气 | `GET /v7/weather/now` | 温度、体感、湿度、风、能见度等 |
| 24 小时预报 | `GET /v7/weather/24h` | 可扩展至 72/168 小时 |
| 多日预报 | `GET /v7/weather/{days}` | 首版使用 7 日 |
| 城市搜索/反查 | `GET /geo/v2/city/lookup` | 支持模糊搜索和经纬度反查 |
| 分钟级降水 | `GET /v7/minutely/5m` | 中国地区，未来 2 小时、每 5 分钟 |
| 天气预警 | `GET /weatheralert/v1/current/{lat}/{lon}` | 官方全球灾害预警 |
| 实时空气质量 | `GET /airquality/v1/current/{lat}/{lon}` | 约 1×1 km 分辨率 |

接口使用账户专属 API Host；旧共享域名从 2026 年开始逐步停用。

## 认证方案

和风天气支持 JWT 和 API Key，官方优先推荐 JWT。JWT 使用 Ed25519，最长有效期 24 小时。
Android SDK 5.x 只支持 JWT，并要求在客户端提供私钥、Project ID 和 Credential ID。

需要明确：移动端 APK 无法可靠保守长期秘密。代码混淆、NDK 或 `local.properties` 只能降低
提取门槛，不能解决根本问题。

建议分两阶段：

1. 本地开发：API Key 只放在未提交的 `local.properties`，通过请求 Header 使用。
2. 发布版本：用 Cloudflare Worker、Serverless Function 或自有服务生成短期 JWT/转发请求，
   并实施速率限制、来源校验、配额告警和缓存。

数据层继续暴露 `WeatherRepository`，认证细节只存在于 QWeather data source 内部。

## 费用与容量

和风天气采用按请求、按月累计的阶梯计费。官方账单示例显示天气 API 每月前 50,000 次位于
免费档，超出部分示例单价为 ¥0.0007/次；不同服务（天气、预警、空气质量、GeoAPI）分别计费，
最终价格应以控制台计算器和当期价格页为准。

按一个活跃用户每天刷新 4 次、每次调用当前天气 + 小时 + 日预报 + 空气质量计算，约为
16 次请求/日，即约 480 次/月。缓存、合并刷新和按页面懒加载会显著降低请求量。

## 合规与产品约束

- 应用必须清晰展示 `Weather service by QWeather` 并链接至 QWeather。
- 天气预警还必须展示响应中 `refer.sources` 的全部内容，且不能修改。
- GeoAPI 数据不能被批量下载、缓存成离线地理索引或用于自建索引。
- 非 2xx 的无效请求过多可能触发限制，因此必须做参数校验、退避和错误分类。
- API Key 认证从 2027-01-01 起将受到每日请求量限制，长期方案不应依赖裸 API Key。

这意味着旧版随包附带完整城市数据库的方案不应再用 GeoAPI 数据重建。多城市收藏只保存用户
明确选择的少量 Location ID、名称和坐标；搜索结果采用短期内存缓存。

## 与 Open-Meteo 的对照

Open-Meteo 免费接口适合非商业原型，当前限制为 10,000 次/日、300,000 次/月，无 SLA；
免费层不允许商业使用，并要求数据署名。其优势是无需 Key、开放源码和全球模型丰富，劣势是
中国本地预警、城市体验和分钟降水不如和风天气贴合。

因此建议：

- 主要产品数据：QWeather。
- 自动化测试与无凭据演示：固定 fixture，不依赖线上服务。
- 暂不做运行时双供应商切换；保留领域模型边界即可。

## 其他免费或带免费额度的接口

| 服务 | 免费额度 | 商业使用 | 对 WeatherFocus 的判断 |
| --- | --- | --- | --- |
| WeatherAPI.com | 100,000 次/月 | 官方称支持商业和非商业；免费层要求署名 | 接口集中、含城市搜索和空气质量，最适合做和风的海外型备选 |
| OpenWeather | 基础免费层 60 次/分钟、1,000,000 次/月；One Call 前 1,000 次/日免费 | 需遵守其开放数据许可和署名要求 | 全球生态成熟，但 One Call 需订阅按量计划，注意防止意外超额 |
| Visual Crossing | 1,000 个 query records/日 | 免费层可商业使用，但需要署名 | 单一 Timeline 接口能一次返回当前、小时、日预报和预警，集成成本低 |
| Open-Meteo | 10,000 次/日、300,000 次/月 | 免费公共 API 不允许商业使用 | 最适合开发、测试和开源演示，不适合作为商业发布版的免费后端 |
| MET Norway | 无 API Key，不承诺固定免费额度，要求缓存、限流和可识别 User-Agent | CC BY 4.0，可按许可使用 | 真正开放、全球 9 日预报；中国本地服务和预警能力有限 |
| 彩云天气 | 当前价格页列出 1,000 次/日免费档；协议还写有认证后 10,000 次/6个月，需向平台确认 | 商业使用需遵守套餐与署名条款 | 中国分钟级降水很强，但免费档不含分钟降水、AQI 和预警，升级价格较高 |
| Meteosource | 400 次/日 | 免费/试用仅限非商业 | 可用于个人原型，不适合计划发布的版本 |

### 候选排序

1. **和风天气**：中国用户体验与功能覆盖最佳，免费档足以支撑早期测试。
2. **WeatherAPI.com**：免费额度清晰，单接口能力全面，适合快速原型或海外备选。
3. **Visual Crossing**：一次请求返回完整 Timeline，适合降低请求次数；需要注意 record 计费定义。
4. **Open-Meteo**：无 Key、开发方便，只用于开发/演示或购买商业计划后使用。
5. **MET Norway**：适合作为开放数据实验源，不作为中国天气产品主源。

不建议为了“免费”在运行时同时聚合多个供应商。不同来源的更新时间、天气代码、预警等级和
温度模型并不一致，会显著增加解释和测试成本。正确做法是用供应商无关领域模型保留替换能力，
但生产环境只选择一个主源。

## 接入顺序

1. 注册新版 QWeather 项目，获取专属 API Host。
2. 创建仅用于本地开发的 API Key，旧仓库中的 2017 Key 必须作废。
3. 先接城市搜索、当前天气、24 小时和 7 日预报。
4. 完成 Room 缓存和请求去重后，再接空气质量、分钟降水和预警。
5. 发布前部署认证代理，并补充署名、隐私说明、额度监控与错误退避。

## 官方资料

- https://dev.qweather.com/docs/start/
- https://dev.qweather.com/docs/configuration/authentication/
- https://dev.qweather.com/docs/configuration/api-host/
- https://dev.qweather.com/docs/api/weather/weather-now/
- https://dev.qweather.com/docs/api/weather/weather-hourly-forecast/
- https://dev.qweather.com/docs/api/geoapi/city-lookup/
- https://dev.qweather.com/docs/api/minutely/minutely-precipitation/
- https://dev.qweather.com/docs/api/air-quality/air-current/
- https://dev.qweather.com/docs/api/warning/weather-alert/
- https://dev.qweather.com/docs/terms/attribution/
- https://dev.qweather.com/docs/terms/restriction/
- https://dev.qweather.com/price/
- https://www.weatherapi.com/pricing.aspx
- https://openweathermap.org/price
- https://www.visualcrossing.com/weather-data-editions/
- https://open-meteo.com/en/pricing
- https://docs.api.met.no/doc/TermsOfService.html
- https://caiyunapp.com/api/pricing.html
