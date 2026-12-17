package polaris.sdk.ui.controls;
import polaris.sdk.ui.*;

public class Notification extends Callout {private String title,body;public Notification(){this("通知","操作已完成");}public Notification(String title,String body){super(title,body);this.title=title;this.body=body;}public void show(Ui ui){ui.notify(title,body);}}
