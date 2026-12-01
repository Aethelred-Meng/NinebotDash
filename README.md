<div align="center">
  <img src="assets/app-icon.png" alt="NinebotDash Icon" width="112" />
  <h1>NinebotDash</h1>
  <p><strong>九号全彩仪表跨平台开源自定义投屏工具（iOS · Android · macOS）</strong></p>

  <p>
    <a href="https://github.com/zyfzsi/NinebotDash/actions/workflows/build-ios-ipa.yml">
      <img src="https://github.com/zyfzsi/NinebotDash/actions/workflows/build-ios-ipa.yml/badge.svg" alt="Build iOS IPA &amp; Android APK" />
    </a>
    <a href="https://github.com/zyfzsi/NinebotDash/releases/latest">
      <img src="https://img.shields.io/github/v/release/zyfzsi/NinebotDash?label=Latest%20Release&color=0ea5e9&style=flat-square" alt="Latest Release" />
    </a>
    <img src="https://img.shields.io/badge/iOS-16.0%2B%20(IPA)-10b981?style=flat-square" alt="iOS 16.0+" />
    <img src="https://img.shields.io/badge/Android-8.0%2B%20(APK)-3ddc84?style=flat-square" alt="Android 8.0+" />
    <img src="https://img.shields.io/badge/BLE-Read--Only%20V2-38bdf8?style=flat-square" alt="BLE Read-Only V2" />
    <a href="LICENSE">
      <img src="https://img.shields.io/badge/License-GPL--3.0-22c55e?style=flat-square" alt="License: GPL-3.0" />
    </a>
    <a href="#作者与交流">
      <img src="https://img.shields.io/badge/Author-%40Fancy-111827?style=flat-square" alt="Author @Fancy" />
    </a>
  </p>

  <p>
    <a href="https://github.com/zyfzsi/NinebotDash/releases/latest"><strong>下载安装包 (IPA / APK)</strong></a>
    ·
    <a href="#内置主题">内置主题</a>
    ·
    <a href="#快速上手">快速上手</a>
    ·
    <a href="#高德骑行导航">高德骑行导航</a>
    ·
    <a href="#离线蓝牙与电量配置">蓝牙与电量</a>
    ·
    <a href="#本地编译与预览">源码编译</a>
    ·
    <a href="#常见问题">常见问题</a>
    ·
    <a href="#作者与交流">作者</a>
    ·
    <a href="https://github.com/zyfzsi/NinebotDash/issues">反馈问题</a>
  </p>
</div>

---

## 简介

**NinebotDash** 是面向九号智能全彩 TFT 仪表（主力支持 5 寸 `848×480`，实验性支持 4.3 寸与 7 寸）的开源仪表盘投屏工具，包含 **iOS App**、**Android App** 以及 **macOS 本地预览与直推命令行工具**。双端均采用原生系统框架实现，无第三方业务依赖，手机连接仪表热点（Android 支持 Wi-Fi Direct 直连）即可将自定义仪表界面实时投屏至车机屏幕。

### 两种数据模式

- **仅手机测速（免蓝牙凭证）**：安装后即可直接投屏，通过手机 **GPS + 50 Hz 六轴惯导（航向对齐与延迟补偿）** 提供车速、纵向 G 值、极速、均速、里程与骑行时间；若车辆使用小哈锂电，无需蓝牙凭证即可直接读取实时电量。
- **离线蓝牙实车遥测（可选）**：导入用户自行准备的离线蓝牙凭证后，无需联网即可直连车辆蓝牙读取 **实车车速、实时电机功率 / 动能回收（W / kW）、电量 / 电压与剩余续航**；支持系统已连蓝牙设备复用，蓝牙断开时自动回退至 GPS 测速。

### 主要特性

