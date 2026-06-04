# ApiDemos — Android 平台 API 示例应用指南

> 基于 Android 36 / targetSdk 35 | 14 个功能类别 | 322+ Activity 示例  
> 源码路径：`com.example.android.apis`

ApiDemos 是 Android 官方的平台 API 展示应用，通过数百个按功能组织的示例演示各种 Android API 的使用方法。

---

## 目录

1. [accessibility — 无障碍](#1-accessibility--无障碍)
2. [animation — 动画](#2-animation--动画)
3. [app — 应用组件](#3-app--应用组件)
4. [appwidget — 桌面小组件](#4-appwidget--桌面小组件)
5. [content — 内容与资源](#5-content--内容与资源)
6. [graphics — 图形绘制](#6-graphics--图形绘制)
7. [hardware — 硬件与传感器](#7-hardware--硬件与传感器)
8. [inputmethod — 输入法](#8-inputmethod--输入法)
9. [media — 多媒体](#9-media--多媒体)
10. [nfc — 近场通信](#10-nfc--近场通信)
11. [os — 系统功能](#11-os--系统功能)
12. [security — 安全](#12-security--安全)
13. [text — 文本处理](#13-text--文本处理)
14. [view — 视图与控件](#14-view--视图与控件)

---

## 图标说明

| 图标 | 含义 |
|:--:|------|
| ⭐ | 重点推荐 demo |
| 🆕 | 较新 API demo |

---

## 1. accessibility — 无障碍 (3个)

展示如何为应用添加无障碍支持，配合 TalkBack 等辅助服务使用。

| Demo | 功能说明 |
|------|---------|
| `CustomViewAccessibilityActivity` | ⭐ 自定义 View 无障碍支持：继承重写 vs AccessibilityDelegate 两种方式 |
| `ClockBackActivity` | 引导用户开启无障碍服务设置 |
| `TaskListActivity` | 无障碍服务操作的待办事项列表 |

---

## 2. animation — 动画 (17个)

展示属性动画、视图动画、布局过渡、场景转场等全方位动画 API。

| Demo | 功能说明 |
|------|---------|
| `ActivityTransition` / `ActivityTransitionDetails` | ⭐ 共享元素过渡动画 (makeSceneTransitionAnimation) |
| `PathAnimations` | ⭐ Path 路径动画：ofFloat/ofInt/ofObject 沿路径运动 |
| `BouncingBalls` | ⭐ 触摸驱动动画：点击产生弹跳小球 + 挤压拉伸 + 背景色渐变 |
| `MultiPropertyAnimation` | ⭐ 多属性同步动画 + Keyframe 关键帧 |
| `Transitions` | ⭐ Scene + TransitionManager + beginDelayedTransition 场景过渡 |
| `LayoutAnimations` | ⭐ LayoutTransition 自动布局过渡（添加/移除/变更子View） |
| `Transition3d` | 自定义 3D 旋转动画：ListView ↔ ImageView 翻转 |
| `CustomEvaluator` | 自定义 TypeEvaluator |
| `AnimationSeeking` | ValueAnimator seek 手动控制播放位置 |
| `AnimationLoading` | 从 XML 资源加载 Animator (AnimatorInflater) |
| `AnimationCloning` | Animator clone() 复用 |
| `AnimatorEvents` | AnimatorListener 事件回调 |
| `ReversingAnimation` | ValueAnimator reverse() 反向播放 |
| `LayoutAnimationsByDefault` | XML animateLayoutChanges 启用布局动画 |
| `LayoutAnimationsHideShow` | LayoutTransition 子View 显隐动画 |
| `ListFlipper` | 3D Y轴翻转两个 ListView |

---

## 3. app — 应用组件 (90+)

展示 Activity、Fragment、Service、通知、ActionBar 等应用核心组件。

### ActionBar & 菜单

| Demo | 功能说明 |
|------|---------|
| `ActionBarMechanics` | ActionBar 基本机制和 split action bar |
| `ActionBarNavigation` | 下拉导航模式（列表/标签） |
| `ActionBarTabs` | 标签页导航 |
| `ActionBarUsage` | SearchView 搜索功能 |
| `ActionBarDisplayOptions` | 显示选项：logo/标题/home 按钮组合 |
| `ActionBarSettingsActionProviderActivity` | 自定义 ActionProvider |
| `ActionBarShareActionProviderActivity` | ShareActionProvider 分享按钮 |
| `MenuInflateFromXml` | XML 加载菜单资源 |

### Fragment 系列

| Demo | 功能说明 |
|------|---------|
| `FragmentLayout` | ⭐ 根据屏幕方向/尺寸自适应布局 |
| `FragmentStack` | ⭐ Fragment 回退栈管理 |
| `FragmentRetainInstance` | ⭐ retainInstance 模式在配置变更时保持实例 |
| `FragmentArguments` | 向 Fragment 传递参数 |
| `FragmentReceiveResult` | Fragment 间传递返回结果 |
| `FragmentDialog` / `FragmentAlertDialog` | DialogFragment 使用 |
| `FragmentDialogOrActivity` | 🆕 屏幕大→嵌入Activity，屏幕小→Dialog |
| `FragmentContextMenu` | Fragment 上下文菜单 |
| `FragmentCustomAnimations` | Fragment 过渡动画 |
| `FragmentHideShow` | Fragment 隐藏/显示 |
| `FragmentMenu` | Fragment 选项菜单 |
| `FragmentTabs` / `FragmentNestingTabs` | Tab + Fragment 组合 |

### Service 系列

| Demo | 功能说明 |
|------|---------|
| `LocalServiceActivities` | ⭐ 本地 Service 绑定与控制 |
| `MessengerServiceActivities` | ⭐ Messenger 跨进程通信 |
| `RemoteService` | ⭐ AIDL 远程 Service |
| `ForegroundService` | ⭐ 前台 Service（带通知保活） |
| `IsolatedService` | 隔离进程 Service |
| `JobWorkServiceActivity` | 🆕 JobScheduler + JobService |
| `ServiceStartArguments` | onStartCommand 不同返回值对比 |

### 通知系列

| Demo | 功能说明 |
|------|---------|
| `IncomingMessage` | ⭐ Heads-up 通知 + 消息样式通知 |
| `StatusBarNotifications` | 状态栏通知各种类型展示 |
| `NotifyWithText` | 带文本内容的基础通知 |

### Activity 生命周期与交互

| Demo | 功能说明 |
|------|---------|
| `HelloWorld` | Activity 基本示例（入门） |
| `Animation` | Activity overridePendingTransition 切换动画 |
| `Forwarding` / `ForwardTarget` | Activity 跳转转发 |
| `SendResult` | startActivityForResult 传递结果 |
| `IntentActivityFlags` | Intent 各种 Flag 演示 |
| `Intents` | Intent 基本用法 |
| `DialogActivity` | 对话框主题 Activity |
| `CustomDialogActivity` | 自定义对话框 Activity |
| `CustomTitle` | 自定义标题栏 |
| `ActivityRecreate` | recreate() 方法 |
| `FinishAffinity` | finishAffinity() 结束整个任务栈 |
| `LauncherShortcuts` | 🆕 桌面快捷方式 |
| `ContentPictureInPicture` | 🆕 画中画模式 |
| `MultiPointSize` / `MultiPointSquare` | 🆕 多窗口/分屏模式 |
| `MaxAspectRatioUnset` / `MaxAspectRatioSquare` | 🆕 最大宽高比限制 |
| `TranslucentActivity` / `TranslucentBlurActivity` | 半透明 Activity 效果 |
| `WallpaperActivity` | 壁纸主题 Activity |
| `SoftInputModes` | 软键盘输入模式（adjustPan/Resize 对比） |
| `KeepClearRects` | 🆕 键盘弹出时保持可见区域设置 |
| `ShareContent` | 分享内容功能 |
| `ContactsFilter` | 联系人筛选 |

---

## 4. appwidget — 桌面小组件 (2个)

| Demo | 功能说明 |
|------|---------|
| `ExampleAppWidgetProvider` | AppWidgetProvider：桌面小组件创建与更新 |
| `ExampleAppWidgetConfigure` | 小组件配置 Activity |

---

## 5. content — 内容与资源 (18个)

展示 ContentProvider、资源访问、存储操作等。

| Demo | 功能说明 |
|------|---------|
| `ResourcesSample` | ⭐ getString/getDimension/getColor/getDrawable 等资源访问 |
| `AssetsList` | 列举 Assets 目录文件 |
| `ReadAsset` | 读取显示 Asset 文件内容 |
| `StyledText` | 带样式文本资源加载 |
| `ClipboardSample` | 剪贴板操作：文本复制/粘贴 |
| `PickContact` | ContentProvider 选择联系人 |
| `StorageList` | 列举设备存储卷 |
| `ExternalStorage` | 外部存储读写 |
| `InstallApk` / `UninstallApk` | 通过 ContentProvider 安装/卸载 APK |

---

## 6. graphics — 图形绘制 (52个)

展示 Canvas 2D 绘图、Bitmap 处理、Shader、滤镜等全部图形 API。

### 绘图与画笔

| Demo | 功能说明 |
|------|---------|
| `TouchPaint` | ⭐ 手指跟踪绘制，多色画笔 |
| `FingerPaint` | ⭐ 多色 + 橡皮擦 + BlurMaskFilter/EmbossMaskFilter |
| `Arcs` | 各种圆弧绘制 |
| `RoundRects` | 圆角矩形绘制 |
| `DrawPoints` | 点绘制 |

### Bitmap 处理

| Demo | 功能说明 |
|------|---------|
| `BitmapMesh` | ⭐ Canvas.drawBitmapMesh 网格变形（波浪效果） |
| `BitmapPixels` | ⭐ 像素级操作：getPixels/setPixels 滤镜效果 |
| `BitmapDecode` | 各种解码格式对比：RGB_565/ARGB_8888/ALPHA_8 |
| `AlphaBitmap` | Bitmap alpha 透明度操作 |
| `CreateBitmap` | 创建各种格式 Bitmap |
| `PurgeableBitmap` | 可回收 Bitmap 的使用 |

### 色彩与滤镜

| Demo | 功能说明 |
|------|---------|
| `ColorMatrixSample` | ⭐ ColorMatrix 5×4 色彩矩阵（饱和度/对比度/色调） |
| `ColorFilters` | LightingColorFilter/PorterDuffColorFilter |
| `Xfermodes` | ⭐ PorterDuff 16种像素混合模式 |

### 路径与图形

| Demo | 功能说明 |
|------|---------|
| `PathEffects` | CornerPathEffect/DashPathEffect/ComposePathEffect 等 |
| `PathFillTypes` | WINDING/EVEN_ODD/INVERSE 等填充类型 |
| `GradientDrawable1` | 各种渐变 Drawable |
| `ShapeDrawable1` | ShapeDrawable + Shader 绘制 |
| `Patterns` | BitmapShader + TileMode 图案填充 |

### 变换与裁剪

| Demo | 功能说明 |
|------|---------|
| `PolyToPoly` | Matrix.setPolyToPoly 多边形变换 |
| `ScaleToFit` | Matrix.ScaleToFit 缩放适配模式对比 |
| `Regions` | Region union/difference/intersect/xor 操作 |
| `Clipping` | Canvas clipRect/clipPath/clipRegion |
| `Vertices` | Canvas.drawVertices 顶点绘制网格变形 |

### Canvas 高级

| Demo | 功能说明 |
|------|---------|
| `Layers` | saveLayer() 离屏图层合成 |
| `Pictures` | Picture 录制/回放绘图命令 |
| `Compass` | Canvas 绘制指南针 |
| `Sweep` | SweepGradient 扫描渐变 |
| `TextAlign` | 文本对齐 LEFT/CENTER/RIGHT |
| `MeasureText` | measureText/getTextBounds/FontMetrics |
| `Typefaces` | SERIF/SANS_SERIF/MONOSPACE 等字体 |
| `UnicodeChart` | Unicode 字符集绘制 |
| `SurfaceViewOverlay` | SurfaceView 叠加绘制 |
| `SensorTest` | 传感器驱动 3D 立方体 |
| `CameraPreview` | 相机预览 + SurfaceView |

---

## 7. hardware — 硬件与传感器 (1个)

| Demo | 功能说明 |
|------|---------|
| `ConsumerIr` | ⭐ 红外发射器 API：发送红外信号控制家电 |

---

## 8. inputmethod — 输入法 (3个)

展示自定义输入法（IME）开发。

| Demo | 功能说明 |
|------|---------|
| `SoftKeyboard` | ⭐ 自定义软键盘输入法（完整 IME 实现） |
| `ShowInputMethodAndSubtypeEnabler` | 打开系统输入法设置界面 |
| `HintLocales` | 输入法语言环境提示 |

---

## 9. media — 多媒体 (6个)

展示音频、视频播放与特效。

| Demo | 功能说明 |
|------|---------|
| `MediaPlayerDemo` | ⭐ MediaPlayer 基本播放：本地/网络音视频 |
| `VideoViewDemo` | VideoView 视频播放组件 |
| `AudioFxDemo` | ⭐ 音频特效：Equalizer/BassBoost/Virtualizer/Reverb/Visualizer |
| `MediaProjectionDemo` | 🆕 屏幕录制与投屏 |

---

## 10. nfc — 近场通信 (2个)

| Demo | 功能说明 |
|------|---------|
| `ForegroundDispatch` | ⭐ 前台 NFC 调度：拦截 NFC 标签事件 |
| `TechFilter` | ⭐ 按技术类型（NfcA/Ndef 等）过滤标签 |

---

## 11. os — 系统功能 (6个)

| Demo | 功能说明 |
|------|---------|
| `MorseCode` | 莫尔斯码编解码实现 |
| `SmsMessagingDemo` | ⭐ SmsManager 短信发送 |
| `MmsMessagingDemo` | ⭐ 彩信发送：带图片/音频的 MMS |
| `RotationVectorDemo` | 旋转矢量传感器 3D 方向追踪 |
| `TriggerSensors` | 触发传感器演示 |

---

## 12. security — 安全 (1个)

| Demo | 功能说明 |
|------|---------|
| `KeyStoreUsage` | ⭐ KeyStore 密钥库：生成密钥对、签名/验证、加密/解密 |

---

## 13. text — 文本处理 (4个)

| Demo | 功能说明 |
|------|---------|
| `Link` | ⭐ Linkify 自动识别 URL/电话/邮箱/地址链接 |
| `Marquee` | 跑马灯文字效果 |
| `LogTextBox1` | 自定义 LogTextBox 实时日志滚动组件 |
| `TextViewDemo` | TextView 字号/颜色/样式展示 |

---

## 14. view — 视图与控件 (130+)

这是最大的分类，展示所有 UI 控件、布局、列表、动画、手势等。

### 布局 (Layout)

| Demo | 数量 | 功能说明 |
|------|:--:|------|
| `LinearLayout1~10` | 10 | 线性布局：权重、嵌套、方向等 |
| `RelativeLayout1~2` | 2 | 相对布局：相对父容器和兄弟控件定位 |
| `TableLayout1~12` | 12 | 表格布局：span/stretch/collapse |
| `GridLayout0~3` | 4 | 网格布局：行列跨度、权重 |
| `FrameLayout1` | 1 | 帧布局：层叠与 gravity |
| `Baseline1~4` | 4 | Baseline 基线对齐布局 |

### 基础控件

| Demo | 功能说明 |
|------|---------|
| `Controls1~9` | 综合控件展示：Button/EditText/RadioButton/Checkbox/Spinner/ToggleButton 等 |
| `AutoComplete1~4` | AutoCompleteTextView 自动完成 |
| `DateWidgets1~2` | DatePicker/TimePicker/Dialog |
| `ChronometerDemo` | 计时器控件 |
| `ImageButton1` | 图片按钮 |
| `ImageView1` | 图片视图缩放类型 |
| `ProgressBar1~3` | 进度条：水平/圆形/标题栏 |
| `RadioGroup1` | 单选组 |
| `RatingBar1` | 评分控件 |
| `SeekBar1` | 拖动条 |
| `Spinner1` | 下拉选择器 |
| `Switches` | Switch/ToggleButton 开关 |
| `TextClockDemo` | 文本时钟 |
| `TextSwitcher1` | 文字切换器（带动画） |
| `Tooltips` | Tooltip 提示 |

### 列表与适配器

| Demo | 数量 | 功能说明 |
|------|:--:|------|
| `List1~17` | 17 | ⭐ ArrayAdapter/CursorAdapter/自定义/Header/Footer/筛选 |
| `ExpandableList1~3` | 3 | ExpandableListView 可展开列表 |
| `Grid0~3` | 4 | GridView 网格视图 |

### 滚动与焦点

| Demo | 数量 | 功能说明 |
|------|:--:|------|
| `ScrollView1~2` | 2 | 垂直滚动容器 |
| `HorizontalScrollView1` | 1 | 水平滚动 |
| `ScrollBar1~3` | 3 | 滚动条样式 |
| `Focus1~3` | 3 | 按键焦点/触摸模式/焦点链 |
| `InternalSelectionFocus` | 1 | 文本选择焦点控制 |
| `InternalSelectionScroll` | 1 | 文本选择自动滚动 |

### 动画效果

| Demo | 数量 | 功能说明 |
|------|:--:|------|
| `Animation1~3` | 3 | 补间动画 + Interpolator 插值器 |
| `LayoutAnimation1~7` | 7 | 列表项入场动画 + 各种 Interpolator |
| `RotatingButton` | 1 | 旋转按钮动画 |
| `ViewFrameRateActivity` | 1 | View 帧率监控 |

### 高级 UI

| Demo | 功能说明 |
|------|---------|
| `DragAndDropDemo` | ⭐ 拖放操作 |
| `PopupMenu1` | PopupMenu 弹出菜单 |
| `SearchViewActionBar` | ActionBar 中的 SearchView |
| `SearchViewFilterMode` | SearchView 过滤模式 |
| `SecureView` | 🆕 FLAG_SECURE 防截屏 |
| `SplitTouchView` | 多点触控分离 |
| `Hover` | 🆕 悬停事件处理 |
| `PointerShapes` | 🆕 自定义指针形状 |
| `WebView1` | WebView 加载网页 |
| `VideoPlayerActivity` | 内嵌视频播放器 |
| `Visibility1` | View 可见性 VISIBLE/INVISIBLE/GONE |
| `OverlayWindowActivity` | 🆕 悬浮窗 (TYPE_APPLICATION_OVERLAY) |
| `NumberPickerActivity` | NumberPicker 数字选择器 |
| `SystemUIModes` | ⭐ 系统 UI 模式：沉浸式/隐藏导航栏/全屏 |
| `TranslucentBarsActivity` | 半透明状态栏和导航栏 |

---

## 统计总览

| 类别 | Activity 数 | 亮点 |
|------|:---:|------|
| view | 130+ | 最全面，涵盖所有 UI 控件 |
| app | 90+ | Fragment/Service/通知 全景展示 |
| graphics | 52 | Canvas/Bitmap/Shader/滤镜 完整覆盖 |
| animation | 17 | 属性动画全系列 API |
| content | 18 | 资源访问/存储/ContentProvider |
| media | 6 | 音视频播放 + 音频特效 |
| os | 6 | 传感器/短信/莫尔斯码 |
| text | 4 | Linkify/跑马灯/自定义 TextBox |
| accessibility | 3 | 无障碍 继承+组合 两种方式 |
| inputmethod | 3 | 完整 IME 实现 |
| appwidget | 2 | 桌面小组件 |
| nfc | 2 | NFC 标签读取 |
| security | 1 | KeyStore 密钥管理 |
| hardware | 1 | 红外发射 |
| **总计** | **~322** | |

---

> 本文档基于项目源码自动分析生成。每个 Demo 的具体实现可查看对应 Java 源码和 XML 布局文件。
