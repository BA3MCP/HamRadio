# HamRadio — 业余无线电：空中联络

在 Minecraft 里架一台真的电台。42 款按原厂面板建模的手台、车台、基地台，天波按弯曲地球的一至三跳算，雨衰ITU-R P.838，APRS AX.25，FT8 15 秒时隙排队，SSTV 有 43 项模式。你按下的每一次 PTT 都要过天线增益、馈线损耗和建筑遮挡。

* **42 款电台**：UV-5R、UV-K5/K6、FT-710、IC-7300、TS-990S…… 机壳分屏、按键布局、屏幕分区各自对应原厂
* **传播是真的**：D 层吸收、地波、电离层散射、流星余迹、偶发 E、卫星转发、自由空间损耗，外加大气与空间天气
* **台站是完整的**：发电 → 储能 → 馈线 → 电台 → 天线，FE 计费，积灰和天气会压低产量
* **不碰现实**：不发真实射频、不进 APRS-IS、不读你的坐标，卫星轨道走公开 TLE
* **能当服务器玩**：无必需管理员命令，多人权限按方块交互判定

Minecraft 26.2 / Fabric Loader 0.20.1 / Java 25，Apache-2.0

### 3.2.3

* **在 B 上做的改动会生效**：选中 B 后设频率、改模式、选亚音、调频差、改步进、功率、静噪和尾音，退回 A 时不再被覆盖回旧值；A 的数据照旧原样保留。
* **CTCSS／DCS 列表整页覆盖**：列表改在按钮之后绘制，铺满整页、不再被「下一信道／存储／载入／中继切换」压住；行数按窗口高度算，滚轮翻页与点选命中用同一套行距。
* **发射时频谱出现载波**：按讲即由服务端送出载波峰值，不再要求通过发射门限；客户端在峰值表缺这一条时补上自己的发射峰。载波因中继频差落在 ±25 kHz 之外时，窗口左右边缘各画一条暗橙短标。

### 3.2.2

* **信道逻辑改为双频守候**（UV‑K6 式）：A、B 两个守候频道各自保存频率、模式、亚音、频差、步进、功率、静噪和尾音，接收同时守两个频率，谁的信号好就听谁；发射、天调、驻波、耗电、FT8 排队与待发判定都按当前频道走。
* **A/B 按钮**：「调谐」页原来的「选 B 为 A」换成「A/B」，作用等同于直接切换频率；第一次按下时把当前频率复制成 B 再切过去。按钮只出现在双段机上。
* **频谱只显示当前频道**：服务端峰值与客户端中心统一取当前守候频率，切 A/B 时清空瀑布，不再出现按 A 计算、按 B 绘制导致峰值落在窗口外的情况。
* **发射时显示载波尖峰**：没有实时基带帧（发射中或静默）时用服务端峰值按 ±8 kHz 合成一行，窗口内的峰值额外画一根橙色标线，状态字从「基带待机」改为「载波峰值」。
* **CTCSS／DCS 下拉菜单**：信道页的「设 CTCSS Hz」「设 DCS」换成 `CTCSS ▾`、`DCS ▾`，5 列列表、滚轮翻页、点选即生效；CTCSS 列 50 个标准亚音，DCS 列 103 个标准码，首项都是「关」。
* **信道载入到另一侧**：信道页新增「载入到 B」，双段机可把当前信道载入另一侧并直接切过去。

### 3.2.1

* **FT8 发射时长修正**：由 0.6 秒（12 tick）改为 12.65 秒（253 tick），与 300 tick 的 15 秒时隙精确对齐，发射状态和音频不再刚响即断。
* **FT8 列表回显本台报文**：发射后在报文列表显示自己发出的 CQ／通联报文，前缀 `TX`、淡黄底色，与收到的信号区分，方便确认真实发出了什么。
* **依赖版本约束放宽**：Fabric Loader、Minecraft、Fabric API 由精确匹配改为最低版本要求，更新版加载器和 API 不再被拒绝加载。
* 修正元数据作者字段。

### 3.2.0

* 雨衰改用 **ITU‑R P.838** 模型，按降雨强度计算，仅作用于 10 GHz 以上。
* 新增 SSB 群时延、八木天线高度因子、天线互耦。
* 传播系数外置到 `data/hamradio/propagation.json`，可直接修改，无需重新编译。
* 默认使用乡村环境噪声。
* D‑STAR／C4FM 降级为仅载波。

