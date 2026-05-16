# CODEBUDDY.md

此文件为 CodeBuddy 在此仓库中工作时提供指导。

## 构建命令

### Android.bp (AOSP 环境)

```bash
# 构建主应用
m ApiDemos

# 构建测试 APK
m ApiDemosTests
```

### Gradle (独立编译环境)

首次使用需初始化 Gradle Wrapper：

```bash
# Linux/Mac
bash init-build.sh

# Windows
init-build.bat
```

然后执行构建：

```bash
# Linux/Mac
./gradlew assembleDebug

# Windows
gradlew.bat assembleDebug
```

```bash
# 构建测试 APK
./gradlew assembleAndroidTest

# 运行所有测试
./gradlew connectedAndroidTest

# 运行单个测试类
./gradlew test --tests "com.example.android.apis.os.MorseCodeConverterTest"

# 清理构建
./gradlew clean
```

## 项目架构

ApiDemos 是 Android 官方的平台 API 展示应用，通过数百个按功能组织的示例演示各种 Android API 的使用方法。

### 包结构

所有源码位于 `com.example.android.apis`，包含 14 个功能类别：
- **accessibility** - AccessibilityService、TalkBack 集成、放大功能
- **animation** - 属性动画、视图动画、转场效果、布局动画
- **app** - Activity、Fragment、Service、闹钟、通知、ActionBar、对话框
- **appwidget** - 桌面小组件实现
- **content** - ContentProvider、资源访问、外部存储
- **graphics** - Canvas 绘图、BitmapMesh、像素混合模式、几何图形
- **hardware** - 相机、指纹、传感器 API
- **inputmethod** - 自定义输入法（IME）开发
- **media** - MediaPlayer、音频效果、相机预览
- **nfc** - NFC 标签读取和前台调度
- **os** - AsyncTask、莫尔斯码转换、SMD 通信
- **security** - 凭据存储、加密使用
- **text** - CharSequence 样式、LogTextBox、Linkify
- **view** - 布局、自定义视图、控件、列表、菜单、拖放

### 导航架构

Activity 在 AndroidManifest.xml 中通过 `Intent.CATEGORY_SAMPLE_CODE` 注册自身。主页 `ApiDemos.java` ListActivity 使用 PackageManager 动态发现并展示所有示例 Activity，无需硬编码菜单即可实现层级浏览体验。

### 入口点

- **ApiDemos.java** - 主 ListActivity，通过 PackageManager 查询所有 CATEGORY_SAMPLE_CODE 的 Activity 并层级展示
- **ApiDemosApplication.java** - Application 类，用于应用级初始化
- **Shakespeare.java** - 静态数据源，包含示例文本内容

### 测试结构

`tests/` 目录下的测试使用 Android Instrumentation 框架针对主应用运行。测试继承 `ActivityInstrumentationTestCase2`，验证示例功能。主要测试类包括 ForwardingTest、LocalServiceTest、MorseCodeConverterTest 和 Focus2ActivityTest。

### 构建配置

项目支持双构建系统：
- **Soong (Android.bp)** - 适用于 AOSP 环境
- **Gradle** - 适用于独立 IDE 构建，依赖 androidx-constraintlayout、appcompat、material 等库
