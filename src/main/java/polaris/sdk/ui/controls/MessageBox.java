package polaris.sdk.ui.controls;
import polaris.sdk.ui.*;
import java.util.function.Consumer;
public class MessageBox extends Modal {
 private final Label body;private final Button cancel=new Button("取消"),ok=new Button("确定").primary(true);
 public MessageBox(){this("消息","操作已完成",null);}
 public MessageBox(String title,String message,Consumer<Boolean> answer){
  super(title);w=440;h=212;body=new Label(message);add(body);add(cancel);add(ok);
  cancel.onClick(b->{close();if(answer!=null)answer.accept(false);});
  ok.onClick(b->{close();if(answer!=null)answer.accept(true);});
 }
 @Override protected void layoutChildren(){
  float footer=h-padding-Spacing.CONTROL_HEIGHT,bw=Math.min(104,Math.max(0,(w-2*padding-gap)/2));
  body.bounds(padding,contentTop(),Math.max(0,w-2*padding),Math.max(0,footer-gap-contentTop()));
  cancel.bounds(w-padding-2*bw-gap,footer,bw,Spacing.CONTROL_HEIGHT);
  ok.bounds(w-padding-bw,footer,bw,Spacing.CONTROL_HEIGHT);
 }
}
