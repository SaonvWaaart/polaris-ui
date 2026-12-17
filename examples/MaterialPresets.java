import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;

/** Named presets change all eight material values while retaining the current palette. */
public final class MaterialPresets {
    public static void main(String[] args)throws Exception{
        DesktopWindow.Options options=new DesktopWindow.Options();
        options.title="LiquidGlass — Morden / LiquidGlass / Normal";
        options.width=1280;options.height=850;options.grid=true;options.animate=false;
        for(String arg:args){
            if(arg.startsWith("--frames="))options.frames=Integer.parseInt(arg.substring(9));
            else if(arg.startsWith("--screenshot="))options.screenshot=arg.substring(13);
            else if(arg.equals("--light"))options.light=true;
            else throw new IllegalArgumentException("Unknown argument: "+arg);
        }
        if(options.screenshot!=null&&options.frames==0)options.frames=8;
        DesktopWindow.run(options,ui->{
            // Enum applies exactly the requested values, not a replacement Theme.
            MaterialPreset.MORDEN.applyTo(ui.theme());
            Panel preview=new Panel();preview.bounds(32,32,440,330);
            Label title=new Label("三个模板，共用一套控件").size(22);title.bounds(16,16,408,40);preview.add(title);
            TextField input=new TextField("仍可调整单项参数");input.bounds(16,82,408,40);preview.add(input);
            Switch toggle=new Switch("观察选中 tint 增量");toggle.bounds(16,142,408,36);preview.add(toggle);
            Button action=new Button("按压动画仍然保留");action.bounds(16,206,238,42);
            action.onClick(w->ui.notify("材质模板","只改材质，不改布局与动画"));preview.add(action);
            ui.root().add(preview);

            GlassSettingsDialog dialog=new GlassSettingsDialog();
            Button open=new Button("LiquidGlass 设置 / 模板");open.bounds(32,394,320,42);
            open.onClick(w->dialog.open(ui));ui.root().add(open);dialog.open(ui);

            // Embedded settings panels expose the same operation:
            // dialog.settings().applyPreset(MaterialPreset.LIQUID_GLASS);
            // MaterialPreset.NORMAL.applyTo(ui.theme());
        });
    }
}
