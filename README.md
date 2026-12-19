# PolarisUI Java SDK 2.4.5

本仓库提供 PolarisUI SDK 2.4.5 的 Java 源码版，包含 Java 控件库、C/JNI 原生渲染后端、GLSL 着色器、示例程序与测试套件。独立 C++ SDK 与官网源码不在本仓库内；官网 [下载页](https://ui.polarise.lol/download) 提供单独的预编译发行包，许可应以对应下载包的声明为准。

本仓库仅分发源代码与文档，不包含预编译 JAR、原生动态库（`.dll` / `.so`）、生成的 Javadoc、离线文档站点（`index.html`）。运行桌面图形程序前，需先构建原生渲染库，再编译 Java 目标。完整源码构建步骤见 [BUILD-FROM-SOURCE.md](BUILD-FROM-SOURCE.md)，历史变更见 [CHANGELOG.md](CHANGELOG.md)。

## 界面示例

以下截图由 PolarisUI 2.4.5 的 **Java SDK + OpenGL 后端**实际渲染。点击图片可查看原图。

[![零染色、零模糊的玻璃折射效果](docs/images/refraction-zero.png)](docs/images/refraction-zero.png)

| 材质配置 | 深色音乐播放器 |
| --- | --- |
| [![玻璃材质配置面板](docs/images/material-settings.png)](docs/images/material-settings.png) | [![深色音乐播放器界面](docs/images/music-dark.png)](docs/images/music-dark.png) |
| 实时调节模糊、折射、色散和高光。 | 曲目列表、收藏、播放进度与音量控件。 |
| **浅色偏好设置** | **浅色文件管理** |
| [![浅色偏好设置界面](docs/images/settings-light.png)](docs/images/settings-light.png) | [![浅色文件管理界面](docs/images/files-light.png)](docs/images/files-light.png) |
| 主题切换、表单、配色与开关。 | 目录树、搜索、文件列表与操作控件。 |

应用场景使用本地示例数据，音乐页仅演示界面。可从 [示例目录](examples/) 查看相关代码，或查看[官网渲染记录](https://ui.polarise.lol/media/render-manifest.json)。


## 核心能力

- **Java 8 与 Java 21 双目标**：共享同一套源码与公开 API，分别编译为 class major 52 与 65。包名为 `polaris.sdk.ui`，控件、渲染与场景实现分别位于 `.controls`、`.render`、`.samples`；从旧包名 `dev.liquidglass.ui` 迁移需更新导入并重新编译。构建产物沿用 `liquidglass-ui-jdk8.jar` 与 `liquidglass-ui-jdk21.jar` 命名。
- **68 类控件与实时材质控制**：提供表单、列表、导航、弹窗、布局、动画与自定义绘制能力。内置可复用组件 `GlassSettingsPanel` 与 `GlassSettingsDialog`，可在运行时调节高斯模糊、折射强度、边缘高光、RGB 色散、tint、表面不透明度以及 GPU 网格背景。
- **抗锯齿与字形渲染**：`Antialiasing` 支持 `OFF`、`ANALYTIC` 与 `HIGH`，其中 `HIGH` 对 SDF 覆盖使用四个子像素采样点。文本调用本机系统字体，支持 `TextMode.AUTO`、`COVERAGE`、`SDF` 及像素对齐：小字号静态文本按 framebuffer DPI 缓存灰度覆盖字形，大字号或缩放文本使用单通道 SDF 字形图集。
- **四角独立贝塞尔轮廓与嵌套裁剪**：支持为控件四个角分别配置圆角半径与三次贝塞尔形状（`BezierCorner`），GPU 数值求解到三次曲线的最近点距离。玻璃、描边、边缘高光、填充及 `Panel` 默认开启的子内容裁剪共用同一轮廓。
- **可配置配色系统**：默认采用黑白灰配色，支持自定义背景、玻璃 tint、主次文字、强调色、强调色文字、边缘高光、边缘阴影、选中色与语义色，控件状态变化直接驱动材质参数更新。

## 材质模板

内置 `Morden`（保留原始拼写）、`LiquidGlass` 与 `Normal` 三种材质模板。应用模板会同步设置以下八项参数，不改变配色、字体、圆角、抗锯齿、动画或网格状态，应用后仍可继续单项微调：

| 参数 | Morden | LiquidGlass | Normal |
| --- | --- | --- | --- |
| 模糊强度 / Gaussian sigma（物理 px） | 15 | 1.5 | 0 |
| 折射强度 | 15 | 30 | 0 |
| RGB 色散 | 1 | 2 | 0 |
| 表面不透明度 | 1 | 1 | 1 |
| 边缘高光 | 1.5 | 1.5 | 1.5 |
| 模糊混合比例 | 1.00 | 1.00 | 0 |
| 材质 tint | 0.5 | 0.5 | 1 |
| 选中 tint 增量 | 0.5 | 0.5 | 1 |

`Normal` 按给定参数保留 `1.5` 的边缘高光；当 `sigma` 为 `0` 时，背景模糊开关同步显示为关闭。代码接入可调用 `MaterialPreset.MORDEN.applyTo(ui.theme())`，或通过设置面板调用 `applyPreset(MaterialPreset.LIQUID_GLASS)`。完整示例见 `examples/MaterialPresets.java`，详细说明见 [docs/MATERIAL-PRESETS.md](docs/MATERIAL-PRESETS.md)。

## 环境要求与从源码构建

### 环境要求

- **JDK**：构建 Java 8 与 Java 21 双目标需 JDK 21 或更高版本；仅构建 Java 8 目标可使用 JDK 8 或更高版本。
- **原生工具链**：Linux x64 需安装 C 编译器与 X11 开发头文件；Windows x64 需在 Visual Studio Developer Command Prompt 中构建。
- **图形运行环境**：打开桌面窗口需要本机桌面 Java 运行时与 OpenGL 3.3+ 驱动；Linux 端需要 X11/XWayland、`libGL` 与 `libX11`。

### 构建步骤

1. **先构建原生渲染后端**（需要打开图形窗口的 JAR 依赖此步骤）：

```sh
# Linux x64
sh native/build-linux.sh
```

```bat
:: Windows x64（在 Visual Studio Developer Command Prompt 中运行）
native\build-windows.cmd
```

2. **构建 Java 目标、源码 JAR 与示例**：

```sh
# Linux：同时构建 Java 8 与 Java 21 目标
sh build.sh all
# 仅构建单个目标（8 或 21）
sh build.sh 8
sh build.sh 21
```

```bat
:: Windows
build.cmd all
build.cmd 8
build.cmd 21
```

3. **按需生成本地 Javadoc**：

```sh
# Linux
sh build-docs.sh
```

```bat
:: Windows
build-docs.cmd
```

请勿在同一 classpath 中同时放入 Java 8 与 Java 21 两个目标，也不要混放 library JAR 与 demo JAR。原生动态库需与当前源码版本配套构建，不要与旧版产物混用。

## 最小使用示例

完成构建后，Java 8 目标引用 `jdk8/lib/liquidglass-ui-jdk8.jar`，Java 21 目标引用 `jdk21/lib/liquidglass-ui-jdk21.jar`：

```java
import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;

public final class Hello {
    public static void main(String[] args) throws Exception {
        DesktopWindow.run("PolarisUI 2.4.5", 1080, 740, ui -> {
            ui.theme()
                .antialiasing(Antialiasing.HIGH)
                .textMode(TextMode.AUTO)
                .pixelSnap(true)
                .accent(Colors.hex("#DADADA"))
                .highlight(Colors.WHITE);

            Button button = new Button("四角独立的按钮");
            button.bounds(40, 50, 280, 70);
            button.radius(16, 24, 10, 18);
            button.corner(Corner.TOP_LEFT, new BezierCorner(22, 0.8f));
            button.onClick(w -> ui.notify("完成", "SDF、文字和动画均已接入"));
            ui.root().add(button);
        });
    }
}
```

控件的通用 setter 返回 `Widget`，专用 setter 返回对应具体类型。坐标与圆角半径使用父级局部逻辑单位，高斯模糊 `sigma` 使用物理像素。

## 运行测试、演示与示例

### 运行逻辑测试

```sh
sh tests/run-logic.sh
```

独立的窗口与 GPU 检查脚本位于 `tests/` 目录。

### 启动演示程序

在已构建原生库的图形会话中运行：

```sh
java -jar jdk21/demo/liquidglass-ui-demo-jdk21.jar
java -jar jdk8/demo/liquidglass-ui-demo-jdk8.jar --aa=HIGH --text=AUTO
java -jar jdk21/demo/liquidglass-ui-demo-jdk21.jar --page=8
java -jar jdk21/demo/liquidglass-ui-demo-jdk21.jar --material-settings --grid
```

也可直接执行根目录的 `run-demo.sh` 或 `run-demo.cmd`。

演示程序内置 6 个完整组合界面示例（外卖点餐、即时聊天、客户端模块配置面板、音乐播放、系统设置、文件管理），可通过 `--scene` 参数或 `Ctrl+K` 命令面板跳转：

```sh
java -jar jdk8/demo/liquidglass-ui-demo-jdk8.jar --scene=food
java -jar jdk21/demo/liquidglass-ui-demo-jdk21.jar --scene=chat
java -jar jdk21/demo/liquidglass-ui-demo-jdk21.jar --scene=client --grid
```

`--scene` 支持 `food`、`chat`、`client`、`music`、`settings`、`files`，`--page=0..9` 对应演示程序各分页。所有场景均为纯本地内存态 UI 交互模拟，不联网、不交易、不输出音频、不读写本地磁盘文件，也不包含任何进程注入或游戏外挂功能。实现说明见 [docs/SCENE-EXAMPLES.md](docs/SCENE-EXAMPLES.md)。

### 运行独立示例

`examples/` 目录包含 21 个示例入口与宿主接入源文件（详见 [examples/README.md](examples/README.md)）：

```bat
run-example.cmd 8 RenderingQuality
run-example.cmd 8 OpticsComparison
run-example.cmd 21 BezierCorners
run-example.cmd 21 CustomPalette
```

```sh
sh run-example.sh 21 OpticsComparison
sh run-example.sh 21 MaterialPresets
```

仅编译示例可使用 `compile-examples.sh` 或 `compile-examples.cmd`。

## 目录结构

- `src/`：Java 控件、布局、事件、字体、绘制指令、组合场景（`polaris.sdk.ui.samples`）与展示程序源码。
- `resources/`：玻璃材质、高斯模糊、三次贝塞尔距离场、SDF/覆盖字体及基础图元 GLSL 着色器。
- `native/`：C/JNI 桥接、WGL/GLX 上下文源码及原生构建脚本（`build-linux.sh`、`build-windows.cmd`）。
- `examples/`：21 个独立示例与宿主接入源文件。
- `tests/`：逻辑回归测试、API 测试与窗口/GPU 检查脚本。
- `docs/`：材质模板、光学效果、圆角裁剪、场景示例及限制说明文档。
- `jdk8/`、`jdk21/`：Java 8 与 Java 21 目标构建输出目录。
- `licenses/`：早期发行包许可条款归档。
- `tools/`：构建与文档辅助脚本工具。
- 根目录构建与运行脚本：`build.sh` / `build.cmd`、`build-docs.sh` / `build-docs.cmd`、`compile-examples.sh` / `compile-examples.cmd`、`run-demo.sh` / `run-demo.cmd`、`run-example.sh` / `run-example.cmd` 及 `pom.xml`。

## 验证范围与限制

- **本次验证通过**：Java 8 与 Java 21 目标编译通过，120 项逻辑测试全部通过。
- **本次未验证**：当前源码的原生库编译、Windows 实机环境、真实 GPU / 独立显卡渲染，以及真实 JDK 8 虚拟机运行。
- **平台与功能限制**：
  - 不捆绑字体文件，直接读取本机已安装字体。
  - 原生渲染后端仅覆盖 Windows x64 与 Linux x64，暂无 macOS、ARM 或 32 位实现。
  - 玻璃效果基于屏幕空间采样实现，字形图集采用单通道 SDF（区别于 MSDF），四段三次贝塞尔圆角为独立几何近似。
  - 暂未支持复杂文字 shaping、HDR、透明窗口背景合成、软换行、多列级联菜单与无障碍桥接，详见 [docs/LIMITATIONS.md](docs/LIMITATIONS.md)。

## 许可证

本源码仓库采用 MIT 许可证，允许商业使用，再分发时请保留版权与许可声明，详见 [LICENSE](LICENSE)。

第三方组件与材料各自保留原有许可，详见 [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md)。`licenses/` 目录中归档了早期预编译下载包的使用条款，仅作历史留存，不适用于本 MIT 源码发布版。
