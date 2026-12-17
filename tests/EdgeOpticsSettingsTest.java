import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;
import polaris.sdk.ui.demo.Gallery;

/** Current defaults/presets/API regressions for the 2.4.3 optical repair. */
public final class EdgeOpticsSettingsTest {
 static int n;static LogicTest.RecordingPainter painter=new LogicTest.RecordingPainter();
 static void ok(boolean yes,String what){if(!yes)throw new AssertionError(what);System.out.println("PASS EDGE OPTICS SETTINGS "+(++n)+": "+what);}
 static void draw(Ui ui,double time){ui.render(painter,1360,870,time);}
 static void slider(Ui ui,String id,double value){Slider s=(Slider)ui.find(id);s.value(value);s.changed();draw(ui,2);}
 static boolean neutral(int c){return (c&255)==((c>>8)&255)&&(c&255)==((c>>16)&255);}
 public static void main(String[] args){
  Theme dark=Theme.dark(),light=Theme.light();
  ok(dark.shine==.82f&&dark.dispersion==.85f,"default dark material enables both resolved reflection and dispersion");
  ok(light.shine==dark.shine&&light.dispersion==dark.dispersion,"light theme does not silently erase either optical setting");
  ok(dark.sigma==18&&dark.blur==.98f&&dark.surfaceOpacity==1,"strong body blur and no extra alpha leakage preserved");
  ok(neutral(dark.accent)&&neutral(light.accent)&&neutral(dark.surface)&&neutral(light.surface)&&neutral(dark.highlight)&&neutral(light.highlight),"optical dispersion is not a blue accent/tint/selection palette");
  Theme copy=dark.copy();ok(copy.shine==dark.shine&&copy.dispersion==dark.dispersion,"Theme.copy preserves nonzero optical defaults");
  copy.shine(0).dispersion(0);ok(copy.shine==0&&copy.dispersion==0&&dark.shine>0&&dark.dispersion>0,"explicit OFF values remain supported and copies remain independent");
  Ui ui=new Ui();ui.resize(1360,870);Gallery gallery=new Gallery(ui,0);gallery.openMaterialSettings();draw(ui,1);
  ok(((Slider)ui.find("materialShine")).value()==ui.theme().shine&&((Slider)ui.find("materialDispersion")).value()==ui.theme().dispersion,"sliders expose actual nonzero defaults");
  slider(ui,"materialShine",0);ok(ui.theme().shine==0&&ui.theme().dispersion>0,"highlight control does not disable chromatic separation");
  slider(ui,"materialDispersion",0);ok(ui.theme().dispersion==0&&ui.theme().sigma==18,"color separation control does not alter Gaussian sigma");
  slider(ui,"materialDispersion",2);ok(ui.theme().dispersion==2&&((Spinner)ui.find("materialDispersionValue")).number()==2,"RGB slider full scale synchronizes the exact numeric display");
  Spinner numeric=(Spinner)ui.find("materialShineValue");numeric.number(1.25);numeric.changed();draw(ui,2.1);ok(ui.theme().shine==1.25f&&((Slider)ui.find("materialShine")).value()==1.25,"horizontal numeric editor writes the real highlight strength");
  String[] presets={"materialClear","materialSoft","materialNeutral","materialReset"};
  for(String id:presets){ui.find(id).activate();draw(ui,3);ok(ui.theme().shine>0&&ui.theme().dispersion>0,"preset "+id+" keeps a nonzero edge response");}
  ui.find("materialNeutral").activate();float low=ui.theme().shine,lowColor=ui.theme().dispersion;ui.find("materialReset").activate();
  ok(low<ui.theme().shine&&lowColor<ui.theme().dispersion,"low-reflection preset is distinct from restore-default");
  slider(ui,"materialShine",1.2);slider(ui,"materialDispersion",1.7);ui.find("themeToggle").activate();draw(ui,4);
  ok(!ui.theme().dark&&ui.theme().shine==1.2f&&ui.theme().dispersion==1.7f,"appearance toggle preserves tuned reflection and chromatic offsets");
  ui.theme().highlight(0xffeeddbb).cornerSmoothing(.77f);ui.background().grid(true);ui.find("materialReset").activate();draw(ui,5);
  ok(ui.theme().highlight==0xffeeddbb&&ui.theme().cornerSmoothing==.77f&&ui.background().grid(),"material reset still preserves custom palette, Bezier parameters and live grid");
  ((Dialog)ui.find("materialSettingsDialog")).close();ui.theme().shine(.92f).dispersion(1.1f);gallery.page(5);gallery.openMaterialSettings();draw(ui,6);
  ok(ui.theme().shine==.92f&&ui.theme().dispersion==1.1f,"page switches/reopening never wipe tuned optics");
  ok(((Slider)ui.find("materialShine")).value()==ui.theme().shine&&((Spinner)ui.find("materialDispersionValue")).number()>1,"reopened editor pulls current shared Theme rather than stale fields");
  System.out.println("TOTAL "+n+" EDGE OPTICS SETTINGS CHECKS PASSED");
 }
}
