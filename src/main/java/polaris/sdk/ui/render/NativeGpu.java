package polaris.sdk.ui.render;
import java.awt.Canvas;
import java.nio.*;
/** Internal native contract. Use NativeBackend, which validates thread/lifetime/arguments. */
final class NativeGpu {
 static native int protocolVersion();
 static native void open(Canvas canvas,String jawt,String[] shaders);
 static native void attach(String[] shaders);
 static native long clientSize();
 static native void background(int width,int height,float time,boolean grid,boolean light,int background,int accent);
 static native void submit(FloatBuffer commands,int count,int target,int colorBuffer,int width,int height,float uiWidth,float uiHeight,float sigma,float mouseX,float mouseY);
 static native int createTexture(int width,int height);
 static native void upload(int texture,int x,int y,int width,int height,ByteBuffer data);
 static native void deleteTexture(int texture);
 static native void readPixels(int width,int height,ByteBuffer output);
 static native void swap();static native String rendererString();static native String contextInfo();static native int glError();static native void close();
 private NativeGpu(){}
}
