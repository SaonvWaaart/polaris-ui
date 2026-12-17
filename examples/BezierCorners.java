import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;
/** Four cubics, independently adjustable radii and smoothing, still a GPU distance field. */
public final class BezierCorners {
 public static void main(String[] args)throws Exception{
  DesktopWindow.run("LiquidGlass 2.4 - four cubic corners",1080,740,ui->{
   Panel p=new Panel();p.bounds(40,40,880,470);p.padding(24);ui.root().add(p);
   Label title=new Label("四段三次贝塞尔圆角").size(26);title.bounds(24,24,800,44);p.add(title);
   Button a=new Button("12 / 32 / 6 / 24");a.bounds(24,95,330,105);a.radius(12,32,6,24);p.add(a);
   Button b=new Button("独立左上角");b.bounds(385,95,400,105);b.radius(20);b.corner(Corner.TOP_LEFT,new BezierCorner(48,.9f));p.add(b);
   Slider smooth=new Slider().range(0,1).value(.55);smooth.bounds(24,244,760,38);smooth.onChange(w->{
    float v=(float)smooth.value();ui.theme().cornerSmoothing(v);a.corners(CornerRadii.of(12,32,6,24,v));
   });p.add(smooth);
   Label help=new Label("曲线始终由 GLSL 求最近点。\n四角控制柄与半径可独立配置；圆形控件仍可保持圆形。").size(15);help.bounds(24,316,800,65);p.add(help);
  });
 }
}
