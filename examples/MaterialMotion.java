import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;
/** One material surface per button: states adjust tint, geometry and text spring together. */
public final class MaterialMotion {
 public static void main(String[] args)throws Exception{
  DesktopWindow.run("Material + Motion",920,600,ui->{
   Theme t=Theme.dark(); // Neutral defaults; sigma=18, blur=.98, shine=.82, dispersion=.85.
   // t.reducedMotion=true; // Optional: snap to final state without animated interpolation.
   ui.theme(t);
   Panel panel=new Panel();panel.bounds(40,50,520,340);
   Label title=new Label("Material, not overlays.").size(24).weight(600);title.bounds(24,24,460,40);panel.add(title);
   Button press=new Button("按下并松开").primary(true);press.bounds(24,88,190,44);press.onClick(w->ui.notify("按钮","文字和玻璃共同按压、回弹"));panel.add(press);
   ToggleButton toggle=new ToggleButton("选中只改变玻璃 tint");toggle.bounds(24,158,260,44);panel.add(toggle);
   Switch sw=new Switch("弹性滑动的开关");sw.bounds(24,230,280,36);panel.add(sw);
   ui.root().add(panel);
  });
 }
}
