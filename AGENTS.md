# AGENTS.md

本文件为 AI 编码助手（Zed AI / Agent）在本仓库中工作时的指引。请在生成、修改、审查代码前完整阅读并严格遵守。

## 1. 项目概述

- 项目类型：Android 应用
- 开发编辑器：Zed（使用其内置 AI 功能进行开发）
- 开发语言：Kotlin（必选）
- UI 框架：Jetpack Compose（必选）
- 设计系统：Material Design 3（必选，Material Version 3）
- 构建工具：Gradle 8.9
- **界面语言：应用显示的所有文本必须为英文**（详见第 4 节）

## 2. 技术栈硬性约束（必须遵守）

1. **仅使用 Kotlin** 编写业务代码，不新增 Java 源文件。
2. **UI 必须使用 Jetpack Compose**，禁止新增基于 XML 布局的界面（`res/layout/*.xml`）。
3. **必须使用 Material 3** 组件与主题：
   - 依赖使用 `androidx.compose.material3:material3`，不得使用 `material`（Material 2）包中的组件。
   - 主题必须基于 `MaterialTheme`（Material 3）构建，颜色、字体、形状使用 `MaterialTheme.colorScheme`、`MaterialTheme.typography`、`MaterialTheme.shapes`。
   - 不得使用 `androidx.compose.material.*`（Material 2）的 `Scaffold`、`TopAppBar`、`Button` 等组件，应使用 `androidx.compose.material3.*` 对应版本。
4. **Gradle 版本固定为 8.9**：
   - `gradle/wrapper/gradle-wrapper.properties` 中 `distributionUrl` 必须指向 `gradle-8.9-bin.zip`。
   - 不得擅自升级或降级 Gradle Wrapper。
   - 相应的 Android Gradle Plugin（AGP）、Kotlin 版本需与 Gradle 8.9 兼容，修改前需确认兼容矩阵。
5. 依赖版本统一通过 `gradle/libs.versions.toml`（Version Catalog）管理，不要在 `build.gradle.kts` 中硬编码版本号。

## 3. 构建与依赖规范

- 构建脚本使用 Kotlin DSL（`build.gradle.kts` / `settings.gradle.kts`）。
- 新增依赖时：
  1. 先在 `libs.versions.toml` 中声明版本与库别名；
  2. 再在模块的 `build.gradle.kts` 中以 `libs.xxx` 方式引用。
- Compose 相关依赖应通过 Compose BOM 管理版本，避免各库版本不一致。
- 不得引入 Material 2 相关依赖作为 UI 基础。

## 4. 代码规范

- 遵循 Kotlin 官方代码风格与 Android 官方架构建议。
- Composable 函数命名使用 PascalCase，并以名词或名词短语命名（如 `UserCard`、`SettingsScreen`）。
- Composable 函数应：
  - 接收 `modifier: Modifier = Modifier` 作为可选参数，并作为第一个可选参数传入；
  - 状态提升（State Hoisting），无状态组件优先；
  - 不直接在 Composable 中执行耗时操作或网络请求，应通过 ViewModel 与协程处理。
- 状态管理推荐使用 `ViewModel` + `StateFlow`，UI 通过 `collectAsStateWithLifecycle()` 订阅。
- 避免在 Composable 中创建不必要的对象，必要时使用 `remember` / `derivedStateOf`。
- **语言与文本要求（必须遵守）：**
  - 应用界面显示的所有文本（标题、按钮、提示、标签、占位符、错误信息、通知、对话框、日期/数字格式提示等）**必须为英文**；
  - 所有用户可见文本统一放在 `res/values/strings.xml` 中（英文），在代码中通过 `stringResource(R.string.xxx)` 引用，禁止在 Compose 代码中硬编码文本；
  - 不得在界面中出现中文或其他非英文文本，包括示例数据、Preview 中的展示内容与占位文字；
  - 不新增 `values-zh` 等其他语言的资源目录，除非用户明确要求；
  - 无法翻译或来源为非英文的内容，需先转换为英文后再使用；
  - 代码注释、变量名、函数名仍使用英文，注释可使用中文以便团队阅读。
- 颜色、间距、字体应来自主题（`MaterialTheme`）或统一定义的常量，不要散落魔法数字与硬编码颜色。

## 5. Compose @Preview 规范

- 每个主要 UI 组件应提供至少一个 `@Preview` 函数，以便预览渲染。
- Preview 函数需用项目主题包裹，例如：

```kotlin
@Preview(showBackground = true)
@Composable
private fun UserCardPreview() {
    AppTheme {
        UserCard(user = sampleUser)
    }
}
```

- Preview 中使用的示例数据应定义为私有常量或工厂函数，不依赖真实网络或数据库。
- **注意**：Compose @Preview 的效果图由 **GitHub Actions 直接生成**，因此：
  - Preview 函数必须可以在无设备、无网络、无登录状态下独立渲染；
  - 不得在 Preview 中依赖 `Context` 的真实系统服务、权限或文件；
  - 避免在 Preview 中使用需要 Android 运行时才能工作的 API（如 `LocalContext.current` 之外的真实硬件访问）；
  - 修改 UI 后应确保 Preview 仍可编译通过，以保证 CI 能生成截图。

## 6. CI / GitHub Actions

- Preview 效果图的生成流程运行于 GitHub Actions，修改代码时需注意：
  - 不要破坏现有 workflow 文件（`.github/workflows/*.yml`）；
  - 新增 Preview 时保证其可被 CI 正常编译与渲染；
  - 不要在代码中写入任何密钥、Token 或签名信息，敏感信息使用 GitHub Secrets。


## 7. 工作流程要求（AI 助手必须遵守）

1. **先读后写**：修改前先阅读相关文件与现有结构，保持与项目已有风格一致。
2. **最小改动原则**：只修改完成任务所必需的文件，不做无关重构。
3. **不擅自升级依赖或工具链**：不得修改 Gradle 版本（固定 8.9）、Kotlin 版本或 Material 版本，除非用户明确要求。
4. **生成代码后自检**：
   - 是否使用了 Material 3 组件；
   - 是否为 Compose 代码，未引入 XML 布局；
   - 是否配套了 `@Preview`；
   - 字符串是否已提取到 `strings.xml`。
5. **涉及依赖变更时**，需说明变更原因及对构建的影响。
6. **不确定时提问**，不要凭空假设 API 或库的存在。

## 8. 禁止事项

- 禁止使用 Material 2 组件作为 UI 实现。
- 禁止新增 XML 布局作为主要界面方案。
- 禁止使用 Java 编写新功能代码。
- 禁止擅自修改 Gradle 版本为非 8.9 的版本。
- 禁止在 Preview 中依赖网络、真实数据库或设备特定资源。
- 禁止提交包含密钥、签名文件或个人敏感信息的内容。

## 9. 常用命令

```bash
# 赋予 gradlew 执行权限（Linux/macOS）
chmod +x ./gradlew

# 构建 Debug 包
./gradlew assembleDebug

# 运行单元测试
./gradlew test

# 运行仪器测试（需设备或模拟器）
./gradlew connectedAndroidTest

# 代码检查
./gradlew lint
```

## 10. 参考版本（供参考，具体以 libs.versions.toml 为准）

- Gradle：8.9
- Kotlin：与 Gradle 8.9 及 AGP 兼容的版本
- Jetpack Compose：通过 Compose BOM 统一管理
- Material 3：`androidx.compose.material3:material3`（随 Compose BOM 版本管理）