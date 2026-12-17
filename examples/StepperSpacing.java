import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;

/** Full example: transparent stepper surfaces inside one shared parent glass. */
public final class StepperSpacing {
 public static void main(String[] args)throws Exception {
  DesktopWindow.run("Horizontal steppers",980,680,ui->{
   GroupBox group=new GroupBox("透明微调器 / 统一间距");
   group.bounds(48,48,480,294);group.layout(Panel.Layout.COLUMN);
   Spinner integer=new Spinner(14).range(0,23);
   Spinner decimal=new Spinner(1.25).range(-10,10).step(.25).decimals(2);
   TimePicker time=new TimePicker();
   integer.bounds(0,0,180,40);decimal.bounds(0,0,180,40);time.bounds(0,0,240,38);
   Label value=new Label("点击左右符号，或在中间编辑数值");value.bounds(0,0,400,30);
   integer.onChange(w->value.text("当前数值："+integer.number()));
   group.add(integer);group.add(decimal);group.add(time);group.add(value);ui.root().add(group);
  });
 }
}