## 模组特性

* **按真机建模的 42 款电台。** 手台、车台、基地台、SDR 式分体机，机壳分屏、按键布局、屏幕分区各自对应原厂参考，共用一套功能页。
* **游戏内的模拟射频链路。** 天线增益随方向与极化变化，馈线按频率和线长扣损耗，建筑遮挡用有限方块采样估算，信号与噪声在同一频谱里竞争。
* **真实传播骨架。** 弯曲地球上的多层一至三跳天波、D 层吸收、地波、电离层散射、流星余迹散射、偶发 E、卫星转发，外加大气与空间天气事件。
* **完整的台站链。** 发电 → 储能 → 馈线 → 电台 → 天线，FE 计费，积灰与天气影响产量。
* **文字与图像通信。** AX.25 的 APRS 定位报文、30 秒时隙的 FT8 与自动应答、43 项模式的 SSTV。
* **双频守候。** A、B 两路同时接收，当前频道前有 ▶ 标记，「A/B」一键直接切换频率，在任一路上改的频率与亚音都会写回该路。
* **可视化。** 指针 S 表、驻波表、基带 FFT、瀑布、3K 眼镜的路径可视化、个人面板的电离层剖面。
* **不碰现实。** 不发真实射频、不进 APRS‑IS、不读现实坐标、不存语音；卫星轨道走公开 TLE。
* **可服务器化。** 无必需管理员命令，多人权限按方块交互判定，服主可用 `hamradio.json` 调传播、噪声、卫星观测点和 FT8 自动应答。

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

### 机型扩展

机型扩展入口为 `hamradio:models\\\\\\\\\\\\\\\_v1`（`radio.api.ModelExtension`，API 1）。将兼容扩展的同一 JAR 放入双端 `mods`；硬锁某个主模组版本的扩展须与该版本配套使用。卸载前取回基座内物品、关闭服务器、备份世界再从双端移除模组；移除后自定义设备和接线不能保留。

### 42 款电台：原厂资料、实体资源和操作页对照

这一表格记录机身外观参考。电台直接使用通用功能页。`item/` 和 `block/` 是主 JAR 的 `assets/hamradio/models/` 下的模型；台机烧毁模型在 `special/`，手台附件与基座组合在 `item/`。驻波列是游戏显示方案；独立的游戏诊断不是原机面板仪表。部分机型的原厂完整照片未能取得，侧背板与铭牌作像素化近似；资料入口不等于逐机照片已全数核验。

