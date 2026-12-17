# Java 21 版本

**此源码发布版使用 MIT 许可。** 详见 [许可说明](../docs/LICENSE.md) 与根目录 [LICENSE](../LICENSE)。JAR 的 `META-INF/` 中附带许可及历史声明。

项目引用 `lib/liquidglass-ui-jdk21.jar`；启动展示使用 `run-demo.cmd` 或 `sh run-demo.sh`。

最低运行版本是 Java 21；此包不包含 Java 运行时。Windows/Linux x64 原生库已在 JAR 内。

`lib/` 同时提供源码与 Javadoc JAR。两个目标共享相同 Java API、GLSL 和原生实现，仅编译目标不同。

完整文档、21 个示例及源码位于开发包根目录。根目录执行 `build.cmd 21` 或 `sh build.sh 21` 重建本目标。

## 场景示例

运行展示后点击左侧“场景示例”，或执行 `java -jar demo/liquidglass-ui-demo-jdk21.jar --scene=food`。其他值：chat、client、music、settings、files。材质设置和网格背景保留。
