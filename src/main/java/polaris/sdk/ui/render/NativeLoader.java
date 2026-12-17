package polaris.sdk.ui.render;

import java.io.*;
import java.nio.file.*;
import java.util.Locale;

final class NativeLoader {
    private static boolean loaded;
    static synchronized String load() throws IOException {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        String arch = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT);
        if (!"amd64".equals(arch) && !"x86_64".equals(arch)) {
            throw new IOException("示例只打包了 x64 原生库，当前 Java 架构为 " + arch + "。");
        }
        boolean windows = os.startsWith("windows");
        boolean linux = os.contains("linux");
        if (!windows && !linux) throw new IOException("离线示例目前只打包 Windows x64 / Linux x64 原生库。");

        File javaHome = new File(System.getProperty("java.home"));
        String jawtName = windows ? "jawt.dll" : "libjawt.so";
        String[] roots = windows
                ? new String[]{"bin", "jre/bin"}
                : new String[]{"lib", "lib/amd64", "lib/x86_64", "jre/lib/amd64"};
        File jawt = null;
        for (String dir : roots) {
            File f = new File(new File(javaHome, dir), jawtName);
            if (f.isFile()) { jawt = f; break; }
        }
        if (jawt == null) throw new IOException("没有在 " + javaHome + " 中找到 " + jawtName + "；需要桌面版 Java，而不是 headless-only JRE。");

        String file = windows ? "liquidglass-ui.dll" : "libliquidglass-ui.so";
        String resource = "/natives/" + (windows ? "windows-x64/" : "linux-x64/") + file;
        if(loaded)return jawt.getCanonicalPath();
        Path dir = Files.createTempDirectory("liquidglass-ui-");
        dir.toFile().deleteOnExit();
        Path out = dir.resolve(file);
        try (InputStream in = NativeLoader.class.getResourceAsStream(resource)) {
            if (in == null) throw new IOException("JAR 缺少原生资源：" + resource);
            Files.copy(in, out, StandardCopyOption.REPLACE_EXISTING);
        }
        out.toFile().deleteOnExit();
        System.load(out.toAbsolutePath().toString());
        loaded=true;
        return jawt.getCanonicalPath();
    }
    private NativeLoader() {}
}
