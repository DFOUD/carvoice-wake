# 车机小爱唤醒 v1.0

[GitHub 仓库](https://github.com/DFOUD/carvoice-wake) · [MIT License](LICENSE) · 已测试：红米 K80 Ultra（HyperOS 4）+ RESO 7V + CarWith 4.0.23

作者：**DFOUD**（车主、实车测试）× **耄耋**（AI：逆向、开发、文档）

**RESO 7V 对头盔说「小爱同学」→ 直接唤醒车机 CarWith 上的小爱**

手机不弹窗、不用改装车机。未投屏或没连耳机时自动回退手机小爱。

![车机小爱唤醒 界面截图](screenshot.png)

---

## 已测试

- 手机：REDMI K80 Ultra（红米 K80 Ultra），澎湃 OS 4
- 耳机：RESO 7V（蓝牙名 `Reso_7V`）
- 车机：奇迹车机（Linux，自带无线 CarWith）
- CarWith：4.0.23-20261016（`com.miui.carlink`）
- 实测：投屏 + 耳机在线时，对头盔发语音命令 → 车机小爱引擎启动并从头盔 SCO 麦拾音；约 5 秒静音后自动释放；手机无弹窗

## 安装

1. 下载 [车机小爱唤醒-v1.0.apk](车机小爱唤醒-v1.0.apk) 到手机（约 29 KB）
2. 点击安装；首次会提示允许「安装未知来源应用」，允许即可
3. 桌面出现「车机小爱唤醒」图标（无图标可搜应用名）

## 三步开箱即用

1. **先连好**：手机无线连上 CarWith 投屏、RESO 7V 已连手机。  
   车机上打开 CarWith → **设置 → 音频设置 → 麦克风 → 选「手机」**。
2. **打开 App → 点「一键启用」**：  
   - 系统会申请「蓝牙」和「检测录音状态」权限（本 App 从不录音）；  
   - 随后弹出「选择要使用的应用」：先点 **车机小爱唤醒**，再点右下角的 **始终**。
3. 完成后 App 会显示：
   - CarWith 投屏：● 已连接
   - 头盔耳机：● Reso_7V
   - 语音入口：● 已就绪  
   按钮变为「已就绪 · 点此测试」。  
   之后对头盔说 **「小爱同学」**，等约 1 秒再说指令，车机屏上的小爱就会弹出来用头盔麦收音。

> 说明：第一次点「一键启用」时，系统选择框里选完 App 后还要点一下右下角的「始终」（不是「仅此一次」）；没设成「始终」的话，App 界面会显示「语音入口：○ 未设置」。

## 常见问题

| 情况 | 处理 |
|---|---|
| 点了一键启用没弹出选择框 | 检查是否已授予蓝牙权限；确认 CarWith 投屏和耳机都已连上。可再点一次 |
| 车机小爱弹出来了但听不到我说话 | 车机 CarWith 设置 → 音频设置 → 麦克风 → 选项改成「手机」 |
| 唤醒还是手机小爱在弹 | App 里「语音入口」若是 ○ 未设置，重新点「一键启用」并在系统弹窗里点「始终」 |
| 想恢复原来的默认助手 | 系统设置 → 应用 → 默认应用 → 语音助手/默认打开方式，改回「小爱同学」；或卸载本 App |
| 想暂停这个功能 | 在系统设置里把「语音命令 / 默认打开方式」改回小爱；或卸载 App |

## 权限说明（无联网权限）

- `BLUETOOTH_CONNECT`：查看已连接的头盔蓝牙通话设备
- `MODIFY_AUDIO_SETTINGS`：把手机通话音频路由临时切到头盔 SCO，结束后恢复
- `RECORD_AUDIO`：仅通过系统 API **观察**车机小爱是否开始拾音，用来判断何时释放 SCO；**App 不创建 AudioRecord、不保存不上传任何声音**
- 没有 `INTERNET` 权限，无广告、无统计、不联网

## 适用范围与说明

- 仅适配 **小米 CarWith**（`com.miui.carlink`）的导出语音服务；其它品牌车机/手机系统请先自测
- 实测车机为 Linux 系统自带 CarWith 无线连接；CarWith 版本不同可能行为不同
- 本工具为车主自制，非 RESO 官方产品；RESO 官方已收到把同样能力内置进 Reso Link 的反馈与方案

## 给 B 站视频用的简介 / 置顶评论（可直接复制）

```
头盔喊一句“小爱同学”，直接叫醒车机屏上的 CarWith 小爱！
以前 RESO 7V 唤醒的是手机小爱，骑行时还得掏手机。
这个小工具装上后：对头盔说“小爱同学”→ 车机 CarWith 小爱弹出来 → 用头盔麦说话、车机出声，手机全程不弹窗。

▸ 已实测：红米 K80 Ultra（澎湃OS 4）+ RESO 7V + 奇迹车机（Linux，自带无线 CarWith 4.0.23）
▸ 只适配小米 CarWith，其它机型自测
▸ 首次设置 30 秒：装 APK → 点“一键启用” → 系统弹窗选“车机小爱唤醒”→ 点“始终”；车机 CarWith 设置里把“麦克风”选成“手机”
▸ 没投屏/没连耳机时自动走手机小爱，不影响日常
▸ 无广告、无联网权限、不录音

APK 和详细说明看视频简介/评论区置顶。有车的车友可以先帮试试，评论区报机型和 CarWith 版本，方便继续适配。
```

## 文件

| 文件 | 说明 |
|---|---|
| `车机小爱唤醒-v1.0.apk` | 安装包（约 29 KB，自签名） |
| `app/src/com/carvoice/wake/MainActivity.java` | 一键启用界面与状态检测 |
| `app/src/com/carvoice/wake/WakeActivity.java` | 透明无界面的 VOICE_COMMAND 中转（SCO → CarWith VoiceService → 自动释放） |
| `app/AndroidManifest.xml` | 清单：权限、Launcher、VOICE_COMMAND 入口 |
| `LICENSE` | MIT |

源码共约 500 行 Java，单 Activity + 一个透明 Activity，无第三方库。

## 自行编译

零第三方依赖，用 JDK 17+、Android SDK `platforms;android-36` 与 `build-tools;36.0.0` 手动编译即可：

```bash
AJ=$ANDROID_HOME/platforms/android-36/android.jar
BT=$ANDROID_HOME/build-tools/36.0.0

# 1. 资源/清单 -> base apk
$BT/aapt2 link -o base.apk -I "$AJ" --manifest app/AndroidManifest.xml \
  --min-sdk-version 31 --target-sdk-version 35

# 2. 编译 Java
javac -source 17 -target 17 -encoding UTF-8 -classpath "$AJ" -d classes \
  $(find app/src -name '*.java')

# 3. classes -> dex
mkdir -p dex
$BT/d8 --release --lib "$AJ" --min-api 31 --output dex $(find classes -name '*.class')

# 4. 把 dex/classes.dex 放进 base.apk（zip），然后对齐并签名
zip -j base.apk dex/classes.dex
$BT/zipalign -p -f 4 base.apk aligned.apk
keytool -genkeypair -keystore carvoice.keystore -alias carvoice -storepass carvoice123 \
  -keypass carvoice123 -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=CarVoice Wake,O=CarVoice,C=CN"
$BT/apksigner sign --ks carvoice.keystore --ks-pass pass:carvoice123 \
  --key-pass pass:carvoice123 --out carvoice-wake-v1.0.apk aligned.apk
```

> 注：上面是 Linux/macOS 写法，Windows 下把路径改成反斜杠、用 PowerShell 逐条运行即可；`zip` 也可用 PowerShell 的 `Compress-Archive`/Python zipfile 代替。

## 工作原理（给开发者）

- `WakeActivity`（透明主题、无布局）在 `AndroidManifest` 里注册 `VOICE_COMMAND` / `VOICE_ASSIST` / `ASSIST` 动作，并设置 `android:priority="1000"`。首次需要用户在系统弹窗里把它设为「始终」。
- 收到唤醒时：读取 `Settings.Global.ucar_casting_state` 判断 CarWith 是否投屏；检查 `AudioManager.getMode()==MODE_NORMAL`；从 `AudioManager.getAvailableCommunicationDevices()` 里取蓝牙 SCO / BLE 耳机。
- 调用 `setCommunicationDevice(target)` 把通话音频切到 RESO；轮询 `getCommunicationDevice()`，稳定 300ms 后启动 `com.miui.carlink/com.xiaomi.voiceassistant.VoiceService`（action `com.miui.carlink.ACTION_DOCKER_VOICE_ICON_START_VOICE_ASSIST`）。
- 对比启动前后的 `getActiveRecordingConfigurations()`：出现新的 `MediaRecorder.AudioSource.MIC` 且输出设备为蓝牙 SCO 的录音时，说明车机小爱已开始拾音；这段录音结束 420ms 后调用 `clearCommunicationDevice()` 释放 SCO。最长保持 25 秒。
- 没投屏/没连耳机/正在通话时，把 `VOICE_COMMAND` 显式设包名 `com.miui.voiceassist` 交还手机小爱。

## 已知边界

- 依赖小米 CarWith 的私有组件（`com.miui.carlink` 导出服务、`ucar_casting_state` 设置），CarWith 版本/机型不同行为可能变化
- 连接时出现 `ACQUIRE_TIMEOUT` 一类超时：已把 SCO 等待上限设为 9 秒以覆盖冷启动慢的情况
- 其它品牌车机、iOS 未适配

## 贡献者

- **DFOUD** — 需求提出、设备提供、真机实测（REDMI K80 Ultra / RESO 7V / 奇迹车机）
- **耄耋（AI）** — 问题定位、CarWith 协议逆向、SCO 音频路由方案、App 实现、文档编写与开源发布  
  运行在 DeepSeek Harness 上的 AI 编程代理，模型标识 YMU-AUTO

## 致谢

- 灵感与早期 PoC 来自 「头盔语音桥（dev.resobridge）」实验；
- 感谢所有帮忙实测、反馈机型与 CarWith 版本的车友。
