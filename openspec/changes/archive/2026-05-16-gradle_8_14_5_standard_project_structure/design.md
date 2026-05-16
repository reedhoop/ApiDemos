# 设计：使用 Gradle 8.14.5 重构为标准 Android Studio 项目架构

## 架构设计

### 标准 Android Studio 项目结构

```
ApiDemos/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/              # Java 源代码
│   │   │   ├── res/               # 资源文件
│   │   │   ├── assets/            # 应用资源
│   │   │   ├── aidl/              # AIDL 接口定义
│   │   │   └── AndroidManifest.xml # 应用清单
│   │   ├── test/                  # 单元测试
│   │   └── androidTest/           # Android 测试
│   └── build.gradle               # app 模块构建配置
├── gradle/
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
├── gradle.properties              # Gradle 属性配置
├── build.gradle                   # 根项目构建配置
├── settings.gradle                # 项目设置
└── .gitignore                     # Git 忽略文件
```

## 组件设计

### 1. Gradle 版本配置

**配置文件**：`gradle/wrapper/gradle-wrapper.properties`

```properties
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-8.14.5-bin.zip
```

### 2. Android Gradle Plugin 版本

**配置文件**：`build.gradle`

- 使用与 Gradle 8.14.5 兼容的 AGP 版本（建议 8.7+）
- 配置编译 SDK 和目标 SDK 版本

### 3. 项目设置

**配置文件**：`settings.gradle`

- 包含 `app` 模块
- 配置仓库（Google Maven、Maven Central 等）

### 4. 应用模块配置

**配置文件**：`app/build.gradle`

- 应用 ID：`com.example.android.apis`
- 最小 SDK：21
- 目标 SDK：36
- 编译 SDK：36
- 构建类型配置

## 类图

```
┌─────────────────────────────────────┐
│         项目根目录                    │
│  ┌───────────────────────────────┐  │
│  │       build.gradle            │  │
│  │  - AGP 版本配置               │  │
│  │  - 仓库配置                   │  │
│  └───────────────────────────────┘  │
│  ┌───────────────────────────────┐  │
│  │     settings.gradle           │  │
│  │  - 包含 app 模块              │  │
│  └───────────────────────────────┘  │
└─────────────┬───────────────────────┘
              │
              ▼
┌─────────────────────────────────────┐
│         app/ 模块                    │
│  ┌───────────────────────────────┐  │
│  │   app/build.gradle            │  │
│  │  - 应用配置                   │  │
│  │  - 依赖配置                   │  │
│  └───────────────────────────────┘  │
│  ┌───────────────────────────────┐  │
│  │    src/main/                  │  │
│  │  ├─ java/                     │  │
│  │  ├─ res/                      │  │
│  │  ├─ assets/                   │  │
│  │  ├─ aidl/                     │  │
│  │  └─ AndroidManifest.xml       │  │
│  └───────────────────────────────┘  │
└─────────────────────────────────────┘
```

## 流程图

### 重构流程

```mermaid
flowchart TD
    A[开始] --> B[检查当前项目状态]
    B --> C[创建标准目录结构]
    C --> D[移动源代码文件]
    D --> E[移动资源文件]
    E --> F[配置 Gradle 8.14.5]
    F --> G[配置 AGP]
    G --> H[创建构建配置文件]
    H --> I[创建 .gitignore]
    I --> J[翻译技能文件为中文]
    J --> K[编译验证]
    K --> L{编译成功?}
    L -->|是| M[完成]
    L -->|否| N[修复问题并重试]
    N --> K
```

## 技术决策

| 决策 | 选项 | 选择 | 原因 |
|------|------|------|------|
| Gradle 版本 | 8.14.5 / 8.7 | 8.14.5 | 用户指定版本 |
| AGP 版本 | 8.7 / 8.6 | 8.7 | 与 Gradle 8.14.5 兼容 |
| 编译 SDK | 36 / 34 | 36 | 最新稳定版本 |
| 目标 SDK | 36 / 30 | 36 | 最新稳定版本 |

## 遵循的规范

- ✅ Android 开发规范
- ✅ 标准 Android Studio 项目结构
- ✅ Gradle 最佳实践
- ✅ OpenSpec 规范（简体中文）
