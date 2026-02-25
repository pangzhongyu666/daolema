# 导了吗 - 项目功能文档

## 📱 应用概述

**导了吗** 是一款帮助用户追踪和管理个人习惯（戒色）的 Android 应用。采用 Jetpack Compose 构建现代化 UI，使用 MVVM 架构和 Hilt 依赖注入。

---

## 🗂️ 项目架构

```
app/src/main/java/com/daolema/app/
├── data/                    # 数据层
│   ├── db/                  # Room 数据库
│   │   ├── dao/             # 数据访问对象
│   │   └── entity/          # 数据实体
│   ├── export/              # 数据导出
│   ├── preferences/         # 偏好设置
│   └── repository/          # 数据仓库
├── di/                      # 依赖注入模块
├── domain/                  # 业务逻辑层
│   ├── engine/              # 核心引擎
│   ├── model/               # 领域模型
│   └── usecase/             # 用例
├── security/                # 安全模块
└── ui/                      # UI 层
    ├── challenge/           # 挑战页面
    ├── components/          # 通用组件
    ├── history/             # 历史记录页面
    ├── home/                # 首页
    ├── navigation/          # 导航
    ├── settings/            # 设置页面
    ├── stats/               # 统计页面
    └── theme/               # 主题样式
```

---

## 📄 页面功能详解

### 1. 首页 (HomeScreen)

**功能描述**：应用主页面，展示核心数据概览

| 组件 | 功能 |
|------|------|
| **StreakTimerCard** | 连续天数计时器，显示当前戒色天数、挑战进度 |
| **RiskBanner** | 风险提示横幅，基于历史数据预测高风险时段 |
| **RecordButton** | 快速记录按钮，打开详细记录表单 |
| **RecentRecordItem** | 最近记录列表（显示最近3条） |
| **AchievementUnlockDialog** | 成就解锁弹窗 |
| **RelapseRecoveryDialog** | 复发恢复鼓励弹窗 |
| **ConfettiAnimation** | 成就解锁庆祝动画 |

**数据展示**：
- 当前连续天数
- 今日/本周/本月记录次数
- 活跃挑战进度
- 风险预测提示

---

### 2. 挑战页 (ChallengeScreen)

**功能描述**：管理戒色挑战目标

| 功能 | 说明 |
|------|------|
| **创建挑战** | 预设目标：3/7/14/30/60/90/100/365/999天，支持自定义 |
| **进行中挑战** | 显示进度百分比、已坚持天数、剩余天数 |
| **完成挑战** | 达成目标后领取成就 |
| **放弃挑战** | 确认后放弃当前挑战 |
| **历史挑战** | 展示已完成/已放弃的挑战记录 |

**挑战状态**：
- `isActive`: 是否进行中
- `isCompleted`: 是否已完成
- `targetDays`: 目标天数
- `startTime` / `endTime`: 开始/结束时间

---

### 3. 统计页 (StatsScreen)

**功能描述**：数据分析与可视化，包含4个子标签页

#### 3.1 概览 (OVERVIEW)
| 组件 | 功能 |
|------|------|
| **StatsOverviewCards** | 统计概览卡片（总次数、平均情绪、平均间隔天数、挑战成功率） |
| **MoodDistributionSection** | 心情分布图（饼图展示1-5级情绪占比） |

#### 3.2 日历 (CALENDAR)
| 功能 | 说明 |
|------|------|
| **CalendarView** | 日历视图，标记有记录的日期 |
| **日期选择** | 点击日期查看当日记录 |
| **添加记录** | 为选中日期补记记录 |

#### 3.3 趋势 (TREND)
| 功能 | 说明 |
|------|------|
| **TrendChartView** | 趋势图表 |
| **日视图** | 按月查看每日数据 |
| **月视图** | 按年查看每月数据 |
| **年视图** | 查看年度数据 |

#### 3.4 成就 (ACHIEVEMENTS)
| 功能 | 说明 |
|------|------|
| **AchievementsList** | 成就列表，显示已解锁/未解锁成就 |

---

### 4. 历史记录页 (HistoryScreen)

**功能描述**：查看和管理所有记录

| 功能 | 说明 |
|------|------|
| **搜索** | 按笔记内容搜索记录 |
| **筛选** | 按心情、时间范围筛选 |
| **排序** | 最新优先/最早优先 |
| **记录卡片** | 显示日期、时长、心情、笔记、标签 |
| **删除记录** | 确认后删除单条记录 |

**筛选选项**：
- 心情等级：1-5级（非常不满意 → 非常满意）
- 时间范围：开始日期 - 结束日期
- 排序方式：最新优先/最早优先

---

### 5. 设置页 (SettingsScreen)

**功能描述**：应用个性化配置

| 分类 | 功能 | 说明 |
|------|------|------|
| **外观** | 主题切换 | 始终深色/始终浅色/跟随系统 |
| **数据管理** | 导出数据 | 导出为 JSON 文件备份 |
| | 导入数据 | 从文件恢复数据 |
| | 清除数据 | 删除所有本地数据 |
| **关于** | 版本信息 | v1.0.0 |

---

## 🎮 成就系统

### 成就类型

