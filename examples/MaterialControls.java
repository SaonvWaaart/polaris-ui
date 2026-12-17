import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;

/** Reusable settings UI, live material setters, and standalone grid/animation controls. */
public final class MaterialControls {
    public static void main(String[] args) throws Exception {
        DesktopWindow.Options options=new DesktopWindow.Options();
        options.title="LiquidGlass — 实时材质与网格";
        options.width=1180;options.height=800;options.grid=true;
        DesktopWindow.run(options,ui->{
            ui.theme().sigma(18).blur(.98f).refraction(10).shine(.82f).dispersion(.85f).tint(.20f);
            ui.background().grid(true).animated(false);

            Panel preview=new Panel();preview.bounds(36,36,430,340);
            Label title=new Label("同一块玻璃，实时调节").size(23);
            title.bounds(16,16,390,40);preview.add(title);
            TextField input=new TextField("文字在玻璃之后绘制，保持清晰");
            input.bounds(16,80,398,40);preview.add(input);
            Switch toggle=new Switch("选中使用材质 tint");
            toggle.bounds(16,136,370,38);preview.add(toggle);
            Button action=new Button("示例按钮");action.bounds(16,192,190,40);
            action.onClick(w->ui.notify("LiquidGlass", "设置作用于当前 Ui 的共享主题"));preview.add(action);
            Slider slider=new Slider().range(0,1).value(.5);
            slider.bounds(16,258,398,34);preview.add(slider);ui.root().add(preview);

            // The same panel used by the gallery can be embedded directly, without an overlay.
            GlassSettingsPanel settings=new GlassSettingsPanel();
            settings.bounds(496,36,648,settings.preferredHeight(648));
            ui.root().add(settings);

            // Or use a reusable floating dialog; do not open a new OS/OpenGL window.
            GlassSettingsDialog dialog=new GlassSettingsDialog();
            Button open=new Button("浮动设置窗口");open.bounds(36,400,210,40);
            open.onClick(w->dialog.open(ui));ui.root().add(open);
        });
    }
}
