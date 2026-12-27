# AOSP Screensaver (AOSP 屏保时钟)

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-blue.svg)](https://kotlinlang.org)
[![MinSDK](https://img.shields.io/badge/MinSDK-30%20(Android%2011)-orange.svg)](https://developer.android.com/about/versions/android-11)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)

**AOSP Screensaver** 是一款使用Android Studio中Gemini 3.6 Flash代理编写,高度还原 Android 12+ AOSP / Google Pixel 原生锁屏大数字时钟样式的屏幕保护程序（Daydream / DreamService）应用。内置现代化 Material 3 (Monet) 动态调色体系、防烧屏保护引擎以及丰富的自定义排版选项。

---

## 🌟 核心特性

- 🕒 **AOSP 原生 2x2 堆叠大数字时钟**：忠实还原 Android 12 之后原生4个大数字堆叠时钟排版，极具视觉张力。
- 📅 **左上角自定义日期时间**：支持通过 `SimpleDateFormat` 自由配置格式（如 `M月d日 EEEE HH:mm`、`yyyy-MM-dd HH:mm:ss`），严格遵循自定义规则。
- 🎨 **Monet 莫奈动态色彩**：全面遵循 Android 12+ 系统 Monet 动态提取配色，支持在 Primary、Secondary、Tertiary、Surface Tint、Error 间自由切换。
- 🔋 **底部电池状态实时显示**：可在屏幕底部实时显示电量百分比、电压（伏特 V，保留 2 位小数）、电流（安培 A，保留 3 位小数）与温度（摄氏度 °C，保留 1 位小数）。
- 🛡️ **独立防烧屏保护 (OLED Drift)**：采用平滑平移动画，支持分别为**左上角小时间**、**中央 4 大数字**以及**底部电池信息**设置独立的 X 轴 / Y 轴防烧屏移动距离与平移时间间隔。
- 🌙 **屏保启动自动降低亮度**：支持设置屏保启动时降低屏幕亮度比例（1% ~ 100%），有效降低 OLED 屏幕功耗与发烫。
- ⚙️ **双向联动设置面板**：所有数值调节项均支持**滑动条**与**数字键盘直接输入**双向实时联动。
- 🔒 **标准屏幕保护 Keyguard 锁屏安全机制**：参考谷歌官方 DeskClock (`com.google.android.deskclock`) 和Github社区项目 BestClock (`com.best.deskclock`) ，无论是在应用内点击预览、通过 `am start -n io.github.cyanide.aospscreensaver/.MainActivity` 启动预览还是自动启动屏幕保护，当经历过系统屏幕超时/锁屏后，均会主动请求系统拉起 PIN/图案/指纹锁屏界面，绝不透传暴露先前的应用。
- 📦 **极简极致体积**：Release 构建 APK 大小小于 **4MB**，纯粹高效。

---

## 📱 效果预览与设置项

### 1. 样式与排版调节
* **左上角小字**：自定义 `SimpleDateFormat` 格式、字体大小（sp）、边距（dp）。
* **中央 4 大数字时钟**：字体大小（sp）、X 轴左右相对偏移（dp）、Y 轴上下相对偏移（dp）。
* **底部电池信息**：刷新时间间隔（秒）、字体大小（sp）、X/Y 轴相对偏移（dp）。

### 2. OLED 防烧屏保护
* 可单独调整：
  * 左上角小时间 Max X / Max Y 移动距离（dp）
  * 中央大数字时钟 Max X / Max Y 移动距离（dp）
  * 底部电池信息 Max X / Max Y 移动距离（dp）
  * 平移动画移动时间间隔（秒）

![images](https://github.com/Cyanide-zh/AOSPScreensaver/blob/main/Screenshot_20261227-112841.png)
---

## 🛠️ 项目架构

```
app/src/main/java/io/github/cyanide/aospscreensaver/
├── MainActivity.kt               # 应用主设置界面与全屏预览状态入口
├── ScreensaverActivity.kt          # 适配 Activity 屏保/底座 (DESK_DOCK) 的沉浸式屏保
├── service/
│   └── AOSPDreamService.kt       # 系统 DreamService 屏幕保护程序服务 (支持 ViewTree 生命周期)
├── ui/
│   ├── AospClockView.kt          # AOSP 2x2 堆叠时钟、日期、电池信息与防烧屏平移核心 Render 组件
│   ├── SettingsScreen.kt         # 基于 Material 3 的可视化设置面板 (支持实时效果预览)
│   └── FullPreviewScreen.kt      # 全屏屏保预览与 Keyguard 锁屏安全拦截组件
├── data/
│   ├── BatteryHelper.kt          # 电量、电压 (V)、电流 (A)、温度 (°C) 状态采集工具
│   └── PreferencesRepository.kt  # 屏保配置 SharedPreferences 持久化存储
└── model/
    └── ScreensaverSettings.kt    # 屏保全量设置数据模型与 MonetColorRole 枚举
```

---

## 🚀 编译与安装

### 环境要求
* **Android Studio**：Ladybug (2024.2.1) 或更高版本
* **JDK**：11 或 17
* **Android SDK**：`compileSdk = 35`, `minSdk = 30` (Android 11+)

### 命令行编译

1. **克隆项目**：
   ```bash
   git clone https://github.com/Cyanide_zh/AOSPScreensaver.git
   cd AOSPScreensaver
   ```

2. **编译 Debug APK**：
   ```bash
   ./gradlew assembleDebug
   ```

3. **编译 Release APK**：
   ```bash
   ./gradlew assembleRelease
   ```

4. **也可使用Github Actions编译**：

    编译完成后需手动为APK文件签名。

---

## ⚙️ 系统屏幕保护程序设置

1. 在应用中完成参数个性化配置。
2. 点击应用底部的 **“在安卓系统设置中将其设为屏幕保护”**。
3. 在系统【设置 -> 显示 -> 屏幕保护程序】中，选择 **AOSP 时钟屏幕保护程序**。
4. 可设置触发时机（例如：充电时、插入底座时或任意时刻）。

---

## 📄 开源许可

本项目基于 [Apache License 2.0](LICENSE) 许可证开源。

## Credits
Android Open Source Project https://source.android.com/

Best Clock https://github.com/BlackyHawky/Clock

Google Deskclock https://play.google.com/store/apps/details?id=com.google.android.deskclock


