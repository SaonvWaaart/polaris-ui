import polaris.sdk.ui.*;
import polaris.sdk.ui.controls.*;
import polaris.sdk.ui.demo.Gallery;
import java.util.*;

/** Deterministic model/layout/controller checks; real shader pixels have a separate test. */
public final class MaterialSettingsTest {
 static int checks;static final LogicTest.RecordingPainter painter=new LogicTest.RecordingPainter();
 static void ok(boolean condition,String message){if(!condition)throw new AssertionError(message);System.out.println("PASS SETTINGS LOGIC "+(++checks)+": "+message);}
 static void reject(Runnable run,String name){boolean thrown=false;try{run.run();}catch(IllegalArgumentException e){thrown=true;}ok(thrown,name);}
 static void frame(Ui ui,double t){ui.render(painter,1360,870,t);}
 static void parameter(Ui ui,String id,double value){Slider s=(Slider)ui.find(id);s.value(value);s.changed();frame(ui,2);}
 public static void main(String[] args){
  Theme t=Theme.dark();t.sigma(9).blur(.62f).refraction(17).shine(.5f).dispersion(.6f).opacity(.95f);
  ok(t.sigma==9&&t.blur==.62f&&t.refraction==17&&t.shine==.5f&&t.dispersion==.6f&&t.surfaceOpacity==.95f,"validated material fluent setters update actual render fields");
  reject(()->t.sigma(33),"sigma bound");reject(()->t.refraction(Float.NaN),"nonfinite strength");reject(()->t.blur(-.1f),"blur mix bound");reject(()->t.dispersion(3),"color separation bound");reject(()->t.opacity(1.1f),"surface alpha bound");
  BackgroundSettings bg=new BackgroundSettings();ok(!bg.grid()&&bg.animated(),"background defaults remain unchanged");bg.grid(true);bg.time(10);float time=bg.time(10.2);bg.animated(false);ok(bg.time(20)==time&&bg.time(23)==time,"pause freezes current background time rather than jumping to zero");bg.animated(true);ok(bg.time(23.1)>time&&bg.time(23.1)<time+.11f,"resuming continues smoothly without accumulated paused time");
  Ui ui=new Ui();ui.resize(1360,870);Gallery gallery=new Gallery(ui,0);frame(ui,1);
  ok(ui.find("openMaterialSettings")!=null,"visible settings opener on the main toolbar");
  ui.theme().sigma(7).blur(.6f).refraction(21);gallery.openMaterialSettings();frame(ui,1.3);
  ok(ui.find("materialSettingsDialog") instanceof GlassSettingsDialog,"opens non-modal glass settings dialog");
  ok(((Slider)ui.find("materialSigma")).value()==7&&((Slider)ui.find("materialRefraction")).value()==21,"settings initialize from actual material, not hardcoded defaults");
  parameter(ui,"materialSigma",11.5);ok(ui.theme().sigma==11.5f,"sigma slider writes Gaussian standard deviation");
  parameter(ui,"materialBlur",.25);ok(ui.theme().blur==.25f,"blur mix independently updates");
  parameter(ui,"materialRefraction",29);ok(ui.theme().refraction==29,"refraction slider writes full range");
  parameter(ui,"materialShine",.8);ok(ui.theme().shine==.8f,"highlight slider binding");
  parameter(ui,"materialDispersion",1.2);ok(ui.theme().dispersion==1.2f,"RGB separation binding");
  parameter(ui,"materialTint",.3);ok(ui.theme().tint==.3f,"material tint binding");
  parameter(ui,"materialOpacity",.85);ok(ui.theme().surfaceOpacity==.85f,"compositing opacity binding");
  parameter(ui,"materialSelectedTint",.4);ok(ui.theme().selectedTint==.4f,"selected tint binding");
  ui.find("materialGrid").activate();ok(ui.background().grid(),"grid switch changes real background model");ui.find("materialAnimate").activate();ok(!ui.background().animated(),"animation switch changes clock mode");
  ui.find("materialBlurEnabled").activate();ok(ui.theme().sigma==0&&ui.theme().blur==.25f,"blur disable preserves mix");ui.find("materialBlurEnabled").activate();ok(ui.theme().sigma==11.5f,"blur enable restores previous nonzero sigma");
  ui.theme().sigma(22).refraction(6);frame(ui,2.1);ok(((Slider)ui.find("materialSigma")).value()==22&&((Spinner)ui.find("materialSigmaValue")).number()==22,"external API edits synchronize slider and numeric editor");
  Spinner numeric=(Spinner)ui.find("materialSigmaValue");numeric.number(16.5);numeric.changed();frame(ui,2.2);ok(ui.theme().sigma==16.5f&&((Slider)ui.find("materialSigma")).value()==16.5,"horizontal +/- numeric editor shares the same binding");
  ui.find("themeToggle").activate();frame(ui,2.3);ok(!ui.theme().dark&&ui.theme().sigma==16.5f&&ui.theme().refraction==6&&ui.background().grid(),"light/dark appearance no longer erases material/background settings");
  int accent=0xffcc8855;ui.theme().accent(accent).cornerSmoothing(.77f);ui.find("materialReset").activate();frame(ui,2.4);ok(ui.theme().sigma==18&&ui.theme().blur==.98f&&ui.theme().accent==accent&&ui.theme().cornerSmoothing==.77f&&ui.background().grid(),"material reset does not erase user palette, geometry or grid");
  Widget sigma=ui.find("materialSigma"),blur=ui.find("materialBlur");ok(Math.abs(sigma.width()-blur.width())<.001f&&Math.abs(blur.absoluteX()-(sigma.absoluteX()+sigma.width())-Spacing.GAP)<.001,"equal column widths and common nested spacing");
  ((Dialog)ui.find("materialSettingsDialog")).close();ui.theme().sigma(13).refraction(24);for(int i=0;i<9;i++){gallery.page(i);frame(ui,3+i*.1);ok(ui.find("openMaterialSettings")!=null&&ui.theme().sigma==13,"settings opener and values survive page "+i);}
  gallery.openMaterialSettings();frame(ui,4);ok(((Slider)ui.find("materialSigma")).value()==13&&((Slider)ui.find("materialRefraction")).value()==24,"reopened dialog reads current values without reset");
  Ui narrow=new Ui();GlassSettingsPanel embedded=new GlassSettingsPanel();embedded.bounds(0,0,430,embedded.preferredHeight(430));narrow.root().add(embedded);narrow.render(painter,500,1100,1);
  ok(narrow.find("materialBlur").absoluteY()>narrow.find("materialSigma").absoluteY(),"narrow embedding reflows to one column");
  ok(narrow.find("materialReset").absoluteY()+narrow.find("materialReset").height()<embedded.height(),"single-column content remains inside measured panel height");
  System.out.println("TOTAL "+checks+" MATERIAL SETTINGS LOGIC CHECKS PASSED");
 }
}
