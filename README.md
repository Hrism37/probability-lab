# Probability Lab · 概率实验室

一款**完全离线、无账号、无服务器**的 Android 概率实验与数学学习应用。通过随机转盘、骰子、扑克牌、随机数、赌桌模型和大数定律演示，直观理解随机事件、概率分布、数学期望与「为什么长期赌博会输」。

> 本应用仅用于概率实验与数学学习，不涉及真实资金，不提供任何形式的充值、提现或交易。
> 应用内的「模拟代币」和「运气值」都是教学用的实验变量，没有现实价值，也不能兑换。

---

## 下载

- **已签名 APK**：<https://github.com/Hrism37/probability-lab/releases/tag/v1.0.0>
  - `app-release.apk`：正式版（约 7 MB）
  - `app-debug.apk`：调试版（约 11 MB）
- 也可以从源码自行构建，见下文「构建」。

本次构建与测试记录见 [`docs/VERIFICATION.md`](docs/VERIFICATION.md)。

---

## 功能

### 四个主模块

| 模块 | 内容 |
| --- | --- |
| 首页 Dashboard | 应用介绍、四个实验入口、本地实验概览（累计次数、类型、最近记录） |
| 实验室 Lab | 随机转盘、骰子、扑克牌、随机数、概率赌桌五类实验 |
| 数据分析 Analytics | 实验总览、类型分布、理论 vs 实际、大数定律实验、概率知识库 |
| 设置 Settings | 深/浅/跟随系统、动画与图表选项、实验默认值、运气值默认值、数据导入导出、关于 |

### 概率实验

- **随机转盘**：2–12 个分区，可自定义标签与权重，支持等概率模式和加权模式；动画停止位置与统计结果严格一致。
- **骰子**：单骰/双骰，单次与批量（10/100/500/1000/自定义，最多 10,000 次）；显示点数分布、双骰点数和分布与 6×6 组合热力表。
- **扑克牌**：标准 52 张牌，不放回抽样；支持红色/黑色、四种花色、13 个点数的事件概率分析；可重建牌组。
- **随机数**：自定义区间、数量、是否允许重复；输出平均值、中位数、极值、标准差、极差和直方图。
- **概率赌桌**：轮盘、骰宝、龙虎斗、老虎机、幸运号码五种玩法，全部使用无价值模拟代币。展示真实/调整后胜率、赔率、期望值、庄家优势、所需运气值，并可进行长期模拟与 100 位虚拟玩家的破产率统计。

### 运气值（Luck Offset）

- 范围 **-100 ~ +100**，默认 **0**（不改变真实概率）。
- 只会把目标事件的胜率乘以 `1 + 0.10 × luck / 100`，即最多上下调 10%，并限制在 `0.0001 ~ 0.9999`。
- 这是一个**虚构的实验旋钮**，用于展示「概率假设稍作改变，期望值会怎样变化」，不代表现实中存在可操控的运气。
- 当运气值为 0 时，赌桌所有玩法的真实期望值均为负；长期重复会趋向该负期望。+100 可能让接近公平的单局期望短暂变正，但这只是人为扭曲概率的演示，并不改变真实赌博的数学结构。

### 大数定律实验

选择抛硬币、掷骰子、轮盘红色、抽红牌等场景，设置样本规模（10 ~ 200,000），观察实际频率随样本量增加的收敛曲线，并与理论概率比较。

### 概率知识库

概率、随机事件、样本空间、独立事件、条件概率、数学期望、大数定律、随机误差——每条包含简明解释、公式与示例。

---

## 截图

> 截图占位：将应用截图放到 `docs/screenshots/` 后替换下列链接。
> 构建与测试环境的模拟器截图尚未随源码提供。

| 首页 | 实验室 | 数据分析 | 设置 |
| --- | --- | --- | --- |
| _待补充_ `docs/screenshots/home.png` | _待补充_ `docs/screenshots/lab.png` | _待补充_ `docs/screenshots/analytics.png` | _待补充_ `docs/screenshots/settings.png` |

---

## 技术栈

- Kotlin 2.0.21
- Jetpack Compose（BOM 2024.10.01）+ Material 3
- Navigation Compose 2.8.4
- Room 2.6.1（KSP）
- DataStore Preferences 1.1.1
- Kotlin Coroutines 1.9.0
- 自绘 Canvas 图表（柱状图、折线图、圆环图、直方图、理论/实际对比图）
- Gson 2.11.0（仅用于本地导入导出）
- Gradle 8.11.1 / AGP 8.7.3 / JDK 17

