# 系统接口与许可证

有权按 MIT 授权且未单独标注第三方许可的 PolarisUI Java、C、GLSL、示例、脚本和文档适用根目录 [MIT License](LICENSE)。此许可不替第三方重新授权。此前发行物的许可记录保留于 [历史 MIT](licenses/MIT-legacy.txt) 和 [历史非商业许可](licenses/PolarisUI-NC-FullSource-1.0-legacy.txt)。

WGL 窗口生命周期沿用原 1.1.1 修复版，并扩展为通用绘制后端；没有包含 Apple 私有代码。

没有捆绑 LWJGL、GLFW、Java 运行时、Mesa、操作系统 OpenGL 库或字体文件。系统字体由用户安装的 Java/操作系统在运行时提供。

JNI/JAWT 头文件在构建时从当前 JDK 读取，不复制到发布源包。JDK 及其系统实现适用发行方的许可证。Windows 最小声明只描述所使用的公开 Win32 ABI；运行时从系统加载 OpenGL，JAWT 从 java.home 的绝对位置加载。

开发时参考的公开接口：

- Oracle Java 8 JAWT Native Interface：`https://docs.oracle.com/javase/8/docs/technotes/guides/awt/AWT_Native_Interface.html`
- Oracle Java 8 InputMethodRequests：`https://docs.oracle.com/javase/8/docs/api/java/awt/im/InputMethodRequests.html`
- Microsoft wglMakeCurrent：`https://learn.microsoft.com/en-us/windows/win32/api/wingdi/nf-wingdi-wglmakecurrent`
- Khronos OpenGL reference：`https://registry.khronos.org/OpenGL-Refpages/gl4/`

这些参考不表示官方认证或逐平台验证。实际验证环境见 TEST-REPORT.md。

Javadoc 生成器附带的脚本、样式及其 `docs/javadoc/legal/` 声明保持原有许可；它们不因 SDK 许可变更而被重新授权。

官网宣传片配乐 Electric Dreams — Scott Buckley 继续按 CC BY 4.0 使用，来源为 `https://www.scottbuckley.com.au/library/electric-dreams/`，许可为 `https://creativecommons.org/licenses/by/4.0/`。节选、淡入淡出及响度处理的署名保留于视频 credits。SDK ZIP 不包含宣传片或配乐；本源码版的 MIT 许可不改变该配乐的独立许可。