| 类型 | 成就名称 | 解锁条件 |
|------|----------|----------|
| **连续天数** | 初入定境 | 连续 3 天 |
| | 渐入佳境 | 连续 7 天 |
| | 心如止水 | 连续 30 天 |
| | 超凡入圣 | 连续 90 天 |
| | 天人合一 | 连续 365 天 |
| **累计记录** | 记录达人 | 累计 10 次 |
| | 数据控 | 累计 50 次 |
| | 百次记录 | 累计 100 次 |
| **时段成就** | 夜猫子 | 0:00-4:00 |
| | 晨间运动 | 5:00-9:00 |
| | 下午茶时光 | 14:00-17:00 |
| | 晚间放松 | 18:00-23:00 |
| **时长成就** | 速通玩家 | 单次 < 5 分钟 |
| | 马拉松 | 单次 > 30 分钟 |
| **活动成就** | 每日必修 | 连续 3 天有记录 |
| | 周末战士 | 周末有记录 |
| | 月度冠军 | 单月超过 10 次 |
| **挑战成就** | 挑战赢家 | 完成 1 次挑战 |
| | 挑战大师 | 完成 5 次挑战 |

---

## 🧠 智能引擎

### 1. 成就引擎 (AchievementEngine)
- 检查连续天数成就
- 检查累计记录成就
- 检查时段/时长成就
- 检查挑战完成成就

### 2. 风险预测引擎 (RiskEngine)
- 分析历史时段分布
- 预测当前时段风险等级（低/中/高）
- 计算周末倍数因子
- 实时风险提醒

### 3. 洞察引擎 (InsightEngine)
- 活跃时段分析
- 周末效应分析
- 月度趋势对比
- 规律性评分（0-100）
- 平均情绪统计
- 里程碑提醒

---

## 📊 数据模型

### Record (记录)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键 |
| timestamp | Long | 时间戳 |
| duration | Int? | 时长（分钟） |
| mood | Int? | 心情（1-5） |
| note | String? | 笔记 |
| tags | String? | 标签（逗号分隔） |
| isRelapse | Boolean | 是否复发 |
| createdAt | Long | 创建时间 |

### Challenge (挑战)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键 |
| targetDays | Int | 目标天数 |
| startTime | Long | 开始时间 |
| endTime | Long? | 结束时间 |
| isActive | Boolean | 是否进行中 |
| isCompleted | Boolean | 是否完成 |
| note | String? | 备注 |

### Achievement (成就)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | String | 成就ID |
| unlockedAt | Long | 解锁时间 |
| notified | Boolean | 是否已通知 |

---

## 🎨 技术栈

| 技术 | 用途 |
|------|------|
| **Kotlin** | 开发语言 |
| **Jetpack Compose** | UI 框架 |
| **Material Design 3** | 设计系统 |
| **Hilt** | 依赖注入 |
| **Room** | 本地数据库 |
| **MVVM** | 架构模式 |
| **StateFlow** | 状态管理 |

---

## 📁 主要文件索引

### 页面文件
| 文件 | 说明 |
|------|------|
| [HomeScreen.kt](app/src/main/java/com/daolema/app/ui/home/HomeScreen.kt) | 首页 |
| [ChallengeScreen.kt](app/src/main/java/com/daolema/app/ui/challenge/ChallengeScreen.kt) | 挑战页 |
| [StatsScreen.kt](app/src/main/java/com/daolema/app/ui/stats/StatsScreen.kt) | 统计页 |
| [HistoryScreen.kt](app/src/main/java/com/daolema/app/ui/history/HistoryScreen.kt) | 历史记录页 |
| [SettingsScreen.kt](app/src/main/java/com/daolema/app/ui/settings/SettingsScreen.kt) | 设置页 |

### 核心引擎
| 文件 | 说明 |
|------|------|
| [AchievementEngine.kt](app/src/main/java/com/daolema/app/domain/engine/AchievementEngine.kt) | 成就检测引擎 |
| [RiskEngine.kt](app/src/main/java/com/daolema/app/domain/engine/RiskEngine.kt) | 风险预测引擎 |
| [InsightEngine.kt](app/src/main/java/com/daolema/app/domain/engine/InsightEngine.kt) | 数据洞察引擎 |

### 数据实体
| 文件 | 说明 |
|------|------|
| [Record.kt](app/src/main/java/com/daolema/app/data/db/entity/Record.kt) | 记录实体 |
| [Challenge.kt](app/src/main/java/com/daolema/app/data/db/entity/Challenge.kt) | 挑战实体 |
| [Achievement.kt](app/src/main/java/com/daolema/app/data/db/entity/Achievement.kt) | 成就实体 |

---

## ✅ 总结

**导了吗** 是一个功能完善的习惯追踪工具，主要特点包括：

1. **5个核心页面**：首页、挑战、统计、历史记录、设置
2. **20种成就**：涵盖连续天数、累计记录、时段、时长、活动、挑战等类型
3. **3大智能引擎**：成就检测、风险预测、数据洞察
4. **完整的数据管理**：支持导入/导出、筛选搜索、统计分析
5. **现代化技术栈**：Kotlin + Jetpack Compose + MVVM + Hilt + Room
