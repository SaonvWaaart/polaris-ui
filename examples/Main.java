import polaris.sdk.ui.DesktopWindow;
import polaris.sdk.ui.controls.Button;
import polaris.sdk.ui.controls.Label;
import polaris.sdk.ui.controls.Panel;
import polaris.sdk.ui.controls.TextField;

public final class Main {
    public static void main(String[] args) throws Exception {
        DesktopWindow.run("我的 LiquidGlass 程序", 1000, 700, ui -> {
            // 创建一次，后续由库负责事件、动画和绘制。
            Panel panel = new Panel();
            panel.bounds(40, 40, 440, 280);
            panel.layout(Panel.Layout.COLUMN);
            panel.padding(16).gap(12);

            Label title = new Label("液态玻璃界面").size(22);
            title.bounds(0, 0, 408, 36);

            TextField input = new TextField("输入一些内容");
            input.bounds(0, 0, 408, 40);

            Button button = new Button("读取输入").primary(true);
            button.bounds(0, 0, 408, 40);

            Label result = new Label("等待点击");
            result.bounds(0, 0, 408, 32);

            button.onClick(widget -> {
                result.text(input.value());
                ui.notify("已读取", input.value());
            });

            panel.add(title);
            panel.add(input);
            panel.add(button);
            panel.add(result);
            ui.root().add(panel);
        });
    }
}
