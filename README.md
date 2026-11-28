<div align="center">

# 导了吗 (Daolema)

**安静记录，温柔自律。完全离线、本地加密的个人习惯追踪与戒色辅助 Android 应用。**

[![Release](https://img.shields.io/github/v/release/pangzhongyu666/daolema?style=flat-square&color=4c9a7b)](https://github.com/pangzhongyu666/daolema/releases)
[![Build Release](https://img.shields.io/github/actions/workflow/status/pangzhongyu666/daolema/release.yml?style=flat-square&label=Release%20CI)](https://github.com/pangzhongyu666/daolema/actions/workflows/release.yml)
[![Platform](https://img.shields.io/badge/Android-8.0%2B%20(API%2026%2B)-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![License](https://img.shields.io/github/license/pangzhongyu666/daolema?style=flat-square)](./LICENSE)

[界面预览](#-界面预览) · [下载安装](#-下载安装) · [核心功能](#-核心功能) · [隐私与安全](#-隐私与安全) · [本地构建](#-本地开发与构建) · [自动发布](#-自动打包与发布)

</div>

---

## ✨ 简介

**导了吗** 是一款面向 Android 平台的习惯记录与自律管理应用，使用 **Kotlin + Jetpack Compose + Material 3** 构建。应用坚持 **零网络权限、纯本地 SQLCipher 加密存储**，帮助你以温和、克制的方式记录日常、观察规律、发起阶段性挑战并逐步建立稳定节奏。

## 📸 界面预览

<table>
  <tr>
    <td align="center"><b>首页概览</b></td>
    <td align="center"><b>戒色挑战</b></td>
    <td align="center"><b>统计与情绪分布</b></td>
  </tr>
  <tr>
    <td align="center"><img src="./docs/screenshots/01_home.png" width="240" alt="首页概览" /></td>
    <td align="center"><img src="./docs/screenshots/02_challenge.png" width="240" alt="戒色挑战" /></td>
    <td align="center"><img src="./docs/screenshots/03_stats_overview.png" width="240" alt="统计概览" /></td>
  </tr>
  <tr>
    <td align="center"><b>日历视图</b></td>
    <td align="center"><b>成就系统（31 项）</b></td>
    <td align="center"><b>隐私安全与设置</b></td>
  </tr>
  <tr>
    <td align="center"><img src="./docs/screenshots/04_stats_calendar.png" width="240" alt="日历视图" /></td>
    <td align="center"><img src="./docs/screenshots/05_achievements.png" width="240" alt="成就系统" /></td>
    <td align="center"><img src="./docs/screenshots/06_settings.png" width="240" alt="隐私安全与设置" /></td>
  </tr>
</table>

## 🧩 核心功能

### 1. 首页概览与快速记录
- **贤者模式计时器**：实时展示当前连续天数、距上次记录时长及进行中挑战进度。
- **一键快速记录 / 详细记录**：支持快速打卡，也支持补录时间、时长、心情（1–5 级）、场景标签与文字备注。
- **实时风险提示**：基于历史时段分布与周末效应，在高风险时段给出温和提醒。
- **正向反馈机制**：解锁成就时的庆祝动效与弹窗，以及破戒后的情绪安抚与恢复引导。

### 2. 戒色挑战系统
- 支持 **3 / 7 / 14 / 30 / 60 / 90 / 100 / 365 / 999 天** 预设目标及自定义天数。
- 实时展示完成进度、已坚持天数、剩余天数，支持达成领奖、放弃确认与历史挑战回顾。

### 3. 数据统计与智能洞察
- **概览卡片与情绪分布**：总记录次数、平均情绪、平均间隔、挑战成功率及情绪占比可视化。
- **日历视图**：按月标记记录日期，点击日期查看当日详情或补记。
- **趋势图表**：支持按日、月、年维度观察长期变化趋势。
- **洞察引擎（InsightEngine）**：自动分析活跃时段、周末效应、月度对比与规律性评分。

### 4. 31 项成就系统
涵盖 **连续天数、累计里程碑、活跃时段、单次时长、趣味频率、场景情绪/写作、挑战完成** 等维度（如「初入定境」「心如止水」「浴室哲学家」「全天候玩家」「挑战大师」等），在统计页可查看已解锁与待解锁成就。

### 5. 历史记录管理
- 支持按备注关键词搜索、按心情等级与时间范围筛选、按时间正序/倒序排列。
- 支持查看每条记录的完整时长、心情、标签与备注，并可确认删除。

### 6. 主题与个性化
- 内置 **浅色（宣纸暖白）**、**深色（松烟墨）** 与 **跟随系统** 三种外观模式。
- 统一的流畅动效与微交互体验，支持自定义个人昵称。

## 🔒 隐私与安全

- **无网络上传**：应用不申请网络权限，所有数据仅保存在用户本地设备，无任何埋点或第三方统计。
- **数据库加密**：使用 **SQLCipher** 对 Room 本地数据库进行全库加密，密钥通过 Android Keystore / `EncryptedSharedPreferences` 安全管理。
- **应用锁保护**：支持 4–6 位 PIN 码锁定、自定义后台自动锁定超时（立即 / 30 秒 / 1 分钟 / 5 分钟），以及 **指纹 / 人脸生物识别** 快速解锁。
- **数据自主掌控**：支持随时导出为 **JSON 完整备份**（含记录、挑战与成就，可跨设备导入恢复）或 **CSV 表格**，也支持一键清空本地数据。

## 📦 下载安装

前往 [GitHub Releases](https://github.com/pangzhongyu666/daolema/releases) 页面下载最新版本的签名 APK（`daolema-vX.Y.Z-release.apk`），在 Android 8.0（API 26）及以上设备安装即可使用。

> 每次把 `app/build.gradle.kts` 里的 `versionName` / `versionCode` 改完并推送 `main`，GitHub Actions 会自动打 tag（`v<versionName>`）、编译、签名并发布对应的 Release 安装包及 SHA-256 校验文件。

## 🛠️ 技术栈与架构

| 类别 | 技术选型 |
|------|----------|
| 开发语言 | Kotlin 2.0 |
| UI 框架 | Jetpack Compose + Material Design 3 |
| 架构模式 | Clean Architecture + MVVM + StateFlow |
| 依赖注入 | Hilt + KSP |
| 本地存储 | Room + SQLCipher + Jetpack DataStore |
| 安全隐私 | AndroidX Security Crypto + BiometricPrompt |
| 后台与组件 | WorkManager + Jetpack Glance |
| 构建工具 | Gradle 8.13 (Kotlin DSL + Version Catalog) |

<details>
<summary>📂 目录结构概览</summary>

```text
app/src/main/java/com/daolema/app/
├── data/
│   ├── db/            # Room 数据库、DAO 与 Entity（SQLCipher 加密）
│   ├── export/        # JSON / CSV 导出与导入
│   ├── preferences/   # DataStore 偏好设置
│   └── repository/    # 数据仓库层
├── di/                # Hilt 依赖注入模块
├── domain/
│   ├── engine/        # AchievementEngine / RiskEngine / InsightEngine
│   ├── model/         # 领域模型与 31 项成就定义
│   └── usecase/       # 业务用例
├── security/          # KeyManager / AutoLockManager / BiometricHelper
└── ui/
    ├── challenge/     # 挑战页
    ├── components/    # 通用 UI 组件
    ├── history/       # 历史记录页
    ├── home/          # 首页与记录表单
    ├── lock/          # 应用锁界面
    ├── navigation/    # 导航图与底部导航栏
    ├── settings/      # 设置页
    ├── stats/         # 统计页（概览 / 日历 / 趋势 / 成就）
    └── theme/         # 宣纸暖白 / 松烟墨主题与动效规范
```

</details>

## 💻 本地开发与构建

### 环境要求
- Android Studio Ladybug / Meerkat 或更高版本
- JDK 21（Gradle Daemon 工具链要求，编译目标为 Java 17）
- Android SDK 36（`minSdk = 26`，`targetSdk = 34`）

### 克隆与运行

```bash
git clone https://github.com/pangzhongyu666/daolema.git
cd daolema

# 构建 Debug APK
./gradlew assembleDebug

# 运行单元测试
./gradlew testDebugUnitTest
```

### 本地签名 Release 构建

在项目根目录创建 `keystore.properties`（已被 `.gitignore` 忽略，请勿提交到仓库）：

```properties
storeFile=keystore/daolema-release.jks
storePassword=你的keystore密码
keyAlias=你的key别名
keyPassword=你的key密码
```

然后执行：

```bash
./gradlew assembleRelease
```

产物位于 `app/build/outputs/apk/release/`。

## 🚀 自动打包与发布

仓库已配置 GitHub Actions 工作流 [`.github/workflows/release.yml`](./.github/workflows/release.yml)。**改完版本号推到 `main` 就自动打包发布，无需手动打 tag。**

| 触发方式 | 行为 |
| --- | --- |
| 推送 `main` | 读取 `app/build.gradle.kts` 的 `versionName`，tag 记为 `v<versionName>`；远端没有该 tag → 编译签名 APK 并发布 Release；tag 已存在（版本号没变）→ 直接跳过，不重复打包 |
| 推送 `v*` 标签 | 直接打包发布，覆盖同名 Release |
| Actions → Build & Release APK → Run workflow | 手动补发：可覆盖 tag 名、勾选 `force` 强制重发、勾选 `prerelease` 标记预发布 |

升级版本并发布（一条命令）：

```powershell
./scripts/bump-version.ps1 2.2.0 -Push
```

脚本会改 `versionName`、把 `versionCode` +1，并提交推送到 `main`；推送瞬间自动触发 Release 打包。

等价的纯手工流程：

```bash
# 1. 改 app/build.gradle.kts：versionName -> 2.2.0，versionCode +1
git add app/build.gradle.kts
git commit -m "chore: bump version to 2.2.0"
git push origin main      # 自动打 tag v2.2.0 并发布 Release，无需再 push tag

# 需要手动补 tag（例如重发旧版本、预发布）时：
git tag v2.2.0-beta1
git push origin v2.2.0-beta1
```

每次发布的产物与说明：

- `daolema-vX.Y.Z-release.apk`（已签名）+ 同名 `.sha256`
- Release 说明自动带上 `versionName` / `versionCode` / APK 大小 / SHA-256 / 自上个 tag 以来的提交列表
- `versionCode` 未递增、tag 与 `versionName` 不一致时，工作流会在日志里给出 `::warning::` 提示

> 若 Fork 本仓库并希望启用正式签名打包，请在仓库 **Settings → Secrets and variables → Actions** 中配置以下 4 个 Secrets：
> `RELEASE_KEYSTORE_BASE64`、`RELEASE_KEYSTORE_PASSWORD`、`RELEASE_KEY_ALIAS`、`RELEASE_KEY_PASSWORD`。
> 未配置上述 Secrets 时，工作流将回退生成未签名 Release APK 并注明提示。

## 🤝 参与贡献

欢迎提交 Issue 反馈问题或提出新想法，也欢迎直接发起 Pull Request：

1. Fork 本仓库
2. 创建特性分支（`git checkout -b feat/your-feature`）
3. 提交更改（`git commit -m "feat: add your feature"`）
4. 推送分支并提交 Pull Request

## 📄 开源协议

本项目基于 [MIT License](./LICENSE) 开源。
