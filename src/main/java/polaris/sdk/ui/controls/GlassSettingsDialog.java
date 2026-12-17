package polaris.sdk.ui.controls;

import polaris.sdk.ui.*;

/** Non-modal, draggable settings window. It can remain open while interacting with other controls. */
public class GlassSettingsDialog extends Dialog {
    private final ScrollPane scroller=new ScrollPane();
    private final GlassSettingsPanel settings=new GlassSettingsPanel();
    public GlassSettingsDialog(){
        super("LiquidGlass 设置");id("materialSettingsDialog");w=760;h=HEADER_HEIGHT+Spacing.GAP+settings.preferredHeight(w-2*Spacing.INSET)+Spacing.INSET;
        scroller.id("materialSettingsScroll");scroller.glass(false).padding(0).layout(Panel.Layout.COLUMN);
        settings.id("materialSettingsPanel");scroller.add(settings);add(scroller);
    }
    public GlassSettingsPanel settings(){return settings;}
    @Override protected void layoutChildren(){
        if(ui()!=null){
            w=Math.min(760,Math.max(1,ui().width()-32));
            h=Math.min(HEADER_HEIGHT+Spacing.GAP+settings.preferredHeight(w-2*Spacing.INSET)+Spacing.INSET,Math.max(1,ui().height()-32));
            float nx=Math.max(16,Math.min(x,ui().width()-w-16));
            float ny=Math.max(16,Math.min(y,ui().height()-h-16));
            if(nx!=x||ny!=y){x=nx;y=ny;ax=nx;ay=ny;smoothPosition(false);}
        }
        scroller.bounds(Spacing.INSET,HEADER_HEIGHT+Spacing.GAP,Math.max(0,w-2*Spacing.INSET),Math.max(0,h-HEADER_HEIGHT-Spacing.GAP-Spacing.INSET));
        settings.bounds(0,0,scroller.contentWidth(),settings.preferredHeight(scroller.contentWidth()));
    }
    @Override public void open(Ui ui){settings.syncFromModel();super.open(ui);}
}