> 图表全部由项目自绘，未引入闭源或来源不明的 SDK。

## 架构

```
app/src/main/java/com/probabilitylab/app/
├── core/                 # 设计系统、窗口尺寸、格式化、通用组件
│   ├── components/       # 卡片、按钮、输入、图表、背景
│   ├── design/           # 颜色、字体、主题、图标、尺寸
│   ├── util/             # 数字/百分比格式化
│   └── window/           # WindowSizeClass 适配
├── data/                 # Room、DataStore、仓库、导入导出
│   ├── local/            # 实体、DAO、数据库
│   ├── preferences/      # 用户偏好
│   ├── repository/       # 实验记录仓库
│   └── transfer/         # CSV/JSON 编解码与校验
├── domain/               # 纯 Java/Kotlin 概率引擎（可单元测试）
│   ├── engine/           # 随机源、加权选择、运气模型
│   ├── experiments/      # 转盘、骰子、扑克、随机数
│   ├── casino/           # 赌桌规则与长期模拟
│   ├── stats/            # 统计与直方图
│   ├── knowledge/        # 概率知识库
│   └── model/            # 实验类型
└── presentation/         # Compose 页面与 ViewModel（MVVM）
    ├── home/ lab/ wheel/ dice/ cards/ random/ casino/
    ├── analytics/ settings/
    ├── navigation/       # 路由与底部/侧边导航
    └── common/           # 通用 ViewModel 工厂、实验目录
```

## 构建环境

- Android Studio Ladybug（或更新版本）
- JDK 17
- Android SDK Platform 35、Build-Tools 35.0.0
- Gradle 8.11.1（仓库内含 wrapper）

### 构建 Debug APK

```bash
./gradlew :app:assembleDebug
# 输出：app/build/outputs/apk/debug/app-debug.apk
```

### 构建 Release APK

Release 构建默认需要 `keystore.properties`（已加入 `.gitignore`，不会提交）：

```properties
storeFile=release.keystore
storePassword=你的密码
keyAlias=probabilitylab
keyPassword=你的密码
```

创建密钥：

```bash
keytool -genkeypair -v -keystore release.keystore -alias probabilitylab \
  -keyalg RSA -keysize 2048 -validity 10000
```

然后：

```bash
./gradlew :app:assembleRelease
# 输出：app/build/outputs/apk/release/app-release.apk
```

没有 `keystore.properties` 时，Release 任务会跳过签名，生成未签名 APK。

### 单元测试

```bash
./gradlew :app:testDebugUnitTest
```

测试覆盖：加权随机、运气模型、转盘概率、骰子分布、扑克不放回抽样、随机数边界、统计摘要、赌桌期望值、CSV/JSON 导入导出校验、大数定律收敛。

## 手机与平板适配

- 使用 `BoxWithConstraints` + 纯函数窗口分级（<600dp COMPACT、<840dp MEDIUM、其余 EXPANDED），不针对机型写死。
- 手机：底部导航、单列布局。
- 平板/横屏：NavigationRail 或永久侧边导航。
- 实验页、设置页、数据分析页在宽屏下使用左右分栏/多列布局。
- 支持旋转、分屏与窗口尺寸变化；`MainActivity` 声明 `configChanges` 并在运行时重排。

## 隐私说明

- **不申请 INTERNET 权限**，无网络能力。
- 不接入广告 SDK、分析 SDK、支付 SDK。
- 不收集个人信息、设备标识或实验数据。
- 不需要账号、登录或注册。
- 所有实验记录与偏好仅保存在本机 Room / DataStore。
- 导出/导入使用系统文件选择器（Storage Access Framework），不申请存储权限；文件由用户自行选择保存位置。
- 不使用 WebView 加载远程页面。

详细说明见 [PRIVACY.md](PRIVACY.md)。

## 开源许可证

本项目使用 [MIT License](LICENSE)。

第三方依赖许可证见 [NOTICE.md](NOTICE.md)。

## 代码仓库

https://github.com/Hrism37/probability-lab

```bash
git clone https://github.com/Hrism37/probability-lab.git
```
