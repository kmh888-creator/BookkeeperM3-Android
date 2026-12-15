# 记账本 · Material 3（Android）

Material 3 风格记账本，Jetpack Compose + Material 3 原生组件，无第三方 UI 库、无 emoji 图标，所有图标均为矢量（`ImageVector` / VectorDrawable）。

> 本仓库与 iOS 仓库 [BookkeeperM3-iOS](https://github.com/kmh888-creator/BookkeeperM3-iOS) **相互独立**，两边的构建产物、发布标签、代码互不干扰。

## 下载

十个版本分别发布在各自的 Release 里，每个 Release 只带对应版本的 APK，均为 debug 签名，安装即用。

| 版本 | Release | APK | 变更 |
| --- | --- | --- | --- |
| v1.0 | [v1.0](https://github.com/kmh888-creator/BookkeeperM3-Android/releases/tag/v1.0) | `BookkeeperM3-Android-v1.apk` | 初始版：收支记账、分类、账户、币种、Material 3 界面 |
| v2.0 | [v2.0](https://github.com/kmh888-creator/BookkeeperM3-Android/releases/tag/v2.0) | `BookkeeperM3-Android-v2.apk` | 新增「常用商品」板块；记账页新增常用商品快捷区 |
| v3.0 | [v3.0](https://github.com/kmh888-creator/BookkeeperM3-Android/releases/tag/v3.0) | `BookkeeperM3-Android-v3.apk` | 账单条目点击查看详情；常用商品去掉支付方式与购买人 |
| v4.0 | [v4.0](https://github.com/kmh888-creator/BookkeeperM3-Android/releases/tag/v4.0) | `BookkeeperM3-Android-v4.apk` | 详情页支付方式显示品牌图标；归档导出/导入 |
| v5.0 | [v5.0](https://github.com/kmh888-creator/BookkeeperM3-Android/releases/tag/v5.0) | `BookkeeperM3-Android-v5.apk` | 收入侧去掉购买商品/购买人措辞；常用商品长按可编辑 |
| v5.1 | [v5.1](https://github.com/kmh888-creator/BookkeeperM3-Android/releases/tag/v5.1) | `BookkeeperM3-Android-v5.1.apk` | 设置页：个性化切换 M3 配色、归档导出/导入、关于 |
| v6.0 | [v6.0](https://github.com/kmh888-creator/BookkeeperM3-Android/releases/tag/v6.0) | `BookkeeperM3-Android-v6.0.apk` | 配色切换后背景/表面色随主题一起变色 |
| v7.0 | [v7.0](https://github.com/kmh888-creator/BookkeeperM3-Android/releases/tag/v7.0) | `BookkeeperM3-Android-v7.0.apk` | 个性化新增风格切换（Material 3 / MiuiX）；切到 MiuiX 后隐藏 M3 色板，只留风格切换 |
| v7.1 | [v7.1](https://github.com/kmh888-creator/BookkeeperM3-Android/releases/tag/v7.1) | `BookkeeperM3-Android-v7.1.apk` | 记账页常用商品收成紧凑下拉；选中后其余记账项隐藏，只留付款方式（下拉，默认第一个账户） |
| v7.2 | [v7.2](https://github.com/kmh888-creator/BookkeeperM3-Android/releases/tag/v7.2) | `BookkeeperM3-Android-v7.2.apk` | 读取系统日期，每月结余按月重置；新增历史月份板块（显示年月与结余），点进只读月份明细，不可更改 |
| v7.3 | [v7.3](https://github.com/kmh888-creator/BookkeeperM3-Android/releases/tag/v7.3) | `BookkeeperM3-Android-v7.3.apk` | 账单页顶部「本月结余」卡片变为账单存档入口：点它弹出年月列表（本月标注），点某月看当月只读收支明细，再点条目看只读明细，全部不可改动 |
| v7.4 | [v7.4](https://github.com/kmh888-creator/BookkeeperM3-Android/releases/tag/v7.4) | `BookkeeperM3-Android-v7.4.apk` | 账户新增微信零钱、支付宝余额、数字人民币钱包 |
| v7.5 | [v7.5](https://github.com/kmh888-creator/BookkeeperM3-Android/releases/tag/v7.5) | `BookkeeperM3-Android-v7.5.apk` | 账户新增境外钱包：PayPal、Venmo、Cash App、Wise |
| v7.6 | [v7.6](https://github.com/kmh888-creator/BookkeeperM3-Android/releases/tag/v7.6) | `BookkeeperM3-Android-v7.6.apk` | 账户图标全部换成官方品牌图形（微信零钱、支付宝余额、数字人民币、羊城通、PayPal、Venmo、Cash App、Wise），网络真图素材，非手绘 |

> 想要最新功能直接装 v7.6；想看某个历史版本的原始安装包，进对应版本的 Release 下载即可。

## 功能

- **记账**：支出 / 收入，金额、分类、支付账户、币种一次录完；账户已保存时可从下拉选择
- **常用商品**：把常买的东西存成模板，记账页以紧凑下拉呈现；选中后其余记账项隐藏，只留付款方式（默认第一个账户），一键带入；长按可修改模板
- **账单详情**：点任意一笔查看完整信息，支付方式带微信 / 支付宝品牌图标
- **按月结余**：读取系统日期，每月结余按月重置；账单页列出历史月份（年月 + 收支与结余），点进只读月份明细，只能查看、不能改动
- **账户**：银行卡（可选银行、尾号）、微信零钱、支付宝余额、数字人民币钱包、羊城通，以及 PayPal、Venmo、Cash App、Wise 境外钱包，支持多币种
- **归档**：导出的 `.m3bk` 文件可在另一台装了本 App 的设备上导入，合并读取全部账目、账户与常用商品
- **设置**：个性化顶部切换界面风格（Material 3 / MiuiX）；选 Material 3 时可换配色（紫罗兰/海蓝/青绿/暖橙），背景与表面色随主题一起变色；选 MiuiX 后使用自带 HyperOS 色板、隐藏 M3 色板；归档导出/导入；关于含版本号与 GitHub 仓库

> 说明：官方 miuix 库基于 Kotlin 2.0+ Compose Multiplatform，当前工程为 Kotlin 1.9.23 离线构建，MiuiX 项先在同一套 Compose 原语上叠加 HyperOS 色板；风格选择本身已持久化，后续升级工具链可接入官方组件。

## 工程结构

```
app/src/main/java/com/m3/bookkeeper/
├── MainActivity.kt   # 数据模型、SharedPreferences 存储、AppRoot、账单列表
├── Screens.kt        # 汇总卡片、账单行、详情弹层、统计面板
└── Sheets.kt         # 账户列表与编辑表单、常用商品列表与表单、记账表单
```

拆分说明：三个文件同属 `com.m3.bookkeeper` 包，互相引用无需 import；`CategoryInfo` / `CurrencyInfo`、`ExpenseCategories` / `IncomeCategories` / `Currencies` / `Banks`、`FreqItem.toEntry`、`categoryIcon` 因跨文件使用已改为包内公开。

## 技术栈

| 项 | 版本 |
| --- | --- |
| Kotlin | 1.9.23 |
| AGP | 8.1.4 |
| Gradle | 8.2.1 |
| Compose BOM | 2024.02.02 |
| material3 | 1.2.1 |
| minSdk / targetSdk | 24 / 34 |

## 本地编译

```bash
# 需要 JDK 17 与 Android SDK 34
export ANDROID_HOME=/path/to/android-sdk
gradle assembleDebug --offline
# 产物：app/build/outputs/apk/debug/app-debug.apk
```

存储用 `SharedPreferences` 保存 JSON，无数据库、无网络权限（仅归档导出/导入用到 FileProvider 与系统文件选择器）。

## 数据与隐私

所有数据只存在设备本地，不上传、不联网、无统计埋点。
