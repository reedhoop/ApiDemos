# ApiDemos 资源层重构 — AI 辅助编程规则

> 本规则是 ApiDemos 现代化资源层重构的**唯一行为准则**。AI 在执行任何代码修改时，必须逐条遵守。违反任何一条即视为无效提交。

---

## 1. 边界铁律：保留 AOSP 原味

### 1.1 仅替换数据源

- **必须**仅将硬编码字符串、颜色、尺寸提取为资源引用。
- **严禁**改变控件的调用方式、继承关系、生命周期逻辑。
- **严禁**引入任何工具类、扩展函数、Base 类等封装层。
- **严禁**将 `findViewById` 替换为 ViewBinding / DataBinding。
- **严禁**将 XML 布局转换为 Compose。

### 1.2 Demo 豁免条款

- 如果硬编码字符串是为了**直观展示 API 输入格式**（如 `"content://com.example.provider/items"`、`"android.intent.action.MAIN"`），**必须保留原样**，并在行尾添加注释：

  ```java
  // Demo: 硬编码用于展示 API 输入格式，不提取
  ```

- 以下场景的硬编码**豁免提取**，但必须加 `// Demo:` 注释：
  - Intent action / category / data 字符串
  - ContentProvider URI
  - MIME type 字符串
  - Permission 字符串
  - ComponentName 字符串
  - API 参数示例值（如 `setBackgroundColor(0xFF0000FF)` 中的颜色值）

### 1.3 一致性校验

- 重构前后，每个 Activity 的**运行时可见行为**必须完全一致。
- 如果无法确认某处硬编码是否属于 Demo 豁免，**必须保留原样并加注释**，不得擅自提取。

---

## 2. 国际化 (i18n)

### 2.1 零硬编码文本

- 所有用户可见文本**必须**提取为 `strings.xml` 资源引用。
- 包括但不限于：Activity 标题、Button 文本、TextView 文本、Toast 消息、Dialog 消息、Menu 项、Notification 文本。
- 以下**豁免提取**（同 §1.2）：
  - API 参数示例值
  - Intent/URI/MIME 常量
  - Log tag（`TAG` 常量）

### 2.2 目录规范

```
res/
├── values/
│   ├── strings.xml              # 全局/通用字符串
│   ├── strings_a11y.xml         # 无障碍字符串（_cd / _hint 后缀）
│   ├── strings_app_demo.xml     # App 模块演示字符串
│   ├── strings_animation_demo.xml  # Animation 模块字符串
│   ├── strings_views_demo.xml   # Views 模块字符串
│   ├── strings_graphics_demo.xml   # Graphics 模块字符串
│   ├── strings_content_demo.xml    # Content 模块字符串
│   ├── strings_media_demo.xml      # Media 模块字符串
│   ├── strings_os_demo.xml         # OS 模块字符串
│   ├── strings_text_demo.xml       # Text 模块字符串
│   ├── strings_nfc_demo.xml        # NFC 模块字符串
│   ├── strings_security_demo.xml   # Security 模块字符串
│   ├── strings_hardware_demo.xml   # Hardware 模块字符串
│   ├── strings_accessibility_demo.xml  # Accessibility 模块字符串
│   ├── colors.xml               # 语义化颜色（引用 palette）
│   ├── colors_m3_palette.xml    # M3 设计令牌色板值
│   ├── dimens.xml               # 尺寸
│   └── themes.xml               # 主题
├── values-night/
│   ├── colors.xml               # 暗色语义颜色（引用 dark palette）
│   └── themes.xml               # 暗色主题
├── values-zh/
│   ├── strings.xml              # 中文翻译（全局）
│   ├── strings_a11y.xml         # 中文无障碍翻译
│   ├── strings_app_demo.xml     # 中文 App 模块翻译
│   ├── strings_animation_demo.xml  # 中文 Animation 翻译
│   ├── strings_views_demo.xml   # 中文 Views 翻译
│   ├── strings_graphics_demo.xml   # 中文 Graphics 翻译
│   ├── strings_content_demo.xml    # 中文 Content 翻译
│   ├── strings_media_demo.xml      # 中文 Media 翻译
│   ├── strings_os_demo.xml         # 中文 OS 翻译
│   ├── strings_text_demo.xml       # 中文 Text 翻译
│   ├── strings_nfc_demo.xml        # 中文 NFC 翻译
│   ├── strings_security_demo.xml   # 中文 Security 翻译
│   ├── strings_hardware_demo.xml   # 中文 Hardware 翻译
│   └── strings_accessibility_demo.xml  # 中文 Accessibility 翻译
├── drawable/                    # 矢量图 & 形状
└── layout/                      # 布局（本次不修改）
```

