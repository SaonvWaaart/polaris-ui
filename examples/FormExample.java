import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;

/** Local form validation demo. No account creation, network request or secret logging. */
public final class FormExample {
 public static void main(String[] args)throws Exception {
  DesktopWindow.run("LiquidGlass Form",1000,720,ui->{
   GroupBox form=new GroupBox("表单示例");form.bounds(45,45,540,575);ui.root().add(form);
   TextField name=new TextField();name.placeholder("名称");name.bounds(24,61,492,40);form.add(name);
   PasswordField password=new PasswordField();password.placeholder("密码（仅本地演示）");password.bounds(24,121,492,40);form.add(password);
   ComboSelect mode=new ComboSelect("个人工作区","团队工作区","测试工作区");mode.bounds(24,181,492,40);form.add(mode);
   NumberField capacity=new NumberField(10).range(1,100);capacity.bounds(24,241,492,40);form.add(capacity);
   RadioGroup quality=new RadioGroup("标准","精细","自定义");quality.bounds(24,301,492,38);quality.select(0);form.add(quality);
   CheckBox agreement=new CheckBox("确认这是本地示例，不会发送数据");agreement.bounds(24,356,492,38);form.add(agreement);
   Button submit=new Button("验证表单").primary(true);submit.bounds(24,418,492,42);form.add(submit);
   Label status=new Label("尚未提交").size(13);status.bounds(24,486,492,56);form.add(status);
   submit.onClick(w->{
    if(name.value().trim().isEmpty()){status.text("请输入名称。");ui.focus(name);return;}
    if(password.value().length()<6){status.text("演示校验：密码至少 6 个字符。");ui.focus(password);return;}
    if(!agreement.selected()){status.text("请勾选确认。");return;}
    status.text("验证通过："+name.value()+" / "+mode.value()+" / "+capacity.number());
    ui.notify("表单通过本地校验","密码没有写入日志、文件或网络。");
   });
  });
 }
}
