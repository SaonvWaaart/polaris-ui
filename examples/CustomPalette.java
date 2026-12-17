import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;
/** Global theme colors; all values are ARGB, not RGBA. */
public final class CustomPalette {
 public static void main(String[] args)throws Exception{
  DesktopWindow.run("LiquidGlass 2.4 - custom palette",1080,740,ui->{
   Theme custom=Theme.dark()
    .background(Colors.hex("#15111C")).backgroundAccent(Colors.hex("#3A2E49"))
    .surface(Colors.hex("#241A30")).text(Colors.hex("#F4EEF8")).muted(Colors.hex("#B9AFC5"))
    .accent(Colors.hex("#DBCBEB")).accentText(Colors.hex("#251B30"))
    .highlight(Colors.hex("#F3E6FF")).shadow(Colors.BLACK)
    .selected(Colors.hex("#70745C8A")).disabledText(Colors.hex("#807187"))
    .antialiasing(Antialiasing.HIGH).textMode(TextMode.AUTO);
   ui.setTheme(custom);
   Panel p=new Panel();p.bounds(40,40,600,450);p.layout(Panel.Layout.COLUMN).padding(24).gap(16);ui.root().add(p);
   Label label=new Label("全局自定义配色").size(26).weight(600);label.bounds(0,0,500,44);p.add(label);
   TextField input=new TextField("颜色只改变材质参数，不新增覆盖层");input.bounds(0,0,500,42);p.add(input);
   Button button=new Button("主题颜色按钮").primary(true);button.bounds(0,0,500,42);button.onClick(w->ui.notify("颜色已应用","按钮、通知和弹出层共享主题。"));p.add(button);
   ColorPicker accent=new ColorPicker().color(custom.accent);accent.bounds(0,0,500,42);accent.onChange(w->ui.theme().accent(accent.color()));p.add(accent);
   ColorPicker tint=new ColorPicker().color(custom.surface);tint.bounds(0,0,500,42);tint.onChange(w->ui.theme().surface(tint.color()));p.add(tint);
   Switch sw=new Switch("开关也使用当前强调色");sw.bounds(0,0,500,36);sw.selected(true);p.add(sw);
  });
 }
}
