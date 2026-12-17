import polaris.sdk.ui.Theme;
import polaris.sdk.ui.render.NativeBackend;
import polaris.sdk.ui.render.NativePainter;
import java.awt.Canvas;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Frame;
import java.nio.ByteBuffer;

/** Off-screen window test of the packaged JNI library; no Robot or input injection. */
public final class NamespaceNativeSmoke {
    public static void main(String[] args) throws Exception {
        System.setProperty("sun.java2d.opengl", "false");
        System.setProperty("sun.java2d.d3d", "false");
        Frame window = new Frame("PolarisUI namespace smoke");
        Canvas canvas = new Canvas();
        EventQueue.invokeAndWait(() -> {
            window.setUndecorated(true);
            canvas.setPreferredSize(new Dimension(640, 480));
            window.add(canvas);
            window.pack();
            window.setLocation(-5000, -3000);
            window.setVisible(true);
        });
        try (NativeBackend gpu = NativeBackend.open(canvas);
             NativePainter painter = new NativePainter(gpu)) {
            Theme theme = Theme.dark().tint(0f).blur(0f).refraction(30f);
            gpu.background(640, 480, 0, false, theme);
            painter.begin(640, 480, 640, 480);
            painter.configure(theme);
            painter.fill(0, 0, 640, 480, 0, 0xff102137);
            painter.fill(40, 40, 200, 180, 0, 0xffff0000);
            painter.backdrop();
            painter.glass(280, 80, 240, 240, 32, theme, 0);
            painter.text("PolarisUI", 300, 130, 22, 0xffffffff);
            painter.flushWindow(640, 480, 0, 0, 0);
            gpu.checkError();
            ByteBuffer pixels = gpu.screenshot(640, 480);
            int center = ((480 - 1 - 100) * 640 + 100) * 4;
            if ((pixels.get(center) & 255) < 240 || (pixels.get(center + 1) & 255) > 10) {
                throw new AssertionError("Framebuffer does not contain the rendered red shape");
            }
            gpu.swap();
            System.out.println("PASS packaged JNI load, OpenGL draw/readback and glyph upload: " + gpu.renderer());
        } finally {
            EventQueue.invokeAndWait(window::dispose);
        }
    }
}