- 默认 `values/` 下的文件**必须**为英文。
- `values-zh/` 下的文件**必须**包含所有默认资源的中文翻译，不得遗漏。
- `values/` 和 `values-zh/` 对应文件的 key 集合**必须**完全一致。
- Android 编译器会自动合并同目录下所有 XML 文件，因此拆分为多文件是安全的。

### 2.3 占位符

- 含变量的字符串**必须**使用标准占位符：

  ```xml
  <!-- 英文 -->
  <string name="app_item_count">%1$d items found in %2$s</string>
  <!-- 中文（调整语序） -->
  <string name="app_item_count">在 %2$s 中找到 %1$d 项</string>
  ```

- **严禁**使用字符串拼接（`"Found " + count + " items"`），必须用占位符。
- **严禁**使用 `%s` / `%d`，必须使用位置限定符 `%1$s` / `%1$d`。
- 中文翻译**必须**根据语序调整占位符编号。

### 2.4 复数形式

- 数量词**必须**使用 `<plurals>`：

  ```xml
  <!-- 英文 -->
  <plurals name="app_message_count">
      <item quantity="one">%1$d message</item>
      <item quantity="other">%1$d messages</item>
  </plurals>
  <!-- 中文 -->
  <plurals name="app_message_count">
      <item quantity="other">%1$d 条消息</item>
  </plurals>
  ```

- 中文 `<plurals>` 通常只需 `quantity="other"`。

---

## 3. 无障碍 (a11y)

### 3.1 contentDescription

- 有语义的图片/图标**必须**添加 `android:contentDescription`：
  ```xml
  <ImageView
      android:contentDescription="@string/app_icon_search_cd"
      ... />
  ```

- 资源命名**必须**以 `_cd` 结尾。
- **必须**提供中英双语。

- 纯装饰性图片**必须**显式设置：
  ```xml
  <ImageView
      android:contentDescription="@null"
      ... />
  ```

- **严禁**省略 `contentDescription`（lint 会报错）。

### 3.2 EditText hint

- 所有 `EditText` / `AutoCompleteTextView` **必须**提供 `android:hint`：
  ```xml
  <EditText
      android:hint="@string/app_search_query_hint"
      ... />
  ```

- 资源命名**必须**以 `_hint` 结尾。
- **必须**提供中英双语。

### 3.3 labelFor

- 无标签的输入控件**必须**通过 `android:labelFor` 关联到可见标签：
  ```xml
  <TextView
      android:id="@+id/label_username"
      android:text="@string/app_username"
      android:labelFor="@id/edit_username" />
  <EditText
      android:id="@+id/edit_username"
      android:hint="@string/app_username_hint" />
  ```

---

## 4. 为 Compose 铺路的命名规范

### 4.1 语义化命名原则

- 资源命名**必须**描述内容语义，**严禁**描述控件类型或位置：

  | 禁止 | 正确 |
  |------|------|
  | `textview_success` | `app_submission_success_msg` |
  | `button_click_me` | `app_action_submit` |
  | `red_color` | `app_color_error` |
  | `main_layout_padding` | `app_spacing_content` |

- 命名**必须**不依赖特定 View 体系，以便 Compose 直接用 `stringResource()` / `colorResource()` 复用。

### 4.2 模块化前缀

- 所有资源**必须**使用前缀防止命名冲突：

  | 前缀 | 适用范围 | 示例 |
  |------|----------|------|
  | `app_` | 全局通用资源 / App 模块 | `app_name`, `app_color_primary`, `app_screenshot_detection` |
  | `views_` | Views/图形相关 | `views_surface_color`, `views_shape_radius` |
  | `gfx_` | 图形/渲染相关 | `gfx_vertex_shader`, `gfx_color_clear` |
  | `animation_` | 动画相关 | `animation_cloning`, `animation_bouncing_balls` |
  | `media_` | 媒体/音频相关 | `media_play_label`, `media_color_waveform` |
  | `content_` | 内容/Provider相关 | `content_clipboard`, `content_storage` |
  | `os_` | 系统API相关 | `os_mms_messaging`, `os_rotation_vector` |
  | `text_` | 文本相关 | `text_variable_font` |
  | `nfc_` | NFC相关 | `nfc_foregrounddispatch` |
  | `security_` | 安全相关 | `security_keystore` |
  | `hardware_` | 硬件相关 | `hardware_consumer_ir` |
  | `accessibility_` | 无障碍相关 | `accessibility_service` |
  | `nav_` | 导航相关 | `nav_destination_home`, `nav_color_indicator` |