|模组 ID（`hamradio:`）|机壳与分屏|模型与贴图|实体面板上的主要控件|驻波位置|厂商资料|
|-|-|-|-|-|-|
|`uv\\\\\\\\\\\\\\\_5r`|左座／数字键／横栅  1 屏区|`item/uv\\\\\\\\\\\\\\\_5r`  `radio30/uv\\\\\\\\\\\\\\\_5r.png`|MENU、▲、▼、A/B|仅游戏诊断|[BaoFeng UV‑5R](https://www.baofengradio.com/products/uv‑5r)|
|`uv\\\\\\\\\\\\\\\_k5`|左座／数字键／冲孔格栅  1 屏区|`item/uv\\\\\\\\\\\\\\\_k5`  `radio30/uv\\\\\\\\\\\\\\\_k5.png`|M、▲、▼、A/B|仅游戏诊断|[泉盛资料入口](http://www.qsfj.com/)|
|`uv\\\\\\\\\\\\\\\_k6`|左座／数字键／冲孔格栅  1 屏区|`item/uv\\\\\\\\\\\\\\\_k6`  `radio30/uv\\\\\\\\\\\\\\\_k6.png`|M、▲、▼、A/B|仅游戏诊断|[泉盛资料入口](http://www.qsfj.com/)|
|`ft\\\\\\\\\\\\\\\_60r`|左座／数字键／阶梯格栅  1 屏区|`item/ft\\\\\\\\\\\\\\\_60r`  `radio30/ft\\\\\\\\\\\\\\\_60r.png`|V/M、▲、▼、BAND|仅游戏诊断|[Yaesu 业余台资料／手册入口](https://www.yaesu.com/)|
|`ft\\\\\\\\\\\\\\\_65r`|左座／数字键／横栅  1 屏区|`item/ft\\\\\\\\\\\\\\\_65r`  `radio30/ft\\\\\\\\\\\\\\\_65r.png`|F、▲、▼、V/M|仅游戏诊断|[Yaesu 业余台资料／手册入口](https://www.yaesu.com/)|
|`ft\\\\\\\\\\\\\\\_70dr`|左座／数字键／阶梯格栅  1 屏区|`item/ft\\\\\\\\\\\\\\\_70dr`  `radio30/ft\\\\\\\\\\\\\\\_70dr.png`|MODE、BAND、V/M、DIAL|仅游戏诊断|[Yaesu 业余台资料／手册入口](https://www.yaesu.com/)|
|`ft5dr`|左座／触屏／横栅  1 屏区|`item/ft5dr`  `radio30/ft5dr.png`|A/B、MODE、BAND、V/M|仅游戏诊断|[Yaesu 业余台资料／手册入口](https://www.yaesu.com/)|
|`ft\\\\\\\\\\\\\\\_4xr`|左座／数字键／阶梯格栅  1 屏区|`item/ft\\\\\\\\\\\\\\\_4xr`  `radio30/ft\\\\\\\\\\\\\\\_4xr.png`|F、▲、▼、BAND|仅游戏诊断|[Yaesu 业余台资料／手册入口](https://www.yaesu.com/)|
|`ft\\\\\\\\\\\\\\\_25r`|左座／数字键／阶梯格栅  1 屏区|`item/ft\\\\\\\\\\\\\\\_25r`  `radio30/ft\\\\\\\\\\\\\\\_25r.png`|F、▲、▼、V/M|仅游戏诊断|[Yaesu 业余台资料／手册入口](https://www.yaesu.com/)|
|`id\\\\\\\\\\\\\\\_50a`|左座／导航键／横栅  1 屏区|`item/id\\\\\\\\\\\\\\\_50a`  `radio30/id\\\\\\\\\\\\\\\_50a.png`|MODE、ENT、V/M、BAND|仅游戏诊断|[Icom ID‑50A](https://www.icomjapan.com/lineup/products/ID‑50A/)|
|`id\\\\\\\\\\\\\\\_52a\\\\\\\\\\\\\\\_plus`|左座／导航键／横栅  1 屏区|`item/id\\\\\\\\\\\\\\\_52a\\\\\\\\\\\\\\\_plus`  `radio30/id\\\\\\\\\\\\\\\_52a\\\\\\\\\\\\\\\_plus.png`|MODE、ENT、QUICK、BAND|仅游戏诊断|[Icom ID‑52APLUS](https://www.icomjapan.com/lineup/products/ID‑52APLUS/)|
|`ic\\\\\\\\\\\\\\\_t10`|左座／精简键／横栅  1 屏区|`item/ic\\\\\\\\\\\\\\\_t10`  `radio30/ic\\\\\\\\\\\\\\\_t10.png`|MODE、▲、▼、V/M|仅游戏诊断|[Icom IC‑T10](https://www.icomjapan.com/lineup/products/IC‑T10/)|
|`ic\\\\\\\\\\\\\\\_v86`|左座／精简键／竖栅  1 屏区|`item/ic\\\\\\\\\\\\\\\_v86`  `radio30/ic\\\\\\\\\\\\\\\_v86.png`|V/M、▲、▼、SQL|仅游戏诊断|[Icom IC‑V86](https://www.icomjapan.com/lineup/products/IC‑V86/)|
|`ic\\\\\\\\\\\\\\\_u86`|左座／精简键／竖栅  1 屏区|`item/ic\\\\\\\\\\\\\\\_u86`  `radio30/ic\\\\\\\\\\\\\\\_u86.png`|V/M、▲、▼、SQL|仅游戏诊断|[Icom 设备支持](https://www.icomjapan.com/support/)|
|`th\\\\\\\\\\\\\\\_d72a`|右座／数字键／冲孔格栅  1 屏区|`item/th\\\\\\\\\\\\\\\_d72a`  `radio30/th\\\\\\\\\\\\\\\_d72a.png`|MENU、ENT、A/B、BAND|仅游戏诊断|[Kenwood 业余无线电手册入口](https://www.kenwood.com/i/products/info/amateur.html)|
|`th\\\\\\\\\\\\\\\_d74a`|右座／数字键／阶梯格栅  1 屏区|`item/th\\\\\\\\\\\\\\\_d74a`  `radio30/th\\\\\\\\\\\\\\\_d74a.png`|MENU、ENT、A/B、MODE|仅游戏诊断|[Kenwood 业余无线电手册入口](https://www.kenwood.com/i/products/info/amateur.html)|
|`th\\\\\\\\\\\\\\\_d75a`|右座／数字键／阶梯格栅  1 屏区|`item/th\\\\\\\\\\\\\\\_d75a`  `radio30/th\\\\\\\\\\\\\\\_d75a.png`|MENU、ENT、A/B、MODE|仅游戏诊断|[Kenwood 业余无线电手册入口](https://www.kenwood.com/i/products/info/amateur.html)|
|`ic\\\\\\\\\\\\\\\_2730a`|分体  1 屏区|`block/ic\\\\\\\\\\\\\\\_2730a`  `radio30/ic\\\\\\\\\\\\\\\_2730a.png`|DIAL、MAIN、V/M、BAND、SQL、DIAL|仅游戏诊断|[Icom IC‑2730A](https://www.icomjapan.com/lineup/products/IC‑2730A/)|
|`ic\\\\\\\\\\\\\\\_705`|便携  1 屏区|`block/ic\\\\\\\\\\\\\\\_705`  `radio30/ic\\\\\\\\\\\\\\\_705.png`|AF/SQL、TUNING、MENU、MODE、BAND|屏内条形驻波|[Icom IC‑705](https://www.icomjapan.com/lineup/products/IC‑705/)|
|`ic\\\\\\\\\\\\\\\_7100`|分体  1 屏区|`block/ic\\\\\\\\\\\\\\\_7100`  `radio30/ic\\\\\\\\\\\\\\\_7100.png`|TUNING、MENU、MODE、BAND、AF/SQL|屏内条形驻波|[Icom IC‑7100USA](https://www.icomjapan.com/lineup/products/IC‑7100USA/)|
|`ic\\\\\\\\\\\\\\\_718`|正面扬声器  1 屏区|`block/ic\\\\\\\\\\\\\\\_718`  `radio30/ic\\\\\\\\\\\\\\\_718.png`|AF、RF、TUNING、MODE、BAND、V/M|屏内条形驻波|[Icom IC‑718](https://www.icomjapan.com/lineup/products/IC‑718/)|
|`ic\\\\\\\\\\\\\\\_7300`|台式散热  1 屏区|`block/ic\\\\\\\\\\\\\\\_7300`  `radio30/ic\\\\\\\\\\\\\\\_7300.png`|POWER、AF/RF、TUNE、TUNING、MENU、MODE、BAND|屏内条形驻波|[Icom IC‑7300EUR](https://www.icomjapan.com/lineup/products/IC‑7300EUR/)|
|`ic\\\\\\\\\\\\\\\_7300mk2`|台式散热  1 屏区|`block/ic\\\\\\\\\\\\\\\_7300mk2`  `radio30/ic\\\\\\\\\\\\\\\_7300mk2.png`|POWER、AF/RF、TUNE、TUNING、MENU、MODE、BAND|屏内条形驻波|[Icom IC‑7300MK2](https://www.icomjapan.com/lineup/products/IC‑7300MK2/)|
|`ic\\\\\\\\\\\\\\\_7610`|台式散热  1 屏区|`block/ic\\\\\\\\\\\\\\\_7610`  `radio30/ic\\\\\\\\\\\\\\\_7610.png`|POWER、AF/RF、TUNE、TUNING、MAIN、MENU、BAND、MODE|屏内条形驻波|[Icom IC‑7610](https://www.icomjapan.com/lineup/products/IC‑7610/)|
|`ic\\\\\\\\\\\\\\\_7760`|分体  2 屏区|`block/ic\\\\\\\\\\\\\\\_7760`  `radio30/ic\\\\\\\\\\\\\\\_7760.png`|POWER、MENU、MODE、BAND、TUNING、TUNE、AF/RF|屏内条形驻波|[Icom IC‑7760](https://www.icomjapan.com/lineup/products/IC‑7760/)|
|`ic\\\\\\\\\\\\\\\_905`|分体  1 屏区|`block/ic\\\\\\\\\\\\\\\_905`  `radio30/ic\\\\\\\\\\\\\\\_905.png`|AF SQL、TUNING、MENU、BAND、MODE|屏内条形驻波|[Icom IC‑905](https://www.icomjapan.com/lineup/products/IC‑905/)|
|`ic\\\\\\\\\\\\\\\_9700`|台式散热  1 屏区|`block/ic\\\\\\\\\\\\\\\_9700`  `radio30/ic\\\\\\\\\\\\\\\_9700.png`|POWER、AF/RF、TUNING、MAIN、MENU、MODE、BAND|屏内条形驻波|[Icom IC‑9700](https://www.icomjapan.com/lineup/products/IC‑9700/)|
|`ft\\\\\\\\\\\\\\\_2980r`|车台散热  1 屏区|`block/ft\\\\\\\\\\\\\\\_2980r`  `radio30/ft\\\\\\\\\\\\\\\_2980r.png`|VOL、SQL、DIAL、MHz、REV、D/M|仅游戏诊断|[Yaesu 业余台资料／手册入口](https://www.yaesu.com/)|
|`ft\\\\\\\\\\\\\\\_710`|台式散热  1 屏区|`block/ft\\\\\\\\\\\\\\\_710`  `radio30/ft\\\\\\\\\\\\\\\_710.png`|POWER、AF、TUNE、FUNC、TUNING、MODE、BAND|屏内条形驻波|[Yaesu 业余台资料／手册入口](https://www.yaesu.com/)|
|`ft\\\\\\\\\\\\\\\_891`|分体  1 屏区|`block/ft\\\\\\\\\\\\\\\_891`  `radio30/ft\\\\\\\\\\\\\\\_891.png`|A/B、TUNING、MULTI、A、B、C|屏内条形驻波|[Yaesu 业余台资料／手册入口](https://www.yaesu.com/)|
|`ft\\\\\\\\\\\\\\\_991a`|台式散热  1 屏区|`block/ft\\\\\\\\\\\\\\\_991a`  `radio30/ft\\\\\\\\\\\\\\\_991a.png`|POWER、AF/RF、TUNING、TUNE、MODE、BAND、F/M|屏内条形驻波|[Yaesu 业余台资料／手册入口](https://www.yaesu.com/)|
|`ftdx10`|台式散热  1 屏区|`block/ftdx10`  `radio30/ftdx10.png`|TUNING、AF、TUNE、POWER、MODE、BAND、FUNC|屏内条形驻波|[Yaesu 业余台资料／手册入口](https://www.yaesu.com/)|
|`ftdx101d`|台式散热  1 屏区|`block/ftdx101d`  `radio30/ftdx101d.png`|POWER、AF、TUNE、MAIN、SUB、MODE、BAND、FUNC|屏内指针驻波|[Yaesu 业余台资料／手册入口](https://www.yaesu.com/)|
|`ftm\\\\\\\\\\\\\\\_300dr`|分体  1 屏区|`block/ftm\\\\\\\\\\\\\\\_300dr`  `radio30/ftm\\\\\\\\\\\\\\\_300dr.png`|DIAL、DIAL、BAND、MODE、V/M、A/B|仅游戏诊断|[Yaesu 业余台资料／手册入口](https://www.yaesu.com/)|
|`ftm\\\\\\\\\\\\\\\_500dr`|分体  1 屏区|`block/ftm\\\\\\\\\\\\\\\_500dr`  `radio30/ftm\\\\\\\\\\\\\\\_500dr.png`|DIAL、VOL、BAND、GM、MODE、A/B|仅游戏诊断|[Yaesu 业余台资料／手册入口](https://www.yaesu.com/)|
|`g90`|分体  1 屏区|`block/g90`  `radio30/g90.png`|AF、TUNING、TUNE、MODE、BAND、FUNC|屏内条形驻波|[Xiegu G90 产品资料](https://xiegu.eu/product/xiegu‑g90/)|
|`tm\\\\\\\\\\\\\\\_v71a`|分体  1 屏区|`block/tm\\\\\\\\\\\\\\\_v71a`  `radio30/tm\\\\\\\\\\\\\\\_v71a.png`|DIAL、VOL SQL、BAND、VFO、MR、F|仅游戏诊断|[Kenwood 业余无线电手册入口](https://www.kenwood.com/i/products/info/amateur.html)|
|`tm\\\\\\\\\\\\\\\_d710ga`|分体  1 屏区|`block/tm\\\\\\\\\\\\\\\_d710ga`  `radio30/tm\\\\\\\\\\\\\\\_d710ga.png`|DIAL、VOL、A/B、VFO、MR、F、MSG|仅游戏诊断|[Kenwood 业余无线电手册入口](https://www.kenwood.com/i/products/info/amateur.html)|
|`ts\\\\\\\\\\\\\\\_590sg`|台式散热  1 屏区|`block/ts\\\\\\\\\\\\\\\_590sg`  `radio30/ts\\\\\\\\\\\\\\\_590sg.png`|AF、TUNE、TUNING、MODE、BAND、M/V、MENU|屏内条形驻波|[Kenwood 业余无线电手册入口](https://www.kenwood.com/i/products/info/amateur.html)|
|`ts\\\\\\\\\\\\\\\_890s`|台式散热  1 屏区|`block/ts\\\\\\\\\\\\\\\_890s`  `radio30/ts\\\\\\\\\\\\\\\_890s.png`|POWER、TUNE、TUNING、AF/RF、MODE、BAND、MENU|屏内条形驻波|[Kenwood 业余无线电手册入口](https://www.kenwood.com/i/products/info/amateur.html)|
|`ts\\\\\\\\\\\\\\\_990s`|台式散热  2 屏区|`block/ts\\\\\\\\\\\\\\\_990s`  `radio30/ts\\\\\\\\\\\\\\\_990s.png`|POWER、TUNE、MAIN、SUB、MODE、BAND、MENU、AF/RF|屏内指针驻波|[Kenwood 业余无线电手册入口](https://www.kenwood.com/i/products/info/amateur.html)|
|`repeater`|机架  1 屏区|`block/repeater`  `radio30/repeater.png`|SET、A、B|仅游戏诊断|[Yaesu 业余台资料／手册入口](https://www.yaesu.com/)|

## 安装

1. 安装上述 Minecraft 版本和加载器。
2. 将发布 JAR 放入该游戏实例的 mods 文件夹。
3. Fabric API 使用 0.161.0+26.2 或更高版本；Team Reborn Energy 5.0.0 已内置于主 JAR，无需另装。
4. 启动该实例，在模组列表中确认已加载。
5. Fabric Loader 0.20.1 或更高版本均可加载本模组，无需再安装额外版本的 Loader JAR。

## 从源码构建

解压完整源码 ZIP，使用上面列出的构建 JDK，在工程目录执行：

* Windows：`gradlew.bat build`
* Linux 或 macOS：`sh ./gradlew build`

首次构建需要联网下载 Gradle 与依赖。发布文件位于对应模块构建任务的输出目录，请使用经验证的模组 JAR。

## 文档

* 功能说明与常见问题（32 节功能说明 + 31 条 FAQ）：`HamRadio-3.2.3-功能说明与常见问题.md`
* 版本与介绍（本版本更新、模组特性、实现的内容、玩法、文档链接、画廊）：`HamRadio-3.2.3-版本与介绍.md`
* 仓库主页：[https://github.com/BA3MCP/HamRadio](https://github.com/BA3MCP/HamRadio)
* APRS 细节：[https://github.com/BA3MCP/HamRadio/blob/main/art/docs/APRS.md](https://github.com/BA3MCP/HamRadio/blob/main/art/docs/APRS.md)
* 音频设计：[https://github.com/BA3MCP/HamRadio/blob/main/art/docs/AUDIO-DESIGN.md](https://github.com/BA3MCP/HamRadio/blob/main/art/docs/AUDIO-DESIGN.md)
* Fabric 兼容边界：[https://github.com/BA3MCP/HamRadio/blob/main/art/docs/FABRIC-COMPATIBILITY.md](https://github.com/BA3MCP/HamRadio/blob/main/art/docs/FABRIC-COMPATIBILITY.md)
* 3.2.0 传播模型：[https://github.com/BA3MCP/HamRadio/blob/main/art/docs/PROPAGATION-3.2.0.md](https://github.com/BA3MCP/HamRadio/blob/main/art/docs/PROPAGATION-3.2.0.md)

## 验证记录

已通过 Gradle 构建、加载器元数据、Minecraft 目标版本和 Java 字节码检查。已完成游戏启动和游戏内功能测试。APRS、指针S表、FFT瀑布、新增传播与噪声相关改动仅做离线检查；界面实机布局、实际联机、硬件电键和声卡、Core Utilities、Tech Reborn 和 RebornCore 的同装玩法及帧率未测。Tech Reborn 供电等级和接法的验证边界见源码内 `art/docs/FABRIC‑COMPATIBILITY.md`。