- **双端一致与后台保活**：仪表主题以 Swift（`DashCanvas`）为单一真源，经 `Tools/sync_themes.py` 自动同步生成 Android Kotlin，保证双端 10 套主题渲染一致；支持锁屏后台持续推流与非投屏状态休眠；内置静默版本检查（仅提示前往 Releases 手动下载，离线静默跳过）。
- **高德骑行导航投屏**：配置个人免费高德「Web服务」Key 后，支持电动车 / 自行车路线规划、偏航重算、路口转向提示与暗黑街景底图，并提供适合 4.3 寸小屏或强光环境的 **简易导航模式**（纯黑背景大号转向箭头、转向距离与剩余里程）；投屏走仪表 Wi-Fi、导航走手机蜂窝数据，纯视觉显示不打断音频。
- **多尺寸仪表与自动联动**：主力支持 **5 寸屏（`848×480` H.264/UDP）**，实验性支持 **4.3 寸（`480×272` JPEG/UDP）** 与 **7 寸（`1024×600` H.264/KCP）**；支持仪表网段识别、Wi-Fi 自动联动、可选实验性 **BLE 投屏开屏（`0x23:0x71` 白名单）** 与热开关机重连。
- **低延迟与链路保护**：默认 `15 FPS` 低延迟档位，内置 `5013` 心跳积压排空、动态关键帧画质保护与静止低帧保活；支持端口占用检测、防抢屏保活以及 Android Wi-Fi Direct 蓝牙 MAC 同号段核验与断线重连。
- **多来源车电显示**：支持原厂车机电量、无库仑计车型 **48V / 60V / 72V 实时电压 + 容量估算**，以及 **小哈锂电 BLE 广播读取**（支持绑定防串台与锁屏保持）。
- **动态功率自适应与界面避让**：蓝牙获取功率时（支持九号车机、外置控制器与蓝牙 BMS 三路），输出/回收功率量程上限随本次骑行实测最高功率自动浮动（输出 `500 W` 起步至 `20 kW+`，回收 `200 W` 起步，行程「清零」重置），并带分级变色与峰值保持标记；所有主题遵循 [仪表盘设计规范](docs/DASHBOARD_DESIGN_SPEC.md)，严格避让九号顶部原生状态栏与右上角悬浮卡片。
- **默认只读与本地存储**：蓝牙采用只读 **V2 协议（`0x5B` / `0x5D` 握手 + `cmd = 0x01` 读寄存器）**，代码层不实现、不发送 `SET_PWD (0x5C)` 自动配对写密钥及任何改车/控车指令（实验性 `0x23:0x71` 开屏默认关闭，需首次连车成功后手动开启）；所有凭证仅加密保存在本机，不上传网络。

---

## 内置主题

