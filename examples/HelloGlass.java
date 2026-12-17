import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;

/** A complete minimal application. All client controls are painted by the OpenGL backend. */
public final class HelloGlass {
 public static void main(String[] args)throws Exception {
  DesktopWindow.run("Hello LiquidGlass",980,680,ui->{
   Panel panel=new Panel();panel.bounds(56,65,520,350);panel.padding(24).gap(18).layout(Panel.Layout.COLUMN);
   Label heading=new Label("我的第一个液态玻璃界面").size(22);heading.bounds(0,0,440,38);
   TextField input=new TextField("Hello, LiquidGlass");input.bounds(0,0,440,40);
   CheckBox blur=new CheckBox("开启背景模糊");blur.bounds(0,0,440,35);blur.selected(true);
   blur.onChange(w->ui.theme().sigma=blur.selected()?18:0);
   Button button=new Button("读取输入内容").primary(true);button.bounds(0,0,440,40);
   Label result=new Label("等待操作").size(14);result.bounds(0,0,440,40);
   button.onClick(w->{result.text(input.value());ui.notify("按钮已点击","事件来自 OpenGL 控件树。");});
   panel.add(heading);panel.add(input);panel.add(blur);panel.add(button);panel.add(result);ui.root().add(panel);
  });
 }
}
