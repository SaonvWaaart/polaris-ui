import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;
import polaris.sdk.ui.demo.Gallery;

/** Exact requested values, model synchronization and measured responsive layout. */
public final class MaterialPresetTest {
    static int checks;
    static final String[] IDS={"materialMorden","materialLiquidGlass","materialNormal"};
    static final String[] NAMES={"Morden","LiquidGlass","Normal"};
    static final String[] FIELDS={"materialSigma","materialRefraction","materialDispersion","materialOpacity","materialShine","materialBlur","materialTint","materialSelectedTint"};
    // Test fixtures copied from the request, not obtained from the implementation.
    static final float[][] EXPECTED={{15,15,1,1,1.5f,1,.5f,.5f},{1.5f,30,2,1,1.5f,1,.5f,.5f},{0,0,0,1,1.5f,0,1,1}};
    static final MaterialPreset[] PRESETS={MaterialPreset.MORDEN,MaterialPreset.LIQUID_GLASS,MaterialPreset.NORMAL};
    static final LogicTest.RecordingPainter painter=new LogicTest.RecordingPainter();
    static void ok(boolean value,String message){if(!value)throw new AssertionError(message);checks++;System.out.println("PASS PRESET "+checks+": "+message);}
    static float[] values(Theme t){return new float[]{t.sigma,t.refraction,t.dispersion,t.surfaceOpacity,t.shine,t.blur,t.tint,t.selectedTint};}
    static boolean exact(Theme t,int i){float[] a=values(t),b=EXPECTED[i];for(int k=0;k<a.length;k++)if(a[k]!=b[k])return false;return true;}
    static void render(Ui ui,double time){ui.render(painter,1360,870,time);}
    static boolean synchronizedFields(Ui ui,int i){for(int k=0;k<FIELDS.length;k++){
        if(Math.abs(((Slider)ui.find(FIELDS[k])).value()-EXPECTED[i][k])>1e-6)return false;
        if(Math.abs(((Spinner)ui.find(FIELDS[k]+"Value")).number()-EXPECTED[i][k])>1e-6)return false;
    }return true;}
    public static void main(String[] args){
        for(int mode=0;mode<2;mode++)for(int i=0;i<3;i++){
            Theme t=mode==0?Theme.dark():Theme.light();
            t.background=0xff443322;t.accent=0xff996633;t.highlight=0xffddccbb;t.fontFamily="Dialog";
            t.cornerSmoothing=.7f;t.radius=13;t.reducedMotion=true;t.antialiasing=Antialiasing.ANALYTIC;
            Theme result=PRESETS[i].applyTo(t);
            ok(result==t&&exact(t,i),NAMES[i]+" writes all eight exact values in "+(mode==0?"dark":"light")+" theme");
            ok(t.background==0xff443322&&t.accent==0xff996633&&t.highlight==0xffddccbb&&t.fontFamily.equals("Dialog")&&t.cornerSmoothing==.7f&&t.radius==13&&t.reducedMotion&&t.antialiasing==Antialiasing.ANALYTIC&&t.dark==(mode==0),"preset retains non-material style and theme identity");
        }
        for(int i=0;i<3;i++)ok(PRESETS[i].displayName().equals(NAMES[i]),"exact requested label: "+NAMES[i]);
        boolean rejected=false;try{MaterialPreset.NORMAL.applyTo(null);}catch(NullPointerException e){rejected=true;}ok(rejected,"null theme is rejected before mutation");
        Ui ui=new Ui();ui.resize(1360,870);Gallery gallery=new Gallery(ui,0);gallery.openMaterialSettings();render(ui,1);
        GlassSettingsPanel panel=(GlassSettingsPanel)ui.find("materialSettingsPanel");
        float previousSigma=ui.theme().sigma;ok(previousSigma==18,"opening panel does not auto-apply a template");
        ui.background().grid(true).animated(false);
        int[] sequence={0,1,2,0,2,1};
        for(int i:sequence){
            ui.find(IDS[i]).activate();render(ui,2);
            ok(exact(ui.theme(),i)&&synchronizedFields(ui,i),"button "+NAMES[i]+" applies every value and synchronizes all 16 editors");
            ok(ui.background().grid()&&!ui.background().animated(),"template preserves grid/animation controls");
            ok(((Switch)ui.find("materialBlurEnabled")).selected()==(EXPECTED[i][0]>0),"blur switch reflects sigma for "+NAMES[i]);
        }
        ui.find("themeToggle").activate();render(ui,3);ok(!ui.theme().dark&&exact(ui.theme(),1),"light/dark switch preserves the chosen material");
        ((Dialog)ui.find("materialSettingsDialog")).close();gallery.page(9);render(ui,4);gallery.openMaterialSettings();render(ui,5);
        ok(exact(ui.theme(),1)&&synchronizedFields(ui,1),"template persists across scene navigation and dialog reopen");
        panel=(GlassSettingsPanel)ui.find("materialSettingsPanel");
        Spinner edit=(Spinner)ui.find("materialSigmaValue");ui.focus(edit);edit.value("7.5");panel.applyPreset(MaterialPreset.LIQUID_GLASS);ui.focus(null);render(ui,6);
        ok(exact(ui.theme(),1)&&edit.number()==1.5,"explicit preset replaces unfinished focused numeric edits");
        panel.applyPreset(MaterialPreset.NORMAL);ok(exact(ui.theme(),2)&&!((Switch)ui.find("materialBlurEnabled")).selected(),"Normal disables sigma and mix but keeps requested highlighter 1.5");
        panel.setBlurEnabled(true);ok(ui.theme().sigma==1.5f&&ui.theme().blur==0,"manual blur enable restores last nonzero sigma without inventing a new mix");
        ui.find("materialMorden").activate();render(ui,7);Slider sigma=(Slider)ui.find("materialSigma");sigma.value(11);sigma.changed();render(ui,8);
        ok(ui.theme().sigma==11,"template does not lock subsequent manual adjustment");
        ui.find("materialMorden").activate();render(ui,9);ok(exact(ui.theme(),0),"same template can be reapplied to restore exact values");
        ui.find("materialReset").activate();render(ui,10);ok(ui.theme().sigma==18&&ui.theme().shine==.82f&&ui.theme().dispersion==.85f,"existing default reset remains unchanged");
        for(String id:new String[]{"materialClear","materialSoft","materialNeutral"}){ui.find(id).activate();render(ui,11);ok(ui.theme().sigma>0&&ui.theme().dispersion>0,"original preset remains functional: "+id);}
        for(int width:new int[]{728,590,589,430,384,300,240,180})for(float gap:new float[]{12,20}){
            Ui narrow=new Ui();GlassSettingsPanel p=new GlassSettingsPanel();p.gap(gap);p.bounds(0,0,width,p.preferredHeight(width));narrow.root().add(p);
            narrow.render(painter,width+40,1600,1);
            boolean fits=true,sameGaps=true;
            String[][] groups={IDS,new String[]{"materialClear","materialSoft","materialNeutral","materialReset"}};
            for(String[] group:groups){Widget previous=null;for(String id:group){Widget b=narrow.find(id);
                fits&=b.x()>=0&&b.y()>=0&&b.x()+b.width()<=width+.002&&b.y()+b.height()<=p.height()+.002;
                if(previous!=null&&Math.abs(b.y()-previous.y())<.002)sameGaps&=Math.abs(b.x()-previous.x()-previous.width()-gap)<.002;
                previous=b;
            }}
            Widget note=narrow.find("materialNote");fits&=Math.abs(note.y()+note.height()-p.height())<.002;
            ok(fits&&sameGaps&&Math.abs(p.height()-p.preferredHeight(width))<.002,"no overlap/overflow and common measured gap at width "+width+", gap "+gap);
        }
        System.out.println("TOTAL "+checks+" MATERIAL PRESET CHECKS PASSED");
    }
}
