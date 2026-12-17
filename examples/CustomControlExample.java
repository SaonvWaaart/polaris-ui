import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;

/** Custom retained Widget painted through the same backend-independent Painter interface. */
public final class CustomControlExample {
 public static final class Gauge extends Widget {
  private float value=.62f;
  public Gauge(){w=180;h=180;focusable=true;tooltip("点击切换进度；圆环在 shader 中绘制。");}
  public Gauge value(float v){value=Math.max(0,Math.min(1,v));return this;}
  @Override protected void paint(Painter p){
   p.glass(ax,ay,w,h,25,theme(),theme().blur);
   p.ring(ax+25,ay+25,130,9,1,-.25f,theme().border);
   p.ring(ax+25,ay+25,130,9,value,-.25f,theme().accent);
   String label=Math.round(value*100)+"%";p.text(label,ax+(w-p.textWidth(label,26))/2,ay+75,26,ink());
  }
  @Override public void activate(){value=value>.8f?.2f:value+.2f;changed();super.activate();}
 }
 public static void main(String[] args)throws Exception {
  DesktopWindow.run("Custom SDF Control",980,680,ui->{Gauge gauge=new Gauge();gauge.bounds(70,70,180,180);ui.root().add(gauge);});
 }
}
