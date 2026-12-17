import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;
/** Run this example to compare global coverage and text reconstruction. */
public final class RenderingQuality {
 public static void main(String[] args)throws Exception{
  DesktopWindow.run("LiquidGlass 2.4 - rendering quality",1100,760,ui->{
   ui.theme().antialiasing(Antialiasing.HIGH).textMode(TextMode.AUTO).pixelSnap(true);
   Panel panel=new Panel();panel.bounds(40,40,800,580);panel.layout(Panel.Layout.COLUMN).padding(24).gap(16);
   Label title=new Label("抗锯齿与字体 / Rendering quality").size(26).weight(600);title.bounds(0,0,750,42);panel.add(title);
   ButtonGroup quality=new ButtonGroup("关闭","解析 AA","高质量 AA");quality.bounds(0,0,750,40);quality.select(2);
   quality.onChange(w->ui.antialiasing(Antialiasing.values()[quality.selectedIndex()]));panel.add(quality);
   ButtonGroup textMode=new ButtonGroup("自动选择","DPI 原生覆盖","SDF 字体");textMode.bounds(0,0,750,40);textMode.select(0);
   textMode.onChange(w->ui.theme().textMode(TextMode.values()[textMode.selectedIndex()]));panel.add(textMode);
   for(int size:new int[]{12,16,24,36}){Label line=new Label("清晰的文字 / Aa Bb 012345  "+size+"px").size(size);line.bounds(0,0,750,size+16);panel.add(line);}
   TextField input=new TextField("可编辑，试试选区、光标和中英文混排");input.bounds(0,0,750,42);panel.add(input);
   ui.root().add(panel);
  });
 }
}
