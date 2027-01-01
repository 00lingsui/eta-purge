# AGENTS.md — 00lingsui/eta-purge (UI Fork)

本仓库是 [dfkcj/eta-purge](https://github.com/dfkcj/eta-purge) 的 Fork（已同步至上游 `v1.8.2`，基线 commit `9c650bf`）。
**本 Fork 的唯一目标是优化与维护 UI 界面，禁止改动任何功能/业务代码。**

---

## 一、严格修改边界（红线）

### 允许修改（仅限 UI 与构建脚本）
- `app/src/main/assets/webui/index.html`（**仅限** `<style>` 样式、`<header>`/`<nav>`/图标等纯展示结构、主题切换脚本；禁止改动任何 `EtaPurge.*` 调用、数据处理、配置读写或刷新业务 JS）
- `app/src/main/res/values/styles.xml`（浅色系统栏样式）
- `app/src/main/res/values-night/styles.xml`（深色系统栏样式）
- 启动图标相关资源：`res/drawable/ic_launcher.xml`、`res/drawable/ic_launcher_foreground.xml`、`res/drawable-anydpi-v26/ic_launcher.xml`、`res/values/colors.xml`（仅图标用途）
- `app/src/main/java/io/github/etapurge/MainActivity.java`（**仅限**状态栏 / 导航栏 / `WebView` 背景色与系统栏图标明暗适配，禁止改动 `WebViewClient`、`WebChromeClient`、`Bridge`、广播接收器、安全策略或生命周期逻辑）
- `scripts/build-local.sh` 与 `.github/workflows/release.yml`（仅限分架构构建与 CI 修复）
- `README.md` / `AGENTS.md`（文档）

### 严格禁止修改（红线）
- `app/src/main/java/io/github/etapurge/hook/**`（所有 Xposed/LSPosed Hook 与注入逻辑）
- `app/src/main/java/io/github/etapurge/*.java`（除上述 `MainActivity.java` 外观颜色外：`Bridge`、`BackupManager`、`ConfigSync`、`Disclaimer`、`InstallResultReceiver`、`ModuleMain`、`PatchTable`、`PurgeApp`、`PurgeConfig`、`RuleStore`、`UpdateManager`、`UpstreamManager`、`VersionUtil` 一律禁止改动）
- `app/src/main/assets/default_prompt.txt`、`eta_prompt_ref.txt`、`patches.json`
- `app/src/main/resources/META-INF/xposed/*`
- `app/src/main/AndroidManifest.xml`
- `signing/*`、`tools/*`、`app/build.gradle.kts`（除非用户明确要求升级版本号）

> 每次提交前务必执行 `git diff --stat upstream/main..HEAD` 复核，确保没有误碰任何功能文件。

---

## 二、相比上游（`dfkcj/eta-purge` @ `9c650bf`，`v1.8.2`）已做改动

| 文件 | 改动摘要 |
| --- | --- |
| `app/src/main/assets/webui/index.html` | 重构为 **MIUIX / HyperOS（默认）** 与 **MD3 Expressive（MD3E）** 双主题切换（顶栏 `MIUIX / MD3E` 胶囊，`localStorage` 持久化）；新增 `@media (prefers-color-scheme: dark)` 与 `<meta name="color-scheme" content="light dark">` 自动深色模式适配（MIUIX 纯黑 `#000000` / MD3E `#141218`）；所有按钮、胶囊、徽章、`未上报` 状态条、`发布页 ↗`、三列信息格（`.hero-meta>div`）、双列瓦片（`.tile`）统一严格水平+垂直居中；重绘两套内联 SVG 刷新图标（MIUIX 细线圆弧 / MD3E 粗弧实心箭头 + 按压圆角形变） |
| `app/src/main/res/values/styles.xml` | 切换为浅色系统栏主题（`Theme.Material.Light.NoActionBar`，`#F7F7F7` 背景） |
| `app/src/main/res/values-night/styles.xml` | 新增深色系统栏主题（`Theme.Material.NoActionBar`，`#000000` 背景，自动跟随系统） |
| `app/src/main/java/io/github/etapurge/MainActivity.java` | 仅按系统 `UI_MODE_NIGHT_MASK` 动态设置状态栏、导航栏与 `WebView` 背景色（`#000000` / `#f7f7f7`），其余逻辑零改动 |
| `app/src/main/res/**`（图标资源） | 重绘启动图标为深空底亮蓝盾牌+闪电镂空 glyph（#171C25 / #5B8CFF）；新增自适应图标与 `monochrome` 单色层，Android 13+ 主题图标随壁纸动态取色 |
| `scripts/build-local.sh` | 新增 `SPLIT_ABI` 环境变量（支持 `arm64-v8a` / `x86_64` / `all`），按架构仅打包对应 `libdexkit.so` |
| `.github/workflows/release.yml` | 改为依次构建并校验 `arm64-v8a` 与 `x86_64` 两个分架构 APK，补加 `chmod +x scripts/fetch-libs.sh`，修正 `x86_64` 包的 `lib/x86_64/libdexkit.so` 校验 |

---

## 三、使用的设计规范 Skill（必读）

本 Fork 的 UI 严格遵循私人 Skill 仓库 **[`00lingsui/myagentskill`](https://github.com/00lingsui/myagentskill)** 中的三份规范：

- **`miuix`**：HyperOS / MIUIX 设计系统、浅灰画布 `#F7F7F7`、纯白无描边 `16px` 卡片、`12px` 光学内圆角控件、`#3482FF` 主蓝、深色纯黑 `#000000` 等规范
- **`m3-expressive`**：Material 3 Expressive 精确色阶/圆角/弹簧动效 token（`surface #FEF7FF` / dark `#141218`、`28px` 卡片、`16px` 光学内圆角、按钮按压 `CornerFull → 12px` 形变、`cubic-bezier(.42,1.67,.21,.90)`）
- **`material-expressive`**：交互完整性、对比度、居中对齐、减少动态效果（`prefers-reduced-motion`）与审查清单

### 拉取与加载方式

- **云端 Antigravity**：在项目资源中挂载 `00lingsui/myagentskill`（或授权 GitHub 访问），AGY 会自动扫描 `.agents/skills/*/SKILL.md`。
- **命令行拉取**：
  ```bash
  gh repo clone 00lingsui/myagentskill -- --depth 1
  # 规范路径：
  # myagentskill/.agents/skills/miuix/SKILL.md
  # myagentskill/.agents/skills/m3-expressive/SKILL.md
  # myagentskill/.agents/skills/material-expressive/SKILL.md
  ```

---

## 四、分架构构建与发布

当前 UI Fork Release：[`v1.8.3-ui`](https://github.com/00lingsui/eta-purge/releases/tag/v1.8.3-ui)（含 `etapurge-1.8.3-ui-arm64-v8a.apk`、`etapurge-1.8.3-ui-x86_64.apk` 与 `SHA256SUMS`）。

```bash
# 本地分架构构建
SPLIT_ABI=arm64-v8a ./scripts/build-local.sh
SPLIT_ABI=x86_64 ./scripts/build-local.sh

# 推送 main 后，在新版本上打标签并推送即可自动触发分架构发布（标签推送触发；注意 -R 显式指定 Fork 仓库，避免误指上游 dfkcj/eta-purge）
git push origin main
git tag v1.8.3-ui && git push origin v1.8.3-ui
# 仅在需要手动重跑时使用：
gh workflow run release.yml -R 00lingsui/eta-purge --ref v1.8.3-ui
```
