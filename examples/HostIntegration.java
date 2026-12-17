import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;
import polaris.sdk.ui.render.*;

/**
 * Adapter for an existing desktop OpenGL 3.3+ renderer (including a LWJGL-owned context).
 * Construct and use on the thread where the host context is already current.
 * The library creates neither a window nor another GL context in this mode.
 */
public final class HostIntegration implements AutoCloseable {
 private final NativeBackend backend;
 private final NativePainter painter;
 public final Ui ui;
 public HostIntegration()throws Exception {
  backend=NativeBackend.attachCurrentContext();painter=new NativePainter(backend);ui=new Ui();
  Panel panel=new Panel();panel.bounds(35,35,410,250);ui.root().add(panel);
  Label label=new Label("宿主 OpenGL 中的 LiquidGlass UI").size(18);label.bounds(20,24,370,35);panel.add(label);
  TextField input=new TextField("可以编辑");input.bounds(20,84,370,40);panel.add(input);
  Button button=new Button("触发事件").primary(true);button.bounds(20,148,180,40);button.onClick(w->ui.notify("宿主集成",input.value()));panel.add(button);
 }
 /** Input coordinates use top-left logical UI units, not physical framebuffer pixels. */
 public void input(UiEvent event){ui.input(event);}
 /** Other threads may schedule model changes rather than touching retained widgets directly. */
 public void post(Runnable task){ui.post(task);}
 /**
  * Call AFTER the host scene has been drawn into an opaque, resolved SDR framebuffer.
  * framebuffer=0/colorBuffer=0x0405: double-buffered window backbuffer.
  * framebuffer>0/colorBuffer=0x8CE0: host FBO, GL_COLOR_ATTACHMENT0.
  */
 public void render(int framebuffer,int colorBuffer,int pixelWidth,int pixelHeight,
                    float logicalWidth,float logicalHeight,double timeSeconds,
                    float pointerX,float pointerY){
  if(pixelWidth<=0||pixelHeight<=0||logicalWidth<=0||logicalHeight<=0)return;
  painter.begin(logicalWidth,logicalHeight,pixelWidth,pixelHeight);
  ui.render(painter,logicalWidth,logicalHeight,timeSeconds);
  painter.flush(framebuffer,colorBuffer,pixelWidth,pixelHeight,ui.theme().sigma,pointerX,pointerY);
 }
 /** Close before destroying the HOST context. The host context itself is not destroyed here. */
 @Override public void close(){try{painter.close();}finally{backend.close();}}
}