支持在 App 内实时切换，全部 10 套主题均适配 5 寸屏阅读距离并支持 `60 / 80 / 100 / 120 km/h` 最高刻度调节，由作者 [@Fancy](https://github.com/zyfzsi) 制作并内置于 NinebotDash：

| 主题 | 预览 | 简介 | 作者 / 来源 |
| :--- | :---: | :--- | :--- |
| **1. 曲速穿梭**<br>`warp` | <img src="assets/warp.jpg" alt="曲速穿梭" width="220" /> | 动态科幻穿梭风格：3D 透视八角曲速隧道、56 道随速拉长星流光束、跑道脉冲与轻微转向视差，居中大车速搭配双侧速度瞄准弧及宽幅等离子功率/G 值共用推进带（支持待机柔顺动态漂移与红线/回收色域联动）。更多视图：[高功率态](assets/warp-redline.jpg) | 作者：[@Fancy](https://github.com/zyfzsi)<br>来源：NinebotDash |
| **2. 战机导航**<br>`navhud` | <img src="assets/navhud.jpg" alt="战机导航" width="220" /> | 对称导航布局：左侧为暗黑街景导航视口（与右侧原生悬浮区对称），居中大字车速搭配双侧标尺与底部功率条（无功率时切为纵向 G 值），可切换简易大箭头导航模式。更多视图：[简易导航](assets/navhud-simple.jpg) · [高功率态](assets/navhud-redline.jpg) | 作者：[@Fancy](https://github.com/zyfzsi)<br>来源：NinebotDash |
| **3. 超跑座舱**<br>`cockpit` | <img src="assets/cockpit.jpg" alt="超跑座舱" width="220" /> | 双表盘金属风格：居中指针车速大表盘配红区刻度，左上为功率圆表（无功率时切为纵向 G 值），左右对称数据区与底部状态栏。更多视图：[高功率态](assets/cockpit-redline.jpg) | 作者：[@Fancy](https://github.com/zyfzsi)<br>来源：NinebotDash |
| **4. 动能竞速**<br>`kinetik` | <img src="assets/kinetik.jpg" alt="动能竞速" width="220" /> | 红白居中功率圆环风格：中间开放式圆环展示实时功率输出与左下动能回收（无功率时切为纵向 G 值），搭配底部能量条与右侧数据区。更多视图：[高功率态](assets/kinetik-redline.jpg) | 作者：[@Fancy](https://github.com/zyfzsi)<br>来源：NinebotDash |
| **5. 锋线竞速**<br>`blade` | <img src="assets/blade.jpg" alt="锋线竞速" width="220" /> | 橙黑折线功率条风格：斜体大字车速搭配折线形功率推进带与左侧回收槽（无功率时切为纵向 G 值），右侧显示实时功率与峰值。更多视图：[高功率态](assets/blade-redline.jpg) | 作者：[@Fancy](https://github.com/zyfzsi)<br>来源：NinebotDash |
| **6. 超维引擎**<br>`hyper` | <img src="assets/hyper.jpg" alt="超维引擎" width="220" /> | 深色环形仪表风格：分段式圆形速度环、随里程旋转的装饰外环与动态线条背景。更多视图：[高功率态](assets/hyper-redline.jpg) | 作者：[@Fancy](https://github.com/zyfzsi)<br>来源：NinebotDash |
| **7. Moto Sport**<br>`motosport` | <img src="assets/motosport.jpg" alt="Moto Sport" width="220" /> | 机车 TFT 风格：大字号斜体车速、`N/D/S/S+` 档位标识、折线速度带、双向功率/回收条与底部信息栏。更多视图：[高功率态](assets/motosport-redline.jpg) | 作者：[@Fancy](https://github.com/zyfzsi)<br>来源：NinebotDash |
| **8. 运动霓虹**<br>`cyber` | <img src="assets/cyber.jpg" alt="运动霓虹" width="220" /> | 深色卡片风格：高对比度速度显示与结构化骑行数据卡片，适合夜间骑行。 | 作者：[@Fancy](https://github.com/zyfzsi)<br>来源：NinebotDash |
| **9. 赛道遥测**<br>`track` | <img src="assets/track.jpg" alt="赛道遥测" width="220" /> | 横向进度条风格：顶部横向速度/负荷条搭配紧凑分区数据格。 | 作者：[@Fancy](https://github.com/zyfzsi)<br>来源：NinebotDash |
| **10. 极简高亮**<br>`daylight` | <img src="assets/daylight.jpg" alt="极简高亮" width="220" /> | 白底黑字日间风格：高反差简洁布局，适合强光环境阅读。 | 作者：[@Fancy](https://github.com/zyfzsi)<br>来源：NinebotDash |

---

## 快速上手

> 仅使用仪表投屏与手机测速时，**无需配置蓝牙凭证或高德 Key**。

### 1. 安装应用

前往 [Releases 页面](https://github.com/zyfzsi/NinebotDash/releases/latest) 下载对应安装包：

- **iOS（16.0+）**：下载 `NinebotDash-*-unsigned.ipa`（Bundle ID：`com.zyfzsi.ninebotdash`）。
  - 已安装 **TrollStore**：分享并通过 TrollStore 直接安装。
  - 未越狱设备：使用 [Sideloadly](https://sideloadly.io/) / AltStore / SideStore / 爱思助手签名安装；首次打开前在 **设置 → 通用 → VPN 与设备管理** 中信任证书（免费 Apple ID 签名每 7 天需续签）。
- **Android / 鸿蒙（Android 8.0+）**：下载 `NinebotDash-Android-*-release.apk` 直接安装（允许安装未知来源应用，同包名支持覆盖升级）。

### 2. 授予权限

首次打开 NinebotDash 时，按提示授予以下权限：
- **定位权限**：先允许「使用中」，再在权限页把位置信息改为「始终允许」，避免锁屏后测速中断。
  - Android 10：首次申请时弹窗内可直接选「始终允许」。
  - Android 11 及以上：系统弹窗不再提供「允许始终」，请进入 **设置 → 应用 → NinebotDash → 权限 → 位置信息** 选择「始终允许」（App 内「设置 → 前往设置开启后台定位」可直接跳转）。
  - 若只授予「使用中」，锁屏或切后台后 GPS 测速会中断，App 日志区会给出提示。
- **本地网络 / 附近设备（Wi-Fi 与蓝牙）**：用于仪表投屏通信及读取蓝牙遥测 / 小哈锂电广播。
- **运动与健身 / 通知权限**：用于惯导速度融合与后台前台服务保活。

> App 默认关闭「模拟骑行模式」。若需在离线状态下预览主题动态效果，可在设置中临时开启，上车前关闭即可。

### 3. 连接并开始投屏

1. **连接仪表网络**：在车机（或官方「九号出行」）开启仪表投屏并连接仪表热点（Android 可在 App 内使用 **Wi-Fi Direct** 直连）。
2. **关闭官方「九号出行」后台**：从手机多任务后台彻底划掉「九号出行」。官方 App 在后台驻留会占用仪表端口和蓝牙连接，导致画面明显延迟或断线（若未关闭，NinebotDash 顶部会显示端口占用提示并支持一键抢回端口）。
3. **开始推流**：回到 NinebotDash，确认仪表尺寸（默认 5 寸，可在设置中切换 4.3 寸 / 7 寸）与主题，点击 **「开始投屏」**。看到状态变为「仪表已回应 · 正在推流」后即可锁屏骑行。

---

## 高德骑行导航

> 可选功能。不配置高德 Key 仍可正常使用全部 10 套主题（含「战机导航」巡航视图）。

1. **申请高德 Key**：登录 [高德开放平台控制台](https://console.amap.com/dev/key/app) 完成个人实名认证 → 创建应用 → 添加 Key，**服务平台选择「Web服务」**（个人免费额度可满足日常骑行）。
   > 注意：请勿选择「Web端(JS API)」「iOS平台」或「Android平台」；创建「Web服务」Key 时 IP 白名单留空即可，无需配置数字签名或安全密钥。
2. **保存并校验**：在 NinebotDash 首页点击 **「高德骑行导航」**（或在设置页进入），粘贴 Key 并点击 **「保存并验证 Key」**。
3. **发起导航**：选择 **电动车** 或 **自行车** 模式，搜索目的地即可开始导航（自动切换至「战机导航」主题，纯视觉引导不打断音乐或通话）。若使用 4.3 寸小屏或偏好大字显示，可在「路线与显示偏好」中开启 **「简易导航模式」**。

> 隐私说明：高德 Key 仅加密保存在本机，仅在请求高德搜索、路径规划与静态底图接口时发送至高德，不上传其他服务器，也不写入诊断日志。

---

## 离线蓝牙与电量配置

> 可选功能。不配置蓝牙凭证仍可正常使用 GPS+IMU 投屏、蓝牙 BMS 保护板与小哈锂电广播。  
> 若需读取实车车速、电机功率/回收与车机电量/续航，车辆需已完成蓝牙配对，并由用户自行准备本车的离线蓝牙凭证（采用标准只读 BLE V2 协议，**本应用不内置凭证提取功能，也不实现自动配对或写密钥**）。

### 1. 导入离线凭证

1. **获取离线凭证（第三方免费开源指路）**：在 App「九号蓝牙连接」页面点击 **「如何获取蓝牙凭证？（免费开源指路）」** 可查看提示并一键打开 / 复制第三方开源项目 **[liberty322/NinebotKey](https://github.com/liberty322/NinebotKey)**（Android 端当前亦暂指路该项目）。
   > **免费与风险自负声明**：上述开源获取方式**完全免费**，切勿轻信任何收费代查或向陌生人提供账号、密码、验证码；本项目与该第三方项目无任何隶属或合作关系，自行获取及使用蓝牙凭证所产生的全部风险均由用户**自行承担**，请妥善保管切勿外泄。
2. **填入车辆 `SN` / 蓝牙名**：在通电车辆旁打开 NinebotDash → **「九号蓝牙连接」** → 点击 **「扫描附近九号车辆自动填入 SN」** 选中车辆（扫描会保留原始蓝牙广播名大小写；也可手动输入 14 位车架号；开启无感解锁导致车辆停止广播时会自动检索系统已连设备）。
3. **导入凭证**：粘贴自行准备的 **32 位或 64 位十六进制离线蓝牙凭证** 并保存。
4. **车型预设与联动**：主流电动二轮车保持默认预设即可（GT3 / G3 / ZT3 等滑板车可在车型预设中切换）；首次连接成功后自动记住设备免扫描直连，可按需开启「检测到仪表 Wi-Fi 自动连蓝牙并投屏」及实验性「蓝牙直启开屏」。

### 2. 电量显示方案

- **蓝牙智能 BMS 保护板（推荐改装锂电使用）**：在 **「电量设置」** 中开启 **蓝牙 BMS 保护板直连**（独立蓝牙通道，可与九号车机及远驱控制器同时在线、锁屏持续刷新，全程严格只读）。支持 **自动识别** 以及 **极空 JK（24S / 32S）**、**嘉佰达 / 小象 JBD（含 LLT / Overkill）**、**蚂蚁 ANT（新旧双代协议）**、**达锂 / 百衡 Daly（Modbus `0xD2`/`0x81` 与经典 `0xA5`）**、**天邦达 TianPower**，实时读取真实库仑计 SOC、总电压、充放电电流、单体压差、温度与告警状态；未连车机/控制器时支持 BMS 功率回退与整趟峰值累计（配合功率上限自适应），并提供 **「反转电流 / 功率方向」** 实时开关以兼容分流器/霍尔反接或特殊固件批次。
- **原厂带库仑计车型**：连接车辆蓝牙后直接显示原厂电量与续航。
- **改装锂电 / 无库仑计车型（仪表显示 0%）**：在 **「电量设置」** 中选择电压平台（自动 48V / 60V / 72V）、电池类型（三元锂 / 磷酸铁锂 / 铅酸）与容量（Ah），根据实车电压估算电量。
- **小哈锂电**：在 **「电量设置」** 中开启 **小哈锂电广播读取**，支持绑定单块电池防串台与锁屏刷新。

> 安全说明：离线蓝牙凭证仅加密保存在本机（iOS Keychain / Android Keystore），不上传网络也不写入日志；蓝牙模块默认严格只读，绝不发送 `0x5C` 写密钥或任何控车、改车指令。

---

## 本地编译与预览

### 1. 双端构建

- **主题同步检查**：`python3 Tools/sync_themes.py --check`（修改 `Sources/NinebotDashCore/Themes/` 下的 Swift 主题后，运行 `python3 Tools/sync_themes.py` 同步到 Android）。
- **iOS（Xcode 16+）**：运行 `python3 Tools/generate_xcodeproj.py` 生成工程，用 Xcode 打开 `NinebotDash.xcodeproj` 选择签名团队后编译运行。
- **Android（JDK 21）**：进入 `AndroidApp/` 运行 `./gradlew :core:test :app:testDebugUnitTest :app:assembleRelease`。

### 2. macOS 本地预览与离线自测

```bash
# 启动本地 HTTP 预览（默认 http://127.0.0.1:9888）
swift run NinebotDashPreview --theme navhud --fps 30

# 运行离线自测与 Swift 核心单元测试
swift run NinebotDashPreview --self-test && swift test

# 导出全部主题 848×480 截图（可加 --keepout-overlay 查看避让区）
swift run NinebotDashPreview --dump-dir ./preview_out --keepout-overlay

# Mac 连接仪表 Wi-Fi 后直接推流测试
swift run NinebotDashPreview --target 192.168.1.1 --fps 30 --theme motosport
```

---

## 常见问题

<details>
<summary><strong>1. 车机画面比手机延迟 1–3 秒怎么办？</strong></summary>

通常是因为官方 **「九号出行」** 仍在后台运行并占用了仪表端口：
1. 在多任务后台彻底划掉「九号出行」，回到 NinebotDash 点击 **抢回端口** 或重启投屏（若主界面顶部出现橙色端口占用提示条，说明后台仍存在占用）。
2. 在设置中确认推流帧率为推荐的 `15 FPS`（Wi-Fi 信号一般时过高帧率容易引起车机解码积压）。

</details>

<details>
<summary><strong>2. 一直显示「等待仪表回应」，车机无画面怎么办？</strong></summary>

请依次检查以下 4 项：
1. **Wi-Fi 连接**：确认手机已连接仪表热点（或 Android Wi-Fi Direct 已连上仪表），而非家庭 Wi-Fi 或纯蜂窝网络。
2. **车机投屏状态**：确认仪表已进入投屏等待页面（若已连蓝牙并手动开启了实验性蓝牙开屏开关，可由 App 自动触发）。
3. **系统权限**：iOS 检查「设置 → 隐私与安全性 → 本地网络」；Android / 鸿蒙确认已授予附近设备与定位权限，并关闭后台省电限制。
4. **仪表型号与 IP**：5 寸默认 `192.168.1.1`（Wi-Fi Direct 常见 `192.168.49.1`），4.3 寸默认 `192.168.169.1`，可在设置中切换型号或手动指定 IP。

</details>

<details>
<summary><strong>3. 等红灯时动态主题动画会卡住吗？</strong></summary>

不会。仅当车辆静止（`0 km/h`）且无动力输出时，App 会自动降低静止帧率以帮车机清理缓存；一旦起步或产生功率变化即恢复正常帧率。

</details>

<details>
<summary><strong>4. 连接蓝牙是否安全，会修改车辆参数吗？</strong></summary>

蓝牙模块默认采用只读模式（仅认证并读取车速、功率、电压、电量、续航与开关机状态），不发送 `0x5C` 配对写密钥或任何改车、锁车、控车指令；唯一的非读白名单指令是默认关闭的实验性 `0x23:0x71` 投屏开屏通知，且不涉及车辆动力或控制参数。离线凭证仅加密保存在本机。

</details>

<details>
<summary><strong>5. 提示「离线蓝牙凭证与车辆不匹配」/「车辆尚未完成蓝牙配对」或无感解锁扫不到车怎么办？</strong></summary>

- **提示凭证不匹配或未配对**：说明离线凭证与当前车辆不一致、SN（或蓝牙广播名）填写有误，或车辆尚未完成蓝牙配对。请确认车辆已配对并核对 SN 与凭证后重新导入。
- **开启无感解锁后扫不到广播**：App 会自动检索系统已连蓝牙设备直接复用，无需关闭无感解锁；若官方「九号出行」仍在后台占链，建议先划掉官方 App 再连接。

</details>

<details>
<summary><strong>6. 连着仪表无网热点投屏时，高德导航能联网吗？</strong></summary>

可以。手机开启移动数据（4G/5G）时，仪表推流绑定仪表热点/直连网卡，高德路线规划、偏航重算与底图加载自动走蜂窝数据；进入隧道或弱网区域时，导航视口会自动切换为本地矢量路线显示。

</details>

<details>
<summary><strong>7. 遇到问题或有建议如何反馈？</strong></summary>

在 App 底部点击 **「导出日志 (.txt)」**（日志已脱敏，不含任何凭证或密钥），前往 [Issues 页面](https://github.com/zyfzsi/NinebotDash/issues) 描述现象并附上日志即可。

</details>

---

## 作者与交流

- **作者**：**@Fancy**（GitHub：[@zyfzsi](https://github.com/zyfzsi)）
- **抖音**：**`@Fancy`** · 抖音号：**`83193588408`**（扫码交流仪表主题与使用反馈）

<div align="center">
  <img src="assets/author-douyin.jpg" alt="作者 @Fancy 抖音名片（抖音号 83193588408）" width="240" />
</div>

---

## 致谢与参考项目

开发过程中参考了以下开源项目的协议分析与实践经验，在此致谢：

- **[xmz28/CarWithin](https://github.com/xmz28/CarWithin)**：参考其九号多尺寸仪表投屏协议（5 寸 H.264/UDP、4.3 寸 JPEG/UDP、7 寸 H.264/KCP）、UDP `5012/5013` 封包、默认网段与 BLE `0x23:0x71` 投屏开屏模式研究。
- **[xmz28/ninebot_pro](https://github.com/xmz28/ninebot_pro)**：参考其 Android 仪表 Wi-Fi Direct (P2P) 连接、心跳节拍与重连防抖实践。
- **[NinebotEnhance](https://github.com/lzl20110/NinebotEnhance)**：参考其 Android 高版本蓝牙（API 26–35）适配与投屏交互思路。
- **[skywind3000/kcp](https://github.com/skywind3000/kcp)**：参考 KCP 线协议规范实现 7 寸仪表零依赖 Swift / Kotlin 兼容客户端。
- **[patman15/aiobmsble](https://github.com/patman15/aiobmsble)**（Apache-2.0）、**[syssi/esphome-jk-bms](https://github.com/syssi/esphome-jk-bms)** 系列（Apache-2.0）与 **[yosle/ant-bms-ble](https://github.com/yosle/ant-bms-ble)**：参考其开源 BLE BMS 只读协议帧格式、UUID、校验算法、电流符号约定与测试向量，实现极空 / 嘉佰达 / 蚂蚁 / 达锂 / 天邦达保护板双端只读接入。
- **[liberty322/NinebotKey](https://github.com/liberty322/NinebotKey)**：仅作蓝牙离线凭证获取的第三方免费开源项目指路参考（与本项目无隶属关系，获取与使用风险自负）。
- **参与实车测试与日志反馈的车友**：感谢在 5 寸 / 4.3 寸 / 7 寸仪表、iOS / Android / 鸿蒙真机及小哈锂电上的实测反馈。

---

## 开源许可与免责声明

- **开源许可**：本项目采用 **[GNU General Public License v3.0 (GPL-3.0)](LICENSE)** 协议开源。任何修改或衍生分发均须遵循 GPL-3.0 协议要求保留版权声明与相同许可。
- **商标与非官方声明**：`Ninebot`、`Segway`、`九号` 及相关标识均为各自权利人的注册商标。本项目为独立第三方开源项目，与九号公司（Ninebot / Segway）及任何车辆制造商无隶属、合作、授权或背书关系。
- **骑行安全免责声明**：本软件按「原样（AS IS）」提供，仅作辅助骑行显示用途。实际车速、电量与行车安全请以车辆原厂显示及道路状况为准，骑行途中请遵守交通法规，切勿低头操作手机。
