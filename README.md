# HamRadio 3.2.2

Minecraft 内的多人业余无线电模拟。先让两台设备通上，再尝试双频、中继、短波、FT8 和卫星。

* Minecraft Java Edition：**26.2**
* Fabric Loader：**0.20.1 或更高**
* Java：**25**（源码构建 JDK 25）
* Fabric API：**0.161.0+26.2 或更高**
* Team Reborn Energy 5.0.0 已内置于主 JAR，无需另装
* 协议：Apache-2.0
* 仓库：[https://github.com/BA3MCP/HamRadio](https://github.com/BA3MCP/HamRadio)

模组只发送游戏数据，不接入现实射频、JTDX 或 WSJT-X，也不采集你的现实地理位置。

\---

## 本版本更新

### 3.2.2

**信道逻辑改为双频守候（UV‑K6 式）。** A、B 两路守候频道各自保存频率、模式、亚音、频差、步进、功率、静噪和尾音；接收同时守两个频率，各算一遍链路与噪声，取 SNR 更好的那路投递音频。发射、天调、驻波、耗电、FT8 排队与待发失效判定全部按当前频道走。以前是 A 只发、B 只收，现在两个频率都在收。

**「选 B 为 A」改为「A/B」。** 按钮作用等同于直接切换频率：按一下当前频道换到另一路，调谐、模式、频谱、S 表、驻波表跟着走；第一次按下时把当前频率复制成 B 再切过去。只有双段机出现这个按钮。

**频谱只显示当前频道。** 服务端峰值与客户端中心统一取当前守候频率，切 A/B 时清空瀑布。原来峰值按 A 计算、中心按 B 绘制，双频机上别人的信号常常落在窗口外。

**发射时的载波尖峰。** 基带 FFT 只在收到音频帧且未按讲时绘制，一发射就清屏。现在没有实时帧时改用服务端峰值按 ±8 kHz 合成一行，窗口内的载波额外画一根橙色标线，状态字从「基带待机」改为「载波峰值」。

**CTCSS／DCS 改为下拉菜单。** 信道页去掉「设 CTCSS Hz」「设 DCS」两个输入框按钮，换成 `CTCSS ▾`、`DCS ▾`：覆盖整页的 5 列列表、滚轮翻页、点一下即生效。CTCSS 列 50 个标准亚音（67.0–254.1 Hz），DCS 列 103 个标准码，首项都是「关」。

**信道可载入到另一侧。** 信道页新增「载入到 B」，双段机把当前信道载入另一路并直接切过去。

### 3.2.1（上一版）

**FT8 发射时长修正。** 由 0.6 秒（12 tick）改为 12.65 秒（253 tick），与 300 tick 的 15 秒时隙精确对齐。

**FT8 列表回显本台报文。** 前缀 `TX`、淡黄底色，与收到的信号区分。

**依赖版本约束放宽。** Fabric Loader、Minecraft、Fabric API 由精确匹配改为最低版本要求。

修正元数据作者字段。

### 3.2.0（更早，仍适用于本版）

|改动|说明|
|-|-|
|雨衰|改用 ITU‑R P.838 模型，按降雨强度计算，仅作用于 10 GHz 以上|
|传播细节|新增 SSB 群时延、八木天线高度因子、天线互耦|
|传播系数外置|移到 `data/hamradio/propagation.json`，可直接修改，无需重新编译|
|噪声默认值|默认使用乡村环境噪声|
|D‑STAR／C4FM|降级为仅载波|

### 升级到 3.2.2

1. 停服，备份整个世界、`config`、上一版主模组和已装扩展。
2. 双端移出旧主 JAR，放入 `hamradio-3.2.2.jar`。同一个 `mods` 不留两个主 JAR。
3. 保持原 Fabric API 和兼容扩展；不清存档、配置，不重开世界。
4. 无需预先打掉任何设备：保留注册 ID、设备身份、原有接线和兼容扩展入口。

旧天线或云台若提示净空不足，先按坐标清障、原地恢复；只有无法清障才拆迁该天线并只重接它的馈线。旧设备装过的外置天调留在原位，内置模式不依赖它，也不会自动返还。

**回退**：关闭双方，恢复旧 JAR、对应世界与配置备份。**不要用旧版直接打开 3.2.2 生成过的世界，回退请使用备份世界。**

\---

## 模组特性

* **按真机建模的 42 款电台。** 手台、车台、基地台、SDR 式分体机，机壳分屏、按键布局、屏幕分区各自对应原厂参考，共用一套功能页。
* **游戏内的模拟射频链路。** 天线增益随方向与极化变化，馈线按频率和线长扣损耗，建筑遮挡用有限方块采样估算，信号与噪声在同一频谱里竞争。
* **真实传播骨架。** 弯曲地球上的多层一至三跳天波、D 层吸收、地波、电离层散射、流星余迹散射、偶发 E、卫星转发，外加大气与空间天气事件。
* **完整的台站链。** 发电 → 储能 → 馈线 → 电台 → 天线，FE 计费，积灰与天气影响产量。
* **文字与图像通信。** AX.25 的 APRS 定位报文、30 秒时隙的 FT8 与自动应答、43 项模式的 SSTV。
* **双频守候。** A、B 两路同时接收，当前频道前有 ▶ 标记，「A/B」一键直接切换频率。
* **可视化。** 指针 S 表、驻波表、基带 FFT、瀑布、3K 眼镜的路径可视化、个人面板的电离层剖面。
* **不碰现实。** 不发真实射频、不进 APRS‑IS、不读现实坐标、不存语音；卫星轨道走公开 TLE。
* **可服务器化。** 无必需管理员命令，多人权限按方块交互判定，服主可用 `hamradio.json` 调传播、噪声、卫星观测点和 FT8 自动应答。

\---

## 实现的内容

### 设备

* 42 款电台：BaoFeng UV‑5R，泉盛 UV‑K5／K6，Yaesu FT‑60R／65R／70DR／4XR／25R、FT5DR、FT‑2980R、FT‑710、FT‑891、FT‑991A、FTDX10、FTDX101D、FTM‑300DR／500DR，Icom IC‑T10、IC‑V86／U86、IC‑2730A、IC‑705、IC‑7100、IC‑718、IC‑7300、IC‑7300MK2、IC‑7610、IC‑7760、IC‑905、IC‑9700、ID‑50A、ID‑52A PLUS，Kenwood TH‑D72A／D74A／D75A、TM‑V71A、TM‑D710GA、TS‑590SG／890S／990S，Xiegu G90。
* 手台 17 款共 34 个便携八木模型，统一按安装点放大 2 倍。
* 地面中继台（Yaesu DR‑2X 原型）、无线手咪、手台充电基座、个人面板、3K 眼镜、天调。

### 天线

* 水平半波偶极、正 V、倒 V、160 米专用倒 V、固定八木、GP 垂直地网、固定 U/V 双段、手台胶棒、手台便携八木、便携 HF、云台八木、微波抛物面。
* 架设预览：蓝色可用、红色受阻，多配置可切组，按最长配置检查净空，不覆盖方块。
* 固定天线可手动设方位／仰角或对准坐标；云台八木支持手动、天波／地波对准、卫星跟踪。

### 能源

* 太阳能板（1×2 格、高 1.5，仅白天）、小型风力发电机（1×1、高 5，昼夜）、储能电池（五段电量、顶灯指示）、充电基座。
* FE 计费：手台 `18 + ceil(8 × W)`，固定台与中继 `165 + ceil(5.5 × W)`，另计待机与线路损耗。
* 积灰衰减与天气波动（±7 EU/s）。

### 通信

* 波段：160／80‑75／60／40／30／20／17／15／12／10／6 m、2 m／1.25 m／70 cm／23 cm，游戏微波档 17 cm／13 cm／6 cm／3 cm。
* 模式：AM、USB、LSB、FM、NFM、CW、D‑STAR（仅载波）、C4FM（仅载波）、APRS、FT8。
* 8 个信道、频差、CTCSS、DCS、双频 A/B、步进 10 Hz–50 kHz。
* 内置／外置天调，游戏驻波上限 3:1（G90 10:1、IC‑705 外置 6:1）。
* 语音按讲、手咪、发射监听、SQL 0–9 静噪、CW 直键与外部电键、自定义尾音。
* APRS：2 m 1200 Bd、30 m 300 Bd，坐标报文，`WIDE1-1,WIDE2-1` 两跳转发。
* FT8：6 条标准报文模板、300 tick 时隙、40 tick 宽限、50 Hz 队列容差、自动应答与 RRR 偏好。
* SSTV：43 项模式，含 Robot、AVT、Martin、Scottie、Wraase、PD、Pasokon、MP／MR／ML、MP‑N、MC‑N。
* 卫星：ISS、SO‑50、AO‑123、AO‑7 Mode B、FO‑29、AO‑73、JO‑97、RS‑44、SO‑131，SGP4 预测。

### 观察与模拟

* 3K 眼镜：直达、遮挡、地波、单／双／三跳天波、散射、偶发 E、中继两段、卫星示意，2048 格内同步最近 32 条。
* 指针 S 表（短波 S9 = −73 dBm、30 MHz 以上 −93 dBm）、驻波表、平均／峰值、基带 FFT ±8 kHz、宽带估算 ±25 kHz。
* 空间天气七类事件、电离层剖面视图、流星与流星雨、行进电离层扰动。

\---

## 玩法

### 1\. 两台手台，先通上

1. 工作台做一台双段手台加一根胶棒，或从「HamRadio」创造分类取。
2. 手持手台右键，到「电台」点「胶棒」安装。
3. 双方「调谐」输入 **145.500 MHz**、**FM**，频差 0、CTCSS／DCS 关闭、静噪低档。
4. 「电台」启用麦克风，按住 **B** 说话，松手。

站得近一点，别隔在厚地下室两侧。有 RX 却听不见，先查游戏音量、音频设备和亚音。

### 2\. 从手台搭到固定台站

1. 平地立风机或露天放太阳能板，摆储能电池。
2. 用电线连接 **发电设备 → 电池**，再从电池接 **电台／基座**。不能一段发电机直连电台代替储能。
3. 打开储能开关，确认顶灯绿、电量条正常，再开台机。
4. 选与波段匹配的天线，无遮挡处预览（蓝色）后放下。
5. 拿同轴线卷点台机和天线，自动分配端口。
6. 从 **14.200 MHz USB** 开始双固定台测试，用天调确认发射机端 SWR。

距离变大时依次看天线方向、馈线损耗、遮挡、游戏电离层和信噪，而不是只拉高功率。

### 3\. 双频守候与中继

* 双段机两路守候同时收，▶ 标在当前频道前；点「A/B」直接换当前频道，调谐、频谱、S 表、发射跟着走。
* 想做分频操作，把两路设成不同频率，需要发哪一路就切到哪一路再按讲。
* 地面中继独立 TX／RX 端口各接一副天线，先 TX 后 RX。中继页设同一波段内的上行、下行频率和 CTCSS。
* 中继只转发一次，不循环级联；结束时五个 20 ms 空白帧，期间保持 RX。

### 4\. 短波、天调与空间天气

* 20 m 用 14.200 MHz USB，天线按 20 m 设好，天调匹配后看驻波表。
* 传播吃游戏时钟：一个昼夜 24,000 tick，约 20 分钟现实时间，等效约 72 倍日变化。
* 太阳活动增强抬 F 层，耀斑增吸收，地磁暴压临界频率，偶发 E 偶尔让 6 m 单跳。
* 个人面板的「当前电离层」显示电子密度切片，橙点是流星余迹剖面。

### 5\. FT8

1. 「电台」设本台呼号与网格（`FN20`／`FN20aa`／`FN20aa12`）。
2. 同频切 FT8，双频机同时核对 B 的接收频率与调制。
3. 「报文」页选 CQ 或直接点 Tx 排队，等下一个 300 tick 边界。
4. 自己发出的报文以 `TX` 前缀、淡黄底色回到列表，能直接看出真实发出了什么。

### 6\. APRS

2 m 调到同一 144–148 MHz 频点切 APRS，或在短波上 10.1476 MHz。填呼号、写 1–45 字报文，正文自动附游戏坐标 `\\\\\\\[x,z]`。要数字转发就选 `WIDE1-1,WIDE2-1`，中间的台必须同频、通电、开「分组转发」。

### 7\. SSTV 传图

「报文」旁的 SSTV 页导入图片（PNG／JPEG／BMP／GIF 首帧，≤16 MiB、≤1200 万像素），选模式发射；接收侧开「收听开关」，解码完整后「保存 PNG」。图片和本地路径都留在客户端。

### 8\. 卫星与《追星》

1. 合成个人面板，进《追星》选星，看上下行、仰角与过境。
2. ISS 例：上行 145.990 MHz、下行 437.800 MHz、CTCSS 67.0 Hz，便携八木；上行放 A，切到 A 再按讲，B 上的下行同时能听到。
3. 线性星要单边带：AO‑7 Mode B 上行 LSB 下行 USB，FO‑29 上行 145.900–146.000 LSB、下行 435.800–435.900 USB。
4. 云台八木可在电台端选同一颗星自动跟踪，不改频、不按讲。

胶棒只能收，不能上星发射。

### 9\. 戴眼镜看电波

3K 眼镜合成：铁锭、玻璃、铁锭 / 玻璃、红石粉、玻璃。主手对空右键进入观察，右键或收起退出。青绿直达、红为遮挡、嫩绿地波、青蓝／蓝／淡紫为单／双／三跳天波、粉紫散射、暖金流星、浅青绿偶发 E、橙中继两段、紫卫星示意。它不显示报文、呼号或语音。

\---

## 现在还不能做的事

* 不接现实电台、声卡发射、JTDX／WSJT‑X、APRS‑IS。
* 不读取或转换现实地理位置；卫星观测点是服务器配置的固定坐标。
* 没有固件仿真、完整电磁求解、实时电离层或地区统计；轨道预测不是实时测量。
* D‑STAR／C4FM 只有载波，没有语音内容。
* 数字 SSTV 不在范围。
* 不支持 1.20.1、网易版、NeoForge、基岩版。

\---

## 文档链接

* 仓库主页与完整手册：[https://github.com/BA3MCP/HamRadio](https://github.com/BA3MCP/HamRadio)
* 中文 README（本文件的事实来源）：[https://github.com/BA3MCP/HamRadio/blob/main/README.md](https://github.com/BA3MCP/HamRadio/blob/main/README.md)
* APRS 细节：[https://github.com/BA3MCP/HamRadio/blob/main/art/docs/APRS.md](https://github.com/BA3MCP/HamRadio/blob/main/art/docs/APRS.md)
* 音频设计（音色、滤波、SNR 门限、SSTV 模式核对）：[https://github.com/BA3MCP/HamRadio/blob/main/art/docs/AUDIO-DESIGN.md](https://github.com/BA3MCP/HamRadio/blob/main/art/docs/AUDIO-DESIGN.md)
* Fabric 兼容边界（Tech Reborn 供电等级与接法验证范围）：[https://github.com/BA3MCP/HamRadio/blob/main/art/docs/FABRIC-COMPATIBILITY.md](https://github.com/BA3MCP/HamRadio/blob/main/art/docs/FABRIC-COMPATIBILITY.md)
* 3.2.0 传播模型：[https://github.com/BA3MCP/HamRadio/blob/main/art/docs/PROPAGATION-3.2.0.md](https://github.com/BA3MCP/HamRadio/blob/main/art/docs/PROPAGATION-3.2.0.md)
* 功能与常见问题（同目录另一份文档）：`HamRadio-3.2.2-功能说明与常见问题.md`

**前置与可选同装**

* Fabric API 0.161.2+26.2：[https://modrinth.com/mod/fabric-api/version/0.161.2+26.2](https://modrinth.com/mod/fabric-api/version/0.161.2+26.2)
* Core Utilities 2.0.4（Fabric 26.2）：[https://www.curseforge.com/minecraft/mc-mods/core-utilities/files/9774037](https://www.curseforge.com/minecraft/mc-mods/core-utilities/files/9774037)
* Tech Reborn 6.1.1（Fabric 26.2）：[https://modrinth.com/mod/techreborn/version/YsPVZIsK](https://modrinth.com/mod/techreborn/version/YsPVZIsK)
* RebornCore 6.1.1：[https://modrinth.com/mod/reborncore/version/xiERLsCF](https://modrinth.com/mod/reborncore/version/xiERLsCF)

**物理与卫星参考**

* ITU‑R P.533：[https://www.itu.int/rec/R-REC-P.533/en](https://www.itu.int/rec/R-REC-P.533/en)
* NOAA 电离层：[https://www.spaceweather.gov/phenomena/ionosphere](https://www.spaceweather.gov/phenomena/ionosphere)
* NOAA 太阳耀斑与无线电黑障：[https://www.spaceweather.gov/phenomena/solar-flares-radio-blackouts](https://www.spaceweather.gov/phenomena/solar-flares-radio-blackouts)
* NOAA 地磁暴：[https://www.spaceweather.gov/phenomena/geomagnetic-storms](https://www.spaceweather.gov/phenomena/geomagnetic-storms)
* NOAA 太阳辐射风暴：[https://www.spaceweather.gov/phenomena/solar-radiation-storm](https://www.spaceweather.gov/phenomena/solar-radiation-storm)
* ARISS 现状：[https://www.ariss.org/current-status-of-iss-stations.html](https://www.ariss.org/current-status-of-iss-stations.html)
* AMSAT 状态：[https://www.amsat.org/status/](https://www.amsat.org/status/)
* AMSAT 线性转发器：[https://www.amsat.org/live-linear-satellites/](https://www.amsat.org/live-linear-satellites/)
* CelesTrak 根数：[https://celestrak.org/NORAD/elements/](https://celestrak.org/NORAD/elements/)
* Icom IC‑7760 产品资料：[https://www.icomjapan.com/lineup/products/IC-7760/](https://www.icomjapan.com/lineup/products/IC-7760/)

\---

## 画廊

> 下列文件名对应 `gallery/` 目录。截图尚未随本文件提供，把同名的 PNG 放进该目录即可正常显示；建议 1920×1080 全屏、默认 GUI 缩放、关闭画面滤镜，保留右下角的模组状态提示。
>
> 提示：文件名为 `gallery/01-handheld.png` 这样的形式，编号决定顺序。

!\[两台手台在 145.500 MHz FM 上互呼](gallery/01-handheld.png)
**两台手台互呼。** 两位玩家手持手台、装胶棒天线，调谐页显示 145.500 MHz FM，一人按讲、一人看到 RX 与频谱峰值。配一句短评：这就是最短的一条链路。

!\[固定台站全景：风机、太阳能板、电池、台机、八木](gallery/02-station.png)
**固定台站。** 同一画面里能看到风力发电机、太阳能板、储能电池和一台 HF 台机，同轴线连到八木。展示"发电 → 电池 → 电台 → 天线"这条链。

!\[调谐页：指针 S 表、频谱与瀑布](gallery/03-tuning.png)
**调谐页。** 指针表、频谱峰、瀑布纹路同框，顶部是频率、模式、功率与收发状态。说明 S9 参考与 dBFS 不是一回事。

!\[驻波表与天调匹配成功](gallery/04-swr.png)
**天调匹配。** 内圈 SWR 刻度从失配回到 1.x:1，电台页显示"HF 天调匹配成功"。对照一张匹配前的读数更有说服力。

!\[地面中继：TX 与 RX 两副天线](gallery/05-repeater.png)
**地面中继。** 中继方块接两副天线、一根供电线，中继页显示上下行频率与 CTCSS。配文说明只转发一次。

!\[FT8 报文页：TX 前缀淡黄底色的本台报文](gallery/06-ft8.png)
**FT8。** 报文列表里能看到自己的 `TX CQ ...` 条目和收到的对方条目，右侧是 Tx1–Tx6 序列。TX 回显特写。

!\[SSTV 收发：进度条与已解码图像预览](gallery/07-sstv.png)
**SSTV。** 一半是发射进度，一半是接收端刚解出的图像预览，底部是"保存 PNG"按钮。

!\[3K 眼镜：单跳天波与卫星示意路径](gallery/08-glasses.png)
**3K 眼镜。** 视野里同时出现青蓝单跳天波折线和紫色卫星方向示意，天线在地面上。这是最能一眼说明"传播是算出来的"的一张。

!\[个人面板：当前电离层剖面](gallery/09-ionosphere.png)
**电离层剖面。** 左太阳、右地球，D／E／F1／F2 分层的蓝点，橙点为流星余迹投影。配文说明示意图放大不改变通联条件。

!\[《追星》：卫星过境与天空绿色四短角](gallery/10-satellite.png)
**《追星》。** 左边是卫星页的仰角与倒计时，右边是抬头看到的绿色四短角准星。FM 卫星上行 145.990 / 下行 437.800 MHz。

!\[云台八木指向与操控面板](gallery/11-rotator.png)
**云台八木。** 八木转向中的姿态，面板上实际角与目标角并列，卫星跟踪标签可见。

\---

## 验证边界

已通过 Gradle 构建、加载器元数据、Minecraft 目标版本和 Java 字节码检查；已完成游戏启动和游戏内功能测试。

APRS、指针 S 表、FFT 瀑布、3.2.0 起新增的传播与噪声相关改动仅做离线检查。界面实机布局、实际联机、硬件电键和声卡、Core Utilities、Tech Reborn 与 RebornCore 的同装玩法及帧率已测。Tech Reborn 供电等级和接法的验证边界见 `art/docs/FABRIC-COMPATIBILITY.md`。

文中频率、功率、驻波上限、耗电为游戏参数，与原厂规格无关。**不要在真正的硬件上照抄游戏频率。**