- 同一模块内的资源**必须**使用相同前缀。
- **严禁**无前缀的资源名。

### 4.3 颜色资源

- 颜色**必须**语义化命名，**严禁**使用颜色值命名：

  ```xml
  <!-- 禁止 -->
  <color name="blue_500">#FF2196F3</color>
  <!-- 正确 -->
  <color name="app_color_primary">#FF2196F3</color>
  ```

- **必须**提供暗色模式变体：
  ```
  res/values/colors.xml          # 亮色语义映射
  res/values/colors_m3_palette.xml  # M3 色板原始值
  res/values-night/colors.xml    # 暗色语义映射
  ```

- 色板层 (`colors_m3_palette.xml`) 存储原始色值（`md_theme_light_*` / `md_theme_dark_*`）。
- 语义层 (`colors.xml`) 通过 `@color/md_theme_*` 引用色板值。
- 亮暗色语义文件**必须**包含完全相同的 key 集合。

### 4.4 尺寸资源

- 所有硬编码的 `dp` / `sp` / `px` 值**必须**提取到 `dimens.xml`：

  ```xml
  <!-- dimens.xml -->
  <dimen name="app_spacing_content">16dp</dimen>
  <dimen name="app_text_size_body">14sp</dimen>
  <dimen name="app_corner_radius_card">8dp</dimen>
  ```

- 命名规范：
  - 间距：`{prefix}_spacing_{语义}`
  - 字号：`{prefix}_text_size_{语义}`
  - 圆角：`{prefix}_corner_radius_{语义}`
  - 尺寸：`{prefix}_size_{语义}`

### 4.5 资源文件组织

- 字符串文件按模块拆分，每个文件对应一个模块前缀。
- 每个文件**必须**包含 Apache 2.0 许可证头。
- 每个文件**必须**有 `<resources>` 根标签。
- 文件内**必须**用注释分组：

  ```xml
  <!-- ===== Animation Module Strings ===== -->
  <string name="animation_cloning">Animation/Cloning</string>
  ```

- `strings.xml`（全局文件）保留 `xmlns:xliff` 声明。
- 无模块前缀的字符串归入 `strings.xml`（全局）。

---

## 5. 执行检查清单

每次修改文件后，AI **必须**逐项自检：

- [ ] 是否仅替换了数据源（字符串/颜色/尺寸 → 资源引用）？
- [ ] 是否改变了控件调用方式？（如果是 → 回退）
- [ ] Demo 豁免的硬编码是否加了 `// Demo:` 注释？
- [ ] 所有用户可见文本是否已提取到 `strings.xml`？
- [ ] `values/` 和 `values-zh/` 对应文件的 key 集合是否一致？
- [ ] 占位符是否使用了 `%1$s` / `%1$d` 格式？中文语序是否调整？
- [ ] 数量词是否使用了 `<plurals>`？
- [ ] 有语义图片是否添加了 `_cd` 结尾的 contentDescription？
- [ ] 装饰性图片是否设置了 `contentDescription="@null"`？
- [ ] EditText 是否提供了 `_hint` 结尾的 hint？
- [ ] 资源命名是否使用了语义化名称 + 模块前缀？
- [ ] 颜色是否语义化命名并提供了暗色变体？
- [ ] 尺寸是否提取到了 `dimens.xml`？
- [ ] 新增字符串是否放入了正确的模块文件？

---

## 6. 禁止行为清单

| 编号 | 禁止行为 | 原因 |
|------|----------|------|
| P1 | 将 XML 布局转为 Compose | 超出资源层重构范围 |
| P2 | 引入 ViewBinding / DataBinding | 改变控件调用方式 |
| P3 | 创建工具类 / 扩展函数 / Base 类 | 过度封装 |
| P4 | 修改 Activity 生命周期逻辑 | 改变业务逻辑 |
| P5 | 重命名 Java/Kotlin 类或包名 | 超出资源层重构范围 |
| P6 | 修改 gradle 依赖 | 超出资源层重构范围 |
| P7 | 使用无前缀的资源名 | 命名冲突风险 |
| P8 | 使用控件类型命名资源 | 不兼容 Compose 复用 |
| P9 | 省略暗色模式颜色 | 无障碍 & 体验 |
| P10 | 在 strings.xml 中使用 `%s` / `%d` | 不支持语序调整 |
| P11 | 将模块字符串放入全局 strings.xml | 违反模块拆分规则 |
| P12 | 在 colors.xml 中硬编码色值而不引用 palette | 违反色板分层规则 |
