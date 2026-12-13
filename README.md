# 彩票数据

> 📦 安装包下载：[Releases](https://github.com/zhao815/Lottery/releases/latest)

一个自己用的安卓小工具：看历史开奖、看统计、抽一组号码。

**仅供娱乐。彩票每期开奖是独立随机事件，任何统计和选号都无法提高中奖概率，本应用不预测、不保证。**

## 功能

- **开奖**：六个彩种的历史开奖记录，彩色号码球展示，顶部下拉切换彩种
- **统计**：可选 50 / 100 / 150 期窗口，展示和值走势、热号、冷号、遗漏最久
- **选号**：四种方式（随机 / 热号 / 冷号 / 遗漏），后三种从真实统计结果里取候选池，再从中随机抽取
- **刷新**：联网拉取最新数据，失败时自动使用本地数据

## 支持的彩种

| 彩种 | 号码 | 备注 |
| --- | --- | --- |
| 双色球 | 6 红 + 1 蓝 | |
| 大乐透 | 前区 5 + 后区 2 | |
| 福彩3D | 3 位（0–9） | 各位独立，允许重复 |
| 排列3 | 3 位（0–9） | 各位独立，允许重复 |
| 排列5 | 5 位（0–9） | 各位独立，允许重复 |
| 快乐8 | 20 个（1–80） | |

## 数据来源

- 开奖数据来自开源项目 [ai-caipiao](https://github.com/ai-caipiao/ai-caipiao)，由 GitHub Actions 每日从官方开奖公告抓取并更新，格式为 CSV。
- App **内置了一份数据快照**（`app/src/main/assets/*.csv`），首次打开或没网时也能正常查看。
- 点右上角刷新时按顺序尝试三个地址，任一成功即写入本地缓存：
  1. `raw.githubusercontent.com`（官方原始地址）
  2. `gh-proxy.com`（国内可访问的 GitHub 代理）
  3. `cdn.jsdelivr.net`（CDN 镜像）

  三个都失败时会提示原因，并继续使用本地数据，界面不会卡住。

## 统计口径

- **出现次数**：统计窗口内该号码出现的累计次数。数位型彩种（福彩3D / 排列3 / 排列5）按位累加，一位开出两次即计两次。
- **遗漏**：该号码距上次开出经过了多少期。它与统计窗口无关，切窗口不会变。
- **和值走势**：每期号码相加的总和，纵轴按当前窗口的最小～最大和值缩放，只反映历史。
- **选号依据**：按所选策略对统计结果排序，取前 N 个号码作为候选池，再从中随机抽取。候选池来自真实统计，抽取是随机的。

## 构建

- Android Studio 打开本目录即可
- 最低版本 Android 11（API 30），编译版本 API 37
- 依赖版本见 `gradle/libs.versions.toml`

```bash
./gradlew assembleDebug
# 产物：app/build/outputs/apk/debug/app-debug.apk
```

## 代码结构

```
app/src/main/java/com/example/lottery/
├── MainActivity.kt              入口
├── data/
│   ├── LotteryData.kt           彩种定义、CSV 解析
│   └── LotteryRepository.kt     读取 / 缓存 / 联网刷新 / 统计 / 选号
└── ui/
    ├── LotteryScreen.kt         开奖、统计、选号三个页面
    └── theme/                   主题与配色
```

## 许可

- **本应用**：GNU General Public License v3.0（`GPL-3.0-or-later`），全文见 [LICENSE](LICENSE)。
  可以自由使用、修改、分发，但分发时必须同样以 GPL 开放源码并保留许可声明。
- **第三方数据（MIT）**：开奖数据来自 [ai-caipiao](https://github.com/ai-caipiao/ai-caipiao)，**MIT License**，Copyright (c) 2026 AI-CaiPiao。
  MIT 与 GPL-3.0 兼容，数据可随本程序一起分发，但原 MIT 版权与许可声明必须保留，见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。这部分数据不因本项目采用 GPL 而改变其原有许可。
- **依赖**：AndroidX / Jetpack Compose / Gradle Wrapper 等为 Apache-2.0，与 GPL-3.0 兼容。

## 声明与免责

- **开奖号码本身**：源自彩票发行机构官方公告，属公开事实信息。
- **应用内提示**：首次启动会弹出使用说明（数据来源、统计含义、选号性质、免责），需确认后才进入；之后可点顶部 **ⓘ** 随时重看。
- **免责**：本应用只做历史数据展示与描述性统计，不做号码推荐、不售彩票、不提高中奖概率、不构成投注建议。
